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

        // === PARTICIPANT + ADMIN COMMANDS (/octa <cmd>) ===
        switch (root) {
            case "bracket", "watch" -> {
                if (sender instanceof Player p) bracketGui.openBracket(p, tm, matchManager);
                return true;
            }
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
            case "vote" -> {
                if (sender instanceof Player p) handleVote(p, args.length >= 2 ? args[1] : null);
                return true;
            }
            case "arena" -> {
                if (sender instanceof Player p) handleVote(p, args.length >= 3 && args[1].equalsIgnoreCase("vote") ? args[2] : null);
                return true;
            }
            case "predict" -> {
                if (sender instanceof Player p) handlePredict(p, args);
                return true;
            }
            case "tokens" -> {
                if (sender instanceof Player p) {
                    MessageUtil.send(p, config.getPrefix() + "&6🪙 Token Balance: &e&l" + plugin.getBettingManager().getBalance(p.getUniqueId()));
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

        // === ADMIN-ONLY COMMANDS (/octa tournament <subcmd>) ===
        if (!isAdmin(sender)) return deny(sender);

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
            case "check" -> preflightCheck.run(sender);
            case "start" -> {
                tm.startTournament();
                MessageUtil.send(sender, config.getPrefix() + "&aOCTA TOURNAMENT initialized & registration opened! Use &e/octa tournament next &awhen ready to start Round 1.");
            }
            case "next", "go" -> {
                if (plugin.getRoundManager().getCurrentRoundNumber() == 0) {
                    plugin.getRoundManager().startRotation();
                    MessageUtil.send(sender, config.getPrefix() + "&aStarted Round 1 of " + plugin.getRoundManager().getTotalRounds() + "!");
                } else {
                    plugin.getRoundManager().skipCurrentRound();
                }
            }
            case "round", "rounds" -> handleRound(sender, args);
            case "pair" -> {
                boolean pairAll = args.length >= 3 && args[2].equalsIgnoreCase("all");
                MessageUtil.send(sender, config.getPrefix() + matchManager.pairNextMatch(tm, pairAll));
            }
            case "status" -> sendStatus(sender);
            case "stop" -> {
                tm.stopTournament();
                MessageUtil.send(sender, config.getPrefix() + "&eTournament safely stopped.");
            }
            case "reset" -> {
                if (args.length < 3 || !args[2].equalsIgnoreCase("confirm")) {
                    MessageUtil.send(sender, config.getPrefix() + "&cRun &e/octa tournament reset confirm &cto wipe current tournament data & arenas.");
                    return true;
                }
                tm.resetTournament();
                MessageUtil.send(sender, config.getPrefix() + "&aTournament data and temporary arenas reset.");
            }
            case "host" -> handleHost(sender, args);
            case "player" -> handlePlayer(sender, args);
            case "match", "matches" -> handleMatch(sender, args);
            case "map" -> handleMap(sender, args);
            case "reward" -> handleReward(sender, args);
            case "finish" -> tm.finishTournament(sender);

            // Clean backward-compatible aliases routing into the unified round/phase system
            case "phase-1" -> {
                if (args.length >= 3 && args[2].equalsIgnoreCase("stop")) phase1.stop(tm);
                else phase1.start(tm);
            }
            case "phase-2" -> {
                if (args.length >= 3 && args[2].equalsIgnoreCase("stop")) tm.stopPhase2();
                else tm.startPhase2();
            }
            case "phase-3" -> {
                if (args.length >= 3 && args[2].equalsIgnoreCase("stop")) phase3.stop(tm);
                else MessageUtil.send(sender, config.getPrefix() + phase3.start(tm));
            }
            default -> sendHelp(sender);
        }
        return true;
    }

    private void handleRound(CommandSender sender, String[] args) {
        if (args.length < 3 || args[2].equalsIgnoreCase("list")) {
            MessageUtil.send(sender, "&b&l=== ROUNDS (" + plugin.getRoundManager().getCurrentRoundNumber()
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
                MessageUtil.send(sender, config.getPrefix() + "&aStarted " + plugin.getRoundManager().getTotalRounds() + "-round tournament!");
            }
            case "skip", "next" -> plugin.getRoundManager().skipCurrentRound();
            case "stop" -> {
                plugin.getRoundManager().stopCurrentRound();
                MessageUtil.send(sender, config.getPrefix() + "&eCurrent round stopped.");
            }
            case "set" -> {
                if (args.length < 4) {
                    MessageUtil.send(sender, config.getPrefix() + "&cUsage: /octa tournament round set <number>");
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

    private void handlePlayer(CommandSender sender, String[] args) {
        if (args.length < 4) {
            MessageUtil.send(sender, config.getPrefix() + "&cUsage: /octa tournament player <info|qualify|eliminate> <player>");
            return;
        }
        String action = args[2].toLowerCase();
        String targetName = args[3];
        TournamentPlayer tp = tm.getPlayerByName(targetName);
        if (tp == null) {
            MessageUtil.send(sender, config.getPrefix() + "&cPlayer &e" + targetName + " &cis not registered.");
            return;
        }
        switch (action) {
            case "info" -> {
                MessageUtil.send(sender, "&b&l--- Player: " + tp.getUsername() + " ---");
                MessageUtil.send(sender, "&7State: &e" + tp.getState().name() + " &7| BYE: &f" + tp.hasReceivedBye());
                MessageUtil.send(sender, "&7In Match: &f" + matchManager.isInMatch(tp.getUuid()));
            }
            case "qualify" -> {
                PlayerState next = tp.getState() == PlayerState.PARTICIPANT ? PlayerState.PHASE_2 : PlayerState.PHASE_3;
                tp.setState(next);
                storage.savePlayerAsync(tp);
                Player p = Bukkit.getPlayer(tp.getUuid());
                if (p != null) {
                    kitManager.clearAndResetPlayer(p);
                    p.setGameMode(GameMode.ADVENTURE);
                    p.teleport(config.getLocation("waiting_area"));
                    MessageUtil.send(p, config.getPrefix() + "&aYou have been qualified to &e" + next.name() + "&a!");
                }
                MessageUtil.send(sender, config.getPrefix() + "&aQualified &e" + tp.getUsername() + " &ato &e" + next.name());
            }
            case "eliminate" -> {
                Match m = matchManager.getMatch(tp.getUuid());
                if (m != null) matchManager.cancelMatch(m);
                tp.setState(PlayerState.ELIMINATED);
                tp.setEliminatedRound("Admin");
                storage.savePlayerAsync(tp);
                Player p = Bukkit.getPlayer(tp.getUuid());
                if (p != null) {
                    kitManager.clearAndResetPlayer(p);
                    p.setGameMode(GameMode.ADVENTURE);
                    p.teleport(config.getLocation("lobby_spawn"));
                    MessageUtil.send(p, config.getPrefix() + "&cYou have been eliminated by an admin.");
                }
                MessageUtil.send(sender, config.getPrefix() + "&aEliminated &e" + tp.getUsername());
            }
            default -> MessageUtil.send(sender, config.getPrefix() + "&cUsage: /octa tournament player <info|qualify|eliminate> <player>");
        }
    }

    private void handleMatch(CommandSender sender, String[] args) {
        if (args.length < 3 || args[1].equalsIgnoreCase("matches") || args[2].equalsIgnoreCase("list") || args[2].equalsIgnoreCase("info")) {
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
            return;
        }
        if (args[2].equalsIgnoreCase("cancel")) {
            if (args.length >= 4) {
                Player target = Bukkit.getPlayerExact(args[3]);
                Match m = target != null ? matchManager.getMatch(target.getUniqueId()) : null;
                if (m == null) {
                    MessageUtil.send(sender, config.getPrefix() + "&cNo active match for &e" + args[3]);
                    return;
                }
                matchManager.cancelMatch(m);
                MessageUtil.send(sender, config.getPrefix() + "&aCancelled match involving &e" + target.getName());
            } else {
                matchManager.cancelAllMatches();
                MessageUtil.send(sender, config.getPrefix() + "&aCancelled all active matches.");
            }
        }
    }

    private void handleReward(CommandSender sender, String[] args) {
        if (args.length < 3 || args[2].equalsIgnoreCase("status")) {
            if (!rewardManager.hasChampion()) {
                MessageUtil.send(sender, config.getPrefix() + "&eNo VIP champion recorded yet. Use &e/octa tournament reward winners &efor Robux winners.");
                return;
            }
            MessageUtil.send(sender, "&b&l--- VIP Reward Status ---");
            MessageUtil.send(sender, "&7Champion: &a" + rewardManager.getChampionName()
                    + " &7| Reward: &6" + rewardManager.getRewardName() + " &7(" + rewardManager.getRewardServer() + ")"
                    + " &7| Status: " + (rewardManager.isDelivered() ? "&aDELIVERED" : "&cPENDING"));
            return;
        }
        switch (args[2].toLowerCase()) {
            case "winners" -> {
                List<TournamentResult> results = plugin.getPrizeManager().getLatestResults();
                if (results.isEmpty()) {
                    MessageUtil.send(sender, config.getPrefix() + "&eNo Robux winners recorded in this session yet.");
                    return;
                }
                MessageUtil.send(sender, "&6&l=== ROBUX WINNERS & PAYOUTS ===");
                for (TournamentResult r : results) {
                    MessageUtil.send(sender, "&e#" + r.placement() + " &f" + r.playerName()
                            + " &7(Roblox: &b" + r.robloxUsername() + "&7) — &b" + r.robux() + " Robux &7[" + r.status() + "]");
                }
            }
            case "payout" -> {
                if (args.length < 6) {
                    MessageUtil.send(sender, config.getPrefix() + "&cUsage: /octa tournament reward payout <player> <1|2|3> <PAID|PENDING>");
                    return;
                }
                try {
                    int place = Integer.parseInt(args[4]);
                    if (plugin.getPrizeManager().updatePayoutStatus(args[3], place, args[5])) {
                        MessageUtil.send(sender, config.getPrefix() + "&aUpdated Robux payout for &e" + args[3] + " (#" + place + ") &ato &b" + args[5].toUpperCase());
                    } else {
                        MessageUtil.send(sender, config.getPrefix() + "&cWinner not found or invalid status.");
                    }
                } catch (NumberFormatException e) {
                    MessageUtil.send(sender, config.getPrefix() + "&cPlacement must be 1, 2, or 3.");
                }
            }
            case "claim" -> {
                if (!rewardManager.hasChampion()) {
                    MessageUtil.send(sender, config.getPrefix() + "&eNo champion recorded yet.");
                    return;
                }
                if (config.isRequireOpConfirmation() && (args.length < 4 || !args[3].equalsIgnoreCase("confirm"))) {
                    MessageUtil.send(sender, config.getPrefix() + "&eRun &e/octa tournament reward claim confirm &eafter granting VIP on &b" + rewardManager.getRewardServer());
                    return;
                }
                rewardManager.markDelivered();
                MessageUtil.send(sender, config.getPrefix() + "&a&lVIP REWARD STATUS: DELIVERED");
            }
        }
    }

    private void handleVote(Player p, String mapId) {
        if (!p.hasPermission("octatournament.vote")) { deny(p); return; }
        if (mapId == null) {
            MessageUtil.send(p, config.getPrefix() + "&eUsage: /octa vote <map>");
            return;
        }
        if (plugin.getRoundManager().castVote(p, mapId)) {
            MessageUtil.send(p, config.getPrefix() + "&aVote recorded for &e" + mapId + "&a!");
            for (Map.Entry<String, Integer> e : plugin.getRoundManager().getVoteCounts().entrySet()) {
                MessageUtil.send(p, " &7- &e" + e.getKey() + "&7: &f" + e.getValue());
            }
        } else {
            MessageUtil.send(p, config.getPrefix() + "&cVoting is not open or invalid map for this round.");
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

    private void handlePrizes(CommandSender sender) {
        MessageUtil.send(sender, "&6&l🏆 OCTA TOURNAMENT PRIZES 🏆");
        MessageUtil.send(sender, " &6VIP RANK &7on &bplay.octadevs.fun");
        for (Map.Entry<Integer, Integer> e : plugin.getPrizeManager().getPlacementRobux().entrySet()) {
            String label = plugin.getPrizeManager().getPlacementLabels().getOrDefault(e.getKey(), "#" + e.getKey());
            MessageUtil.send(sender, " &e" + label + "&7: &b&l" + e.getValue() + " " + plugin.getPrizeManager().getCurrency());
        }
        MessageUtil.send(sender, "&7Set your Roblox username with &e/octa roblox <username>");
    }

    private void handleStats(CommandSender sender, String[] args) {
        String name = args.length >= 2 ? args[1] : sender.getName();
        Player target = Bukkit.getPlayerExact(name);
        if (target == null) {
            MessageUtil.send(sender, config.getPrefix() + "&cPlayer &e" + name + " &cmust be online.");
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
                if (args.length < 3) { MessageUtil.send(p, config.getPrefix() + "&cUsage: /octa practice duel <player>"); return; }
                Player target = Bukkit.getPlayerExact(args[2]);
                if (target == null) { MessageUtil.send(p, config.getPrefix() + "&cPlayer offline."); return; }
                practiceManager.sendDuelRequest(p, target, tm);
            }
            case "accept" -> {
                if (args.length < 3) { MessageUtil.send(p, config.getPrefix() + "&cUsage: /octa practice accept <player>"); return; }
                practiceManager.acceptDuel(p, args[2], tm);
            }
        }
    }

    private void handleHost(CommandSender sender, String[] args) {
        if (args.length < 4) {
            MessageUtil.send(sender, config.getPrefix() + "&cUsage: /octa tournament host <add|remove> <player>");
            return;
        }
        String action = args[2].toLowerCase();
        String targetName = args[3];
        Player online = Bukkit.getPlayerExact(targetName);
        OfflinePlayer off = online != null ? online : Bukkit.getOfflinePlayer(targetName);
        if (action.equals("add")) {
            tm.addHost(off.getUniqueId(), online != null ? online.getName() : targetName);
            MessageUtil.send(sender, config.getPrefix() + "&aAdded &2" + targetName + " &aas Tournament Host (green name).");
        } else if (action.equals("remove")) {
            tm.removeHost(off.getUniqueId());
            MessageUtil.send(sender, config.getPrefix() + "&eRemoved &f" + targetName + " &efrom Tournament Hosts.");
        }
    }

    private void sendStatus(CommandSender sender) {
        MessageUtil.send(sender, "&b&l=== OCTA TOURNAMENT STATUS ===");
        MessageUtil.send(sender, "&7Round: &b" + plugin.getRoundManager().getCurrentRoundNumber()
                + "/" + plugin.getRoundManager().getTotalRounds() + " (" + plugin.getRoundManager().getState().name() + ")");
        MessageUtil.send(sender, "&7Registration: " + (tm.isRegistrationOpen() ? "&aOPEN" : "&cCLOSED")
                + " &7| Registered: &f" + tm.getRegisteredCount() + "/" + config.getMaxPlayers()
                + " &7| Active Matches: &f" + matchManager.getActiveMatches().size());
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
        MessageUtil.send(sender, "&e/octa bracket &7| &espectate [player|exit] &7| &evote <map>");
        MessageUtil.send(sender, "&e/octa practice <parkour|duel|accept|leave> &7| &echallenge <player>");
        MessageUtil.send(sender, "&e/octa predict <player> [amt] &7| &etokens &7| &eprizes &7| &eroblox <name> &7| &estats");
        if (!isAdmin(sender)) return;
        MessageUtil.send(sender, "&6--- ADMIN (/octa tournament ...) ---");
        MessageUtil.send(sender, "&6start &7(open reg) | &6next &7(start/advance round) | &6stop &7| &6reset confirm");
        MessageUtil.send(sender, "&6round <list|start|set <n>|skip|stop> &7| &6pair [all]");
        MessageUtil.send(sender, "&6status &7| &6check &7| &6host <add|remove> <p> &7| &6player <info|qualify|eliminate> <p>");
        MessageUtil.send(sender, "&6match <list|cancel [p]> &7| &6map <list|info|tp> &7| &6reward <status|winners|payout|claim>");
    }
}
