package com.octadevs.tournament;

import com.octadevs.tournament.arenas.ArenaManager;
import com.octadevs.tournament.betting.TokenBettingManager;
import com.octadevs.tournament.commands.*;
import com.octadevs.tournament.configuration.ConfigManager;
import com.octadevs.tournament.cosmetics.CosmeticsManager;
import com.octadevs.tournament.gamemodes.*;
import com.octadevs.tournament.holograms.TournamentHologramManager;
import com.octadevs.tournament.integrations.IntegrationManager;
import com.octadevs.tournament.kits.KitManager;
import com.octadevs.tournament.listeners.MatchListener;
import com.octadevs.tournament.listeners.NpcListener;
import com.octadevs.tournament.listeners.ParkourListener;
import com.octadevs.tournament.listeners.SecurityListener;
import com.octadevs.tournament.maps.MapManager;
import com.octadevs.tournament.matches.MatchManager;
import com.octadevs.tournament.npc.TournamentNpcManager;
import com.octadevs.tournament.phases.Phase1ParkourManager;
import com.octadevs.tournament.phases.Phase3ChampionshipManager;
import com.octadevs.tournament.placeholders.OctaExpansion;
import com.octadevs.tournament.prizes.PrizeManager;
import com.octadevs.tournament.rewards.RewardManager;
import com.octadevs.tournament.rounds.RoundManager;
import com.octadevs.tournament.storage.SQLiteStorage;
import com.octadevs.tournament.tournament.BracketGuiManager;
import com.octadevs.tournament.tournament.PracticeManager;
import com.octadevs.tournament.tournament.SpectatorManager;
import com.octadevs.tournament.tournament.TournamentManager;
import com.octadevs.tournament.utilities.PreflightCheck;
import com.octadevs.tournament.utilities.TeamColorUtil;
import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;

public class OctaTournamentPlugin extends JavaPlugin {
    private ConfigManager configManager;
    private ArenaManager arenaManager;
    private SQLiteStorage storage;
    private TournamentManager tournamentManager;
    private KitManager kitManager;
    private MatchManager matchManager;
    private MapManager mapManager;
    private GameModeRegistry gameModeRegistry;
    private RoundManager roundManager;
    private PrizeManager prizeManager;
    private TokenBettingManager bettingManager;
    private CosmeticsManager cosmeticsManager;
    private SpectatorManager spectatorManager;
    private PracticeManager practiceManager;
    private BracketGuiManager bracketGui;
    private IntegrationManager integrationManager;

