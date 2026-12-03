package com.octadevs.tournament.tournament;

import com.octadevs.tournament.OctaTournamentPlugin;
import com.octadevs.tournament.arenas.ArenaManager;
import com.octadevs.tournament.configuration.ConfigManager;
import com.octadevs.tournament.holograms.TournamentHologramManager;
import com.octadevs.tournament.kits.KitManager;
import com.octadevs.tournament.matches.MatchManager;
import com.octadevs.tournament.npc.TournamentNpcManager;
import com.octadevs.tournament.phases.Phase1ParkourManager;
import com.octadevs.tournament.phases.Phase3ChampionshipManager;
import com.octadevs.tournament.rewards.RewardManager;
import com.octadevs.tournament.storage.SQLiteStorage;
import com.octadevs.tournament.utilities.MessageUtil;
import com.octadevs.tournament.utilities.SoundUtil;
import com.octadevs.tournament.utilities.TeamColorUtil;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class TournamentManager {
    private final OctaTournamentPlugin plugin;
    private final ConfigManager config;
    private final SQLiteStorage storage;
    private final ArenaManager arenaManager;
    private final TournamentNpcManager npcManager;
    private final TournamentHologramManager hologramManager;
    private final KitManager kitManager;
    private final MatchManager matchManager;
    private final RewardManager rewardManager;
    private final Phase1ParkourManager phase1;
    private final Phase3ChampionshipManager phase3;
    private final TeamColorUtil teamColorUtil;

    private SpectatorManager spectatorManager;
    private PracticeManager practiceManager;

    private final Map<UUID, TournamentPlayer> players = new ConcurrentHashMap<>();
    private final Set<UUID> hosts = ConcurrentHashMap.newKeySet();
    private final Map<UUID, PlayerStats> statsMap = new ConcurrentHashMap<>();

    private TournamentPhase phase = TournamentPhase.NONE;
    private boolean registrationOpen = false;
    private boolean running = false;

    public TournamentManager(OctaTournamentPlugin plugin, ConfigManager config, SQLiteStorage storage,
                             ArenaManager arenaManager, TournamentNpcManager npcManager,
                             TournamentHologramManager hologramManager, KitManager kitManager,
                             MatchManager matchManager, RewardManager rewardManager,
                             Phase1ParkourManager phase1, Phase3ChampionshipManager phase3,
                             TeamColorUtil teamColorUtil) {
        this.plugin = plugin;
        this.config = config;
        this.storage = storage;
        this.arenaManager = arenaManager;
        this.npcManager = npcManager;
        this.hologramManager = hologramManager;
        this.kitManager = kitManager;
        this.matchManager = matchManager;
        this.rewardManager = rewardManager;
        this.phase1 = phase1;
        this.phase3 = phase3;
        this.teamColorUtil = teamColorUtil;
    }

    public void setSpectatorManager(SpectatorManager spectatorManager) { this.spectatorManager = spectatorManager; }
    public SpectatorManager getSpectatorManager() { return spectatorManager; }
    public void setPracticeManager(PracticeManager practiceManager) { this.practiceManager = practiceManager; }
    public PracticeManager getPracticeManager() { return practiceManager; }

    public void loadState() {
        players.clear();
        players.putAll(storage.loadPlayers());
        hosts.clear();
        hosts.addAll(storage.loadHosts());
        statsMap.clear();
        statsMap.putAll(storage.loadAllStats());

        Map<String, String> meta = storage.loadAllMeta();
        if (!meta.isEmpty()) {
            try {
                this.phase = TournamentPhase.valueOf(meta.getOrDefault("phase", "NONE"));
            } catch (IllegalArgumentException e) {
                this.phase = TournamentPhase.NONE;
            }
            this.registrationOpen = Boolean.parseBoolean(meta.getOrDefault("registration_open", "false"));
            this.running = Boolean.parseBoolean(meta.getOrDefault("running", "false"));
            rewardManager.loadFromMeta(meta);
        }
    }

    public boolean isHost(UUID uuid) {
        return hosts.contains(uuid);
    }

    public void addHost(UUID uuid, String name) {
        hosts.add(uuid);
        players.remove(uuid); // Ensure host is never registered as a participant
        storage.addHostAsync(uuid, name);
        Player p = Bukkit.getPlayer(uuid);
        if (p != null) {
            teamColorUtil.applyPlayerColor(p, true);
        }
    }

    public void removeHost(UUID uuid) {
        hosts.remove(uuid);
        storage.removeHostAsync(uuid);
        Player p = Bukkit.getPlayer(uuid);
        if (p != null) {
            teamColorUtil.applyPlayerColor(p, false);
        }
    }

    public void applyColor(Player player) {
        teamColorUtil.applyPlayerColor(player, isHost(player.getUniqueId()));
    }

    public PlayerStats getOrCreateStats(UUID uuid, String name) {
        return statsMap.computeIfAbsent(uuid, id -> new PlayerStats(id, name, 0, 0, 0, 0, 0, 0, 0));
    }

    public Collection<PlayerStats> getAllStats() {
        return statsMap.values();
    }

    public synchronized void startTournament() {
        this.running = true;
        this.registrationOpen = true;
        this.phase = TournamentPhase.REGISTRATION;
        saveMetaState();

        arenaManager.prepareWaitingArea();
        arenaManager.buildParkourArena();
        arenaManager.buildPvPArena();
        npcManager.spawnOrRefreshNpc();
        hologramManager.createOrUpdateAll(getRegisteredCount());
        hologramManager.updateLeaderboardHologram(new ArrayList<>(statsMap.values()));

        MessageUtil.broadcast("");
        MessageUtil.broadcast("&b&lOCTA TOURNAMENT");
        MessageUtil.broadcast("&a&lRegistration is now OPEN! &7(Capacity: &e" + config.getMaxPlayers() + " players&7)");
        MessageUtil.broadcast("&7Right-click the &bOCTA TOURNAMENT &7NPC in the lobby to join!");
        MessageUtil.broadcast("");
        SoundUtil.playAll(config.getSoundName("victory", "ENTITY_PLAYER_LEVELUP"), 1.0f, 1.1f);
    }

    public synchronized void stopTournament() {
        this.running = false;
        this.registrationOpen = false;
        if (plugin.getRoundManager() != null) plugin.getRoundManager().stopAll();
        if (phase1.isActive()) phase1.stop(this);
        matchManager.cancelAllMatches();
        phase3.stop(this);
        saveMetaState();
        MessageUtil.broadcast(config.getPrefix() + "&eTournament operations have been safely stopped.");
    }

    public synchronized void resetTournament() {
        stopTournament();
        players.clear();
        matchManager.resetStats();
        rewardManager.reset();
        this.phase = TournamentPhase.NONE;
        this.registrationOpen = false;
        this.running = false;
        storage.clearCurrentTournamentData();
        arenaManager.cleanupTemporaryArenas();
        hologramManager.createOrUpdateAll(0);

        for (Player p : Bukkit.getOnlinePlayers()) {
            if (isHost(p.getUniqueId())) continue;
            kitManager.clearAndResetPlayer(p);
            p.setGameMode(GameMode.ADVENTURE);
            p.teleport(config.getLocation("lobby_spawn"));
        }
    }

    public synchronized void handleNpcClick(Player player) {
        if (isHost(player.getUniqueId())) {
            MessageUtil.send(player, config.getPrefix() + "&aYou are a Tournament Host and cannot register as a participant!");
            return;
        }
        if (!running || !registrationOpen) {
            MessageUtil.send(player, config.getPrefix() + config.getMessage("registration_closed", "&cRegistration is closed!"));
            SoundUtil.play(player, config.getSoundName("error", "ENTITY_VILLAGER_NO"), 1.0f, 1.0f);
            return;
        }
        if (players.containsKey(player.getUniqueId())) {
            MessageUtil.send(player, config.getPrefix() + config.getMessage("already_registered", "&eYou are already registered!"));
            SoundUtil.play(player, config.getSoundName("error", "ENTITY_VILLAGER_NO"), 1.0f, 1.0f);
            return;
        }
        int max = config.getMaxPlayers();
        if (players.size() >= max) {
            MessageUtil.send(player, config.getPrefix() + config.getMessage("tournament_full", "&cThe tournament is full!"));
            SoundUtil.play(player, config.getSoundName("error", "ENTITY_VILLAGER_NO"), 1.0f, 1.0f);
            return;
        }

        TournamentPlayer tp = new TournamentPlayer(
                player.getUniqueId(), player.getName(), PlayerState.PARTICIPANT,
                false, null, System.currentTimeMillis()
        );
        players.put(player.getUniqueId(), tp);
        storage.savePlayerAsync(tp);

        kitManager.clearAndResetPlayer(player);
        player.setGameMode(GameMode.ADVENTURE);
        player.teleport(config.getLocation("waiting_area"));

        int count = players.size();
        hologramManager.updateWaitingHologram(count);

        String msg = config.getMessage("registered_success", "&aYou have registered for &b&lOCTA TOURNAMENT&a! (&e{joined}/50&a)")
                .replace("{joined}", String.valueOf(count));
        MessageUtil.send(player, config.getPrefix() + msg);
        SoundUtil.play(player, config.getSoundName("register", "ENTITY_EXPERIENCE_ORB_PICKUP"), 1.0f, 1.2f);
    }

    public void startPhase2() {
        setPhase(TournamentPhase.PHASE_2);
        setRegistrationOpen(false);
        arenaManager.buildPvPArena();

        for (TournamentPlayer tp : getPlayersByState(PlayerState.PHASE_2)) {
            if (isHost(tp.getUuid())) continue;
            Player p = Bukkit.getPlayer(tp.getUuid());
            if (p != null) {
                kitManager.clearAndResetPlayer(p);
                p.setGameMode(GameMode.ADVENTURE);
                p.teleport(config.getLocation("waiting_area"));
            }
        }

        MessageUtil.broadcast("");
        MessageUtil.broadcast("&b&lOCTA TOURNAMENT");
        MessageUtil.broadcast("&c&lPHASE 2 - 1V1 NETHERITE PVP!");
        MessageUtil.broadcast("&7Qualified players will be randomly paired!");
        MessageUtil.broadcast("");
        MessageUtil.broadcastTitle("&b&lOCTA TOURNAMENT", "&cPHASE 2 - 1V1 NETHERITE PVP", 10, 70, 20);
        SoundUtil.playAll(config.getSoundName("victory", "ENTITY_PLAYER_LEVELUP"), 1.0f, 1.0f);
    }

    public void stopPhase2() {
        matchManager.cancelAllMatches();
        arenaManager.removePvPArena();
        MessageUtil.broadcast(config.getPrefix() + "&ePhase 2 has been stopped.");
    }

    public void finishTournament(org.bukkit.command.CommandSender sender) {
        int total = players.size();
        int matches = matchManager.getTotalMatchesPlayed();
        int elims = getPlayersByState(PlayerState.ELIMINATED).size();
        int byes = matchManager.getTotalByesAssigned();
        String champ = rewardManager.hasChampion() ? rewardManager.getChampionName() : "N/A";
        String runner = !rewardManager.getRunnerUpName().isEmpty() ? rewardManager.getRunnerUpName() : "N/A";
        String score = !rewardManager.getFinalScore().isEmpty() ? rewardManager.getFinalScore() : "N/A";

        storage.saveHistorySync(
                rewardManager.getChampionUuid(), champ,
                rewardManager.getRunnerUpUuid(), runner,
                total, matches, elims, byes, score, rewardManager.getRewardStatus()
        );

        setPhase(TournamentPhase.FINISHED);
        setRegistrationOpen(false);

        MessageUtil.broadcast("");
        MessageUtil.broadcast("&b&lOCTA TOURNAMENT RESULTS");
        MessageUtil.broadcast("&61ST PLACE: &a&l" + champ);
        MessageUtil.broadcast("&e2ND PLACE: &f" + runner);
        MessageUtil.broadcast("&7TOTAL PARTICIPANTS: &f" + total);
        MessageUtil.broadcast("&7TOTAL MATCHES: &f" + matches);
        MessageUtil.broadcast("&7TOTAL ELIMINATIONS: &f" + elims);
        MessageUtil.broadcast("&7TOTAL BYES: &f" + byes);
        MessageUtil.broadcast("&7FINAL SCORE: &e" + score);
        MessageUtil.broadcast("");
        MessageUtil.send(sender, config.getPrefix() + "&aTournament history saved permanently.");
    }

    public TournamentPlayer getPlayer(UUID uuid) { return players.get(uuid); }
    public TournamentPlayer getPlayerByName(String name) {
        for (TournamentPlayer tp : players.values()) {
            if (tp.getUsername().equalsIgnoreCase(name)) return tp;
        }
        return null;
    }
    public Collection<TournamentPlayer> getAllPlayers() { return players.values(); }
    public List<TournamentPlayer> getPlayersByState(PlayerState state) {
        List<TournamentPlayer> list = new ArrayList<>();
        for (TournamentPlayer tp : players.values()) {
            if (tp.getState() == state) list.add(tp);
        }
        return list;
    }
    public int getRegisteredCount() { return players.size(); }
    public TournamentPhase getPhase() { return phase; }
    public void setPhase(TournamentPhase phase) { this.phase = phase; saveMetaState(); }
    public boolean isRegistrationOpen() { return registrationOpen; }
    public void setRegistrationOpen(boolean open) { this.registrationOpen = open; saveMetaState(); }
    public boolean isRunning() { return running; }

    private void saveMetaState() {
        storage.setMeta("phase", phase.name());
        storage.setMeta("registration_open", String.valueOf(registrationOpen));
        storage.setMeta("running", String.valueOf(running));
    }
}
