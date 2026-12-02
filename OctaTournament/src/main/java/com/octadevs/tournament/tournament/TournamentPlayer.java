package com.octadevs.tournament.tournament;

import java.util.UUID;

public class TournamentPlayer {
    private final UUID uuid;
    private String username;
    private PlayerState state;
    private boolean receivedBye;
    private String eliminatedRound;
    private final long registeredAt;

    public TournamentPlayer(UUID uuid, String username, PlayerState state, boolean receivedBye, String eliminatedRound, long registeredAt) {
        this.uuid = uuid;
        this.username = username;
        this.state = state;
        this.receivedBye = receivedBye;
        this.eliminatedRound = eliminatedRound;
        this.registeredAt = registeredAt;
    }

    public UUID getUuid() { return uuid; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public PlayerState getState() { return state; }
    public void setState(PlayerState state) { this.state = state; }
    public boolean hasReceivedBye() { return receivedBye; }
    public void setReceivedBye(boolean receivedBye) { this.receivedBye = receivedBye; }
    public String getEliminatedRound() { return eliminatedRound; }
    public void setEliminatedRound(String eliminatedRound) { this.eliminatedRound = eliminatedRound; }
    public long getRegisteredAt() { return registeredAt; }
}

