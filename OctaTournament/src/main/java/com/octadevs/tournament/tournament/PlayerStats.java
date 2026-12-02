package com.octadevs.tournament.tournament;

import java.util.UUID;

public class PlayerStats {
    private final UUID uuid;
    private String username;
    private int kills;
    private int deaths;
    private double damageDealt;
    private int gapplesEaten;
    private long parkourPbMs;
    private int winStreak;
    private int bestStreak;

    public PlayerStats(UUID uuid, String username, int kills, int deaths, double damageDealt,
                       int gapplesEaten, long parkourPbMs, int winStreak, int bestStreak) {
        this.uuid = uuid;
        this.username = username;
        this.kills = kills;
        this.deaths = deaths;
        this.damageDealt = damageDealt;
        this.gapplesEaten = gapplesEaten;
        this.parkourPbMs = parkourPbMs;
        this.winStreak = winStreak;
        this.bestStreak = bestStreak;
    }

    public UUID getUuid() { return uuid; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public int getKills() { return kills; }
    public void addKill() {
        this.kills++;
        this.winStreak++;
        if (this.winStreak > this.bestStreak) this.bestStreak = this.winStreak;
    }
    public int getDeaths() { return deaths; }
    public void addDeath() {
        this.deaths++;
        this.winStreak = 0;
    }
    public double getDamageDealt() { return damageDealt; }
    public void addDamageDealt(double dmg) { this.damageDealt += dmg; }
    public int getGapplesEaten() { return gapplesEaten; }
    public void addGappleEaten() { this.gapplesEaten++; }
    public long getParkourPbMs() { return parkourPbMs; }
    public void updateParkourPb(long ms) {
        if (ms > 0 && (this.parkourPbMs == 0 || ms < this.parkourPbMs)) {
            this.parkourPbMs = ms;
        }
    }
    public int getWinStreak() { return winStreak; }
    public int getBestStreak() { return bestStreak; }
}
