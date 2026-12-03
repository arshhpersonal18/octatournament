package com.octadevs.tournament.placeholders;

import com.octadevs.tournament.OctaTournamentPlugin;
import com.octadevs.tournament.matches.Match;
import com.octadevs.tournament.rounds.RoundConfig;
import com.octadevs.tournament.tournament.PlayerStats;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.List;

public class OctaExpansion extends PlaceholderExpansion {
    private final OctaTournamentPlugin plugin;

    public OctaExpansion(OctaTournamentPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public String getIdentifier() { return "octa"; }

    @Override
    public String getAuthor() { return "OctaDevs"; }

    @Override
    public String getVersion() { return "2.1.0"; }

    @Override
    public boolean persist() { return true; }

    @Override
    public String onRequest(OfflinePlayer player, String params) {
        if (params.equalsIgnoreCase("round")) {
            return plugin.getRoundManager().getCurrentRoundNumber() + "/" + plugin.getRoundManager().getTotalRounds();
        }
        if (params.equalsIgnoreCase("next_round")) {
            RoundConfig next = plugin.getRoundManager().getNextRoundConfig();
            return next != null ? next.mode() : "FINAL";
        }
        if (params.equalsIgnoreCase("registered")) {
            return String.valueOf(plugin.getTournamentManager().getRegisteredCount());
        }
        if (params.equalsIgnoreCase("p1_health") || params.equalsIgnoreCase("p2_health")) {
            List<Match> matches = plugin.getMatchManager().getActiveMatches();
            if (matches.isEmpty()) return "0";
            Match m = matches.get(0);
            Player target = Bukkit.getPlayer(params.equalsIgnoreCase("p1_health") ? m.getPlayer1() : m.getPlayer2());
            return target != null ? String.valueOf((int) Math.ceil(target.getHealth())) : "0";
        }
        if (params.equalsIgnoreCase("prize_pool")) {
            return plugin.getPrizeManager().getPrizePoolSummary();
        }
        if (player != null) {
            if (params.equalsIgnoreCase("tokens")) {
                return String.valueOf(plugin.getBettingManager().getBalance(player.getUniqueId()));
            }
            PlayerStats stats = plugin.getTournamentManager().getOrCreateStats(
                    player.getUniqueId(), player.getName() != null ? player.getName() : "Player");
            if (params.equalsIgnoreCase("kills")) return String.valueOf(stats.getKills());
            if (params.equalsIgnoreCase("deaths")) return String.valueOf(stats.getDeaths());
            if (params.equalsIgnoreCase("streak")) return String.valueOf(stats.getBestStreak());
            if (params.equalsIgnoreCase("role")) {
                return plugin.getTournamentManager().isHost(player.getUniqueId()) ? "&aHOST" : "&bPLAYER";
            }
        }
        return null;
    }
}
