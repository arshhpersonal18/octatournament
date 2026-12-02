package com.octadevs.tournament.rewards;

import com.octadevs.tournament.configuration.ConfigManager;
import com.octadevs.tournament.storage.SQLiteStorage;

public class RewardManager {
    private final ConfigManager config;
    private final SQLiteStorage storage;

    private String championUuid = "";
    private String championName = "";
    private String runnerUpUuid = "";
    private String runnerUpName = "";
    private String finalScore = "";
    private String tournamentDate = "";
    private String rewardStatus = "PENDING"; // PENDING or DELIVERED

    public RewardManager(ConfigManager config, SQLiteStorage storage) {
        this.config = config;
        this.storage = storage;
    }

    public void loadFromMeta(java.util.Map<String, String> meta) {
        this.championUuid = meta.getOrDefault("champion_uuid", "");
        this.championName = meta.getOrDefault("champion_name", "");
        this.runnerUpUuid = meta.getOrDefault("runner_up_uuid", "");
        this.runnerUpName = meta.getOrDefault("runner_up_name", "");
        this.finalScore = meta.getOrDefault("final_score", "");
        this.tournamentDate = meta.getOrDefault("tournament_date", "");
        this.rewardStatus = meta.getOrDefault("reward_status", "PENDING");
    }

    public void recordChampion(String champUuid, String champName, String runnerUuid, String runnerName, String score, String date) {
        this.championUuid = champUuid;
        this.championName = champName;
        this.runnerUpUuid = runnerUuid;
        this.runnerUpName = runnerName;
        this.finalScore = score;
        this.tournamentDate = date;
        this.rewardStatus = "PENDING";

        storage.setMeta("champion_uuid", champUuid);
        storage.setMeta("champion_name", champName);
        storage.setMeta("runner_up_uuid", runnerUuid);
        storage.setMeta("runner_up_name", runnerName);
        storage.setMeta("final_score", score);
        storage.setMeta("tournament_date", date);
        storage.setMeta("reward_status", "PENDING");
    }

    public boolean hasChampion() {
        return championName != null && !championName.isEmpty();
    }

    public boolean isDelivered() {
        return "DELIVERED".equalsIgnoreCase(rewardStatus);
    }

    public void markDelivered() {
        this.rewardStatus = "DELIVERED";
        storage.setMeta("reward_status", "DELIVERED");
    }

    public void reset() {
        this.championUuid = "";
        this.championName = "";
        this.runnerUpUuid = "";
        this.runnerUpName = "";
        this.finalScore = "";
        this.tournamentDate = "";
        this.rewardStatus = "PENDING";
    }

    public String getChampionUuid() { return championUuid; }
    public String getChampionName() { return championName; }
    public String getRunnerUpUuid() { return runnerUpUuid; }
    public String getRunnerUpName() { return runnerUpName; }
    public String getFinalScore() { return finalScore; }
    public String getTournamentDate() { return tournamentDate; }
    public String getRewardStatus() { return rewardStatus; }
    public String getRewardName() { return config.getRewardName(); }
    public String getRewardServer() { return config.getRewardServer(); }
}

