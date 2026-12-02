package com.octadevs.tournament.phases;

import com.octadevs.tournament.OctaTournamentPlugin;
import com.octadevs.tournament.arenas.ArenaManager;
import com.octadevs.tournament.configuration.ConfigManager;
import com.octadevs.tournament.holograms.TournamentHologramManager;
import com.octadevs.tournament.kits.KitManager;
import com.octadevs.tournament.matches.Match;
import com.octadevs.tournament.matches.MatchManager;
import com.octadevs.tournament.matches.MatchRecord;
import com.octadevs.tournament.rewards.RewardManager;
import com.octadevs.tournament.storage.SQLiteStorage;
import com.octadevs.tournament.tournament.PlayerState;
import com.octadevs.tournament.tournament.TournamentManager;
import com.octadevs.tournament.tournament.TournamentPhase;
import com.octadevs.tournament.tournament.TournamentPlayer;
import com.octadevs.tournament.utilities.MessageUtil;
import com.octadevs.tournament.utilities.ScoreboardUtil;
import com.octadevs.tournament.utilities.SoundUtil;
import org.bukkit.*;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.scheduler.BukkitRunnable;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

public class Phase3ChampionshipManager {
    private final OctaTournamentPlugin plugin;
    private final ConfigManager config;
    private final ArenaManager arenaManager;
    private final KitManager kitManager;
    private final MatchManager matchManager;
    private final TournamentHologramManager hologramManager;
    private final RewardManager rewardManager;
    private final SQLiteStorage storage;
    private final ScoreboardUtil scoreboardUtil = new ScoreboardUtil();

    private Match finalMatch;

    public Phase3ChampionshipManager(OctaTournamentPlugin plugin, ConfigManager config, ArenaManager arenaManager,
                                     KitManager kitManager, MatchManager matchManager,
                                     TournamentHologramManager hologramManager, RewardManager rewardManager,
                                     SQLiteStorage storage) {
        this.plugin = plugin;
        this.config = config;
        this.arenaManager = arenaManager;
        this.kitManager = kitManager;
        this.matchManager = matchManager;
        this.hologramManager = hologramManager;
        this.rewardManager = rewardManager;
        this.storage = storage;
    }

    public Match getFinalMatch() {
        return finalMatch;
    }

    public String start(TournamentManager tm) {
        if (finalMatch != null && finalMatch.getState() != Match.State.ENDED && finalMatch.getState() != Match.State.CANCELLED) {
            return "&cThe Championship Final is already running!";
        }
        if (!matchManager.getActiveMatches().isEmpty()) {
            return "&cThere are still active Phase 2 matches. Finish or cancel them before starting Phase 3!";
        }

        List<TournamentPlayer> finalists = tm.getPlayersByState(PlayerState.PHASE_3);
        if (finalists.size() != 2) {
            return "&cPhase 3 requires exactly 2 finalists with PHASE_3 state! Currently: " + finalists.size();
        }

        TournamentPlayer tp1 = finalists.get(0);
        TournamentPlayer tp2 = finalists.get(1);
        Player p1 = Bukkit.getPlayer(tp1.getUuid());
        Player p2 = Bukkit.getPlayer(tp2.getUuid());
        if (p1 == null || p2 == null) {
            return "&cBoth finalists (" + tp1.getUsername() + " & " + tp2.getUsername() + ") must be online!";
        }

        tm.setPhase(TournamentPhase.PHASE_3);
        arenaManager.buildChampionshipArena();
        arenaManager.clearChampionshipArena();
        hologramManager.createChampionshipHologram();

        finalMatch = new Match(p1.getUniqueId(), p1.getName(), p2.getUniqueId(), p2.getName(), true, -1);
        matchManager.registerMatch(finalMatch);

        MessageUtil.broadcast("");
        MessageUtil.broadcast("&6&lTHE GRAND FINAL");
        MessageUtil.broadcast("&b&lTHE CHAMPIONSHIP FINAL IS ABOUT TO BEGIN!");
        MessageUtil.broadcast("&e&l" + p1.getName() + " &f&lVS &e&l" + p2.getName());
        MessageUtil.broadcast("&7Best of 3 — First to 2 round wins becomes Champion!");
        MessageUtil.broadcast("");

        MessageUtil.broadcastTitle("&6&lTHE GRAND FINAL", "&eONLY ONE WILL BE CHAMPION", 10, 70, 20);
        startNextRound();
        return "&aChampionship Final started: &e" + p1.getName() + " vs " + p2.getName();
    }

