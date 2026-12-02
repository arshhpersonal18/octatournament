package com.octadevs.tournament.matches;

import java.util.UUID;

public record MatchRecord(
        String phase,
        UUID player1Uuid,
        String player1Name,
        UUID player2Uuid,
        String player2Name,
        UUID winnerUuid,
        String winnerName,
        String score,
        long startedAt,
        long endedAt,
        String status
) {}

