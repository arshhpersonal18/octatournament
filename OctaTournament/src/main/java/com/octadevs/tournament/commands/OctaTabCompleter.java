package com.octadevs.tournament.commands;

import com.octadevs.tournament.OctaTournamentPlugin;
import com.octadevs.tournament.maps.ArenaMap;
import com.octadevs.tournament.matches.Match;
import com.octadevs.tournament.matches.MatchManager;
import com.octadevs.tournament.tournament.PlayerState;
import com.octadevs.tournament.tournament.TournamentManager;
import com.octadevs.tournament.tournament.TournamentPlayer;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class OctaTabCompleter implements TabCompleter {
    private final OctaTournamentPlugin plugin;
    private final TournamentManager tm;
    private final MatchManager matchManager;

    private static final List<String> PLAYER_ROOTS = Arrays.asList(
            "help", "bracket", "watch", "spectate", "unspectate",
            "practice", "challenge", "predict", "arena",
            "tokens", "prizes", "roblox", "stats", "cosmetics"
    );

    private static final List<String> TOURNAMENT_SUBS = Arrays.asList(
            "start", "status", "stop", "reset",
            "rounds", "map", "winners", "payout", "host",
            "phase-1", "phase-2", "phase-3",
            "pair", "matches", "match",
            "player", "eliminate", "qualify",
            "final", "champion", "reward", "finish"
    );

    public OctaTabCompleter(OctaTournamentPlugin plugin, TournamentManager tm, MatchManager matchManager) {
        this.plugin = plugin;
        this.tm = tm;
        this.matchManager = matchManager;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        boolean isAdmin = sender.hasPermission("octa.admin") || sender.hasPermission("octatournament.admin") || sender.isOp();

        if (args.length == 1) {
            List<String> opts = new ArrayList<>(PLAYER_ROOTS);
            if (isAdmin) {
                opts.add("check");
                opts.add("tournament");
            }
            return filter(opts, args[0]);
        }

        String root = args[0].toLowerCase();
        if (args.length == 2) {
            return switch (root) {
                case "spectate" -> {
                    List<String> opts = new ArrayList<>(getActiveMatchPlayerNames());
                    opts.add("leave");
                    opts.add("exit");
                    yield filter(opts, args[1]);
                }
                case "practice" -> filter(Arrays.asList("parkour", "duel", "accept", "leave"), args[1]);
                case "challenge", "predict", "stats" -> filter(getOnlinePlayerNames(), args[1]);
                case "arena" -> filter(Collections.singletonList("vote"), args[1]);
                case "tournament" -> isAdmin ? filter(TOURNAMENT_SUBS, args[1]) : Collections.emptyList();
                default -> Collections.emptyList();
            };
        }

        if (args.length == 3) {
            if (root.equals("practice") && (args[1].equalsIgnoreCase("duel") || args[1].equalsIgnoreCase("accept"))) {
                return filter(getOnlinePlayerNames(), args[2]);
            }
            if (root.equals("arena") && args[1].equalsIgnoreCase("vote")) {
                return filter(new ArrayList<>(plugin.getRoundManager().getVoteCounts().keySet()), args[2]);
            }
        }

        if (!isAdmin || !root.equals("tournament")) {
            return Collections.emptyList();
        }

        String sub = args[1].toLowerCase();
        if (args.length == 3) {
            return switch (sub) {
                case "rounds" -> filter(Arrays.asList("list", "start", "skip", "next", "set"), args[2]);
                case "map" -> filter(Arrays.asList("list", "info", "tp"), args[2]);
                case "payout" -> filter(getOnlinePlayerNames(), args[2]);
                case "phase-1", "phase-2", "phase-3" -> filter(Arrays.asList("start", "stop"), args[2]);
                case "pair" -> filter(Collections.singletonList("all"), args[2]);
                case "host" -> filter(Arrays.asList("add", "remove"), args[2]);
                case "match" -> filter(Arrays.asList("info", "cancel"), args[2]);
                case "final" -> filter(Arrays.asList("status", "restart"), args[2]);
                case "reward" -> filter(Arrays.asList("status", "claim"), args[2]);
                case "reset" -> filter(Collections.singletonList("confirm"), args[2]);
                case "player" -> filter(getAllRegisteredNames(), args[2]);
                case "eliminate" -> filter(getEligibleNames(false), args[2]);
                case "qualify" -> filter(getEligibleNames(true), args[2]);
                default -> Collections.emptyList();
            };
        }

        if (args.length == 4) {
            if (sub.equals("map") && (args[2].equalsIgnoreCase("info") || args[2].equalsIgnoreCase("tp"))) {
                List<String> ids = new ArrayList<>();
                for (ArenaMap m : plugin.getMapManager().getAllMaps()) ids.add(m.getId());
                return filter(ids, args[3]);
            }
            if (sub.equals("payout")) {
                return filter(Arrays.asList("1", "2", "3"), args[3]);
            }
            if (sub.equals("host")) {
                return filter(getOnlinePlayerNames(), args[3]);
            }
            if (sub.equals("match") && args[2].equalsIgnoreCase("cancel")) {
                return filter(getActiveMatchPlayerNames(), args[3]);
            }
            if (sub.equals("reward") && args[2].equalsIgnoreCase("claim")) {
                return filter(Collections.singletonList("confirm"), args[3]);
            }
        }

        if (args.length == 5 && sub.equals("payout")) {
            return filter(Arrays.asList("PAID", "PENDING"), args[4]);
        }

        return Collections.emptyList();
    }

    private List<String> getOnlinePlayerNames() {
        List<String> names = new ArrayList<>();
        for (Player p : Bukkit.getOnlinePlayers()) names.add(p.getName());
        return names;
    }

    private List<String> getAllRegisteredNames() {
        List<String> names = new ArrayList<>();
        for (TournamentPlayer tp : tm.getAllPlayers()) names.add(tp.getUsername());
        return names;
    }

    private List<String> getEligibleNames(boolean onlyAdvanceable) {
        List<String> names = new ArrayList<>();
        for (TournamentPlayer tp : tm.getAllPlayers()) {
            PlayerState s = tp.getState();
            if (onlyAdvanceable) {
                if (s == PlayerState.PARTICIPANT || s == PlayerState.PHASE_2) names.add(tp.getUsername());
            } else {
                if (s != PlayerState.ELIMINATED && s != PlayerState.CHAMPION) names.add(tp.getUsername());
            }
        }
        return names;
    }

    private List<String> getActiveMatchPlayerNames() {
        List<String> names = new ArrayList<>();
        for (Match m : matchManager.getActiveMatches()) {
            names.add(m.getPlayer1Name());
            names.add(m.getPlayer2Name());
        }
        return names;
    }

    private List<String> filter(List<String> options, String prefix) {
        String low = prefix.toLowerCase();
        List<String> result = new ArrayList<>();
        for (String opt : options) {
            if (opt.toLowerCase().startsWith(low)) result.add(opt);
        }
        return result;
    }
}
