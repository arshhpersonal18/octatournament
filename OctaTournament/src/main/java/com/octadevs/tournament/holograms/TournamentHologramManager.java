package com.octadevs.tournament.holograms;

import com.octadevs.tournament.OctaTournamentPlugin;
import com.octadevs.tournament.configuration.ConfigManager;
import com.octadevs.tournament.tournament.PlayerStats;
import eu.decentsoftware.holograms.api.DHAPI;
import eu.decentsoftware.holograms.api.holograms.Hologram;
import org.bukkit.Bukkit;
import org.bukkit.Location;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class TournamentHologramManager {
    private static final String NPC_HOLO = "octa_npc_holo";
    private static final String WAITING_HOLO = "octa_waiting_holo";
    private static final String FINAL_HOLO = "octa_final_holo";
    private static final String LEADERBOARD_HOLO = "octa_leaderboard_holo";

    private final OctaTournamentPlugin plugin;
    private final ConfigManager config;
    private final boolean useDecentHolograms;

    public TournamentHologramManager(OctaTournamentPlugin plugin, ConfigManager config) {
        this.plugin = plugin;
        this.config = config;
        this.useDecentHolograms = Bukkit.getPluginManager().isPluginEnabled("DecentHolograms");
    }

    public boolean isDecentHologramsActive() {
        return useDecentHolograms;
    }

    public void createOrUpdateAll(int joinedCount) {
        if (!useDecentHolograms) {
            plugin.getLogger().warning("DecentHolograms not enabled; holograms skipped.");
            return;
        }
        updateNpcHologram();
        updateWaitingHologram(joinedCount);
    }

    public void updateNpcHologram() {
        if (!useDecentHolograms) return;
        Location loc = config.getLocation("npc").clone().add(0, 2.7, 0);
        List<String> lines = config.getNpcHologramLines();
        if (lines.isEmpty()) {
            lines = Arrays.asList("&b&lOCTA TOURNAMENT", "&e&lCLICK TO JOIN", "&750 PLAYER LIMIT");
        }
        createOrUpdate(NPC_HOLO, loc, lines);
    }

    public void updateWaitingHologram(int joinedCount) {
        if (!useDecentHolograms) return;
        Location loc = config.getLocation("waiting_area").clone().add(0, 3.5, -7.0);
        int max = config.getMaxPlayers();
        String colorCode = getCountColor(joinedCount);

        List<String> lines = new ArrayList<>();
        lines.add(config.getWaitingTitle());
        lines.add("");
        lines.add(config.getWaitingSubtitle());
        lines.add("");
        lines.add(colorCode + "&l" + joinedCount + " &7/ &f&l" + max);

        createOrUpdate(WAITING_HOLO, loc, lines);
    }

    public void updateLeaderboardHologram(List<PlayerStats> allStats) {
        updateLeaderboardHologram(allStats, null);
    }

    public void updateLeaderboardHologram(List<PlayerStats> allStats, String prizePoolSummary) {
        if (!useDecentHolograms) return;
        Location loc = config.getLocation("leaderboard_hologram");
        List<PlayerStats> sorted = new ArrayList<>(allStats);
        sorted.sort(Comparator.comparingInt(PlayerStats::getKills).reversed()
                .thenComparingInt(PlayerStats::getBestStreak).reversed());

        List<String> lines = new ArrayList<>();
        lines.add("&6&l🏆 CHAMPION'S HALL & LEADERBOARD 🏆");
        if (prizePoolSummary != null && !prizePoolSummary.isBlank()) {
            lines.add("&ePrize Pool: &b&l" + prizePoolSummary);
        }
        lines.add("");
        if (sorted.isEmpty()) {
            lines.add("&7No combat stats recorded yet.");
        } else {
            int limit = Math.min(5, sorted.size());
            for (int i = 0; i < limit; i++) {
                PlayerStats s = sorted.get(i);
                lines.add("&e#" + (i + 1) + " &f" + s.getUsername()
                        + " &7- &a" + s.getKills() + " Kills &7(Streak: &b" + s.getBestStreak() + "&7)");
            }
        }
        createOrUpdate(LEADERBOARD_HOLO, loc, lines);
    }

    public void createChampionshipHologram() {
        if (!useDecentHolograms) return;
        Location loc = config.getLocation("championship_arena_center").clone().add(0, 6.5, 0);
        List<String> lines = Arrays.asList(
                "&b&lOCTA TOURNAMENT",
                "&6&lTHE GRAND FINAL",
                "&eONLY ONE WILL BE CHAMPION"
        );
        createOrUpdate(FINAL_HOLO, loc, lines);
    }

    public void removeChampionshipHologram() {
        if (!useDecentHolograms) return;
        try { DHAPI.removeHologram(FINAL_HOLO); } catch (Exception ignored) {}
    }

    public void removeAll() {
        if (!useDecentHolograms) return;
        try { DHAPI.removeHologram(NPC_HOLO); } catch (Exception ignored) {}
        try { DHAPI.removeHologram(WAITING_HOLO); } catch (Exception ignored) {}
        try { DHAPI.removeHologram(FINAL_HOLO); } catch (Exception ignored) {}
        try { DHAPI.removeHologram(LEADERBOARD_HOLO); } catch (Exception ignored) {}
    }

    private void createOrUpdate(String name, Location loc, List<String> lines) {
        try {
            Hologram existing = DHAPI.getHologram(name);
            if (existing == null) {
                DHAPI.createHologram(name, loc, false, lines);
            } else {
                DHAPI.moveHologram(existing, loc);
                DHAPI.setHologramLines(existing, lines);
            }
        } catch (Exception e) {
            plugin.getLogger().warning("Failed to update hologram '" + name + "': " + e.getMessage());
        }
    }

    private String getCountColor(int count) {
        if (count <= 10) return "&c";
        if (count <= 25) return "&6";
        if (count <= 39) return "&e";
        return "&a";
    }
}
