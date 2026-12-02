package com.octadevs.tournament.arenas;

import com.octadevs.tournament.configuration.ConfigManager;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Projectile;

public class PvPArenaBuilder {
    private final ConfigManager config;

    public PvPArenaBuilder(ConfigManager config) {
        this.config = config;
    }

    /**
     * Generates all configured parallel 18x18 PvP arenas (+8x8 bigger than 10x10).
     */
    public void buildAll() {
        int count = config.getPvpArenaCount();
        for (int i = 0; i < count; i++) {
            buildArena(i);
        }
    }

    public void buildArena(int index) {
        Location center = config.getPvpArenaCenter(index);
        World world = center.getWorld();
        if (world == null) return;

        int cx = center.getBlockX();
        int cy = center.getBlockY() - 1; // Floor y=120
        int cz = center.getBlockZ();

        // 18x18 fighting floor: -9..+8, wall at -10/+9, spectator gallery at -12/+11
        int minF = -9, maxF = 8;
        int minW = -10, maxW = 9;
        int minS = -12, maxS = 11;

        for (int x = cx + minS; x <= cx + maxS; x++) {
            for (int z = cz + minS; z <= cz + maxS; z++) {
                int dx = x - cx;
                int dz = z - cz;
                boolean inFight = dx >= minF && dx <= maxF && dz >= minF && dz <= maxF;
                boolean onWall = !inFight && dx >= minW && dx <= maxW && dz >= minW && dz <= maxW;

                if (inFight) {
                    Material mat = ((dx + dz) % 2 == 0) ? Material.SMOOTH_QUARTZ : Material.POLISHED_DEEPSLATE;
                    if (dx == 0 || dz == 0) {
                        mat = Material.CYAN_CONCRETE;
                    }
                    if ((dx == -6 && dz == 0) || (dx == 6 && dz == 0)) {
                        mat = Material.RED_CONCRETE;
                    }
                    world.getBlockAt(x, cy - 1, z).setType(Material.DEEPSLATE_BRICKS, false);
                    world.getBlockAt(x, cy, z).setType(mat, false);
                    for (int y = cy + 1; y <= cy + 8; y++) {
                        world.getBlockAt(x, y, z).setType(y == cy + 8 ? Material.BARRIER : Material.AIR, false);
                    }
                } else if (onWall) {
                    world.getBlockAt(x, cy - 1, z).setType(Material.DEEPSLATE_BRICKS, false);
                    world.getBlockAt(x, cy, z).setType(Material.QUARTZ_BLOCK, false);
                    for (int y = cy + 1; y <= cy + 8; y++) {
                        Material m = (y <= cy + 4) ? Material.RED_STAINED_GLASS : Material.BARRIER;
                        world.getBlockAt(x, y, z).setType(m, false);
                    }
                } else {
                    // Elevated spectator gallery
                    world.getBlockAt(x, cy + 1, z).setType(Material.DEEPSLATE_BRICKS, false);
                    world.getBlockAt(x, cy + 2, z).setType(Material.POLISHED_ANDESITE, false);
                    for (int y = cy + 3; y <= cy + 8; y++) {
                        world.getBlockAt(x, y, z).setType(Material.AIR, false);
                    }
                }
            }
        }

        // Corner sea lanterns
        int[][] corners = {
                {cx + minW, cz + minW}, {cx + maxW, cz + minW},
                {cx + minW, cz + maxW}, {cx + maxW, cz + maxW}
        };
        for (int[] c : corners) {
            world.getBlockAt(c[0], cy + 5, c[1]).setType(Material.SEA_LANTERN, false);
        }
    }

    public void clearArenaEntities(int index) {
        Location center = config.getPvpArenaCenter(index);
        World world = center.getWorld();
        if (world == null) return;
        for (Entity entity : world.getNearbyEntities(center, 15, 10, 15)) {
            if (entity instanceof Item || entity instanceof Arrow || entity instanceof Projectile) {
                entity.remove();
            }
        }
    }

    public void removeAll() {
        int count = config.getPvpArenaCount();
        for (int i = 0; i < count; i++) {
            removeArena(i);
        }
    }

    public void removeArena(int index) {
        Location center = config.getPvpArenaCenter(index);
        World world = center.getWorld();
        if (world == null) return;
        int cx = center.getBlockX();
        int cy = center.getBlockY() - 1;
        int cz = center.getBlockZ();
        for (int x = cx - 12; x <= cx + 11; x++) {
            for (int z = cz - 12; z <= cz + 11; z++) {
                for (int y = cy - 1; y <= cy + 8; y++) {
                    world.getBlockAt(x, y, z).setType(Material.AIR, false);
                }
            }
        }
    }
}