    public void startNextRound() {
        if (finalMatch == null) return;
        Player p1 = Bukkit.getPlayer(finalMatch.getPlayer1());
        Player p2 = Bukkit.getPlayer(finalMatch.getPlayer2());
        if (p1 == null || p2 == null) return;

        finalMatch.setPvpEnabled(false);
        finalMatch.setState(Match.State.COUNTDOWN);
        arenaManager.clearChampionshipArena();

        p1.setGameMode(GameMode.ADVENTURE);
        p2.setGameMode(GameMode.ADVENTURE);
        p1.teleport(config.getLocation("championship_spawn_1"));
        p2.teleport(config.getLocation("championship_spawn_2"));

        kitManager.giveNetheritePvPKit(p1);
        kitManager.giveNetheritePvPKit(p2);

        scoreboardUtil.showChampionshipBoard(
                finalMatch.getPlayer1Name(), finalMatch.getPlayer1Score(),
                finalMatch.getPlayer2Name(), finalMatch.getPlayer2Score(),
                finalMatch.getCurrentRound()
        );

        int countdown = config.getCountdownSeconds();
        matchManager.startCountdown(finalMatch, p1, p2, countdown, () -> {
            finalMatch.setState(Match.State.FIGHTING);
            finalMatch.setPvpEnabled(true);
            MessageUtil.title(p1, "&c&lFIGHT!", "&6Round " + finalMatch.getCurrentRound() + " / 3", 0, 25, 10);
            MessageUtil.title(p2, "&c&lFIGHT!", "&6Round " + finalMatch.getCurrentRound() + " / 3", 0, 25, 10);
            SoundUtil.playAll(config.getSoundName("fight", "ENTITY_ENDER_DRAGON_GROWL"), 1.0f, 1.0f);
        });
    }

    public synchronized void handleRoundWin(TournamentManager tm, UUID winnerUuid, UUID loserUuid) {
        if (finalMatch == null || finalMatch.getState() != Match.State.FIGHTING) {
            return; // Prevent duplicate round victories
        }
        finalMatch.setPvpEnabled(false);
        finalMatch.setState(Match.State.COUNTDOWN);
        arenaManager.clearChampionshipArena();

        if (winnerUuid.equals(finalMatch.getPlayer1())) {
            finalMatch.addPlayer1Score();
        } else {
            finalMatch.addPlayer2Score();
        }

        String winnerName = finalMatch.getName(winnerUuid);
        String scoreStr = finalMatch.getPlayer1Score() + " - " + finalMatch.getPlayer2Score();

        scoreboardUtil.showChampionshipBoard(
                finalMatch.getPlayer1Name(), finalMatch.getPlayer1Score(),
                finalMatch.getPlayer2Name(), finalMatch.getPlayer2Score(),
                finalMatch.getCurrentRound()
        );

        MessageUtil.broadcast("");
        MessageUtil.broadcast("&6&lROUND WON!");
        MessageUtil.broadcast("&a&l" + winnerName);
        MessageUtil.broadcast("&eCURRENT SCORE: &f&l" + scoreStr);
        MessageUtil.broadcast("");
        SoundUtil.playAll(config.getSoundName("victory", "ENTITY_PLAYER_LEVELUP"), 1.0f, 1.2f);

        // Best of 3: First to 2 wins becomes Champion
        if (finalMatch.getPlayer1Score() >= 2 || finalMatch.getPlayer2Score() >= 2) {
            declareChampion(tm, winnerUuid, loserUuid, scoreStr);
        } else {
            finalMatch.nextRound();
            new BukkitRunnable() {
                @Override
                public void run() {
                    if (finalMatch != null && finalMatch.getState() != Match.State.CANCELLED && finalMatch.getState() != Match.State.ENDED) {
                        startNextRound();
                    }
                }
            }.runTaskLater(plugin, 60L); // 3s pause between rounds
        }
    }

