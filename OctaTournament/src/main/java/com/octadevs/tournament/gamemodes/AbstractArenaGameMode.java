package com.octadevs.tournament.gamemodes;

import com.octadevs.tournament.OctaTournamentPlugin;
import com.octadevs.tournament.events.PlayerWinEvent;
import com.octadevs.tournament.maps.ArenaMap;
import com.octadevs.tournament.utilities.MessageUtil;
import com.octadevs.tournament.utilities.SoundUtil;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public abstract class AbstractArenaGameMode implements com.octadevs.tournament.gamemodes.GameMode, Listener {
    protected final OctaTournamentPlugin plugin;
    protected ArenaMap arena;
    protected final Set<UUID> activeParticipants = ConcurrentHashMap.newKeySet();
    protected final Set<UUID> alive = ConcurrentHashMap.newKeySet();
    protected final Map<UUID, Integer> scores = new ConcurrentHashMap<>();
    protected final List<BukkitTask> tasks = new ArrayList<>();
    protected boolean finished = false;
    protected boolean running = false;

    protected AbstractArenaGameMode(OctaTournamentPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void start(ArenaMap arena, List<Player> participants) {
        stop();
        this.arena = arena;
        this.finished = false;
        this.running = true;
        this.scores.clear();
        this.alive.clear();
        this.activeParticipants.clear();

        plugin.getMapManager().ensureArenaBuilt(arena);

        List<Location> spawns = arena.getSpawns();
        int idx = 0;
        for (Player p : participants) {
            if (p == null || !p.isOnline()) continue;
            activeParticipants.add(p.getUniqueId());
            alive.add(p.getUniqueId());
            scores.put(p.getUniqueId(), 10); // base participation points
            p.setGameMode(GameMode.ADVENTURE);
            p.setHealth(20.0);
            p.setFoodLevel(20);
            p.getInventory().clear();
            if (!spawns.isEmpty()) {
                p.teleport(spawns.get(idx % spawns.size()));
                idx++;
            }
        }

        Bukkit.getPluginManager().registerEvents(this, plugin);
        onModeStart(arena, participants);
    }

    protected abstract void onModeStart(ArenaMap arena, List<Player> participants);

    protected void onModeStop() {}

    @Override
    public void stop() {
        this.running = false;
        this.finished = true;
        HandlerList.unregisterAll(this);
        for (BukkitTask t : tasks) {
            if (t != null && !t.isCancelled()) t.cancel();
        }
        tasks.clear();
        onModeStop();
        activeParticipants.clear();
        alive.clear();
    }

    protected void eliminatePlayer(Player player, String reason) {
        if (!running || player == null || !alive.remove(player.getUniqueId())) return;
        int placementPoints = Math.max(10, (activeParticipants.size() - alive.size()) * 15);
        scores.put(player.getUniqueId(), placementPoints);

        player.getInventory().clear();
        player.setGameMode(GameMode.SPECTATOR);
        MessageUtil.send(player, "&c&lELIMINATED! &7(" + reason + ") &e+" + placementPoints + " pts");
        SoundUtil.play(player, "ENTITY_VILLAGER_NO", 1.0f, 0.9f);

        if (alive.size() <= 1 && activeParticipants.size() >= 2) {
            finishWithSurvivor();
        } else if (alive.isEmpty()) {
            this.finished = true;
        }
    }

    protected void finishWithSurvivor() {
        if (finished) return;
        this.finished = true;
        if (alive.size() == 1) {
            UUID winId = alive.iterator().next();
            int winPts = activeParticipants.size() * 25 + 50;
            scores.put(winId, winPts);
            Player winner = Bukkit.getPlayer(winId);
            if (winner != null) {
                MessageUtil.broadcast("&6🏆 &e" + winner.getName() + " &awon &b" + id() + " &a(&e+" + winPts + " pts&a)!");
                Bukkit.getPluginManager().callEvent(new PlayerWinEvent(winner, id(), winPts));
            }
        }
    }

    protected void addPoints(UUID uuid, int delta) {
        scores.merge(uuid, delta, Integer::sum);
    }

    @Override
    public Map<UUID, Integer> getScores() {
        return Collections.unmodifiableMap(scores);
    }

    @Override
    public boolean isFinished() {
        return finished;
    }
}
