package com.octadevs.tournament.commands;

import com.octadevs.tournament.OctaTournamentPlugin;
import com.octadevs.tournament.maps.ArenaMap;
import com.octadevs.tournament.prizes.TournamentResult;
import com.octadevs.tournament.rounds.RoundConfig;
import com.octadevs.tournament.tournament.PlayerStats;
import com.octadevs.tournament.utilities.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Map;

public class TournamentCommand implements CommandExecutor {
    private final OctaTournamentPlugin plugin;

    public TournamentCommand(OctaTournamentPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("help")) {
            sendHelp(sender);
            return true;
        }

        String sub = args[0].toLowerCase();
        switch (sub) {
            case "start" -> {
                if (!isAdmin(sender)) return deny(sender);
                plugin.getRoundManager().startRotation();
                MessageUtil.send(sender, "&aStarted configurable " + plugin.getRoundManager().getTotalRounds() + "-round tournament!");
            }
            case "rounds" -> handleRounds(sender, args);
            case "map" -> handleMap(sender, args);
            case "predict" -> handlePredict(sender, args);
            case "arena" -> handleArenaVote(sender, args);
            case "spectate" -> handleSpectate(sender, args);
            case "watch" -> {
                if (sender instanceof Player p) {
                    plugin.getBracketGui().openBracket(p, plugin.getTournamentManager(), plugin.getMatchManager());
                }
            }
            case "challenge" -> handleChallenge(sender, args);
            case "bracket" -> {
                if (sender instanceof Player p) {
                    plugin.getBracketGui().openBracket(p, plugin.getTournamentManager(), plugin.getMatchManager());
                }
            }
            case "tokens" -> {
                if (sender instanceof Player p) {
                    int bal = plugin.getBettingManager().getBalance(p.getUniqueId());
                    MessageUtil.send(p, "&6🪙 Your Token Balance: &e&l" + bal);
                }
            }
            case "prizes" -> handlePrizes(sender);
            case "winners" -> handleWinners(sender);
            case "payout" -> handlePayout(sender, args);
            case "stats" -> handleStats(sender, args);
            case "roblox" -> handleRoblox(sender, args);
            case "cosmetics" -> {
                if (sender instanceof Player p) {
                    boolean on = plugin.getCosmeticsManager().toggleParticles(p);
                    MessageUtil.send(p, "&bVictory particles: " + (on ? "&aENABLED" : "&cDISABLED"));
                }
            }
            default -> sendHelp(sender);
        }
        return true;
    }

    private void handleRounds(CommandSender sender, String[] args) {
        if (args.length < 2 || args[1].equalsIgnoreCase("list")) {
            MessageUtil.send(sender, "&b&l=== TOURNAMENT ROUNDS (" + plugin.getRoundManager().getCurrentRoundNumber()
                    + "/" + plugin.getRoundManager().getTotalRounds() + ") ===");
            for (RoundConfig rc : plugin.getRoundManager().getRounds()) {
                MessageUtil.send(sender, "&e#" + rc.number() + " &b" + rc.mode()
                        + " &7(" + rc.durationSeconds() + "s, maps: " + String.join(", ", rc.mapIds()) + ")");
            }
            return;
        }
        if (!isAdmin(sender)) { deny(sender); return; }
        switch (args[1].toLowerCase()) {
            case "skip", "next" -> plugin.getRoundManager().skipCurrentRound();
            case "set" -> {
                if (args.length < 3) {
                    MessageUtil.send(sender, "&cUsage: /tournament rounds set <number>");
                    return;
                }
                try {
                    int n = Integer.parseInt(args[2]);
                    if (!plugin.getRoundManager().setRound(n)) {
                        MessageUtil.send(sender, "&cInvalid round number.");
                    }
                } catch (NumberFormatException e) {
                    MessageUtil.send(sender, "&cEnter a valid round number.");
                }
            }
        }
    }

    private void handleMap(CommandSender sender, String[] args) {
        if (args.length < 2 || args[1].equalsIgnoreCase("list")) {
            MessageUtil.send(sender, "&b&l=== MAP POOL (" + plugin.getMapManager().getAllMaps().size() + ") ===");
            for (ArenaMap m : plugin.getMapManager().getAllMaps()) {
                MessageUtil.send(sender, "&e" + m.getId() + " &7[" + m.getMode() + "] &f- Valid: " + (m.isValid() ? "&aYES" : "&cNO"));
            }
            return;
        }
        if (!isAdmin(sender)) { deny(sender); return; }
        if (args.length < 3) {
            MessageUtil.send(sender, "&cUsage: /tournament map <info|tp> <map>");
            return;
        }
        ArenaMap map = plugin.getMapManager().getMap(args[2]);
        if (map == null) {
            MessageUtil.send(sender, "&cUnknown map: &e" + args[2]);
            return;
        }
        if (args[1].equalsIgnoreCase("info")) {
            MessageUtil.send(sender, "&bMap: &e" + map.getId() + " &7| Mode: &f" + map.getMode()
                    + " &7| Players: &f" + map.getMinPlayers() + "-" + map.getMaxPlayers()
                    + " &7| Spawns: &f" + map.getSpawns().size());
        } else if (args[1].equalsIgnoreCase("tp") && sender instanceof Player p) {
            plugin.getMapManager().ensureArenaBuilt(map);
            p.teleport(map.getPrimarySpawn());
            MessageUtil.send(p, "&aTeleported to map &e" + map.getId());
        }
    }

    private void handlePredict(CommandSender sender, String[] args) {
        if (!(sender instanceof Player p)) return;
        if (!p.hasPermission("octatournament.predict")) { deny(sender); return; }
        if (args.length < 2) {
            MessageUtil.send(p, "&eUsage: /tournament predict <player> [amount]");
            return;
        }
        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            MessageUtil.send(p, "&cPlayer &e" + args[1] + " &cis not online.");
            return;
        }
        int amount = 50;
        if (args.length >= 3) {
            try { amount = Integer.parseInt(args[2]); } catch (NumberFormatException ignored) {}
        }
        MessageUtil.send(p, plugin.getBettingManager().placeBet(p, target, amount));
    }

    private void handleArenaVote(CommandSender sender, String[] args) {
        if (!(sender instanceof Player p)) return;
        if (!p.hasPermission("octatournament.vote")) { deny(sender); return; }
        if (args.length < 3 || !args[1].equalsIgnoreCase("vote")) {
            MessageUtil.send(p, "&eUsage: /tournament arena vote <map>");
            return;
        }
        if (plugin.getRoundManager().castVote(p, args[2])) {
            MessageUtil.send(p, "&aVote recorded for &e" + args[2] + "&a! Current tally:");
            for (Map.Entry<String, Integer> e : plugin.getRoundManager().getVoteCounts().entrySet()) {
                MessageUtil.send(p, " &7- &e" + e.getKey() + "&7: &f" + e.getValue());
            }
        } else {
            MessageUtil.send(p, "&cVoting is not open or invalid map for this round.");
        }
    }

    private void handleSpectate(CommandSender sender, String[] args) {
        if (!(sender instanceof Player p)) return;
        if (!p.hasPermission("octatournament.spectate")) { deny(sender); return; }
        String target = args.length >= 2 ? args[1] : null;
        if ("exit".equalsIgnoreCase(target) || "leave".equalsIgnoreCase(target)) {
            plugin.getSpectatorManager().unspectate(p, plugin.getTournamentManager());
        } else {
            plugin.getSpectatorManager().spectate(p, plugin.getTournamentManager(), target);
        }
    }

    private void handleChallenge(CommandSender sender, String[] args) {
        if (!(sender instanceof Player p)) return;
        if (!p.hasPermission("octatournament.challenge")) { deny(sender); return; }
        if (args.length < 2) {
            MessageUtil.send(p, "&eUsage: /tournament challenge <player>");
            return;
        }
        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            MessageUtil.send(p, "&cPlayer &e" + args[1] + " &cis not online.");
            return;
        }
        plugin.getPracticeManager().sendDuelRequest(p, target, plugin.getTournamentManager());
    }

    private void handlePrizes(CommandSender sender) {
        MessageUtil.send(sender, "&6&l🏆 OCTA TOURNAMENT PRIZE POOL (" + plugin.getPrizeManager().getCurrency() + ") 🏆");
        Map<Integer, Integer> robux = plugin.getPrizeManager().getPlacementRobux();
        Map<Integer, String> labels = plugin.getPrizeManager().getPlacementLabels();
        for (Map.Entry<Integer, Integer> e : robux.entrySet()) {
            String label = labels.getOrDefault(e.getKey(), "#" + e.getKey());
            MessageUtil.send(sender, " &e" + label + "&7: &b&l" + e.getValue() + " " + plugin.getPrizeManager().getCurrency());
        }
        MessageUtil.send(sender, "&7Set your Roblox username with &e/tournament roblox <username>");
    }

    private void handleWinners(CommandSender sender) {
        if (!isAdmin(sender)) { deny(sender); return; }
        List<TournamentResult> results = plugin.getPrizeManager().getLatestResults();
        if (results.isEmpty()) {
            MessageUtil.send(sender, "&eNo tournament winners recorded in this session yet.");
            return;
        }
        MessageUtil.send(sender, "&6&l=== LATEST WINNERS & ROBUX PAYOUTS ===");
        for (TournamentResult r : results) {
            MessageUtil.send(sender, "&e#" + r.placement() + " &f" + r.playerName()
                    + " &7(Roblox: &b" + r.robloxUsername() + "&7) — &b" + r.robux() + " Robux &7[" + r.status() + "]");
        }
    }

    private void handlePayout(CommandSender sender, String[] args) {
        if (!isAdmin(sender)) { deny(sender); return; }
        if (args.length < 4) {
            MessageUtil.send(sender, "&cUsage: /tournament payout <player> <placement> <PAID|PENDING>");
            return;
        }
        try {
            int place = Integer.parseInt(args[2]);
            if (plugin.getPrizeManager().updatePayoutStatus(args[1], place, args[3])) {
                MessageUtil.send(sender, "&aUpdated payout for &e" + args[1] + " (#" + place + ") &ato &b" + args[3].toUpperCase());
            } else {
                MessageUtil.send(sender, "&cWinner record not found or invalid status (use PAID or PENDING).");
            }
        } catch (NumberFormatException e) {
            MessageUtil.send(sender, "&cPlacement must be a number (1, 2, or 3).");
        }
    }

    private void handleStats(CommandSender sender, String[] args) {
        String name = args.length >= 2 ? args[1] : sender.getName();
        Player target = Bukkit.getPlayerExact(name);
        if (target == null) {
            MessageUtil.send(sender, "&cPlayer &e" + name + " &cmust be online to view live stats.");
            return;
        }
        PlayerStats s = plugin.getTournamentManager().getOrCreateStats(target.getUniqueId(), target.getName());
        int tokens = plugin.getBettingManager().getBalance(target.getUniqueId());
        MessageUtil.send(sender, "&b&l=== STATS: " + target.getName() + " ===");
        MessageUtil.send(sender, "&7Kills: &a" + s.getKills() + " &7| Deaths: &c" + s.getDeaths()
                + " &7| Best Streak: &e" + s.getBestStreak());
        MessageUtil.send(sender, "&7Tokens: &6" + tokens + " &7| Roblox: &b"
                + (plugin.getPrizeManager().getRobloxUsername(target.getUniqueId()).isEmpty() ? "Not set" : plugin.getPrizeManager().getRobloxUsername(target.getUniqueId())));
    }

    private void handleRoblox(CommandSender sender, String[] args) {
        if (!(sender instanceof Player p)) return;
        if (args.length < 2) {
            MessageUtil.send(p, "&eUsage: /tournament roblox <your_roblox_username>");
            return;
        }
        plugin.getPrizeManager().setRobloxUsername(p.getUniqueId(), args[1]);
        MessageUtil.send(p, "&aSaved Roblox username: &b" + args[1] + " &7(required for Robux prizes).");
    }

    private boolean isAdmin(CommandSender s) {
        return s.hasPermission("octatournament.admin") || s.hasPermission("octa.admin") || s.isOp();
    }

    private boolean deny(CommandSender s) {
        MessageUtil.send(s, "&cYou do not have permission for this command.");
        return true;
    }

    private void sendHelp(CommandSender sender) {
        MessageUtil.send(sender, "&b&l=== /tournament COMMANDS ===");
        MessageUtil.send(sender, "&e/tournament prizes &7| &etokens &7| &eroblox <user> &7| &estats [player]");
        MessageUtil.send(sender, "&e/tournament predict <player> [amount] &7| &earena vote <map>");
        MessageUtil.send(sender, "&e/tournament spectate <player|exit> &7| &ewatch &7| &ebracket &7| &echallenge <player>");
        if (isAdmin(sender)) {
            MessageUtil.send(sender, "&6/tournament start &7| &6rounds <list|skip|set|next>");
            MessageUtil.send(sender, "&6/tournament map <list|info|tp> <map>");
            MessageUtil.send(sender, "&6/tournament winners &7| &6payout <player> <placement> <PAID|PENDING>");
        }
    }
}