    @Override
    public void onEnable() {
        this.configManager = new ConfigManager(this);
        this.storage = new SQLiteStorage(this);
        this.storage.init();

        this.arenaManager = new ArenaManager(configManager);
        TournamentNpcManager npcManager = new TournamentNpcManager(this, configManager);
        TournamentHologramManager hologramManager = new TournamentHologramManager(this, configManager);
        this.kitManager = new KitManager(configManager);
        this.matchManager = new MatchManager(this, configManager, arenaManager, kitManager, hologramManager, storage);
        RewardManager rewardManager = new RewardManager(configManager, storage);
        TeamColorUtil teamColorUtil = new TeamColorUtil();

        Phase1ParkourManager phase1 = new Phase1ParkourManager(configManager, arenaManager, kitManager, storage);
        Phase3ChampionshipManager phase3 = new Phase3ChampionshipManager(
                this, configManager, arenaManager, kitManager, matchManager, hologramManager, rewardManager, storage
        );

        this.tournamentManager = new TournamentManager(
                this, configManager, storage, arenaManager, npcManager, hologramManager,
                kitManager, matchManager, rewardManager, phase1, phase3, teamColorUtil
        );

        this.spectatorManager = new SpectatorManager(configManager, matchManager);
        this.practiceManager = new PracticeManager(configManager, arenaManager, kitManager, matchManager, phase1);
        this.bracketGui = new BracketGuiManager();
        PreflightCheck preflightCheck = new PreflightCheck(configManager, npcManager, hologramManager);

        this.tournamentManager.setSpectatorManager(spectatorManager);
        this.tournamentManager.setPracticeManager(practiceManager);
        this.tournamentManager.loadState();

        // v2 Modules: Maps, Gamemode Registry, Rounds, Prizes, Betting, Cosmetics, Integrations
        this.mapManager = new MapManager(this);
        this.mapManager.load();

        this.prizeManager = new PrizeManager(this);
        this.prizeManager.load();

        this.bettingManager = new TokenBettingManager(this);
        this.bettingManager.load();

        this.cosmeticsManager = new CosmeticsManager(this);
        this.cosmeticsManager.load();

        this.gameModeRegistry = new GameModeRegistry();
        registerAllGameModes();

        this.roundManager = new RoundManager(this, gameModeRegistry, mapManager, prizeManager);
        this.roundManager.load();

        this.integrationManager = new IntegrationManager(this);
        this.integrationManager.detect();

        // Commands (single unified /octa command + /tc commentary)
        PluginCommand octaCmd = getCommand("octa");
        if (octaCmd != null) {
            octaCmd.setExecutor(new OctaCommand(
                    this, configManager, tournamentManager, phase1, phase3,
                    matchManager, rewardManager, kitManager, storage,
                    spectatorManager, practiceManager, bracketGui, preflightCheck
            ));
            octaCmd.setTabCompleter(new OctaTabCompleter(this, tournamentManager, matchManager));
        }

        PluginCommand tcCmd = getCommand("tc");
        if (tcCmd != null) {
            tcCmd.setExecutor(new CommentaryCommand(spectatorManager));
        }

        // Listeners
        PluginManager pm = getServer().getPluginManager();
        pm.registerEvents(new NpcListener(this, npcManager, tournamentManager), this);
        pm.registerEvents(new ParkourListener(arenaManager, phase1, tournamentManager), this);
        pm.registerEvents(new MatchListener(configManager, matchManager, phase3, tournamentManager), this);
        pm.registerEvents(new SecurityListener(configManager, matchManager, tournamentManager), this);
        pm.registerEvents(cosmeticsManager, this);

        // Graceful PlaceholderAPI registration
        if (Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            new OctaExpansion(this).register();
            getLogger().info("Registered PlaceholderAPI expansion: %octa_*%");
        } else {
            getLogger().warning("PlaceholderAPI not found; %octa_*% placeholders disabled.");
        }

        getServer().getScheduler().runTaskLater(this, () -> {
            arenaManager.prepareWaitingArea();
            npcManager.spawnOrRefreshNpc();
            hologramManager.createOrUpdateAll(tournamentManager.getRegisteredCount());
            hologramManager.updateLeaderboardHologram(new ArrayList<>(tournamentManager.getAllStats()), prizeManager.getPrizePoolSummary());
        }, 40L);

        getLogger().info("OctaTournament v2.0.0 enabled (" + gameModeRegistry.getIds().size() + " gamemodes, "
                + mapManager.getAllMaps().size() + " maps, " + roundManager.getTotalRounds() + " rounds)!");
    }

    private void registerAllGameModes() {
        gameModeRegistry.register(new ParkourMode(this));
        gameModeRegistry.register(new SpleefMode(this));
        gameModeRegistry.register(new TntRunMode(this));
        gameModeRegistry.register(new SumoMode(this));
        gameModeRegistry.register(new SurvivalGamesMode(this));
        gameModeRegistry.register(new BattleRoyaleMode(this));
        gameModeRegistry.register(new DuelBracketMode(this));
        gameModeRegistry.register(new KingOfHillMode(this));
        gameModeRegistry.register(new BuildBattleMode(this));
        gameModeRegistry.register(new QuizMode(this));
        gameModeRegistry.register(new LuckyBlocksMode(this));
        gameModeRegistry.register(new EndWarMode(this));
        gameModeRegistry.register(new BlockPartyMode(this));
    }

    @Override
    public void onDisable() {
        if (roundManager != null) roundManager.stopCurrentRound();
        if (storage != null) storage.close();
        getLogger().info("OctaTournament disabled.");
    }

    public ConfigManager getConfigManager() { return configManager; }
    public ArenaManager getArenaManager() { return arenaManager; }
    public TournamentManager getTournamentManager() { return tournamentManager; }
    public KitManager getKitManager() { return kitManager; }
    public MatchManager getMatchManager() { return matchManager; }
    public MapManager getMapManager() { return mapManager; }
    public GameModeRegistry getGameModeRegistry() { return gameModeRegistry; }
    public RoundManager getRoundManager() { return roundManager; }
    public PrizeManager getPrizeManager() { return prizeManager; }
    public TokenBettingManager getBettingManager() { return bettingManager; }
    public CosmeticsManager getCosmeticsManager() { return cosmeticsManager; }
    public SpectatorManager getSpectatorManager() { return spectatorManager; }
    public PracticeManager getPracticeManager() { return practiceManager; }
    public BracketGuiManager getBracketGui() { return bracketGui; }
    public IntegrationManager getIntegrationManager() { return integrationManager; }
}
