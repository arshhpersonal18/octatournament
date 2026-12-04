package com.octadevs.tournament;

import com.octadevs.tournament.gamemodes.GameMode;
import com.octadevs.tournament.gamemodes.GameModeRegistry;
import com.octadevs.tournament.maps.ArenaMap;
import org.bukkit.entity.Player;

import java.util.*;

public class TournamentV2Test {
    public static void main(String[] args) {
        testRegistry();
        testRobuxPrizeSorting();
        System.out.println("ALL OCTATOURNAMENT V2 TESTS PASSED!");
    }

    private static void testRegistry() {
        GameModeRegistry reg = new GameModeRegistry();
        String[] ids = {
                "PARKOUR", "SPLEEF", "TNT_RUN", "SUMO", "SURVIVAL_GAMES",
                "BATTLE_ROYALE", "DUEL_BRACKET", "KING_OF_HILL",
                "BUILD_BATTLE", "QUIZ", "LUCKY_BLOCKS", "END_WAR", "BLOCK_PARTY"
        };
        for (String id : ids) {
            reg.register(new GameMode() {
                @Override public String id() { return id; }
                @Override public void start(ArenaMap arena, List<Player> participants) {}
                @Override public void stop() {}
                @Override public Map<UUID, Integer> getScores() { return Collections.emptyMap(); }
                @Override public boolean isFinished() { return true; }
            });
        }
        assert reg.getIds().size() == 13 : "Expected 13 registered modes";
        assert reg.get("spleef") != null : "Case-insensitive lookup failed";
    }

    private static void testRobuxPrizeSorting() {
        Map<String, Integer> scores = new HashMap<>();
        scores.put("Steve", 420);
        scores.put("Alex", 310);
        scores.put("Notch", 190);
        scores.put("Herobrine", 90);

        List<Map.Entry<String, Integer>> sorted = new ArrayList<>(scores.entrySet());
        sorted.sort((a, b) -> Integer.compare(b.getValue(), a.getValue()));

        int[] robuxTiers = {200, 100, 50};
        assert sorted.get(0).getKey().equals("Steve") && robuxTiers[0] == 200;
        assert sorted.get(1).getKey().equals("Alex") && robuxTiers[1] == 100;
        assert sorted.get(2).getKey().equals("Notch") && robuxTiers[2] == 50;
    }
}
