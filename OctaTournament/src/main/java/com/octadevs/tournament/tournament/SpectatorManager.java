package com.octadevs.tournament.tournament;

import com.octadevs.tournament.configuration.ConfigManager;
import com.octadevs.tournament.matches.Match;
import com.octadevs.tournament.matches.MatchManager;
import com.octadevs.tournament.utilities.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class SpectatorManager {
    private final ConfigManager config;
    private final MatchManager matchManager;
    private final Set<UUID> spectators = ConcurrentHashMap.newKeySet();

    public SpectatorManager(ConfigManager config, MatchManager matchManager) {
        this.config = config;
        this.matchManager = matchManager;
    }

    public boolean isSpectating(UUID uuid) {
        return spectators.contains(uuid);
    }

    public void spectate(Player player, TournamentManager tm, String targetName) {
        if (matchManager.isInMatch(player.getUniqueId())) {
            MessageUtil.send(player, config.getPrefix() + "&cYou cannot spectate while in an active match!");
            return;
        }
        TournamentPlayer tp = tm.getPlayer(player.getUniqueId());
        if (tp != null && tp.getState() == PlayerState.PARTICIPANT && tm.getPhase() == TournamentPhase.PHASE_1) {
            MessageUtil.send(player, config.getPrefix() + "&cFinish or wait for Phase 1 to end before spectating!");
            return;
        }

        Match targetMatch = null;
        if (targetName != null && !targetName.isEmpty()) {
            Player target = Bukkit.getPlayerExact(targetName);
            if (target == null) {
                MessageUtil.send(player, config.getPrefix() + "&cPlayer &e" + targetName + " &cis not online.");
                return;
            }
            targetMatch = matchManager.getMatch(target.getUniqueId());
            if (targetMatch == null) {
                MessageUtil.send(player, config.getPrefix() + "&e" + target.getName() + " &cis not in an active match.");
                return;
            }
        } else {
            List<Match> active = matchManager.getActiveMatches();
            if (active.isEmpty()) {
                MessageUtil.send(player, config.getPrefix() + "&eThere are no active matches to spectate right now.");
                return;
            }
            targetMatch = active.get(0);
        }

        Location specLoc = targetMatch.isChampionship()
                ? config.getChampionshipSpectatorLocation()
                : config.getPvpSpectatorLocation(Math.max(0, targetMatch.getArenaIndex()));

        spectators.add(player.getUniqueId());
        player.setGameMode(GameMode.ADVENTURE);
        player.setAllowFlight(true);
        player.setFlying(true);
        player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, Integer.MAX_VALUE, 0, false, false));
        player.teleport(specLoc);

        MessageUtil.send(player, config.getPrefix() + "&aNow spectating &e"
                + targetMatch.getPlayer1Name() + " &fvs &e" + targetMatch.getPlayer2Name()
                + " &7(Use &e/octa unspectate &7to return).");
    }

    public void unspectate(Player player, TournamentManager tm) {
        if (!spectators.remove(player.getUniqueId())) {
            MessageUtil.send(player, config.getPrefix() + "&eYou are not currently spectating.");
            return;
        }
        restorePlayer(player, tm);
        MessageUtil.send(player, config.getPrefix() + "&aReturned from spectator mode.");
    }

    public void restoreForMatch(Match match, TournamentManager tm) {
        for (UUID uid : spectators) {
            Player p = Bukkit.getPlayer(uid);
            if (p != null && p.isOnline()) {
                // Keep spectators if other matches are running, otherwise return them
                if (matchManager.getActiveMatches().isEmpty()) {
                    spectators.remove(uid);
                    restorePlayer(p, tm);
                }
            }
        }
    }

    private void restorePlayer(Player player, TournamentManager tm) {
        player.setFlying(false);
        player.setAllowFlight(false);
        player.removePotionEffect(PotionEffectType.INVISIBILITY);
        player.setGameMode(GameMode.ADVENTURE);

        TournamentPlayer tp = tm.getPlayer(player.getUniqueId());
        boolean inTournament = tp != null && (tp.getState() == PlayerState.PARTICIPANT
                || tp.getState() == PlayerState.PHASE_2 || tp.getState() == PlayerState.PHASE_3);
        player.teleport(inTournament ? config.getLocation("waiting_area") : config.getLocation("lobby_spawn"));
    }
}
