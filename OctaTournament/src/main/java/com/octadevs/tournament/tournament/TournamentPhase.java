package com.octadevs.tournament.tournament;

public enum TournamentPhase {
    NONE("Not Started"),
    REGISTRATION("Registration Open"),
    PHASE_1("Phase 1 - Parkour Qualification"),
    PHASE_2("Phase 2 - 1v1 Netherite PvP"),
    PHASE_3("Phase 3 - Championship Final"),
    FINISHED("Finished");

    private final String displayName;

    TournamentPhase(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}

