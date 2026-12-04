package com.octadevs.tournament.rounds;

import java.util.List;

public record RoundConfig(
        int number,
        String mode,
        int durationSeconds,
        List<String> mapIds,
        String scoring,
        int bestOf
) {}
