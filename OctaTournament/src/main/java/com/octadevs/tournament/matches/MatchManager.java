package com.octadevs.tournament.matches;

import com.octadevs.tournament.OctaTournamentPlugin;
import com.octadevs.tournament.arenas.ArenaManager;
import com.octadevs.tournament.configuration.ConfigManager;
import com.octadevs.tournament.holograms.TournamentHologramManager;
import com.octadevs.tournament.kits.KitManager;
import com.octadevs.tournament.storage.SQLiteStorage;
import com.octadevs.tournament.tournament.PlayerState;
import com.octadevs.tournament.tournament.PlayerStats;
import com.octadevs.tournament.tournament.TournamentManager;
import com.octadevs.tournament.tournament.TournamentPlayer;
import com.octadevs.tournament.utilities.MessageUtil;
import com.octadevs.tournament.utilities.SoundUtil;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class MatchManager {
    private final OctaTournamentPlugin plugin;
    private final ConfigManager config;
    private final ArenaManager arenaManager;
    private final KitManager kitManager;
    private final TournamentHologramManager hologramManager;
    private final SQLiteStorage storage;

    private final Map<UUID, Match> activeMatchesByPlayer = new ConcurrentHashMap<>();
    private final List<Match> activeMatches = Collections.synchronizedList(new ArrayList<>());
    private final AtomicInteger totalMatchesPlayed = new AtomicInteger(0);
    private final AtomicInteger totalByesAssigned = new AtomicInteger(0);
    private final Random random = new Random();

    public MatchManager(OctaTournamentPlugin plugin, ConfigManager config, ArenaManager arenaManager,
                        KitManager kitManager, TournamentHologramManager hologramManager, SQLiteStorage storage) {
        this.plugin = plugin;
        this.config = config;
        this.arenaManager = arenaManager;
        this.kitManager = kitManager;
        this.hologramManager = hologramManager;
        this.storage = storage;
    }

    public boolean isInMatch(UUID uuid) { return activeMatchesByPlayer.containsKey(uuid); }
    public Match getMatch(UUID uuid) { return activeMatchesByPlayer.get(uuid); }
    public List<Match> getActiveMatches() {
        synchronized (activeMatches) { return new ArrayList<>(activeMatches); }
    }
    public int getTotalMatchesPlayed() { return totalMatchesPlayed.get(); }
    public int getTotalByesAssigned() { return totalByesAssigned.get(); }

    public void resetStats() {
        cancelAllMatches();
        totalMatchesPlayed.set(0);
        totalByesAssigned.set(0);
    }

    public int findFreeArenaIndex() {
        int count = config.getPvpArenaCount();
        Set<Integer> used = new HashSet<>();
        for (Match m : getActiveMatches()) {
            if (!m.isChampionship() && m.getArenaIndex() >= 0) {
                used.add(m.getArenaIndex());
            }
        }
        for (int i = 0; i < count; i++) {
            if (!used.contains(i)) return i;
        }
        return -1;
    }

    /**
     * Pairs eligible PHASE_2 players into available parallel arenas.
     * If pairAll is true, fills all free arenas. Handles odd player counts with 1 random BYE.
     */
    public String pairNextMatch(TournamentManager tm, boolean pairAll) {
        List<TournamentPlayer> eligible = new ArrayList<>();
        for (TournamentPlayer tp : tm.getPlayersByState(PlayerState.PHASE_2)) {
            if (!tm.isHost(tp.getUuid()) && !isInMatch(tp.getUuid()) && Bukkit.getPlayer(tp.getUuid()) != null) {
                eligible.add(tp);
            }
        }

        if (eligible.size() < 2) {
            int phase3Count = tm.getPlayersByState(PlayerState.PHASE_3).size();
            return "&eNot enough online PHASE_2 players to pair (" + eligible.size() + " available). PHASE_3 finalists: " + phase3Count + ".";
        }

        // Handle odd player count -> ONE RANDOM BYE
        if (eligible.size() % 2 != 0) {
            List<TournamentPlayer> byeCandidates = new ArrayList<>();
            for (TournamentPlayer tp : eligible) {
                if (!tp.hasReceivedBye()) byeCandidates.add(tp);
            }
            if (byeCandidates.isEmpty()) byeCandidates.addAll(eligible);
            TournamentPlayer byePlayer = byeCandidates.get(random.nextInt(byeCandidates.size()));
            byePlayer.setReceivedBye(true);
            byePlayer.setState(PlayerState.PHASE_3);
            storage.savePlayerAsync(byePlayer);
            storage.recordByeAsync(byePlayer.getUuid(), byePlayer.getUsername());
            totalByesAssigned.incrementAndGet();
            eligible.remove(byePlayer);

            MessageUtil.broadcast("");
            MessageUtil.broadcast("&b&lOCTA TOURNAMENT");
            MessageUtil.broadcast("&6&l" + byePlayer.getUsername() + " HAS RECEIVED A RANDOM BYE!");
            MessageUtil.broadcast("&aCongratulations! You advance to the next stage without playing this round.");
            MessageUtil.broadcast("");
            SoundUtil.playAll(config.getSoundName("qualify", "UI_TOAST_CHALLENGE_COMPLETE"), 1.0f, 1.2f);
        }

        Collections.shuffle(eligible, random);
        int paired = 0;
        StringBuilder summary = new StringBuilder();

        while (eligible.size() >= 2) {
            int arenaIdx = findFreeArenaIndex();
            if (arenaIdx < 0) {
                if (paired == 0) {
                    return "&cAll " + config.getPvpArenaCount() + " PvP arenas are currently occupied!";
                }
                break;
            }
            TournamentPlayer p1 = eligible.remove(0);
            TournamentPlayer p2 = eligible.remove(0);
            Player bp1 = Bukkit.getPlayer(p1.getUuid());
            Player bp2 = Bukkit.getPlayer(p2.getUuid());
            if (bp1 == null || bp2 == null) continue;

            startPhase2Match(bp1, bp2, arenaIdx);
            paired++;
            if (!summary.isEmpty()) summary.append("&7, ");
            summary.append("&e").append(bp1.getName()).append(" &fvs &e").append(bp2.getName())
                   .append(" &7(Arena #").append(arenaIdx + 1).append(")");

            if (!pairAll) break;
        }

        return paired > 0
                ? "&aStarted " + paired + " match(es): " + summary
                : "&eBYE assigned; no pairs started.";
    }

    public void startPhase2Match(Player p1, Player p2, int arenaIndex) {
        arenaManager.clearPvPArena(arenaIndex);
        Match match = new Match(p1.getUniqueId(), p1.getName(), p2.getUniqueId(), p2.getName(), false, arenaIndex);
        registerMatch(match);

        p1.setGameMode(GameMode.ADVENTURE);
        p2.setGameMode(GameMode.ADVENTURE);
        p1.teleport(config.getPvpSpawn1(arenaIndex));
        p2.teleport(config.getPvpSpawn2(arenaIndex));

        kitManager.giveNetheritePvPKit(p1);
        kitManager.giveNetheritePvPKit(p2);

        int countdown = config.getCountdownSeconds();
        MessageUtil.broadcast("");
        MessageUtil.broadcast("&b&lOCTA TOURNAMENT &7[Arena #" + (arenaIndex + 1) + "]");
        MessageUtil.broadcast("&e&l" + p1.getName() + " &f&lVS &e&l" + p2.getName());
        MessageUtil.broadcast("&7Match starting in " + countdown + " seconds!");
        MessageUtil.broadcast("");

        startCountdown(match, p1, p2, countdown, () -> {
            match.setState(Match.State.FIGHTING);
            match.setPvpEnabled(true);
            MessageUtil.title(p1, "&c&lFIGHT!", "&7Defeat " + p2.getName(), 0, 25, 10);
            MessageUtil.title(p2, "&c&lFIGHT!", "&7Defeat " + p1.getName(), 0, 25, 10);
            SoundUtil.play(p1, config.getSoundName("fight", "ENTITY_ENDER_DRAGON_GROWL"), 1.0f, 1.0f);
            SoundUtil.play(p2, config.getSoundName("fight", "ENTITY_ENDER_DRAGON_GROWL"), 1.0f, 1.0f);
        });
    }

    public void registerMatch(Match match) {
        synchronized (activeMatches) { activeMatches.add(match); }
        activeMatchesByPlayer.put(match.getPlayer1(), match);
        activeMatchesByPlayer.put(match.getPlayer2(), match);
    }

    public void unregisterMatch(Match match) {
        if (match.getCountdownTask() != null) match.getCountdownTask().cancel();
        synchronized (activeMatches) { activeMatches.remove(match); }
        activeMatchesByPlayer.remove(match.getPlayer1());
        activeMatchesByPlayer.remove(match.getPlayer2());
    }

    public void startCountdown(Match match, Player p1, Player p2, int seconds, Runnable onFinish) {
        BukkitRunnable task = new BukkitRunnable() {
            int remaining = seconds;
            @Override
            public void run() {
                if (match.getState() == Match.State.CANCELLED || match.getState() == Match.State.ENDED) {
                    cancel();
                    return;
                }
                if (remaining <= 0) {
                    cancel();
                    onFinish.run();
                    return;
                }
                String color = remaining <= 2 ? "&c&l" : "&e&l";
                MessageUtil.title(p1, color + remaining, "&7Get ready!", 0, 22, 5);
                MessageUtil.title(p2, color + remaining, "&7Get ready!", 0, 22, 5);
                SoundUtil.play(p1, config.getSoundName("countdown", "BLOCK_NOTE_BLOCK_PLING"), 1.0f, 1.0f);
                SoundUtil.play(p2, config.getSoundName("countdown", "BLOCK_NOTE_BLOCK_PLING"), 1.0f, 1.0f);
                remaining--;
            }
        };
        match.setCountdownTask(task.runTaskTimer(plugin, 0L, 20L));
    }

    public synchronized void handlePhase2Win(TournamentManager tm, Match match, UUID winnerUuid, UUID loserUuid, String reason) {
        if (match.getState() == Match.State.ENDED || match.getState() == Match.State.CANCELLED) return;
        match.setPvpEnabled(false);
        match.setState(Match.State.ENDED);
        unregisterMatch(match);
        totalMatchesPlayed.incrementAndGet();

        if (match.getArenaIndex() >= 0) {
            arenaManager.clearPvPArena(match.getArenaIndex());
        }

        String winnerName = match.getName(winnerUuid);
        String loserName = match.getName(loserUuid);

        // Update Tournament States
        TournamentPlayer tpWinner = tm.getPlayer(winnerUuid);
        if (tpWinner != null) {
            tpWinner.setState(PlayerState.PHASE_3);
            storage.savePlayerAsync(tpWinner);
        }
        TournamentPlayer tpLoser = tm.getPlayer(loserUuid);
        if (tpLoser != null) {
            tpLoser.setState(PlayerState.ELIMINATED);
            tpLoser.setEliminatedRound("Phase 2 (" + reason + ")");
            storage.savePlayerAsync(tpLoser);
        }

        // Update Persistent Combat Stats & Leaderboard
        PlayerStats wStats = tm.getOrCreateStats(winnerUuid, winnerName);
        wStats.addKill();
        wStats.addDamageDealt(match.getDamage(winnerUuid));
        for (int i = 0; i < match.getGapples(winnerUuid); i++) wStats.addGappleEaten();
        storage.saveStatsAsync(wStats);

        PlayerStats lStats = tm.getOrCreateStats(loserUuid, loserName);
        lStats.addDeath();
        lStats.addDamageDealt(match.getDamage(loserUuid));
        for (int i = 0; i < match.getGapples(loserUuid); i++) lStats.addGappleEaten();
        storage.saveStatsAsync(lStats);

        hologramManager.updateLeaderboardHologram(new ArrayList<>(tm.getAllStats()));

        long durSec = Math.max(1, (System.currentTimeMillis() - match.getStartedAt()) / 1000);
        storage.saveMatchAsync(new MatchRecord(
                "PHASE_2",
                match.getPlayer1(), match.getPlayer1Name(),
                match.getPlayer2(), match.getPlayer2Name(),
                winnerUuid, winnerName,
                "1-0", match.getStartedAt(), System.currentTimeMillis(), "COMPLETED"
        ));

        Location waiting = config.getLocation("waiting_area");
        Player bpWinner = Bukkit.getPlayer(winnerUuid);
        if (bpWinner != null) {
            kitManager.clearAndResetPlayer(bpWinner);
            bpWinner.setGameMode(GameMode.ADVENTURE);
            bpWinner.teleport(waiting);
            MessageUtil.title(bpWinner, "&a&lVICTORY!", "&fYou advance to the next stage!", 10, 60, 15);
            SoundUtil.play(bpWinner, config.getSoundName("victory", "ENTITY_PLAYER_LEVELUP"), 1.0f, 1.2f);
            sendCombatSummary(bpWinner, match, winnerUuid, durSec);
        }

        Player bpLoser = Bukkit.getPlayer(loserUuid);
        if (bpLoser != null) {
            kitManager.clearAndResetPlayer(bpLoser);
            bpLoser.setGameMode(GameMode.ADVENTURE);
            bpLoser.teleport(config.getLocation("lobby_spawn"));
            MessageUtil.send(bpLoser, config.getPrefix() + config.getMessage("pvp_eliminated",
                    "&cYou have been eliminated from the tournament."));
            sendCombatSummary(bpLoser, match, loserUuid, durSec);
        }

        tm.getSpectatorManager().restoreForMatch(match, tm);

        MessageUtil.broadcast("");
        MessageUtil.broadcast("&a&lVICTORY!");
        MessageUtil.broadcast("&e" + winnerName + " &fhas defeated &c" + loserName + "&f!");
        MessageUtil.broadcast("&7Congratulations! You advance to the next stage.");
        MessageUtil.broadcast("");
    }

    private void sendCombatSummary(Player player, Match match, UUID self, long durationSec) {
        UUID opp = match.getOpponent(self);
        MessageUtil.send(player, "&8&m------------------------------");
        MessageUtil.send(player, "&b&lMATCH COMBAT SUMMARY &7(" + durationSec + "s)");
        MessageUtil.send(player, "&7Damage Dealt: &c" + String.format("%.1f", match.getDamage(self))
                + " &7| Taken: &e" + String.format("%.1f", match.getDamage(opp)));
        MessageUtil.send(player, "&7Golden Apples Eaten: &6" + match.getGapples(self));
        MessageUtil.send(player, "&8&m------------------------------");
    }

    public synchronized boolean cancelMatch(Match match) {
        if (match == null || match.getState() == Match.State.CANCELLED || match.getState() == Match.State.ENDED) {
            return false;
        }
        match.setPvpEnabled(false);
        match.setState(Match.State.CANCELLED);
        unregisterMatch(match);
        if (match.getArenaIndex() >= 0) {
            arenaManager.clearPvPArena(match.getArenaIndex());
        }

        Location waiting = config.getLocation("waiting_area");
        for (UUID uid : new UUID[]{match.getPlayer1(), match.getPlayer2()}) {
            Player p = Bukkit.getPlayer(uid);
            if (p != null) {
                kitManager.clearAndResetPlayer(p);
                p.setGameMode(GameMode.ADVENTURE);
                p.teleport(waiting);
                MessageUtil.send(p, config.getPrefix() + "&eYour active match was cancelled by an admin.");
            }
        }
        storage.saveMatchAsync(new MatchRecord(
                match.isChampionship() ? "PHASE_3" : "PHASE_2",
                match.getPlayer1(), match.getPlayer1Name(),
                match.getPlayer2(), match.getPlayer2Name(),
                null, null,
                match.getPlayer1Score() + "-" + match.getPlayer2Score(),
                match.getStartedAt(), System.currentTimeMillis(), "CANCELLED"
        ));
        return true;
    }

    public void cancelAllMatches() {
        for (Match m : getActiveMatches()) {
            cancelMatch(m);
        }
    }
}
