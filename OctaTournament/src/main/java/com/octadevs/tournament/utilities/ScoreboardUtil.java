package com.octadevs.tournament.utilities;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.*;

public class ScoreboardUtil {
    private Scoreboard finalBoard;

    public void showChampionshipBoard(String p1Name, int p1Score, String p2Name, int p2Score, int currentRound) {
        ScoreboardManager manager = Bukkit.getScoreboardManager();
        if (manager == null) return;

        finalBoard = manager.getNewScoreboard();
        Objective obj = finalBoard.registerNewObjective("octa_final", Criteria.DUMMY,
                MessageUtil.component("&b&lOCTA CHAMPIONSHIP"));
        obj.setDisplaySlot(DisplaySlot.SIDEBAR);

        String[] lines = new String[]{
                "&7 ",
                "&b&l" + p1Name,
                "&fScore: &a&l" + p1Score,
                "&8 ",
                "&e&lVS",
                "&9 ",
                "&c&l" + p2Name,
                "&fScore: &a&l" + p2Score,
                "&0 ",
                "&6ROUND: &f&l" + currentRound + " / 3",
                "&1 ",
                "&bplay.octadevs.fun"
        };

        int score = lines.length;
        for (String line : lines) {
            obj.getScore(MessageUtil.color(line)).setScore(score--);
        }

        for (Player p : Bukkit.getOnlinePlayers()) {
            p.setScoreboard(finalBoard);
        }
    }

    public void clearChampionshipBoard() {
        ScoreboardManager manager = Bukkit.getScoreboardManager();
        if (manager == null) return;
        Scoreboard main = manager.getMainScoreboard();
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (p.getScoreboard().equals(finalBoard)) {
                p.setScoreboard(main);
            }
        }
        finalBoard = null;
    }
}

