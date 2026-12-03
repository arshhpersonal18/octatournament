package com.octadevs.tournament.betting;

import com.octadevs.tournament.OctaTournamentPlugin;
import com.octadevs.tournament.utilities.MessageUtil;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class TokenBettingManager {
    private final OctaTournamentPlugin plugin;
    private final Map<UUID, Integer> balances = new ConcurrentHashMap<>();
    private final Map<UUID, Bet> activeBets = new ConcurrentHashMap<>();

    private boolean enabled = true;
    private int minBet = 10;
    private int maxBet = 500;
    private double multiplier = 2.0;
    private int startingTokens = 100;

    public record Bet(UUID bettor, UUID target, String targetName, int amount) {}

    public TokenBettingManager(OctaTournamentPlugin plugin) {
        this.plugin = plugin;
    }

    public void load() {
        File file = new File(plugin.getDataFolder(), "rounds.yml");
        if (!file.exists()) return;
        YamlConfiguration yml = YamlConfiguration.loadConfiguration(file);
        enabled = yml.getBoolean("betting.enabled", true);
        minBet = yml.getInt("betting.min", 10);
        maxBet = yml.getInt("betting.max", 500);
        multiplier = yml.getDouble("betting.payout_multiplier", 2.0);
        startingTokens = yml.getInt("betting.starting_tokens", 100);
    }

    public int getBalance(UUID uuid) {
        return balances.computeIfAbsent(uuid, k -> startingTokens);
    }

    public void addTokens(UUID uuid, int amount) {
        balances.put(uuid, Math.max(0, getBalance(uuid) + amount));
    }

    public String placeBet(Player bettor, Player target, int amount) {
        if (!enabled) return "&cBetting is currently disabled.";
        if (amount < minBet || amount > maxBet) {
            return "&cBet amount must be between &e" + minBet + " &cand &e" + maxBet + " &ctokens.";
        }
        int bal = getBalance(bettor.getUniqueId());
        if (bal < amount) {
            return "&cYou only have &e" + bal + " &ctokens.";
        }
        if (activeBets.containsKey(bettor.getUniqueId())) {
            return "&cYou already have an active prediction bet this round!";
        }
        balances.put(bettor.getUniqueId(), bal - amount);
        activeBets.put(bettor.getUniqueId(), new Bet(bettor.getUniqueId(), target.getUniqueId(), target.getName(), amount));
        return "&aBet placed: &e" + amount + " tokens &aon &b" + target.getName()
                + " &7(Potential payout: &6" + (int) (amount * multiplier) + "&7)";
    }

    public void settleBets(UUID winnerUuid) {
        for (Bet bet : activeBets.values()) {
            Player p = org.bukkit.Bukkit.getPlayer(bet.bettor());
            if (bet.target().equals(winnerUuid)) {
                int payout = (int) Math.round(bet.amount() * multiplier);
                addTokens(bet.bettor(), payout);
                if (p != null) {
                    MessageUtil.send(p, "&a🎉 Prediction won! You earned &6" + payout + " tokens&a!");
                }
            } else if (p != null) {
                MessageUtil.send(p, "&cPrediction lost (" + bet.targetName() + " did not win).");
            }
        }
        activeBets.clear();
    }
}
