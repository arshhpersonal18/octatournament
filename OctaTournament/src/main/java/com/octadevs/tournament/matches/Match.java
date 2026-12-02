package com.octadevs.tournament.matches;

import org.bukkit.scheduler.BukkitTask;

import java.util.UUID;

public class Match {
    public enum State {
        COUNTDOWN,
        FIGHTING,
        ENDED,
        CANCELLED
    }

    private final UUID matchId;
    private final UUID player1;
    private final String player1Name;
    private final UUID player2;
    private final String player2Name;
    private final boolean championship;
    private final int arenaIndex;
    private final long startedAt;

    private State state = State.COUNTDOWN;
    private boolean pvpEnabled = false;
    private int player1Score = 0;
    private int player2Score = 0;
    private int currentRound = 1;
    private double player1Damage = 0;
    private double player2Damage = 0;
    private int player1Gapples = 0;
    private int player2Gapples = 0;
    private BukkitTask countdownTask;

    public Match(UUID player1, String player1Name, UUID player2, String player2Name, boolean championship, int arenaIndex) {
        this.matchId = UUID.randomUUID();
        this.player1 = player1;
        this.player1Name = player1Name;
        this.player2 = player2;
        this.player2Name = player2Name;
        this.championship = championship;
        this.arenaIndex = arenaIndex;
        this.startedAt = System.currentTimeMillis();
    }

    public UUID getMatchId() { return matchId; }
    public UUID getPlayer1() { return player1; }
    public String getPlayer1Name() { return player1Name; }
    public UUID getPlayer2() { return player2; }
    public String getPlayer2Name() { return player2Name; }
    public boolean isChampionship() { return championship; }
    public int getArenaIndex() { return arenaIndex; }
    public long getStartedAt() { return startedAt; }
    public void addDamage(UUID uuid, double dmg) {
        if (player1.equals(uuid)) player1Damage += dmg;
        else if (player2.equals(uuid)) player2Damage += dmg;
    }
    public double getDamage(UUID uuid) {
        return player1.equals(uuid) ? player1Damage : player2Damage;
    }
    public void addGapple(UUID uuid) {
        if (player1.equals(uuid)) player1Gapples++;
        else if (player2.equals(uuid)) player2Gapples++;
    }
    public int getGapples(UUID uuid) {
        return player1.equals(uuid) ? player1Gapples : player2Gapples;
    }

    public State getState() { return state; }
    public void setState(State state) { this.state = state; }
    public boolean isPvpEnabled() { return pvpEnabled; }
    public void setPvpEnabled(boolean pvpEnabled) { this.pvpEnabled = pvpEnabled; }
    public int getPlayer1Score() { return player1Score; }
    public void addPlayer1Score() { this.player1Score++; }
    public int getPlayer2Score() { return player2Score; }
    public void addPlayer2Score() { this.player2Score++; }
    public int getCurrentRound() { return currentRound; }
    public void nextRound() { this.currentRound++; }
    public void resetScores() { this.player1Score = 0; this.player2Score = 0; this.currentRound = 1; }

    public BukkitTask getCountdownTask() { return countdownTask; }
    public void setCountdownTask(BukkitTask countdownTask) { this.countdownTask = countdownTask; }

    public boolean involves(UUID uuid) {
        return player1.equals(uuid) || player2.equals(uuid);
    }

    public UUID getOpponent(UUID uuid) {
        if (player1.equals(uuid)) return player2;
        if (player2.equals(uuid)) return player1;
        return null;
    }

    public String getName(UUID uuid) {
        if (player1.equals(uuid)) return player1Name;
        if (player2.equals(uuid)) return player2Name;
        return "Unknown";
    }
}

