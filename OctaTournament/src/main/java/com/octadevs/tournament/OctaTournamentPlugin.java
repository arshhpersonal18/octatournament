package com.octadevs.tournament;

import com.octadevs.tournament.arenas.ArenaManager;
import com.octadevs.tournament.commands.OctaCommand;
import com.octadevs.tournament.commands.OctaTabCompleter;
import com.octadevs.tournament.configuration.ConfigManager;
import com.octadevs.tournament.holograms.TournamentHologramManager;
import com.octadevs.tournament.kits.KitManager;
import com.octadevs.tournament.listeners.MatchListener;
import com.octadevs.tournament.listeners.NpcListener;
import com.octadevs.tournament.listeners.ParkourListener;
import com.octadevs.tournament.listeners.SecurityListener;
import com.octadevs.tournament.matches.MatchManager;
import com.octadevs.tournament.npc.TournamentNpcManager;
import com.octadevs.tournament.phases.Phase1ParkourManager;
import com.octadevs.tournament.phases.Phase3ChampionshipManager;
import com.octadevs.tournament.rewards.RewardManager;
import com.octadevs.tournament.storage.SQLiteStorage;
import com.octadevs.tournament.tournament.BracketGuiManager;
import com.octadevs.tournament.tournament.PracticeManager;
import com.octadevs.tournament.tournament.SpectatorManager;
import com.octadevs.tournament.tournament.TournamentManager;
import com.octadevs.tournament.utilities.PreflightCheck;
import com.octadevs.tournament.utilities.TeamColorUtil;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;

public class OctaTournamentPlugin extends JavaPlugin {
    private SQLiteStorage storage;
    private TournamentManager tournamentManager;

    @Override
    public void onEnable() {
        ConfigManager configManager = new ConfigManager(this);
        this.storage = new SQLiteStorage(this);
        this.storage.init();

        ArenaManager arenaManager = new ArenaManager(configManager);
        TournamentNpcManager npcManager = new TournamentNpcManager(this, configManager);
        TournamentHologramManager hologramManager = new TournamentHologramManager(this, configManager);
        KitManager kitManager = new KitManager(configManager);
        MatchManager matchManager = new MatchManager(this, configManager, arenaManager, kitManager, hologramManager, storage);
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

        SpectatorManager spectatorManager = new SpectatorManager(configManager, matchManager);
        PracticeManager practiceManager = new PracticeManager(configManager, arenaManager, kitManager, matchManager, phase1);
        BracketGuiManager bracketGui = new BracketGuiManager();
        PreflightCheck preflightCheck = new PreflightCheck(configManager, npcManager, hologramManager);

        this.tournamentManager.setSpectatorManager(spectatorManager);
        this.tournamentManager.setPracticeManager(practiceManager);
        this.tournamentManager.loadState();

        PluginCommand octaCmd = getCommand("octa");
        if (octaCmd != null) {
            octaCmd.setExecutor(new OctaCommand(
                    configManager, tournamentManager, phase1, phase3,
                    matchManager, rewardManager, kitManager, storage,
                    spectatorManager, practiceManager, bracketGui, preflightCheck
            ));
            octaCmd.setTabCompleter(new OctaTabCompleter(tournamentManager, matchManager));
        }

        PluginManager pm = getServer().getPluginManager();
        pm.registerEvents(new NpcListener(npcManager, tournamentManager), this);
        pm.registerEvents(new ParkourListener(arenaManager, phase1, tournamentManager), this);
        pm.registerEvents(new MatchListener(configManager, matchManager, phase3, tournamentManager), this);
        pm.registerEvents(new SecurityListener(configManager, matchManager, tournamentManager), this);

        getServer().getScheduler().runTaskLater(this, () -> {
            arenaManager.prepareWaitingArea();
            npcManager.spawnOrRefreshNpc();
            hologramManager.createOrUpdateAll(tournamentManager.getRegisteredCount());
            hologramManager.updateLeaderboardHologram(new ArrayList<>(tournamentManager.getAllStats()));
        }, 40L);

        getLogger().info("OctaTournament v1.1.0 enabled successfully!");
    }

    @Override
    public void onDisable() {
        if (storage != null) {
            storage.close();
        }
        getLogger().info("OctaTournament disabled.");
    }
}
