package com.octadevs.tournament.arenas;

import com.octadevs.tournament.configuration.ConfigManager;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Projectile;

public class ArenaManager {
    private final ConfigManager config;
    private final WaitingAreaBuilder waitingBuilder;
    private final ParkourArenaBuilder parkourBuilder;
    private final PvPArenaBuilder pvpBuilder;
    private final ChampionshipArenaBuilder championshipBuilder;

    public ArenaManager(ConfigManager config) {
        this.config = config;
        this.waitingBuilder = new WaitingAreaBuilder(config);
        this.parkourBuilder = new ParkourArenaBuilder(config);
        this.pvpBuilder = new PvPArenaBuilder(config);
        this.championshipBuilder = new ChampionshipArenaBuilder(config);
    }

    public void prepareWaitingArea() {
        waitingBuilder.build();
    }

    public void buildParkourArena() {
        parkourBuilder.build();
    }

    public void removeParkourArena() {
        parkourBuilder.remove();
    }

    public Location getParkourFinishPlate() {
        return parkourBuilder.getFinishPlateLocation();
    }

    public void buildPvPArena() {
        pvpBuilder.buildAll();
    }

    public void clearPvPArena(int index) {
        pvpBuilder.clearArenaEntities(index);
    }

    public void removePvPArena() {
        pvpBuilder.removeAll();
    }

    public void buildChampionshipArena() {
        championshipBuilder.build();
    }

    public void clearChampionshipArena() {
        Location center = config.getLocation("championship_arena_center");
        World world = center.getWorld();
        if (world == null) return;
        for (Entity entity : world.getNearbyEntities(center, 18, 12, 18)) {
            if (entity instanceof Item || entity instanceof Arrow || entity instanceof Projectile) {
                entity.remove();
            }
        }
    }

    public void removeChampionshipArena() {
        championshipBuilder.remove();
    }

    public void cleanupTemporaryArenas() {
        removeParkourArena();
        removePvPArena();
        removeChampionshipArena();
    }
}
