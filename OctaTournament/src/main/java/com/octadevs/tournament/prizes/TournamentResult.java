package com.octadevs.tournament.prizes;

import java.util.UUID;

public record TournamentResult(
        UUID playerUuid,
        String playerName,
        String robloxUsername,
        int placement,
        int robux,
        int score,
        String status,
        long timestamp
) {}
