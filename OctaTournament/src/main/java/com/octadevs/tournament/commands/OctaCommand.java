package com.octadevs.tournament.commands;

import com.octadevs.tournament.OctaTournamentPlugin;
import com.octadevs.tournament.configuration.ConfigManager;
import com.octadevs.tournament.kits.KitManager;
import com.octadevs.tournament.maps.ArenaMap;
import com.octadevs.tournament.matches.Match;
import com.octadevs.tournament.matches.MatchManager;
import com.octadevs.tournament.phases.Phase1ParkourManager;
import com.octadevs.tournament.phases.Phase3ChampionshipManager;
import com.octadevs.tournament.prizes.TournamentResult;
import com.octadevs.tournament.rewards.RewardManager;
import com.octadevs.tournament.rounds.RoundConfig;
import com.octadevs.tournament.storage.SQLiteStorage;
import com.octadevs.tournament.tournament.*;
import com.octadevs.tournament.utilities.MessageUtil;
import com.octadevs.tournament.utilities.PreflightCheck;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Map;

public class OctaCommand implements CommandExecutor {
    private final OctaTournamentPlugin plugin;
    private final ConfigManager config;
    private final TournamentManager tm;
    private final Phase1ParkourManager phase1;
    private final Phase3ChampionshipManager phase3;
    private final MatchManager matchManager;
    private final RewardManager rewardManager;
    private final KitManager kitManager;
    private final SQLiteStorage storage;
    private final SpectatorManager spectatorManager;
    private final PracticeManager practiceManager;
    private final BracketGuiManager bracketGui;
    private final PreflightCheck preflightCheck;

    public OctaCommand(OctaTournamentPlugin plugin, ConfigManager config, TournamentManager tm,
                       Phase1ParkourManager phase1, Phase3ChampionshipManager phase3,
                       MatchManager matchManager, RewardManager rewardManager, KitManager kitManager,
                       SQLiteStorage storage, SpectatorManager spectatorManager,
                       PracticeManager practiceManager, BracketGuiManager bracketGui,
                       PreflightCheck preflightCheck) {
        this.plugin = plugin;
        this.config = config;
        this.tm = tm;
        this.phase1 = phase1;
        this.phase3 = phase3;
        this.matchManager = matchManager;
        this.rewardManager = rewardManager;
        this.kitManager = kitManager;
        this.storage = storage;
        this.spectatorManager = spectatorManager;
        this.practiceManager = practiceManager;
        this.bracketGui = bracketGui;
        this.preflightCheck = preflightCheck;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("help")) {
            sendHelp(sender);
            return true;
        }

        String root = args[0].toLowerCase();

        // Unified player-accessible commands under /octa
        switch (root) {
            case "spectate" -> {
                if (!(sender instanceof Player p)) return true;
                if (!p.hasPermission("octatournament.spectate")) return deny(p);
                String target = args.length >= 2 ? args[1] : null;
                if ("leave".equalsIgnoreCase(target) || "exit".equalsIgnoreCase(target)) {
                    spectatorManager.unspectate(p, tm);
                } else {
                    spectatorManager.spectate(p, tm, target);
                }
                return true;
            }
            case "unspectate" -> {
                if (sender instanceof Player p) spectatorManager.unspectate(p, tm);
                return true;
            }
            case "bracket", "watch" -> {
                if (sender instanceof Player p) bracketGui.openBracket(p, tm, matchManager);
                return true;
            }
            case "practice" -> {
                if (sender instanceof Player p) handlePractice(p, args);
                return true;
            }
            case "challenge" -> {
                if (!(sender instanceof Player p)) return true;
                if (!p.hasPermission("octatournament.challenge")) return deny(p);
                if (args.length < 2) {
                    MessageUtil.send(p, config.getPrefix() + "&eUsage: /octa challenge <player>");
                    return true;
                }
                Player target = Bukkit.getPlayerExact(args[1]);
                if (target == null) {
                    MessageUtil.send(p, config.getPrefix() + "&cPlayer &e" + args[1] + " &cis not online.");
                    return true;
                }
                practiceManager.sendDuelRequest(p, target, tm);
                return true;
            }
            case "predict" -> {
                if (sender instanceof Player p) handlePredict(p, args);
                return true;
            }
            case "arena" -> {
                if (sender instanceof Player p) handleArenaVote(p, args);
                return true;
            }
            case "tokens" -> {
                if (sender instanceof Player p) {
                    int bal = plugin.getBettingManager().getBalance(p.getUniqueId());
                    MessageUtil.send(p, config.getPrefix() + "&6🪙 Token Balance: &e&l" + bal);
                }
                return true;
            }
            case "prizes" -> {
                handlePrizes(sender);
                return true;
            }
            case "roblox" -> {
                if (sender instanceof Player p) handleRoblox(p, args);
                return true;
            }
            case "stats" -> {
                handleStats(sender, args);
                return true;
            }
            case "cosmetics" -> {
                if (sender instanceof Player p) {
                    boolean on = plugin.getCosmeticsManager().toggleParticles(p);
                    MessageUtil.send(p, config.getPrefix() + "&bVictory particles: " + (on ? "&aENABLED" : "&cDISABLED"));
                }
                return true;
            }
        }

