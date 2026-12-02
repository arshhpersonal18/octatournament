package com.octadevs.tournament.commands;

import com.octadevs.tournament.configuration.ConfigManager;
import com.octadevs.tournament.kits.KitManager;
import com.octadevs.tournament.matches.Match;
import com.octadevs.tournament.matches.MatchManager;
import com.octadevs.tournament.phases.Phase1ParkourManager;
import com.octadevs.tournament.phases.Phase3ChampionshipManager;
import com.octadevs.tournament.rewards.RewardManager;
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

public class OctaCommand implements CommandExecutor {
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

    public OctaCommand(ConfigManager config, TournamentManager tm, Phase1ParkourManager phase1,
                       Phase3ChampionshipManager phase3, MatchManager matchManager,
                       RewardManager rewardManager, KitManager kitManager, SQLiteStorage storage,
                       SpectatorManager spectatorManager, PracticeManager practiceManager,
                       BracketGuiManager bracketGui, PreflightCheck preflightCheck) {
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

        // Player-accessible commands
        switch (root) {
            case "spectate" -> {
                if (!(sender instanceof Player p)) return true;
                String target = args.length >= 2 ? args[1] : null;
                if ("leave".equalsIgnoreCase(target)) {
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
            case "bracket" -> {
                if (sender instanceof Player p) bracketGui.openBracket(p, tm, matchManager);
                return true;
            }
            case "practice" -> {
                if (!(sender instanceof Player p)) return true;
                handlePractice(p, args);
                return true;
            }
        }

        // Admin-only commands
        if (!sender.hasPermission("octa.admin") && !sender.isOp()) {
            MessageUtil.send(sender, config.getPrefix() + "&cYou do not have permission to use tournament admin commands.");
            return true;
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
        MessageUtil.send(sender, "&7Phase: &e" + tm.getPhase().getDisplayName());
        MessageUtil.send(sender, "&7Running: " + (tm.isRunning() ? "&aYES" : "&cNO")
                + " &7| Registration: " + (tm.isRegistrationOpen() ? "&aOPEN" : "&cCLOSED"));
        MessageUtil.send(sender, "&7Registered: &f" + registered + "/" + config.getMaxPlayers());
        MessageUtil.send(sender, "&7Qualified (P2: &a" + p2 + "&7, P3: &6" + p3 + "&7) | Eliminated: &c" + elim + " &7| Remaining: &e" + remaining);
        MessageUtil.send(sender, "&7Active Matches: &f" + matchManager.getActiveMatches().size()
                + " &7| Awaiting Match (P2): &f" + p2);
        MessageUtil.send(sender, "&7BYEs Assigned: &e" + (byes.isEmpty() ? "None" : byes.toString()));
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

    private void sendHelp(CommandSender sender) {
        MessageUtil.send(sender, "&b&l=== OCTA TOURNAMENT COMMANDS ===");
        MessageUtil.send(sender, "&e/octa bracket &7- Open Live Bracket & Matchup GUI");
        MessageUtil.send(sender, "&e/octa spectate [player] &7| &e/octa unspectate");
        MessageUtil.send(sender, "&e/octa practice <parkour|duel <player>|accept <player>|leave>");
        if (!sender.hasPermission("octa.admin") && !sender.isOp()) {
            MessageUtil.send(sender, "&7Right-click the &bOCTA TOURNAMENT &7NPC in the lobby to register!");
            return;
        }
        MessageUtil.send(sender, "&e/octa check &7- Pre-flight check (NPC, GrimAC, AuthMe, Arenas)");
        MessageUtil.send(sender, "&e/octa tournament host <add|remove> <player> &7- Manage green Hosts");
        MessageUtil.send(sender, "&e/octa tournament start | status | stop | reset confirm");
        MessageUtil.send(sender, "&e/octa tournament phase-1 <start|stop>");
        MessageUtil.send(sender, "&e/octa tournament phase-2 <start|stop>");
        MessageUtil.send(sender, "&e/octa tournament pair [all] &7- Pair 1v1s (up to 4 arenas + auto BYE)");
        MessageUtil.send(sender, "&e/octa tournament matches | match <info|cancel> [player]");
        MessageUtil.send(sender, "&e/octa tournament phase-3 <start|stop> | final <status|restart>");
        MessageUtil.send(sender, "&e/octa tournament player <player> | eliminate <player> | qualify <player>");
        MessageUtil.send(sender, "&e/octa tournament champion | reward <status|claim> | finish");
    }
}
