package com.octadevs.tournament.commands;

import com.octadevs.tournament.OctaTournamentPlugin;
import com.octadevs.tournament.maps.ArenaMap;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class TournamentTabCompleter implements TabCompleter {
    private final OctaTournamentPlugin plugin;

    public TournamentTabCompleter(OctaTournamentPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        boolean isAdmin = sender.hasPermission("octatournament.admin") || sender.hasPermission("octa.admin") || sender.isOp();

        if (args.length == 1) {
            List<String> opts = new ArrayList<>(Arrays.asList(
                    "help", "prizes", "tokens", "roblox", "stats", "predict", "arena", "spectate", "watch", "bracket", "challenge", "cosmetics"
            ));
            if (isAdmin) {
                opts.addAll(Arrays.asList("start", "rounds", "map", "winners", "payout"));
            }
            return filter(opts, args[0]);
        }

        String sub = args[0].toLowerCase();
        if (args.length == 2) {
            return switch (sub) {
                case "rounds" -> filter(isAdmin ? Arrays.asList("list", "skip", "next", "set") : Collections.singletonList("list"), args[1]);
                case "map" -> filter(isAdmin ? Arrays.asList("list", "info", "tp") : Collections.singletonList("list"), args[1]);
                case "arena" -> filter(Collections.singletonList("vote"), args[1]);
                case "spectate" -> {
                    List<String> names = onlineNames();
                    names.add("exit");
                    yield filter(names, args[1]);
                }
                case "predict", "challenge", "stats", "payout" -> filter(onlineNames(), args[1]);
                default -> Collections.emptyList();
            };
        }

        if (args.length == 3) {
            if (sub.equals("map") && (args[1].equalsIgnoreCase("info") || args[1].equalsIgnoreCase("tp"))) {
                List<String> ids = new ArrayList<>();
                for (ArenaMap m : plugin.getMapManager().getAllMaps()) ids.add(m.getId());
                return filter(ids, args[2]);
            }
            if (sub.equals("arena") && args[1].equalsIgnoreCase("vote")) {
                return filter(new ArrayList<>(plugin.getRoundManager().getVoteCounts().keySet()), args[2]);
            }
            if (sub.equals("payout")) {
                return filter(Arrays.asList("1", "2", "3"), args[2]);
            }
        }

        if (args.length == 4 && sub.equals("payout")) {
            return filter(Arrays.asList("PAID", "PENDING"), args[3]);
        }

        return Collections.emptyList();
    }

    private List<String> onlineNames() {
        List<String> list = new ArrayList<>();
        for (Player p : Bukkit.getOnlinePlayers()) list.add(p.getName());
        return list;
    }

    private List<String> filter(List<String> opts, String prefix) {
        String low = prefix.toLowerCase();
        List<String> out = new ArrayList<>();
        for (String o : opts) {
            if (o.toLowerCase().startsWith(low)) out.add(o);
        }
        return out;
    }
}