        // Admin-only commands
        if (!isAdmin(sender)) {
            return deny(sender);
        }

        if (root.equals("check")) {
            preflightCheck.run(sender);
            return true;
        }

        if (!root.equals("tournament") || args.length < 2) {
            sendHelp(sender);
            return true;
        }

        String sub = args[1].toLowerCase();
        switch (sub) {
            case "start" -> {
                tm.startTournament();
                MessageUtil.send(sender, config.getPrefix() + "&aOCTA TOURNAMENT initialized and registration opened!");
            }
            case "stop" -> {
                tm.stopTournament();
                MessageUtil.send(sender, config.getPrefix() + "&eTournament stopped.");
            }
            case "reset" -> {
                if (args.length < 3 || !args[2].equalsIgnoreCase("confirm")) {
                    MessageUtil.send(sender, config.getPrefix() + "&cAre you sure? Run &e/octa tournament reset confirm &cto wipe tournament data and arenas.");
                    return true;
                }
                tm.resetTournament();
                MessageUtil.send(sender, config.getPrefix() + "&aTournament data and temporary arenas have been reset.");
            }
            case "status" -> sendStatus(sender);
            case "rounds" -> handleRounds(sender, args);
            case "map" -> handleMap(sender, args);
            case "winners" -> handleWinners(sender);
            case "payout" -> handlePayout(sender, args);
            case "host" -> handleHost(sender, args);
            case "phase-1" -> handlePhase1(sender, args);
            case "phase-2" -> handlePhase2(sender, args);
            case "phase-3" -> handlePhase3(sender, args);
            case "pair" -> {
                boolean pairAll = args.length >= 3 && args[2].equalsIgnoreCase("all");
                String res = matchManager.pairNextMatch(tm, pairAll);
                MessageUtil.send(sender, config.getPrefix() + res);
            }
            case "matches" -> sendMatches(sender);
            case "match" -> handleMatch(sender, args);
            case "player" -> handlePlayerInfo(sender, args);
            case "eliminate" -> handleEliminate(sender, args);
            case "qualify" -> handleQualify(sender, args);
            case "final" -> handleFinal(sender, args);
            case "champion" -> handleChampionInfo(sender);
            case "reward" -> handleReward(sender, args);
            case "finish" -> tm.finishTournament(sender);
            default -> sendHelp(sender);
        }
        return true;
    }

    private void handleRounds(CommandSender sender, String[] args) {
        if (args.length < 3 || args[2].equalsIgnoreCase("list")) {
            MessageUtil.send(sender, "&b&l=== TOURNAMENT ROUNDS (" + plugin.getRoundManager().getCurrentRoundNumber()
                    + "/" + plugin.getRoundManager().getTotalRounds() + ") ===");
            for (RoundConfig rc : plugin.getRoundManager().getRounds()) {
                MessageUtil.send(sender, "&e#" + rc.number() + " &b" + rc.mode()
                        + " &7(" + rc.durationSeconds() + "s, maps: " + String.join(", ", rc.mapIds()) + ")");
            }
            return;
        }
        switch (args[2].toLowerCase()) {
            case "start" -> {
                plugin.getRoundManager().startRotation();
                MessageUtil.send(sender, config.getPrefix() + "&aStarted " + plugin.getRoundManager().getTotalRounds() + "-round rotation!");
            }
            case "skip", "next" -> plugin.getRoundManager().skipCurrentRound();
            case "set" -> {
                if (args.length < 4) {
                    MessageUtil.send(sender, config.getPrefix() + "&cUsage: /octa tournament rounds set <number>");
                    return;
                }
                try {
                    int n = Integer.parseInt(args[3]);
                    if (!plugin.getRoundManager().setRound(n)) {
                        MessageUtil.send(sender, config.getPrefix() + "&cInvalid round number.");
                    }
                } catch (NumberFormatException e) {
                    MessageUtil.send(sender, config.getPrefix() + "&cEnter a valid round number.");
                }
            }
        }
    }

    private void handleMap(CommandSender sender, String[] args) {
        if (args.length < 3 || args[2].equalsIgnoreCase("list")) {
            MessageUtil.send(sender, "&b&l=== MAP POOL (" + plugin.getMapManager().getAllMaps().size() + ") ===");
            for (ArenaMap m : plugin.getMapManager().getAllMaps()) {
                MessageUtil.send(sender, "&e" + m.getId() + " &7[" + m.getMode() + "] &f- Valid: " + (m.isValid() ? "&aYES" : "&cNO"));
            }
            return;
        }
        if (args.length < 4) {
            MessageUtil.send(sender, config.getPrefix() + "&cUsage: /octa tournament map <info|tp> <map>");
            return;
        }
        ArenaMap map = plugin.getMapManager().getMap(args[3]);
        if (map == null) {
            MessageUtil.send(sender, config.getPrefix() + "&cUnknown map: &e" + args[3]);
            return;
        }
        if (args[2].equalsIgnoreCase("info")) {
            MessageUtil.send(sender, config.getPrefix() + "&bMap: &e" + map.getId() + " &7| Mode: &f" + map.getMode()
                    + " &7| Players: &f" + map.getMinPlayers() + "-" + map.getMaxPlayers()
                    + " &7| Spawns: &f" + map.getSpawns().size());
        } else if (args[2].equalsIgnoreCase("tp") && sender instanceof Player p) {
            plugin.getMapManager().ensureArenaBuilt(map);
            p.teleport(map.getPrimarySpawn());
            MessageUtil.send(p, config.getPrefix() + "&aTeleported to map &e" + map.getId());
        }
    }

    private void handlePredict(Player p, String[] args) {
        if (!p.hasPermission("octatournament.predict")) { deny(p); return; }
        if (args.length < 2) {
            MessageUtil.send(p, config.getPrefix() + "&eUsage: /octa predict <player> [amount]");
            return;
        }
        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            MessageUtil.send(p, config.getPrefix() + "&cPlayer &e" + args[1] + " &cis not online.");
            return;
        }
        int amount = 50;
        if (args.length >= 3) {
            try { amount = Integer.parseInt(args[2]); } catch (NumberFormatException ignored) {}
        }
        MessageUtil.send(p, config.getPrefix() + plugin.getBettingManager().placeBet(p, target, amount));
    }

    private void handleArenaVote(Player p, String[] args) {
        if (!p.hasPermission("octatournament.vote")) { deny(p); return; }
        if (args.length < 3 || !args[1].equalsIgnoreCase("vote")) {
            MessageUtil.send(p, config.getPrefix() + "&eUsage: /octa arena vote <map>");
            return;
        }
        if (plugin.getRoundManager().castVote(p, args[2])) {
            MessageUtil.send(p, config.getPrefix() + "&aVote recorded for &e" + args[2] + "&a! Tally:");
            for (Map.Entry<String, Integer> e : plugin.getRoundManager().getVoteCounts().entrySet()) {
                MessageUtil.send(p, " &7- &e" + e.getKey() + "&7: &f" + e.getValue());
            }
        } else {
            MessageUtil.send(p, config.getPrefix() + "&cVoting is not open or invalid map for this round.");
        }
    }

    private void handlePrizes(CommandSender sender) {
        MessageUtil.send(sender, "&6&l🏆 OCTA TOURNAMENT PRIZES (" + plugin.getPrizeManager().getCurrency() + ") 🏆");
        Map<Integer, Integer> robux = plugin.getPrizeManager().getPlacementRobux();
        Map<Integer, String> labels = plugin.getPrizeManager().getPlacementLabels();
        for (Map.Entry<Integer, Integer> e : robux.entrySet()) {
            String label = labels.getOrDefault(e.getKey(), "#" + e.getKey());
            MessageUtil.send(sender, " &e" + label + "&7: &b&l" + e.getValue() + " " + plugin.getPrizeManager().getCurrency());
        }
        MessageUtil.send(sender, "&7Set your Roblox username with &e/octa roblox <username>");
    }

    private void handleWinners(CommandSender sender) {
        List<TournamentResult> results = plugin.getPrizeManager().getLatestResults();
        if (results.isEmpty()) {
            MessageUtil.send(sender, config.getPrefix() + "&eNo tournament winners recorded in this session yet.");
            return;
        }
        MessageUtil.send(sender, "&6&l=== LATEST WINNERS & ROBUX PAYOUTS ===");
        for (TournamentResult r : results) {
            MessageUtil.send(sender, "&e#" + r.placement() + " &f" + r.playerName()
                    + " &7(Roblox: &b" + r.robloxUsername() + "&7) — &b" + r.robux() + " Robux &7[" + r.status() + "]");
        }
    }

    private void handlePayout(CommandSender sender, String[] args) {
        if (args.length < 5) {
            MessageUtil.send(sender, config.getPrefix() + "&cUsage: /octa tournament payout <player> <placement> <PAID|PENDING>");
            return;
        }
        try {
            int place = Integer.parseInt(args[3]);
            if (plugin.getPrizeManager().updatePayoutStatus(args[2], place, args[4])) {
                MessageUtil.send(sender, config.getPrefix() + "&aUpdated payout for &e" + args[2] + " (#" + place + ") &ato &b" + args[4].toUpperCase());
            } else {
                MessageUtil.send(sender, config.getPrefix() + "&cWinner record not found or invalid status (PAID/PENDING).");
            }
        } catch (NumberFormatException e) {
            MessageUtil.send(sender, config.getPrefix() + "&cPlacement must be a number (1, 2, or 3).");
        }
    }

    private void handleStats(CommandSender sender, String[] args) {
        String name = args.length >= 2 ? args[1] : sender.getName();
        Player target = Bukkit.getPlayerExact(name);
        if (target == null) {
            MessageUtil.send(sender, config.getPrefix() + "&cPlayer &e" + name + " &cmust be online to view live stats.");
            return;
        }
        PlayerStats s = tm.getOrCreateStats(target.getUniqueId(), target.getName());
        int tokens = plugin.getBettingManager().getBalance(target.getUniqueId());
        String rblx = plugin.getPrizeManager().getRobloxUsername(target.getUniqueId());
        MessageUtil.send(sender, "&b&l=== STATS: " + target.getName() + " ===");
        MessageUtil.send(sender, "&7Kills: &a" + s.getKills() + " &7| Deaths: &c" + s.getDeaths()
                + " &7| Best Streak: &e" + s.getBestStreak());
        MessageUtil.send(sender, "&7Tokens: &6" + tokens + " &7| Roblox: &b" + (rblx.isEmpty() ? "Not set" : rblx));
    }

    private void handleRoblox(Player p, String[] args) {
        if (args.length < 2) {
            MessageUtil.send(p, config.getPrefix() + "&eUsage: /octa roblox <your_roblox_username>");
            return;
        }
        plugin.getPrizeManager().setRobloxUsername(p.getUniqueId(), args[1]);
        MessageUtil.send(p, config.getPrefix() + "&aSaved Roblox username: &b" + args[1]);
    }

    private void handlePractice(Player p, String[] args) {
        if (args.length < 2) {
            MessageUtil.send(p, config.getPrefix() + "&eUsage: /octa practice <parkour|duel <player>|accept <player>|leave>");
            return;
        }
        switch (args[1].toLowerCase()) {
            case "parkour" -> practiceManager.startParkourPractice(p, tm);
            case "leave" -> practiceManager.leavePractice(p, tm);
            case "duel" -> {
                if (args.length < 3) {
                    MessageUtil.send(p, config.getPrefix() + "&cUsage: /octa practice duel <player>");
                    return;
                }
                Player target = Bukkit.getPlayerExact(args[2]);
                if (target == null) {
                    MessageUtil.send(p, config.getPrefix() + "&cPlayer &e" + args[2] + " &cis not online.");
                    return;
                }
                practiceManager.sendDuelRequest(p, target, tm);
            }
            case "accept" -> {
                if (args.length < 3) {
                    MessageUtil.send(p, config.getPrefix() + "&cUsage: /octa practice accept <player>");
                    return;
                }
                practiceManager.acceptDuel(p, args[2], tm);
            }
            default -> MessageUtil.send(p, config.getPrefix() + "&eUsage: /octa practice <parkour|duel <player>|accept <player>|leave>");
        }
    }

    private void handleHost(CommandSender sender, String[] args) {
        if (args.length < 4) {
            MessageUtil.send(sender, config.getPrefix() + "&cUsage: /octa tournament host <add|remove> <playername>");
            return;
        }
        String action = args[2].toLowerCase();
        String targetName = args[3];
        Player online = Bukkit.getPlayerExact(targetName);
        OfflinePlayer off = online != null ? online : Bukkit.getOfflinePlayer(targetName);

        if (action.equals("add")) {
            tm.addHost(off.getUniqueId(), online != null ? online.getName() : targetName);
            MessageUtil.send(sender, config.getPrefix() + "&aAdded &2" + (online != null ? online.getName() : targetName)
                    + " &aas a Tournament Host (green name, excluded from matches).");
            if (online != null) {
                MessageUtil.send(online, config.getPrefix() + "&aYou are now a &2&lTournament Host&a!");
            }
        } else if (action.equals("remove")) {
            tm.removeHost(off.getUniqueId());
            MessageUtil.send(sender, config.getPrefix() + "&eRemoved &f" + (online != null ? online.getName() : targetName)
                    + " &efrom Tournament Hosts.");
        } else {
            MessageUtil.send(sender, config.getPrefix() + "&cUsage: /octa tournament host <add|remove> <playername>");
        }
    }

    private void handlePhase1(CommandSender sender, String[] args) {
        if (args.length < 3) {
            MessageUtil.send(sender, config.getPrefix() + "&cUsage: /octa tournament phase-1 <start|stop>");
            return;
        }
        if (args[2].equalsIgnoreCase("start")) {
            phase1.start(tm);
            MessageUtil.send(sender, config.getPrefix() + "&aPhase 1 Parkour Qualification started!");
        } else if (args[2].equalsIgnoreCase("stop")) {
            phase1.stop(tm);
            MessageUtil.send(sender, config.getPrefix() + "&ePhase 1 stopped.");
        }
    }

    private void handlePhase2(CommandSender sender, String[] args) {
        if (args.length < 3) {
            MessageUtil.send(sender, config.getPrefix() + "&cUsage: /octa tournament phase-2 <start|stop>");
            return;
        }
        if (args[2].equalsIgnoreCase("start")) {
            tm.startPhase2();
            MessageUtil.send(sender, config.getPrefix() + "&aPhase 2 1v1 Netherite PvP started!");
        } else if (args[2].equalsIgnoreCase("stop")) {
            tm.stopPhase2();
            MessageUtil.send(sender, config.getPrefix() + "&ePhase 2 stopped.");
        }
    }

    private void handlePhase3(CommandSender sender, String[] args) {
        if (args.length < 3) {
            MessageUtil.send(sender, config.getPrefix() + "&cUsage: /octa tournament phase-3 <start|stop>");
            return;
        }
        if (args[2].equalsIgnoreCase("start")) {
            String res = phase3.start(tm);
            MessageUtil.send(sender, config.getPrefix() + res);
        } else if (args[2].equalsIgnoreCase("stop")) {
            phase3.stop(tm);
            MessageUtil.send(sender, config.getPrefix() + "&ePhase 3 stopped.");
        }
    }

    private void handleMatch(CommandSender sender, String[] args) {
        if (args.length < 3) {
            MessageUtil.send(sender, config.getPrefix() + "&cUsage: /octa tournament match <info|cancel> [player]");
            return;
        }
        if (args[2].equalsIgnoreCase("info")) {
            sendMatches(sender);
        } else if (args[2].equalsIgnoreCase("cancel")) {
            if (args.length >= 4) {
                Player target = Bukkit.getPlayerExact(args[3]);
                Match m = target != null ? matchManager.getMatch(target.getUniqueId()) : null;
                if (m == null) {
                    MessageUtil.send(sender, config.getPrefix() + "&cNo active match found for &e" + args[3]);
                    return;
                }
                matchManager.cancelMatch(m);
                MessageUtil.send(sender, config.getPrefix() + "&aCancelled match involving &e" + target.getName());
            } else {
                List<Match> active = matchManager.getActiveMatches();
                if (active.isEmpty()) {
                    MessageUtil.send(sender, config.getPrefix() + "&eNo active matches to cancel.");
                    return;
                }
                matchManager.cancelAllMatches();
                MessageUtil.send(sender, config.getPrefix() + "&aCancelled all active matches.");
            }
        }
    }

    private void handlePlayerInfo(CommandSender sender, String[] args) {
        if (args.length < 3) {
            MessageUtil.send(sender, config.getPrefix() + "&cUsage: /octa tournament player <player>");
            return;
        }
        TournamentPlayer tp = tm.getPlayerByName(args[2]);
        if (tp == null) {
            MessageUtil.send(sender, config.getPrefix() + "&cPlayer &e" + args[2] + " &cis not registered.");
            return;
        }
        MessageUtil.send(sender, "&b&l--- Player Info: " + tp.getUsername() + " ---");
        MessageUtil.send(sender, "&7UUID: &f" + tp.getUuid());
        MessageUtil.send(sender, "&7State: &e" + tp.getState().name());
        MessageUtil.send(sender, "&7Received BYE: &f" + tp.hasReceivedBye());
        MessageUtil.send(sender, "&7Eliminated Round: &f" + (tp.getEliminatedRound() == null ? "None" : tp.getEliminatedRound()));
        MessageUtil.send(sender, "&7In Active Match: &f" + matchManager.isInMatch(tp.getUuid()));
    }

    private void handleEliminate(CommandSender sender, String[] args) {
        if (args.length < 3) {
            MessageUtil.send(sender, config.getPrefix() + "&cUsage: /octa tournament eliminate <player>");
            return;
        }
        TournamentPlayer tp = tm.getPlayerByName(args[2]);
        if (tp == null) {
            MessageUtil.send(sender, config.getPrefix() + "&cPlayer &e" + args[2] + " &cis not registered.");
            return;
        }
        if (tp.getState() == PlayerState.ELIMINATED) {
            MessageUtil.send(sender, config.getPrefix() + "&e" + tp.getUsername() + " is already eliminated.");
            return;
        }
        Match m = matchManager.getMatch(tp.getUuid());
        if (m != null) matchManager.cancelMatch(m);
        tp.setState(PlayerState.ELIMINATED);
        tp.setEliminatedRound("Manual Admin Elimination");
        storage.savePlayerAsync(tp);

        Player p = Bukkit.getPlayer(tp.getUuid());
        if (p != null) {
            kitManager.clearAndResetPlayer(p);
            p.setGameMode(GameMode.ADVENTURE);
            p.teleport(config.getLocation("lobby_spawn"));
            MessageUtil.send(p, config.getPrefix() + "&cYou have been eliminated from the tournament by an admin.");
        }
        MessageUtil.send(sender, config.getPrefix() + "&aEliminated &e" + tp.getUsername() + "&a.");
    }

    private void handleQualify(CommandSender sender, String[] args) {
        if (args.length < 3) {
            MessageUtil.send(sender, config.getPrefix() + "&cUsage: /octa tournament qualify <player>");
            return;
        }
        TournamentPlayer tp = tm.getPlayerByName(args[2]);
        if (tp == null) {
            MessageUtil.send(sender, config.getPrefix() + "&cPlayer &e" + args[2] + " &cis not registered.");
            return;
        }
        PlayerState next = switch (tp.getState()) {
            case PARTICIPANT -> PlayerState.PHASE_2;
            case PHASE_2 -> PlayerState.PHASE_3;
            default -> null;
        };
        if (next == null) {
            MessageUtil.send(sender, config.getPrefix() + "&cCannot advance &e" + tp.getUsername() + " &cfrom state &e" + tp.getState());
            return;
        }
        tp.setState(next);
        storage.savePlayerAsync(tp);

        Player p = Bukkit.getPlayer(tp.getUuid());
        if (p != null) {
            kitManager.clearAndResetPlayer(p);
            p.setGameMode(GameMode.ADVENTURE);
            p.teleport(config.getLocation("waiting_area"));
            MessageUtil.send(p, config.getPrefix() + "&aYou have been advanced to &e" + next.name() + " &aby an admin!");
        }
        MessageUtil.send(sender, config.getPrefix() + "&aQualified &e" + tp.getUsername() + " &ato &e" + next.name() + "&a.");
    }

    private void handleFinal(CommandSender sender, String[] args) {
        if (args.length < 3) {
            MessageUtil.send(sender, config.getPrefix() + "&cUsage: /octa tournament final <status|restart>");
            return;
        }
        if (args[2].equalsIgnoreCase("status")) {
            Match m = phase3.getFinalMatch();
            if (m == null) {
                MessageUtil.send(sender, config.getPrefix() + "&eChampionship Final has not started.");
                return;
            }
            MessageUtil.send(sender, "&6&l--- Grand Final Status ---");
            MessageUtil.send(sender, "&e" + m.getPlayer1Name() + " &f(" + m.getPlayer1Score() + ") vs &e" + m.getPlayer2Name() + " &f(" + m.getPlayer2Score() + ")");
            MessageUtil.send(sender, "&7Round: &f" + m.getCurrentRound() + " / 3 | &7State: &e" + m.getState().name());
        } else if (args[2].equalsIgnoreCase("restart")) {
            MessageUtil.send(sender, config.getPrefix() + phase3.restartFinal(tm));
        }
    }

    private void handleChampionInfo(CommandSender sender) {
        if (!rewardManager.hasChampion()) {
            MessageUtil.send(sender, config.getPrefix() + "&eNo champion has been crowned yet.");
            return;
        }
        MessageUtil.send(sender, "&b&l--- OCTA TOURNAMENT CHAMPION ---");
        MessageUtil.send(sender, "&6Champion: &a&l" + rewardManager.getChampionName());
        MessageUtil.send(sender, "&7Runner-up: &f" + rewardManager.getRunnerUpName());
        MessageUtil.send(sender, "&7Final Score: &e" + rewardManager.getFinalScore());
        MessageUtil.send(sender, "&7Date: &f" + rewardManager.getTournamentDate());
    }

    private void handleReward(CommandSender sender, String[] args) {
        if (args.length < 3) {
            MessageUtil.send(sender, config.getPrefix() + "&cUsage: /octa tournament reward <status|claim>");
            return;
        }
        if (!rewardManager.hasChampion()) {
            MessageUtil.send(sender, config.getPrefix() + "&eNo champion reward record exists yet.");
            return;
        }
        if (args[2].equalsIgnoreCase("status")) {
            MessageUtil.send(sender, "&b&l--- Reward Status ---");
            MessageUtil.send(sender, "&7Champion: &a" + rewardManager.getChampionName());
            MessageUtil.send(sender, "&7Reward: &6" + rewardManager.getRewardName());
            MessageUtil.send(sender, "&7Target Server: &b" + rewardManager.getRewardServer());
            MessageUtil.send(sender, "&7Delivery Status: " + (rewardManager.isDelivered() ? "&a&lDELIVERED" : "&c&lPENDING"));
        } else if (args[2].equalsIgnoreCase("claim")) {
            if (rewardManager.isDelivered()) {
                MessageUtil.send(sender, config.getPrefix() + "&eReward for &a" + rewardManager.getChampionName() + " &ehas already been marked DELIVERED.");
                return;
            }
            if (config.isRequireOpConfirmation() && (args.length < 4 || !args[3].equalsIgnoreCase("confirm"))) {
                MessageUtil.send(sender, config.getPrefix() + "&eConfirm that you have manually granted &6" + rewardManager.getRewardName()
                        + " &eon &b" + rewardManager.getRewardServer() + " &eto &a" + rewardManager.getChampionName() + "&e.");
                MessageUtil.send(sender, config.getPrefix() + "&7Run: &e/octa tournament reward claim confirm");
                return;
            }
            rewardManager.markDelivered();
            MessageUtil.send(sender, config.getPrefix() + "&a&lREWARD STATUS: DELIVERED &7(" + rewardManager.getChampionName() + ")");
        }
    }

    private void sendStatus(CommandSender sender) {
        int registered = tm.getRegisteredCount();
        int p1 = tm.getPlayersByState(PlayerState.PARTICIPANT).size();
        int p2 = tm.getPlayersByState(PlayerState.PHASE_2).size();
        int p3 = tm.getPlayersByState(PlayerState.PHASE_3).size();
        int elim = tm.getPlayersByState(PlayerState.ELIMINATED).size();
        int remaining = p1 + p2 + p3;

        StringBuilder byes = new StringBuilder();
        for (TournamentPlayer tp : tm.getAllPlayers()) {
            if (tp.hasReceivedBye()) {
                if (!byes.isEmpty()) byes.append(", ");
                byes.append(tp.getUsername());
            }
        }

        MessageUtil.send(sender, "&b&l=== OCTA TOURNAMENT STATUS ===");
        MessageUtil.send(sender, "&7Phase: &e" + tm.getPhase().getDisplayName()
                + " &7| Round: &b" + plugin.getRoundManager().getCurrentRoundNumber() + "/" + plugin.getRoundManager().getTotalRounds()
                + " (" + plugin.getRoundManager().getState().name() + ")");
        MessageUtil.send(sender, "&7Running: " + (tm.isRunning() ? "&aYES" : "&cNO")
                + " &7| Registration: " + (tm.isRegistrationOpen() ? "&aOPEN" : "&cCLOSED"));
        MessageUtil.send(sender, "&7Registered: &f" + registered + "/" + config.getMaxPlayers());
        MessageUtil.send(sender, "&7Qualified (P2: &a" + p2 + "&7, P3: &6" + p3 + "&7) | Eliminated: &c" + elim + " &7| Remaining: &e" + remaining);
        MessageUtil.send(sender, "&7Active Matches: &f" + matchManager.getActiveMatches().size()
                + " &7| BYEs: &e" + (byes.isEmpty() ? "None" : byes.toString()));
    }

    private void sendMatches(CommandSender sender) {
        List<Match> active = matchManager.getActiveMatches();
        if (active.isEmpty()) {
            MessageUtil.send(sender, config.getPrefix() + "&eNo active matches.");
            return;
        }
        MessageUtil.send(sender, "&b&l--- Active Matches ---");
        for (Match m : active) {
            String arenaLabel = m.isChampionship() ? "Final Bo3" : ("Arena #" + (m.getArenaIndex() + 1));
            MessageUtil.send(sender, "&e" + m.getPlayer1Name() + " &fvs &e" + m.getPlayer2Name()
                    + " &7[" + arenaLabel + " | " + m.getState().name() + "]");
        }
    }

    private boolean isAdmin(CommandSender s) {
        return s.hasPermission("octa.admin") || s.hasPermission("octatournament.admin") || s.isOp();
    }

    private boolean deny(CommandSender s) {
        MessageUtil.send(s, config.getPrefix() + "&cYou do not have permission for this command.");
        return true;
    }

    private void sendHelp(CommandSender sender) {
        MessageUtil.send(sender, "&b&l=== /octa COMMANDS ===");
        MessageUtil.send(sender, "&e/octa bracket &7| &ewatch &7| &eprizes &7| &etokens &7| &estats [player]");
        MessageUtil.send(sender, "&e/octa roblox <name> &7| &epredict <player> [amt] &7| &earena vote <map>");
        MessageUtil.send(sender, "&e/octa spectate [player|exit] &7| &echallenge <player> &7| &ecosmetics");
        MessageUtil.send(sender, "&e/octa practice <parkour|duel <player>|accept <player>|leave>");
        if (!isAdmin(sender)) return;
        MessageUtil.send(sender, "&6/octa check &7- Pre-flight check");
        MessageUtil.send(sender, "&6/octa tournament start|status|stop|reset confirm");
        MessageUtil.send(sender, "&6/octa tournament rounds <list|start|skip|next|set <n>>");
        MessageUtil.send(sender, "&6/octa tournament map <list|info <map>|tp <map>>");
        MessageUtil.send(sender, "&6/octa tournament host <add|remove> <player>");
        MessageUtil.send(sender, "&6/octa tournament phase-1|phase-2|phase-3 <start|stop> &7| &epair [all]");
        MessageUtil.send(sender, "&6/octa tournament winners &7| &epayout <player> <1|2|3> <PAID|PENDING>");
        MessageUtil.send(sender, "&6/octa tournament champion &7| &ereward <status|claim> &7| &efinish");
    }
}
