package com.octadevs.tournament.storage;

import com.octadevs.tournament.OctaTournamentPlugin;
import com.octadevs.tournament.matches.MatchRecord;
import com.octadevs.tournament.tournament.PlayerState;
import com.octadevs.tournament.tournament.PlayerStats;
import com.octadevs.tournament.tournament.TournamentPlayer;

import java.io.File;
import java.sql.*;
import java.util.*;

public class SQLiteStorage {
    private final OctaTournamentPlugin plugin;
    private Connection connection;

    public SQLiteStorage(OctaTournamentPlugin plugin) {
        this.plugin = plugin;
    }

    public void init() {
        try {
            File folder = plugin.getDataFolder();
            if (!folder.exists()) {
                folder.mkdirs();
            }
            File dbFile = new File(folder, "tournament.db");
            connection = DriverManager.getConnection("jdbc:sqlite:" + dbFile.getAbsolutePath());
            createTables();
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to initialize SQLite database: " + e.getMessage());
        }
    }

    private void createTables() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS players (
                    uuid TEXT PRIMARY KEY,
                    username TEXT NOT NULL,
                    state TEXT NOT NULL,
                    received_bye INTEGER NOT NULL DEFAULT 0,
                    eliminated_round TEXT,
                    registered_at INTEGER NOT NULL
                )
            """);
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS hosts (
                    uuid TEXT PRIMARY KEY,
                    username TEXT NOT NULL,
                    added_at INTEGER NOT NULL
                )
            """);
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS player_stats (
                    uuid TEXT PRIMARY KEY,
                    username TEXT NOT NULL,
                    kills INTEGER NOT NULL DEFAULT 0,
                    deaths INTEGER NOT NULL DEFAULT 0,
                    damage_dealt REAL NOT NULL DEFAULT 0,
                    gapples_eaten INTEGER NOT NULL DEFAULT 0,
                    parkour_pb_ms INTEGER NOT NULL DEFAULT 0,
                    win_streak INTEGER NOT NULL DEFAULT 0,
                    best_streak INTEGER NOT NULL DEFAULT 0
                )
            """);
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS matches (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    phase TEXT NOT NULL,
                    player1_uuid TEXT NOT NULL,
                    player1_name TEXT NOT NULL,
                    player2_uuid TEXT NOT NULL,
                    player2_name TEXT NOT NULL,
                    winner_uuid TEXT,
                    winner_name TEXT,
                    score TEXT,
                    started_at INTEGER NOT NULL,
                    ended_at INTEGER,
                    status TEXT NOT NULL
                )
            """);
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS byes (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    player_uuid TEXT NOT NULL,
                    player_name TEXT NOT NULL,
                    assigned_at INTEGER NOT NULL
                )
            """);
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS tournament_meta (
                    meta_key TEXT PRIMARY KEY,
                    meta_value TEXT NOT NULL
                )
            """);
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS tournament_history (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    champion_uuid TEXT,
                    champion_name TEXT,
                    runner_up_uuid TEXT,
                    runner_up_name TEXT,
                    total_participants INTEGER,
                    total_matches INTEGER,
                    total_eliminations INTEGER,
                    total_byes INTEGER,
                    final_score TEXT,
                    reward_status TEXT,
                    completed_at INTEGER
                )
            """);
        }
    }

    public Map<UUID, TournamentPlayer> loadPlayers() {
        Map<UUID, TournamentPlayer> map = new LinkedHashMap<>();
        if (connection == null) return map;
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM players")) {
            while (rs.next()) {
                UUID uuid = UUID.fromString(rs.getString("uuid"));
                String name = rs.getString("username");
                PlayerState state = PlayerState.valueOf(rs.getString("state"));
                boolean bye = rs.getInt("received_bye") == 1;
                String elimRound = rs.getString("eliminated_round");
                long regAt = rs.getLong("registered_at");
                map.put(uuid, new TournamentPlayer(uuid, name, state, bye, elimRound, regAt));
            }
        } catch (Exception e) {
            plugin.getLogger().warning("Error loading players from SQLite: " + e.getMessage());
        }
        return map;
    }

    public Set<UUID> loadHosts() {
        Set<UUID> hosts = new HashSet<>();
        if (connection == null) return hosts;
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT uuid FROM hosts")) {
            while (rs.next()) {
                hosts.add(UUID.fromString(rs.getString("uuid")));
            }
        } catch (Exception e) {
            plugin.getLogger().warning("Error loading hosts: " + e.getMessage());
        }
        return hosts;
    }

    public void addHostAsync(UUID uuid, String username) {
        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
            if (connection == null) return;
            try (PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO hosts (uuid, username, added_at) VALUES (?, ?, ?) " +
                    "ON CONFLICT(uuid) DO UPDATE SET username = excluded.username")) {
                ps.setString(1, uuid.toString());
                ps.setString(2, username);
                ps.setLong(3, System.currentTimeMillis());
                ps.executeUpdate();
            } catch (SQLException e) {
                plugin.getLogger().warning("Error adding host: " + e.getMessage());
            }
        });
    }

    public void removeHostAsync(UUID uuid) {
        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
            if (connection == null) return;
            try (PreparedStatement ps = connection.prepareStatement("DELETE FROM hosts WHERE uuid = ?")) {
                ps.setString(1, uuid.toString());
                ps.executeUpdate();
            } catch (SQLException e) {
                plugin.getLogger().warning("Error removing host: " + e.getMessage());
            }
        });
    }

    public Map<UUID, PlayerStats> loadAllStats() {
        Map<UUID, PlayerStats> stats = new HashMap<>();
        if (connection == null) return stats;
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM player_stats")) {
            while (rs.next()) {
                UUID uuid = UUID.fromString(rs.getString("uuid"));
                stats.put(uuid, new PlayerStats(
                        uuid,
                        rs.getString("username"),
                        rs.getInt("kills"),
                        rs.getInt("deaths"),
                        rs.getDouble("damage_dealt"),
                        rs.getInt("gapples_eaten"),
                        rs.getLong("parkour_pb_ms"),
                        rs.getInt("win_streak"),
                        rs.getInt("best_streak")
                ));
            }
        } catch (Exception e) {
            plugin.getLogger().warning("Error loading player stats: " + e.getMessage());
        }
        return stats;
    }

    public void saveStatsAsync(PlayerStats s) {
        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> saveStatsSync(s));
    }

    public synchronized void saveStatsSync(PlayerStats s) {
        if (connection == null) return;
        String sql = """
            INSERT INTO player_stats (uuid, username, kills, deaths, damage_dealt, gapples_eaten, parkour_pb_ms, win_streak, best_streak)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT(uuid) DO UPDATE SET
                username = excluded.username,
                kills = excluded.kills,
                deaths = excluded.deaths,
                damage_dealt = excluded.damage_dealt,
                gapples_eaten = excluded.gapples_eaten,
                parkour_pb_ms = excluded.parkour_pb_ms,
                win_streak = excluded.win_streak,
                best_streak = excluded.best_streak
        """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, s.getUuid().toString());
            ps.setString(2, s.getUsername());
            ps.setInt(3, s.getKills());
            ps.setInt(4, s.getDeaths());
            ps.setDouble(5, s.getDamageDealt());
            ps.setInt(6, s.getGapplesEaten());
            ps.setLong(7, s.getParkourPbMs());
            ps.setInt(8, s.getWinStreak());
            ps.setInt(9, s.getBestStreak());
            ps.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().warning("Error saving stats: " + e.getMessage());
        }
    }

    public void savePlayerAsync(TournamentPlayer tp) {
        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> savePlayerSync(tp));
    }

    public synchronized void savePlayerSync(TournamentPlayer tp) {
        if (connection == null) return;
        String sql = """
            INSERT INTO players (uuid, username, state, received_bye, eliminated_round, registered_at)
            VALUES (?, ?, ?, ?, ?, ?)
            ON CONFLICT(uuid) DO UPDATE SET
                username = excluded.username,
                state = excluded.state,
                received_bye = excluded.received_bye,
                eliminated_round = excluded.eliminated_round
        """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, tp.getUuid().toString());
            ps.setString(2, tp.getUsername());
            ps.setString(3, tp.getState().name());
            ps.setInt(4, tp.hasReceivedBye() ? 1 : 0);
            ps.setString(5, tp.getEliminatedRound());
            ps.setLong(6, tp.getRegisteredAt());
            ps.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().warning("Error saving player " + tp.getUsername() + ": " + e.getMessage());
        }
    }

    public void recordByeAsync(UUID uuid, String name) {
        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
            if (connection == null) return;
            try (PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO byes (player_uuid, player_name, assigned_at) VALUES (?, ?, ?)")) {
                ps.setString(1, uuid.toString());
                ps.setString(2, name);
                ps.setLong(3, System.currentTimeMillis());
                ps.executeUpdate();
            } catch (SQLException e) {
                plugin.getLogger().warning("Error saving BYE: " + e.getMessage());
            }
        });
    }

    public void saveMatchAsync(MatchRecord record) {
        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
            if (connection == null) return;
            String sql = """
                INSERT INTO matches (phase, player1_uuid, player1_name, player2_uuid, player2_name,
                    winner_uuid, winner_name, score, started_at, ended_at, status)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setString(1, record.phase());
                ps.setString(2, record.player1Uuid().toString());
                ps.setString(3, record.player1Name());
                ps.setString(4, record.player2Uuid().toString());
                ps.setString(5, record.player2Name());
                ps.setString(6, record.winnerUuid() != null ? record.winnerUuid().toString() : null);
                ps.setString(7, record.winnerName());
                ps.setString(8, record.score());
                ps.setLong(9, record.startedAt());
                ps.setLong(10, record.endedAt());
                ps.setString(11, record.status());
                ps.executeUpdate();
            } catch (SQLException e) {
                plugin.getLogger().warning("Error saving match: " + e.getMessage());
            }
        });
    }

    public void setMeta(String key, String value) {
        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> setMetaSync(key, value));
    }

    public synchronized void setMetaSync(String key, String value) {
        if (connection == null) return;
        try (PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO tournament_meta (meta_key, meta_value) VALUES (?, ?) " +
                "ON CONFLICT(meta_key) DO UPDATE SET meta_value = excluded.meta_value")) {
            ps.setString(1, key);
            ps.setString(2, value == null ? "" : value);
            ps.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().warning("Error saving meta " + key + ": " + e.getMessage());
        }
    }

    public synchronized Map<String, String> loadAllMeta() {
        Map<String, String> meta = new HashMap<>();
        if (connection == null) return meta;
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT meta_key, meta_value FROM tournament_meta")) {
            while (rs.next()) {
                meta.put(rs.getString("meta_key"), rs.getString("meta_value"));
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("Error loading meta: " + e.getMessage());
        }
        return meta;
    }

    public void saveHistorySync(String champUuid, String champName, String runnerUuid, String runnerName,
                                int totalParticipants, int totalMatches, int totalElims, int totalByes,
                                String finalScore, String rewardStatus) {
        if (connection == null) return;
        String sql = """
            INSERT INTO tournament_history (champion_uuid, champion_name, runner_up_uuid, runner_up_name,
                total_participants, total_matches, total_eliminations, total_byes, final_score, reward_status, completed_at)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, champUuid);
            ps.setString(2, champName);
            ps.setString(3, runnerUuid);
            ps.setString(4, runnerName);
            ps.setInt(5, totalParticipants);
            ps.setInt(6, totalMatches);
            ps.setInt(7, totalElims);
            ps.setInt(8, totalByes);
            ps.setString(9, finalScore);
            ps.setString(10, rewardStatus);
            ps.setLong(11, System.currentTimeMillis());
            ps.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().warning("Error saving tournament history: " + e.getMessage());
        }
    }

    public synchronized void clearCurrentTournamentData() {
        if (connection == null) return;
        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate("DELETE FROM players");
            stmt.executeUpdate("DELETE FROM matches");
            stmt.executeUpdate("DELETE FROM byes");
            stmt.executeUpdate("DELETE FROM tournament_meta");
        } catch (SQLException e) {
            plugin.getLogger().warning("Error clearing tournament data: " + e.getMessage());
        }
    }

    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException ignored) {}
    }
}
