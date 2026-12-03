package com.octadevs.tournament.placeholders;

import com.octadevs.tournament.OctaTournamentPlugin;
import com.octadevs.tournament.matches.Match;
import com.octadevs.tournament.rounds.RoundConfig;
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
    public String getVersion() { return "2.0.0"; }

    @Override
    public boolean persist() { return true; }

    @Override
    public String onRequest(OfflinePlayer player, String params) {
        if (params.equalsIgnoreCase("round")) {
            return plugin.getRoundManager().getCurrentRoundNumber() + "/" + plugin.getRoundManager().getTotalRounds();
        }
        if (params.equalsIgnoreCase("next_round")) {
            RoundConfig next = plugin.getRoundManager().getNextRoundConfig();
            return next != null ? next.mode() : "NONE";
        }
        if (params.equalsIgnoreCase("p1_health") || params.equalsIgnoreCase("p2_health")) {
            List<Match> matches = plugin.getMatchManager().getActiveMatches();
            if (matches.isEmpty()) return "0";
            Match m = matches.get(0);
            Player target = Bukkit.getPlayer(params.equalsIgnoreCase("p1_health") ? m.getPlayer1() : m.getPlayer2());
            return target != null ? String.valueOf((int) Math.ceil(target.getHealth())) : "0";
        }
        if (params.equalsIgnoreCase("tokens") && player != null) {
            return String.valueOf(plugin.getBettingManager().getBalance(player.getUniqueId()));
        }
        if (params.equalsIgnoreCase("prize_pool")) {
            return plugin.getPrizeManager().getPrizePoolSummary();
        }
        return null;
    }
}
