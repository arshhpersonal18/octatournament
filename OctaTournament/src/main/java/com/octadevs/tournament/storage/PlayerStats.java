package com.octadevs.tournament.storage;

import java.util.UUID;

public class PlayerStats {
    private final UUID uuid;
    private String username;
    private int kills;
    private int deaths;
    private int wins;
    private int matchesPlayed;
    private double damageDealt;
    private int gapplesEaten;
    private long bestParkourMs;

    public PlayerStats(UUID uuid, String username, int kills, int deaths, int wins,
                       int matchesPlayed, double damageDealt, int gapplesEaten, long bestParkourMs) {
        this.uuid = uuid;
        this.username = username;
        this.kills = kills;
        this.deaths = deaths;
        this.wins = wins;
        this.matchesPlayed = matchesPlayed;
        this.damageDealt = damageDealt;
        this.gapplesEaten = gapplesEaten;
        this.bestParkourMs = bestParkourMs;
    }

    public UUID getUuid() { return uuid; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public int getKills() { return kills; }
    public int getDeaths() { return deaths; }
    public int getWins() { return wins; }
    public int getMatchesPlayed() { return matchesPlayed; }
    public double getDamageDealt() { return damageDealt; }
    public int getGapplesEaten() { return gapplesEaten; }
    public long getBestParkourMs() { return bestParkourMs; }
}
