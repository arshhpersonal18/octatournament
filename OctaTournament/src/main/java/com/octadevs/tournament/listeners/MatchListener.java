package com.octadevs.tournament.listeners;

import com.octadevs.tournament.configuration.ConfigManager;
import com.octadevs.tournament.matches.Match;
import com.octadevs.tournament.matches.MatchManager;
import com.octadevs.tournament.phases.Phase3ChampionshipManager;
import com.octadevs.tournament.tournament.TournamentManager;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.UUID;

public class MatchListener implements Listener {
    private final ConfigManager config;
    private final MatchManager matchManager;
    private final Phase3ChampionshipManager phase3;
    private final TournamentManager tm;

    public MatchListener(ConfigManager config, MatchManager matchManager, Phase3ChampionshipManager phase3, TournamentManager tm) {
        this.config = config;
        this.matchManager = matchManager;
        this.phase3 = phase3;
        this.tm = tm;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerDamageByPlayer(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player victim)) return;
        if (!(event.getDamager() instanceof Player attacker)) return;

        // Allow Practice Duels
        if (tm.getPracticeManager().isInPracticeDuel(victim.getUniqueId())
                && tm.getPracticeManager().isInPracticeDuel(attacker.getUniqueId())) {
            return;
        }

        Match victimMatch = matchManager.getMatch(victim.getUniqueId());
        Match attackerMatch = matchManager.getMatch(attacker.getUniqueId());

        if (victimMatch == null || !victimMatch.equals(attackerMatch) || !victimMatch.isPvpEnabled()) {
            event.setCancelled(true);
            return;
        }

        victimMatch.addDamage(attacker.getUniqueId(), event.getFinalDamage());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onConsumeGapple(PlayerItemConsumeEvent event) {
        if (event.getItem().getType() != Material.GOLDEN_APPLE) return;
        Match m = matchManager.getMatch(event.getPlayer().getUniqueId());
        if (m != null) {
            m.addGapple(event.getPlayer().getUniqueId());
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player loser = event.getEntity();

        // Practice duel death
        if (tm.getPracticeManager().isInPracticeDuel(loser.getUniqueId())) {
            event.getDrops().clear();
            event.setDroppedExp(0);
            event.deathMessage(null);
            loser.getServer().getScheduler().runTaskLater(
                    loser.getServer().getPluginManager().getPlugin("OctaTournament"),
                    () -> {
                        if (loser.isDead()) loser.spigot().respawn();
                        tm.getPracticeManager().endPracticeDuel(loser.getUniqueId(), tm);
                    }, 2L
            );
            return;
        }

        Match match = matchManager.getMatch(loser.getUniqueId());
        if (match == null) return;

        if (match.getState() != Match.State.FIGHTING) {
            event.getDrops().clear();
            return;
        }

        event.getDrops().clear();
        event.setDroppedExp(0);
        event.deathMessage(null);

        UUID loserUuid = loser.getUniqueId();
        UUID winnerUuid = match.getOpponent(loserUuid);
        if (winnerUuid == null) return;

        loser.getServer().getScheduler().runTaskLater(
                loser.getServer().getPluginManager().getPlugin("OctaTournament"),
                () -> {
                    if (loser.isDead()) {
                        loser.spigot().respawn();
                    }
                }, 2L
        );

        if (match.isChampionship()) {
            phase3.handleRoundWin(tm, winnerUuid, loserUuid);
        } else {
            matchManager.handlePhase2Win(tm, match, winnerUuid, loserUuid, "Defeated");
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player leaver = event.getPlayer();

        if (tm.getPracticeManager().isInPracticeDuel(leaver.getUniqueId())) {
            tm.getPracticeManager().endPracticeDuel(leaver.getUniqueId(), tm);
            return;
        }

        Match match = matchManager.getMatch(leaver.getUniqueId());
        if (match == null) return;

        if (!config.isDisconnectForfeit()) {
            matchManager.cancelMatch(match);
            return;
        }

        if (match.getState() == Match.State.ENDED || match.getState() == Match.State.CANCELLED) {
            return;
        }

        UUID loserUuid = leaver.getUniqueId();
        UUID winnerUuid = match.getOpponent(loserUuid);
        if (winnerUuid == null) return;

        if (match.isChampionship()) {
            match.setPvpEnabled(false);
            phase3.handleRoundWin(tm, winnerUuid, loserUuid);
        } else {
            matchManager.handlePhase2Win(tm, match, winnerUuid, loserUuid, "Disconnect Forfeit");
        }
    }
}
