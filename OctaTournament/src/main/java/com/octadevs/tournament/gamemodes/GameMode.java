package com.octadevs.tournament.gamemodes;

import com.octadevs.tournament.maps.ArenaMap;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface GameMode {
    String id();

    void start(ArenaMap arena, List<Player> participants);

    void stop();

    Map<UUID, Integer> getScores();

    default int getScore(Player player) {
        return player == null ? 0 : getScores().getOrDefault(player.getUniqueId(), 0);
    }

    boolean isFinished();
}
