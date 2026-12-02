package com.octadevs.tournament.phases;

import com.octadevs.tournament.arenas.ArenaManager;
import com.octadevs.tournament.configuration.ConfigManager;
import com.octadevs.tournament.kits.KitManager;
import com.octadevs.tournament.storage.SQLiteStorage;
import com.octadevs.tournament.tournament.PlayerState;
import com.octadevs.tournament.tournament.PlayerStats;
import com.octadevs.tournament.tournament.TournamentManager;
import com.octadevs.tournament.tournament.TournamentPhase;
import com.octadevs.tournament.tournament.TournamentPlayer;
import com.octadevs.tournament.utilities.MessageUtil;
import com.octadevs.tournament.utilities.SoundUtil;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.List;

public class Phase1ParkourManager {
    private final ConfigManager config;
    private final ArenaManager arenaManager;
    private final KitManager kitManager;
    private final SQLiteStorage storage;
    private boolean active = false;
    private long startedAtMs = 0L;

    public Phase1ParkourManager(ConfigManager config, ArenaManager arenaManager, KitManager kitManager, SQLiteStorage storage) {
        this.config = config;
        this.arenaManager = arenaManager;
        this.kitManager = kitManager;
        this.storage = storage;
    }

    public boolean isActive() {
        return active;
    }

    public void start(TournamentManager tm) {
        tm.setRegistrationOpen(false);
        tm.setPhase(TournamentPhase.PHASE_1);
        arenaManager.buildParkourArena();
        this.active = true;
        this.startedAtMs = System.currentTimeMillis();

        Location startLoc = config.getLocation("parkour_spawn");
        List<TournamentPlayer> participants = tm.getPlayersByState(PlayerState.PARTICIPANT);

        for (TournamentPlayer tp : participants) {
            if (tm.isHost(tp.getUuid())) continue;
            Player p = Bukkit.getPlayer(tp.getUuid());
            if (p != null) {
                kitManager.clearAndResetPlayer(p);
                p.setGameMode(GameMode.ADVENTURE);
                p.teleport(startLoc);
            }
        }

        MessageUtil.broadcast("");
        MessageUtil.broadcast("&b&lOCTA TOURNAMENT");
        MessageUtil.broadcast("&e&lPHASE 1 - PARKOUR QUALIFICATION HAS BEGUN!");
        MessageUtil.broadcast("&7Reach the gold finish plate to qualify for Phase 2!");
        MessageUtil.broadcast("");

        MessageUtil.broadcastTitle("&b&lOCTA TOURNAMENT", "&ePHASE 1 - PARKOUR QUALIFICATION", 10, 70, 20);
        SoundUtil.playAll(config.getSoundName("victory", "ENTITY_PLAYER_LEVELUP"), 1.0f, 1.0f);
    }

    public synchronized void handleFinish(TournamentManager tm, Player player) {
        if (tm.isHost(player.getUniqueId())) return;

        // Practice mode finish
        if (!active) {
            if (tm.getPracticeManager().isPracticingParkour(player.getUniqueId())) {
                MessageUtil.title(player, "&a&lPRACTICE COMPLETE!", "&7Nice run!", 5, 40, 10);
                SoundUtil.play(player, config.getSoundName("qualify", "UI_TOAST_CHALLENGE_COMPLETE"), 1.0f, 1.2f);
                tm.getPracticeManager().leavePractice(player, tm);
            }
            return;
        }

        TournamentPlayer tp = tm.getPlayer(player.getUniqueId());
        if (tp == null || tp.getState() != PlayerState.PARTICIPANT) {
            return;
        }

        long elapsedMs = Math.max(1000L, System.currentTimeMillis() - startedAtMs);
        PlayerStats stats = tm.getOrCreateStats(player.getUniqueId(), player.getName());
        stats.updateParkourPb(elapsedMs);
        storage.saveStatsAsync(stats);

        tp.setState(PlayerState.PHASE_2);
        storage.savePlayerAsync(tp);

        kitManager.clearAndResetPlayer(player);
        player.setGameMode(GameMode.ADVENTURE);
        player.teleport(config.getLocation("waiting_area"));

        String timeSec = String.format("%.1fs", elapsedMs / 1000.0);
        MessageUtil.title(player, "&a&lCONGRATULATIONS!", "&eQualified in " + timeSec + "!", 10, 60, 15);
        MessageUtil.send(player, config.getPrefix() + config.getMessage("qualify_message",
                "&a&lCONGRATULATIONS! &fYou have qualified for Phase 2!") + " &7(" + timeSec + ")");
        SoundUtil.play(player, config.getSoundName("qualify", "UI_TOAST_CHALLENGE_COMPLETE"), 1.0f, 1.2f);
        MessageUtil.broadcast(config.getPrefix() + "&e" + player.getName() + " &ahas qualified for Phase 2! &7(" + timeSec + ")");
    }

    public void stop(TournamentManager tm) {
        this.active = false;
        Location waiting = config.getLocation("waiting_area");
        Location lobby = config.getLocation("lobby_spawn");

        for (TournamentPlayer tp : tm.getPlayersByState(PlayerState.PARTICIPANT)) {
            if (tm.isHost(tp.getUuid())) continue;
            tp.setState(PlayerState.ELIMINATED);
            tp.setEliminatedRound("Phase 1 - Parkour");
            storage.savePlayerAsync(tp);

            Player p = Bukkit.getPlayer(tp.getUuid());
            if (p != null) {
                kitManager.clearAndResetPlayer(p);
                p.setGameMode(GameMode.ADVENTURE);
                p.teleport(lobby);
                MessageUtil.send(p, config.getPrefix() + config.getMessage("phase1_eliminated",
                        "&cYou couldn't qualify for the next round. Thanks for playing!"));
            }
        }

        for (TournamentPlayer tp : tm.getPlayersByState(PlayerState.PHASE_2)) {
            Player p = Bukkit.getPlayer(tp.getUuid());
            if (p != null) {
                p.teleport(waiting);
            }
        }

        arenaManager.removeParkourArena();
        MessageUtil.broadcast(config.getPrefix() + "&ePhase 1 Parkour Qualification has ended!");
    }
}
