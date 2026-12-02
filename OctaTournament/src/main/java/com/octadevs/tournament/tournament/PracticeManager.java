package com.octadevs.tournament.tournament;

import com.octadevs.tournament.arenas.ArenaManager;
import com.octadevs.tournament.configuration.ConfigManager;
import com.octadevs.tournament.kits.KitManager;
import com.octadevs.tournament.matches.MatchManager;
import com.octadevs.tournament.phases.Phase1ParkourManager;
import com.octadevs.tournament.utilities.MessageUtil;
import com.octadevs.tournament.utilities.SoundUtil;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class PracticeManager {
    private final ConfigManager config;
    private final ArenaManager arenaManager;
    private final KitManager kitManager;
    private final MatchManager matchManager;
    private final Phase1ParkourManager phase1;

    private final Set<UUID> practicingParkour = ConcurrentHashMap.newKeySet();
    private final Map<UUID, UUID> pendingDuels = new ConcurrentHashMap<>(); // target -> challenger
    private final Map<UUID, UUID> activeDuels = new ConcurrentHashMap<>();  // player -> opponent
    private final Map<UUID, Integer> duelArenas = new ConcurrentHashMap<>();

    public PracticeManager(ConfigManager config, ArenaManager arenaManager, KitManager kitManager,
                           MatchManager matchManager, Phase1ParkourManager phase1) {
        this.config = config;
        this.arenaManager = arenaManager;
        this.kitManager = kitManager;
        this.matchManager = matchManager;
        this.phase1 = phase1;
    }

    public boolean isInPracticeDuel(UUID uuid) {
        return activeDuels.containsKey(uuid);
    }

    public boolean isPracticingParkour(UUID uuid) {
        return practicingParkour.contains(uuid);
    }

    public void startParkourPractice(Player player, TournamentManager tm) {
        if (tm.isHost(player.getUniqueId())) {
            MessageUtil.send(player, config.getPrefix() + "&cHosts cannot enter practice mode.");
            return;
        }
        if (phase1.isActive() || matchManager.isInMatch(player.getUniqueId()) || isInPracticeDuel(player.getUniqueId())) {
            MessageUtil.send(player, config.getPrefix() + "&cYou cannot practice parkour right now.");
            return;
        }
        arenaManager.buildParkourArena();
        practicingParkour.add(player.getUniqueId());
        player.setGameMode(GameMode.ADVENTURE);
        player.teleport(config.getLocation("parkour_spawn"));
        MessageUtil.send(player, config.getPrefix() + "&aEntered &eParkour Practice&a! Use &e/octa practice leave &ato return.");
    }

    public void sendDuelRequest(Player challenger, Player target, TournamentManager tm) {
        if (challenger.equals(target)) {
            MessageUtil.send(challenger, config.getPrefix() + "&cYou cannot duel yourself.");
            return;
        }
        if (tm.isHost(challenger.getUniqueId()) || tm.isHost(target.getUniqueId())) {
            MessageUtil.send(challenger, config.getPrefix() + "&cHosts cannot participate in practice duels.");
            return;
        }
        if (matchManager.isInMatch(challenger.getUniqueId()) || matchManager.isInMatch(target.getUniqueId())
                || isInPracticeDuel(challenger.getUniqueId()) || isInPracticeDuel(target.getUniqueId())) {
            MessageUtil.send(challenger, config.getPrefix() + "&cOne of you is already in a match or duel!");
            return;
        }
        pendingDuels.put(target.getUniqueId(), challenger.getUniqueId());
        MessageUtil.send(challenger, config.getPrefix() + "&aWarmup duel request sent to &e" + target.getName() + "&a.");
        MessageUtil.send(target, config.getPrefix() + "&e" + challenger.getName()
                + " &achallenged you to a Warmup Duel! Type &e/octa practice accept " + challenger.getName());
    }

    public void acceptDuel(Player target, String challengerName, TournamentManager tm) {
        UUID challengerUuid = pendingDuels.remove(target.getUniqueId());
        if (challengerUuid == null) {
            MessageUtil.send(target, config.getPrefix() + "&cYou have no pending duel requests.");
            return;
        }
        Player challenger = Bukkit.getPlayer(challengerUuid);
        if (challenger == null || !challenger.getName().equalsIgnoreCase(challengerName)) {
            MessageUtil.send(target, config.getPrefix() + "&cThat duel request expired or player is offline.");
            return;
        }
        if (tm.getPhase() == TournamentPhase.PHASE_1 && phase1.isActive()) {
            MessageUtil.send(target, config.getPrefix() + "&cPractice duels are disabled while Phase 1 is active.");
            return;
        }

        int freeArena = matchManager.findFreeArenaIndex();
        if (freeArena < 0) {
            MessageUtil.send(target, config.getPrefix() + "&cAll PvP arenas are currently in use for tournament matches!");
            return;
        }

        arenaManager.buildPvPArena();
        arenaManager.clearPvPArena(freeArena);

        activeDuels.put(challenger.getUniqueId(), target.getUniqueId());
        activeDuels.put(target.getUniqueId(), challenger.getUniqueId());
        duelArenas.put(challenger.getUniqueId(), freeArena);
        duelArenas.put(target.getUniqueId(), freeArena);

        challenger.setGameMode(GameMode.ADVENTURE);
        target.setGameMode(GameMode.ADVENTURE);
        challenger.teleport(config.getPvpSpawn1(freeArena));
        target.teleport(config.getPvpSpawn2(freeArena));
        kitManager.giveNetheritePvPKit(challenger);
        kitManager.giveNetheritePvPKit(target);

        MessageUtil.title(challenger, "&a&lWARMUP DUEL", "&7vs " + target.getName(), 5, 40, 10);
        MessageUtil.title(target, "&a&lWARMUP DUEL", "&7vs " + challenger.getName(), 5, 40, 10);
        SoundUtil.play(challenger, config.getSoundName("fight", "ENTITY_ENDER_DRAGON_GROWL"), 0.8f, 1.2f);
        SoundUtil.play(target, config.getSoundName("fight", "ENTITY_ENDER_DRAGON_GROWL"), 0.8f, 1.2f);
    }

    public void endPracticeDuel(UUID loserUuid, TournamentManager tm) {
        UUID winnerUuid = activeDuels.remove(loserUuid);
        if (winnerUuid == null) return;
        activeDuels.remove(winnerUuid);
        Integer arenaIdx = duelArenas.remove(loserUuid);
        duelArenas.remove(winnerUuid);
        if (arenaIdx != null) {
            arenaManager.clearPvPArena(arenaIdx);
        }

        Player winner = Bukkit.getPlayer(winnerUuid);
        Player loser = Bukkit.getPlayer(loserUuid);

        if (winner != null) {
            kitManager.clearAndResetPlayer(winner);
            returnToSafeArea(winner, tm);
            MessageUtil.send(winner, config.getPrefix() + "&aYou won the warmup duel!");
        }
        if (loser != null) {
            kitManager.clearAndResetPlayer(loser);
            returnToSafeArea(loser, tm);
            MessageUtil.send(loser, config.getPrefix() + "&eWarmup duel ended.");
        }
    }

    public void leavePractice(Player player, TournamentManager tm) {
        if (isInPracticeDuel(player.getUniqueId())) {
            endPracticeDuel(player.getUniqueId(), tm);
            return;
        }
        practicingParkour.remove(player.getUniqueId());
        kitManager.clearAndResetPlayer(player);
        returnToSafeArea(player, tm);
        MessageUtil.send(player, config.getPrefix() + "&aLeft practice mode.");
    }

    private void returnToSafeArea(Player player, TournamentManager tm) {
        TournamentPlayer tp = tm.getPlayer(player.getUniqueId());
        boolean inTournament = tp != null && tp.getState() != PlayerState.ELIMINATED;
        player.teleport(inTournament ? config.getLocation("waiting_area") : config.getLocation("lobby_spawn"));
    }
}
