package com.octadevs.tournament.gamemodes;

import com.octadevs.tournament.OctaTournamentPlugin;
import com.octadevs.tournament.maps.ArenaMap;
import com.octadevs.tournament.utilities.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;

public class DuelBracketMode extends AbstractArenaGameMode {
    private final List<UUID> bracketQueue = new ArrayList<>();
    private UUID currentP1;
    private UUID currentP2;
    private int bestOf = 1;
    private int p1Wins = 0;
    private int p2Wins = 0;

    public DuelBracketMode(OctaTournamentPlugin plugin) {
        super(plugin);
    }

    public void setBestOf(int bestOf) {
        this.bestOf = Math.max(1, bestOf);
    }

    @Override
    public String id() { return "DUEL_BRACKET"; }

    @Override
    protected void onModeStart(ArenaMap arena, List<Player> participants) {
        bracketQueue.clear();
        for (Player p : participants) {
            if (p != null && p.isOnline()) bracketQueue.add(p.getUniqueId());
        }
        Collections.shuffle(bracketQueue);
        MessageUtil.broadcast("&b&lDUEL BRACKET! &f1v1 elimination bracket (Best of " + bestOf + ")!");
        startNextBracketMatch();
    }

    private void startNextBracketMatch() {
        if (!running) return;
        if (bracketQueue.size() <= 1) {
            if (bracketQueue.size() == 1) {
                UUID champ = bracketQueue.get(0);
                scores.put(champ, 250);
                Player p = Bukkit.getPlayer(champ);
                if (p != null) {
                    MessageUtil.broadcast("&6🏆 &e" + p.getName() + " &awon the Duel Bracket!");
                }
            }
            this.finished = true;
            return;
        }

        currentP1 = bracketQueue.remove(0);
        currentP2 = bracketQueue.remove(0);
        p1Wins = 0;
        p2Wins = 0;
        spawnDuelists();
    }

    private void spawnDuelists() {
        Player p1 = Bukkit.getPlayer(currentP1);
        Player p2 = Bukkit.getPlayer(currentP2);
        if (p1 == null || p2 == null) {
            if (p1 != null) bracketQueue.add(p1.getUniqueId());
            if (p2 != null) bracketQueue.add(p2.getUniqueId());
            startNextBracketMatch();
            return;
        }
        List<Location> spawns = arena.getSpawns();
        if (spawns.size() >= 2) {
            p1.teleport(spawns.get(0));
            p2.teleport(spawns.get(1));
        }
        plugin.getKitManager().giveNetheritePvPKit(p1);
        plugin.getKitManager().giveNetheritePvPKit(p2);
        MessageUtil.broadcast("&c&lBRACKET DUEL: &e" + p1.getName() + " &fvs &e" + p2.getName());
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        if (!running) return;
        UUID dead = event.getEntity().getUniqueId();
        if (!dead.equals(currentP1) && !dead.equals(currentP2)) return;
        event.getDrops().clear();
        event.deathMessage(null);

        UUID win = dead.equals(currentP1) ? currentP2 : currentP1;
        if (win.equals(currentP1)) p1Wins++; else p2Wins++;
        addPoints(win, 50);

        int needed = (bestOf / 2) + 1;
        if (p1Wins >= needed || p2Wins >= needed) {
            bracketQueue.add(win);
            eliminatePlayer(event.getEntity(), "Lost in Duel Bracket");
            new BukkitRunnable() {
                @Override
                public void run() { startNextBracketMatch(); }
            }.runTaskLater(plugin, 40L);
        } else {
            new BukkitRunnable() {
                @Override
                public void run() { spawnDuelists(); }
            }.runTaskLater(plugin, 40L);
        }
    }
}
