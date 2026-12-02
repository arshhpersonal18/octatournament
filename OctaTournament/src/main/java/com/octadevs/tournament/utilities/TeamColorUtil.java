package com.octadevs.tournament.utilities;

import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.ScoreboardManager;
import org.bukkit.scoreboard.Team;

public class TeamColorUtil {
    private static final String HOST_TEAM = "octa_host";
    private static final String PLAYER_TEAM = "octa_player";

    public void applyPlayerColor(Player player, boolean isHost) {
        ScoreboardManager manager = Bukkit.getScoreboardManager();
        if (manager == null) return;
        Scoreboard board = manager.getMainScoreboard();

        Team hostTeam = board.getTeam(HOST_TEAM);
        if (hostTeam == null) {
            hostTeam = board.registerNewTeam(HOST_TEAM);
        }
        hostTeam.color(NamedTextColor.GREEN);
        hostTeam.prefix(MessageUtil.component("&a&l[HOST] &a"));

        Team playerTeam = board.getTeam(PLAYER_TEAM);
        if (playerTeam == null) {
            playerTeam = board.registerNewTeam(PLAYER_TEAM);
        }
        playerTeam.color(NamedTextColor.WHITE);
        playerTeam.prefix(MessageUtil.component("&f"));

        String entry = player.getName();
        if (isHost) {
            playerTeam.removeEntry(entry);
            hostTeam.addEntry(entry);
            player.displayName(MessageUtil.component("&a" + entry));
            player.playerListName(MessageUtil.component("&a&l[HOST] &a" + entry));
        } else {
            hostTeam.removeEntry(entry);
            playerTeam.addEntry(entry);
            player.displayName(MessageUtil.component("&f" + entry));
            player.playerListName(MessageUtil.component("&f" + entry));
        }
    }
}
