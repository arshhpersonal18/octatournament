package com.octadevs.tournament.holograms;

import com.octadevs.tournament.OctaTournamentPlugin;
import com.octadevs.tournament.configuration.ConfigManager;
import com.octadevs.tournament.tournament.PlayerStats;
import eu.decentsoftware.holograms.api.DHAPI;
import eu.decentsoftware.holograms.api.holograms.Hologram;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class TournamentHologramManager {
    private static final String NPC_HOLO = "octa_npc_holo";
    private static final String PRACTICE_HOLO = "octa_practice_holo";
    private static final String PRIZES_HOLO = "octa_prizes_holo";
    private static final String BRACKET_HOLO = "octa_bracket_holo";
    private static final String RULES_HOLO = "octa_rules_holo";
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
        updateLobbyInstructionHolograms();
        updateWaitingHologram(joinedCount);
    }

    public void updateNpcHologram() {
        if (!useDecentHolograms) return;
        Location loc = config.getLocation("npc").clone().add(0, 4.3, 0);
        List<String> lines = Arrays.asList(
                "#ICON: NETHER_STAR",
                "&b&lOCTA TOURNAMENT",
                "&fCompetitive 50-Player Event",
                "&e&l▶ RIGHT-CLICK TO JOIN ◀",
                "&7Registered: &a&l%octa_registered% &7/ &f50",
                "&btournament.octadevs.fun"
        );
        createOrUpdate(NPC_HOLO, loc, lines);
    }

    public void updateLobbyInstructionHolograms() {
        if (!useDecentHolograms) return;
        World w = config.getLocation("npc").getWorld();
        if (w == null) return;

        createOrUpdate(PRACTICE_HOLO, new Location(w, 13.5, 126.5, 0.5), Arrays.asList(
                "#ICON: DIAMOND_BOOTS",
                "&a&lPRACTICE PARKOUR",
                "&7Warm up before rounds start!",
                "&e&l▶ CLICK NPC TO PLAY ◀",
                "&btournament.octadevs.fun"
        ));

        createOrUpdate(PRIZES_HOLO, new Location(w, -12.5, 126.5, 0.5), Arrays.asList(
                "#ICON: GOLD_INGOT",
                "&6&lROBUX & VIP PRIZES",
                "&ePool: &b&l%octa_prize_pool%",
                "&7+ VIP on play.octadevs.fun",
                "&e&l▶ CLICK FOR BREAKDOWN ◀"
        ));

        createOrUpdate(BRACKET_HOLO, new Location(w, 0.5, 126.5, 13.5), Arrays.asList(
                "#ICON: NETHERITE_SWORD",
                "&e&lBRACKET & SPECTATE",
                "&7View matchups & watch live!",
                "&e&l▶ CLICK TO OPEN GUI ◀",
                "&btournament.octadevs.fun"
        ));

        createOrUpdate(RULES_HOLO, new Location(w, 0.5, 126.5, -12.5), Arrays.asList(
                "#ICON: WRITABLE_BOOK",
                "&f&lRULES & YOUR STATS",
                "&7No Hacks &8• &7No Teaming &8• &7Fair Play",
                "&7Set Roblox: &e/octa roblox <name>",
                "&btournament.octadevs.fun"
        ));
    }

    public void updateWaitingHologram(int joinedCount) {
        if (!useDecentHolograms) return;
        Location loc = config.getLocation("waiting_area").clone().add(0, 5.0, -7.0);
        int max = config.getMaxPlayers();
        String colorCode = getCountColor(joinedCount);

        List<String> lines = Arrays.asList(
                "#ICON: BEACON",
                "&b&lOCTA TOURNAMENT",
                "&f&lWAITING AREA",
                "",
                "&7Players Joined: " + colorCode + "&l" + joinedCount + " &7/ &f&l" + max,
                "&7Current Round: &e%octa_round%",
                "&btournament.octadevs.fun"
        );
        createOrUpdate(WAITING_HOLO, loc, lines);
    }

    public void updateLeaderboardHologram(List<PlayerStats> allStats) {
        updateLeaderboardHologram(allStats, null);
    }

    public void updateLeaderboardHologram(List<PlayerStats> allStats, String prizePoolSummary) {
        if (!useDecentHolograms) return;
        Location loc = config.getLocation("leaderboard_hologram").clone().add(0, 1.8, 0);
        List<PlayerStats> sorted = new ArrayList<>(allStats);
        sorted.sort(Comparator.comparingInt(PlayerStats::getKills).reversed()
                .thenComparingInt(PlayerStats::getBestStreak).reversed());

        String topPlayerHead = sorted.isEmpty() ? "MHF_Steve" : sorted.get(0).getUsername();
        List<String> lines = new ArrayList<>();
        lines.add("#ICON: PLAYER_HEAD (" + topPlayerHead + ")");
        lines.add("&6&l🏆 CHAMPION'S HALL 🏆");
        if (prizePoolSummary != null && !prizePoolSummary.isBlank()) {
            lines.add("&ePrize Pool: &b&l" + prizePoolSummary);
        }
        lines.add("&8&m------------------------");
        if (sorted.isEmpty()) {
            lines.add("&7No combat stats recorded yet.");
            lines.add("&7Be the first Champion!");
        } else {
            int limit = Math.min(5, sorted.size());
            for (int i = 0; i < limit; i++) {
                PlayerStats s = sorted.get(i);
                lines.add("&e#" + (i + 1) + " &f" + s.getUsername()
                        + " &8| &a" + s.getKills() + " Kills &8| &b" + s.getBestStreak() + " Streak");
            }
        }
        lines.add("&btournament.octadevs.fun");
        createOrUpdate(LEADERBOARD_HOLO, loc, lines);
    }

    public void createChampionshipHologram() {
        if (!useDecentHolograms) return;
        Location loc = config.getLocation("championship_arena_center").clone().add(0, 7.8, 0);
        List<String> lines = Arrays.asList(
                "#ICON: NETHER_STAR",
                "&b&lOCTA TOURNAMENT",
                "&6&lTHE GRAND FINAL",
                "&fONLY ONE WILL BE CHAMPION",
                "&btournament.octadevs.fun"
        );
        createOrUpdate(FINAL_HOLO, loc, lines);
    }

    public void removeChampionshipHologram() {
        if (!useDecentHolograms) return;
        try { DHAPI.removeHologram(FINAL_HOLO); } catch (Exception ignored) {}
    }

    public void removeAll() {
        if (!useDecentHolograms) return;
        for (String id : Arrays.asList(NPC_HOLO, PRACTICE_HOLO, PRIZES_HOLO, BRACKET_HOLO, RULES_HOLO, WAITING_HOLO, FINAL_HOLO, LEADERBOARD_HOLO)) {
            try { DHAPI.removeHologram(id); } catch (Exception ignored) {}
        }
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
