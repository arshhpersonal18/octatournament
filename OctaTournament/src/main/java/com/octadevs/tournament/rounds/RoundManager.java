package com.octadevs.tournament.rounds;

import com.octadevs.tournament.OctaTournamentPlugin;
import com.octadevs.tournament.gamemodes.DuelBracketMode;
import com.octadevs.tournament.gamemodes.GameMode;
import com.octadevs.tournament.gamemodes.GameModeRegistry;
import com.octadevs.tournament.maps.ArenaMap;
import com.octadevs.tournament.maps.MapManager;
import com.octadevs.tournament.prizes.PrizeManager;
import com.octadevs.tournament.tournament.PlayerState;
import com.octadevs.tournament.tournament.TournamentManager;
import com.octadevs.tournament.tournament.TournamentPlayer;
import com.octadevs.tournament.utilities.MessageUtil;
import com.octadevs.tournament.utilities.SoundUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.io.File;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class RoundManager {
    public enum State { IDLE, VOTING, ACTIVE, FINISHED }

    private final OctaTournamentPlugin plugin;
    private final GameModeRegistry registry;
    private final MapManager mapManager;
    private final PrizeManager prizeManager;

    private final List<RoundConfig> rounds = new ArrayList<>();
    private final Map<UUID, Integer> totalScores = new ConcurrentHashMap<>();
    private final Map<UUID, String> mapVotes = new ConcurrentHashMap<>();

    private int currentRoundIndex = 0;
    private State state = State.IDLE;
    private GameMode activeGameMode;
    private ArenaMap activeMap;
    private BukkitTask roundTimerTask;
    private BukkitTask voteTimerTask;
    private int votingDurationSeconds = 30;
    private boolean votingEnabled = true;

    public RoundManager(OctaTournamentPlugin plugin, GameModeRegistry registry, MapManager mapManager, PrizeManager prizeManager) {
        this.plugin = plugin;
        this.registry = registry;
        this.mapManager = mapManager;
        this.prizeManager = prizeManager;
    }

    public void load() {
        rounds.clear();
        File file = new File(plugin.getDataFolder(), "rounds.yml");
        if (!file.exists()) {
            plugin.saveResource("rounds.yml", false);
        }
        YamlConfiguration yml = YamlConfiguration.loadConfiguration(file);
        this.votingEnabled = yml.getBoolean("voting.enabled", true);
        this.votingDurationSeconds = yml.getInt("voting.duration_seconds", 30);
        int minRounds = yml.getInt("minimum_rounds", 5);

        ConfigurationSection sec = yml.getConfigurationSection("rounds");
        if (sec != null) {
            List<Integer> keys = new ArrayList<>();
            for (String k : sec.getKeys(false)) {
                try { keys.add(Integer.parseInt(k)); } catch (NumberFormatException ignored) {}
            }
            Collections.sort(keys);
            for (int num : keys) {
                ConfigurationSection r = sec.getConfigurationSection(String.valueOf(num));
                if (r == null) continue;
                rounds.add(new RoundConfig(
                        num,
                        r.getString("mode", "PARKOUR").toUpperCase(),
                        r.getInt("duration", 300),
                        r.getStringList("maps"),
                        r.getString("scoring", "POINTS"),
                        r.getInt("best_of", 1)
                ));
            }
        }
        if (rounds.size() < minRounds) {
            plugin.getLogger().warning("rounds.yml has " + rounds.size() + " rounds (minimum configured: " + minRounds + ").");
        }
        plugin.getLogger().info("Loaded " + rounds.size() + " tournament rounds.");
    }

    public List<RoundConfig> getRounds() { return Collections.unmodifiableList(rounds); }
    public int getCurrentRoundNumber() { return currentRoundIndex; }
    public int getTotalRounds() { return rounds.size(); }
    public State getState() { return state; }
    public GameMode getActiveGameMode() { return activeGameMode; }
    public ArenaMap getActiveMap() { return activeMap; }
    public Map<UUID, Integer> getTotalScores() { return Collections.unmodifiableMap(totalScores); }

    public RoundConfig getCurrentRoundConfig() {
        if (currentRoundIndex < 1 || currentRoundIndex > rounds.size()) return null;
        return rounds.get(currentRoundIndex - 1);
    }

    public RoundConfig getNextRoundConfig() {
        int next = currentRoundIndex + 1;
        if (next < 1 || next > rounds.size()) return null;
        return rounds.get(next - 1);
    }

    public void startRotation() {
        if (rounds.isEmpty()) return;
        stopAll();
        totalScores.clear();
        currentRoundIndex = 0;
        plugin.getTournamentManager().setRegistrationOpen(false);
        advanceToNextRound();
    }

    public void advanceToNextRound() {
        stopCurrentRound();
        if (currentRoundIndex >= rounds.size()) {
            finishTournament();
            return;
        }
        currentRoundIndex++;
        RoundConfig rc = getCurrentRoundConfig();
        if (rc == null) return;

        if (votingEnabled && rc.mapIds().size() > 1) {
            startVoting(rc);
        } else {
            beginRound(rc, pickMap(rc, null));
        }
    }

    public void skipCurrentRound() {
        MessageUtil.broadcast("&e⏭ Admin skipped Round " + currentRoundIndex + "/" + rounds.size() + "!");
        advanceToNextRound();
    }

    public boolean setRound(int roundNumber) {
        if (roundNumber < 1 || roundNumber > rounds.size()) return false;
        stopCurrentRound();
        currentRoundIndex = roundNumber - 1;
        advanceToNextRound();
        return true;
    }

    private void startVoting(RoundConfig rc) {
        state = State.VOTING;
        mapVotes.clear();
        MessageUtil.broadcast("");
        MessageUtil.broadcast("&b&lROUND " + rc.number() + "/" + rounds.size() + " &7(" + rc.mode() + ") — &e&lMAP VOTING OPEN!");
        MessageUtil.broadcast("&7Vote with &e/octa arena vote <map> &7(" + votingDurationSeconds + "s): &f" + String.join(", ", rc.mapIds()));
        MessageUtil.broadcast("");

        voteTimerTask = new BukkitRunnable() {
            @Override
            public void run() {
                String winnerMapId = resolveWinningVote(rc);
                beginRound(rc, pickMap(rc, winnerMapId));
            }
        }.runTaskLater(plugin, votingDurationSeconds * 20L);
    }

    public boolean castVote(Player player, String mapId) {
        if (state != State.VOTING) return false;
        RoundConfig rc = getCurrentRoundConfig();
        if (rc == null) return false;
        for (String allowed : rc.mapIds()) {
            if (allowed.equalsIgnoreCase(mapId)) {
                mapVotes.put(player.getUniqueId(), allowed);
                return true;
            }
        }
        return false;
    }

    public Map<String, Integer> getVoteCounts() {
        Map<String, Integer> counts = new LinkedHashMap<>();
        RoundConfig rc = getCurrentRoundConfig();
        if (rc != null) {
            for (String m : rc.mapIds()) counts.put(m, 0);
        }
        for (String v : mapVotes.values()) {
            counts.merge(v, 1, Integer::sum);
        }
        return counts;
    }

    private String resolveWinningVote(RoundConfig rc) {
        Map<String, Integer> counts = getVoteCounts();
        String best = rc.mapIds().isEmpty() ? null : rc.mapIds().get(0);
        int bestCount = -1;
        for (Map.Entry<String, Integer> e : counts.entrySet()) {
            if (e.getValue() > bestCount) {
                bestCount = e.getValue();
                best = e.getKey();
            }
        }
        return best;
    }

    private ArenaMap pickMap(RoundConfig rc, String preferredId) {
        if (preferredId != null) {
            ArenaMap m = mapManager.getMap(preferredId);
            if (m != null) return m;
        }
        if (!rc.mapIds().isEmpty()) {
            String id = rc.mapIds().get(new Random().nextInt(rc.mapIds().size()));
            ArenaMap m = mapManager.getMap(id);
            if (m != null) return m;
        }
        List<ArenaMap> byMode = mapManager.getMapsForMode(rc.mode());
        return byMode.isEmpty() ? null : byMode.get(0);
    }

    private void beginRound(RoundConfig rc, ArenaMap map) {
        if (voteTimerTask != null) { voteTimerTask.cancel(); voteTimerTask = null; }
        GameMode mode = registry.get(rc.mode());
        if (mode == null || map == null) {
            plugin.getLogger().warning("Cannot start round " + rc.number() + ": missing mode or map.");
            advanceToNextRound();
            return;
        }

        if (mode instanceof DuelBracketMode dbm) {
            dbm.setBestOf(rc.bestOf());
        }

        this.state = State.ACTIVE;
        this.activeGameMode = mode;
        this.activeMap = map;

        TournamentManager tm = plugin.getTournamentManager();
        List<Player> participants = new ArrayList<>();
        // Prefer registered non-eliminated players if any exist; otherwise include all non-host online players
        if (tm.getRegisteredCount() > 0) {
            for (TournamentPlayer tp : tm.getAllPlayers()) {
                if (tm.isHost(tp.getUuid()) || tp.getState() == PlayerState.ELIMINATED) continue;
                Player p = Bukkit.getPlayer(tp.getUuid());
                if (p != null && p.isOnline()) participants.add(p);
            }
        } else {
            for (Player p : Bukkit.getOnlinePlayers()) {
                if (!tm.isHost(p.getUniqueId())) participants.add(p);
            }
        }

        MessageUtil.broadcastTitle("&b&lROUND " + rc.number() + " / " + rounds.size(),
                "&e" + rc.mode() + " &7on &f" + map.getId(), 10, 60, 15);
        SoundUtil.playAll("ENTITY_PLAYER_LEVELUP", 1.0f, 1.1f);
        mode.start(map, participants);

        roundTimerTask = new BukkitRunnable() {
            int remaining = rc.durationSeconds();

            @Override
            public void run() {
                if (state != State.ACTIVE) { cancel(); return; }
                if (mode.isFinished() || remaining <= 0) {
                    cancel();
                    completeCurrentRound();
                    return;
                }
                remaining--;
            }
        }.runTaskTimer(plugin, 20L, 20L);
    }

    private void completeCurrentRound() {
        UUID roundWinner = null;
        int topScore = -1;
        if (activeGameMode != null) {
            for (Map.Entry<UUID, Integer> e : activeGameMode.getScores().entrySet()) {
                totalScores.merge(e.getKey(), e.getValue(), Integer::sum);
                if (e.getValue() > topScore) {
                    topScore = e.getValue();
                    roundWinner = e.getKey();
                }
            }
        }
        if (roundWinner != null && plugin.getBettingManager() != null) {
            plugin.getBettingManager().settleBets(roundWinner);
        }
        stopCurrentRound();
        MessageUtil.broadcast("&a✔ Round " + currentRoundIndex + "/" + rounds.size() + " complete!");
        if (currentRoundIndex >= rounds.size()) {
            finishTournament();
        } else {
            new BukkitRunnable() {
                @Override
                public void run() {
                    if (state != State.IDLE && state != State.FINISHED) advanceToNextRound();
                }
            }.runTaskLater(plugin, 80L);
        }
    }

    public void stopCurrentRound() {
        if (voteTimerTask != null) { voteTimerTask.cancel(); voteTimerTask = null; }
        if (roundTimerTask != null) { roundTimerTask.cancel(); roundTimerTask = null; }
        if (activeGameMode != null) {
            activeGameMode.stop();
            activeGameMode = null;
        }
        activeMap = null;

        // Return non-host players cleanly to waiting area or lobby
        TournamentManager tm = plugin.getTournamentManager();
        Location waiting = plugin.getConfigManager().getLocation("waiting_area");
        Location lobby = plugin.getConfigManager().getLocation("lobby_spawn");
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (tm.isHost(p.getUniqueId())) continue;
            if (plugin.getMatchManager().isInMatch(p.getUniqueId())) continue;
            plugin.getKitManager().clearAndResetPlayer(p);
            p.setGameMode(org.bukkit.GameMode.ADVENTURE);
            TournamentPlayer tp = tm.getPlayer(p.getUniqueId());
            boolean inTourney = tp != null && tp.getState() != PlayerState.ELIMINATED;
            p.teleport(inTourney ? waiting : lobby);
        }
    }

    public void stopAll() {
        stopCurrentRound();
        this.state = State.IDLE;
        this.currentRoundIndex = 0;
    }

    public void finishTournament() {
        stopCurrentRound();
        this.state = State.FINISHED;
        prizeManager.processTournamentFinish(totalScores);
    }
}