    private void declareChampion(TournamentManager tm, UUID championUuid, UUID runnerUpUuid, String finalScore) {
        finalMatch.setState(Match.State.ENDED);
        matchManager.unregisterMatch(finalMatch);

        String championName = finalMatch.getName(championUuid);
        String runnerUpName = finalMatch.getName(runnerUpUuid);

        TournamentPlayer tpChamp = tm.getPlayer(championUuid);
        if (tpChamp != null) {
            tpChamp.setState(PlayerState.CHAMPION);
            storage.savePlayerAsync(tpChamp);
        }
        TournamentPlayer tpRunner = tm.getPlayer(runnerUpUuid);
        if (tpRunner != null) {
            tpRunner.setState(PlayerState.RUNNER_UP);
            storage.savePlayerAsync(tpRunner);
        }

        storage.saveMatchAsync(new MatchRecord(
                "PHASE_3",
                finalMatch.getPlayer1(), finalMatch.getPlayer1Name(),
                finalMatch.getPlayer2(), finalMatch.getPlayer2Name(),
                championUuid, championName,
                finalScore, finalMatch.getStartedAt(), System.currentTimeMillis(), "COMPLETED"
        ));

        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        rewardManager.recordChampion(championUuid.toString(), championName, runnerUpUuid.toString(), runnerUpName, finalScore, date);
        tm.setPhase(TournamentPhase.FINISHED);

        Location celeb = config.getLocation("celebration_platform");
        Player bpChamp = Bukkit.getPlayer(championUuid);
        if (bpChamp != null) {
            kitManager.clearAndResetPlayer(bpChamp);
            bpChamp.setGameMode(GameMode.ADVENTURE);
            bpChamp.teleport(celeb);
        }
        Player bpRunner = Bukkit.getPlayer(runnerUpUuid);
        if (bpRunner != null) {
            kitManager.clearAndResetPlayer(bpRunner);
            bpRunner.setGameMode(GameMode.ADVENTURE);
            bpRunner.teleport(celeb);
            MessageUtil.send(bpRunner, config.getPrefix() + config.getMessage("runner_up",
                    "&eYou finished as the runner-up! Thank you for participating in the OCTA Tournament."));
        }

        MessageUtil.broadcastTitle("&6&lCHAMPION!", "&b&l" + championName, 10, 100, 20);
        MessageUtil.broadcast("");
        MessageUtil.broadcast("&b&lOCTA TOURNAMENT");
        MessageUtil.broadcast("&6&lWE HAVE A CHAMPION!");
        MessageUtil.broadcast("&a&lCONGRATULATIONS TO " + championName + "!");
        MessageUtil.broadcast("&7Final Score: &e" + finalScore);
        MessageUtil.broadcast("");

        SoundUtil.playAll(config.getSoundName("champion", "UI_TOAST_CHALLENGE_COMPLETE"), 1.0f, 1.0f);
        launchCelebrationFireworks(celeb);

        // Notify OPs about manual VIP reward
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (p.hasPermission("octa.admin") || p.isOp()) {
                MessageUtil.send(p, "");
                MessageUtil.send(p, "&b&lOCTA TOURNAMENT");
                MessageUtil.send(p, "&fCHAMPION: &a&l" + championName);
                MessageUtil.send(p, "&fREWARD: &6&l" + rewardManager.getRewardName());
                MessageUtil.send(p, "&fSERVER: &b" + rewardManager.getRewardServer());
                MessageUtil.send(p, "&fSTATUS: &c&lPENDING MANUAL DISTRIBUTION");
                MessageUtil.send(p, "&7Run &e/octa tournament reward claim confirm &7after granting VIP.");
                MessageUtil.send(p, "");
            }
        }
    }

    private void launchCelebrationFireworks(Location center) {
        new BukkitRunnable() {
            int count = 0;

            @Override
            public void run() {
                if (count >= 8 || center.getWorld() == null) {
                    cancel();
                    return;
                }
                Firework fw = center.getWorld().spawn(center.clone().add(0, 1, 0), Firework.class);
                FireworkMeta meta = fw.getFireworkMeta();
                meta.addEffect(FireworkEffect.builder()
                        .withColor(Color.AQUA, Color.YELLOW, Color.LIME)
                        .withFade(Color.WHITE)
                        .with(FireworkEffect.Type.BALL_LARGE)
                        .trail(true)
                        .flicker(true)
                        .build());
                meta.setPower(1);
                fw.setFireworkMeta(meta);
                count++;
            }
        }.runTaskTimer(plugin, 0L, 15L);
    }

    public String restartFinal(TournamentManager tm) {
        if (finalMatch == null) {
            return "&cNo Championship Final has been started yet.";
        }
        finalMatch.resetScores();
        startNextRound();
        return "&aChampionship Final restarted (Score reset to 0 - 0).";
    }

    public void stop(TournamentManager tm) {
        if (finalMatch != null) {
            matchManager.cancelMatch(finalMatch);
            finalMatch = null;
        }
        scoreboardUtil.clearChampionshipBoard();
        hologramManager.removeChampionshipHologram();
        arenaManager.removeChampionshipArena();
    }
}

