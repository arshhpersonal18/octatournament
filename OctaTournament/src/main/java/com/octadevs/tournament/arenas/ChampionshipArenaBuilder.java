package com.octadevs.tournament.arenas;

import com.octadevs.tournament.configuration.ConfigManager;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;

public class ChampionshipArenaBuilder {
    private final ConfigManager config;

    public ChampionshipArenaBuilder(ConfigManager config) {
        this.config = config;
    }

    /**
     * Generates a grand symmetrical 25x25 Championship Arena
     * with spectator viewing gallery, professional lighting, and celebration platform.
     */
    public void build() {
        Location center = config.getLocation("championship_arena_center");
        World world = center.getWorld();
        if (world == null) return;

        int cx = center.getBlockX();
        int cy = center.getBlockY() - 1; // Floor y=120
        int cz = center.getBlockZ();

        int r = 12; // 25x25 fighting floor (-12..+12)
        int wall = 13;
        int spec = 16; // Spectator balcony

        for (int x = cx - spec; x <= cx + spec; x++) {
            for (int z = cz - spec; z <= cz + spec; z++) {
                int dx = Math.abs(x - cx);
                int dz = Math.abs(z - cz);
                boolean inFight = dx <= r && dz <= r;
                boolean onWall = !inFight && dx <= wall && dz <= wall;

                if (inFight) {
                    world.getBlockAt(x, cy - 1, z).setType(Material.DEEPSLATE_BRICKS, false);
                    Material floorMat = Material.POLISHED_DEEPSLATE;
                    if (dx == 0 && dz == 0) {
                        floorMat = Material.GOLD_BLOCK;
                    } else if (dx <= 2 && dz <= 2) {
                        floorMat = Material.DIAMOND_BLOCK;
                    } else if (dx == 0 || dz == 0) {
                        floorMat = Material.CYAN_CONCRETE;
                    } else if (dx == r || dz == r) {
                        floorMat = Material.SMOOTH_QUARTZ;
                    } else if (dx % 4 == 0 && dz % 4 == 0) {
                        floorMat = Material.SEA_LANTERN;
                    }
                    world.getBlockAt(x, cy, z).setType(floorMat, false);

                    for (int y = cy + 1; y <= cy + 10; y++) {
                        world.getBlockAt(x, y, z).setType(y == cy + 10 ? Material.BARRIER : Material.AIR, false);
                    }
                } else if (onWall) {
                    world.getBlockAt(x, cy - 1, z).setType(Material.DEEPSLATE_BRICKS, false);
                    world.getBlockAt(x, cy, z).setType(Material.QUARTZ_BLOCK, false);
                    for (int y = cy + 1; y <= cy + 10; y++) {
                        Material m;
                        if (y == cy + 1) m = Material.QUARTZ_BLOCK;
                        else if (y <= cy + 5) m = Material.CYAN_STAINED_GLASS;
                        else if (y == cy + 6) m = Material.GOLD_BLOCK;
                        else m = Material.BARRIER;
                        world.getBlockAt(x, y, z).setType(m, false);
                    }
                } else {
                    // Raised spectator viewing area
                    world.getBlockAt(x, cy + 1, z).setType(Material.DEEPSLATE_BRICKS, false);
                    world.getBlockAt(x, cy + 2, z).setType(Material.SMOOTH_QUARTZ, false);
                    for (int y = cy + 3; y <= cy + 10; y++) {
                        world.getBlockAt(x, y, z).setType(Material.AIR, false);
                    }
                }
            }
        }

        // Grand corner pillars with sea lanterns & gold caps
        int[][] corners = {
                {cx - wall, cz - wall}, {cx + wall, cz - wall},
                {cx - wall, cz + wall}, {cx + wall, cz + wall}
        };
        for (int[] c : corners) {
            for (int y = cy + 1; y <= cy + 8; y++) {
                world.getBlockAt(c[0], y, c[1]).setType(Material.QUARTZ_PILLAR, false);
            }
            world.getBlockAt(c[0], cy + 9, c[1]).setType(Material.SEA_LANTERN, false);
            world.getBlockAt(c[0], cy + 10, c[1]).setType(Material.GOLD_BLOCK, false);
        }

        // Celebration Platform above center (y = cy + 7 = 127, walkable at 128)
        Location celeb = config.getLocation("celebration_platform");
        int px = celeb.getBlockX();
        int py = celeb.getBlockY() - 1;
        int pz = celeb.getBlockZ();
        for (int x = px - 3; x <= px + 3; x++) {
            for (int z = pz - 3; z <= pz + 3; z++) {
                boolean border = (x == px - 3 || x == px + 3 || z == pz - 3 || z == pz + 3);
                world.getBlockAt(x, py, z).setType(border ? Material.GOLD_BLOCK : Material.QUARTZ_BLOCK, false);
                world.getBlockAt(x, py + 1, z).setType(border ? Material.LIGHT_BLUE_STAINED_GLASS_PANE : Material.AIR, false);
            }
        }
        world.getBlockAt(px, py, pz).setType(Material.DIAMOND_BLOCK, false);
    }

    public void remove() {
        Location center = config.getLocation("championship_arena_center");
        World world = center.getWorld();
        if (world == null) return;
        int cx = center.getBlockX();
        int cy = center.getBlockY() - 1;
        int cz = center.getBlockZ();
        for (int x = cx - 16; x <= cx + 16; x++) {
            for (int z = cz - 16; z <= cz + 16; z++) {
                for (int y = cy - 1; y <= cy + 12; y++) {
                    world.getBlockAt(x, y, z).setType(Material.AIR, false);
                }
            }
        }
    }
}

