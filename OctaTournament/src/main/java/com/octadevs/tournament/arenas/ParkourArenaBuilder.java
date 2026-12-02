package com.octadevs.tournament.arenas;

import com.octadevs.tournament.configuration.ConfigManager;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;

public class ParkourArenaBuilder {
    private final ConfigManager config;
    private Location finishPlateLocation;

    public ParkourArenaBuilder(ConfigManager config) {
        this.config = config;
    }

    /**
     * Generates an enclosed 28x28 arena containing a 22x22 playable parkour course
     * (+15x15 bigger than before), safe pit underneath, wide retry stairs, and finish plate.
     */
    public void build() {
        Location origin = config.getLocation("parkour_origin");
        World world = origin.getWorld();
        if (world == null) return;

        int cx = origin.getBlockX();
        int cy = origin.getBlockY() - 1; // Pit floor y=120
        int cz = origin.getBlockZ();

        int r = 14; // 29x29 enclosed shell, 22x22 playable interior (-11..+11)
        for (int x = cx - r; x <= cx + r; x++) {
            for (int z = cz - r; z <= cz + r; z++) {
                boolean isWall = (x == cx - r || x == cx + r || z == cz - r || z == cz + r);

                world.getBlockAt(x, cy - 1, z).setType(Material.DEEPSLATE_BRICKS, false);
                world.getBlockAt(x, cy, z).setType(isWall ? Material.SMOOTH_QUARTZ : Material.LIGHT_BLUE_CONCRETE, false);

                for (int y = cy + 1; y <= cy + 17; y++) {
                    if (isWall) {
                        Material wallMat;
                        if (y <= cy + 2) wallMat = Material.POLISHED_DEEPSLATE;
                        else if (y == cy + 17) wallMat = Material.BARRIER;
                        else if (y % 4 == 0) wallMat = Material.SEA_LANTERN;
                        else wallMat = Material.CYAN_STAINED_GLASS;
                        world.getBlockAt(x, y, z).setType(wallMat, false);
                    } else if (y == cy + 17) {
                        world.getBlockAt(x, y, z).setType(Material.BARRIER, false);
                    } else {
                        world.getBlockAt(x, y, z).setType(Material.AIR, false);
                    }
                }
            }
        }

        // Start Platform (at z = cz - 12 .. cz - 10, y = cy + 4 = 124, walkable at 125)
        for (int x = cx - 3; x <= cx + 3; x++) {
            for (int z = cz - 13; z <= cz - 10; z++) {
                world.getBlockAt(x, cy + 4, z).setType(Material.EMERALD_BLOCK, false);
            }
        }

        // Wide Retry Stairs (West & East sides) from pit floor (y=120) up to Start Platform (y=124)
        for (int i = 1; i <= 4; i++) {
            for (int w = 0; w <= 2; w++) {
                world.getBlockAt(cx - 6 + w, cy + i, cz - 13 + i).setType(Material.QUARTZ_BLOCK, false);
                world.getBlockAt(cx + 6 - w, cy + i, cz - 13 + i).setType(Material.QUARTZ_BLOCK, false);
            }
        }
        world.getBlockAt(cx - 4, cy + 4, cz - 10).setType(Material.SMOOTH_QUARTZ, false);
        world.getBlockAt(cx + 4, cy + 4, cz - 10).setType(Material.SMOOTH_QUARTZ, false);

        // === 22x22 MULTI-STAGE PLAYABLE PARKOUR COURSE ===
        // Stage 1: Southbound warm-up jumps (y+4 -> y+6)
        setPad(world, cx, cy + 4, cz - 8, Material.QUARTZ_BLOCK);
        setPad(world, cx + 2, cy + 5, cz - 6, Material.CYAN_CONCRETE);
        setPad(world, cx + 5, cy + 5, cz - 5, Material.LIGHT_BLUE_CONCRETE);
        setPad(world, cx + 8, cy + 6, cz - 3, Material.SEA_LANTERN);

        // Stage 2: East wall climb with obstacles (y+6 -> y+8)
        setPad(world, cx + 10, cy + 6, cz, Material.QUARTZ_BLOCK);
        setPad(world, cx + 9, cy + 7, cz + 3, Material.CYAN_CONCRETE);
        setPad(world, cx + 10, cy + 7, cz + 6, Material.BLUE_ICE);
        setPad(world, cx + 8, cy + 8, cz + 9, Material.SEA_LANTERN);

        // Stage 3: South-East -> West precision jumps (y+8 -> y+10)
        setPad(world, cx + 5, cy + 8, cz + 10, Material.LIGHT_BLUE_CONCRETE);
        setPad(world, cx + 2, cy + 9, cz + 9, Material.QUARTZ_BLOCK);
        setPad(world, cx - 1, cy + 9, cz + 10, Material.CYAN_CONCRETE);
        // Obstacle pillar jump
        setPad(world, cx - 4, cy + 10, cz + 9, Material.DIAMOND_BLOCK);
        world.getBlockAt(cx - 4, cy + 11, cz + 9).setType(Material.AIR, false);
        setPad(world, cx - 7, cy + 10, cz + 7, Material.LIGHT_BLUE_CONCRETE);

        // Stage 4: West climb & spiral inward (y+10 -> y+12)
        setPad(world, cx - 10, cy + 10, cz + 4, Material.SEA_LANTERN);
        setPad(world, cx - 10, cy + 11, cz + 1, Material.QUARTZ_BLOCK);
        setPad(world, cx - 9, cy + 11, cz - 2, Material.CYAN_CONCRETE);
        setPad(world, cx - 10, cy + 12, cz - 5, Material.DIAMOND_BLOCK);
        setPad(world, cx - 7, cy + 12, cz - 7, Material.LIGHT_BLUE_CONCRETE);

        // Stage 5: Final High-Altitude Sprint to Center Spire (y+12 -> y+14)
        setPad(world, cx - 4, cy + 13, cz - 5, Material.SEA_LANTERN);
        setPad(world, cx - 2, cy + 13, cz - 2, Material.QUARTZ_BLOCK);
        setPad(world, cx, cy + 14, cz + 1, Material.DIAMOND_BLOCK);
        setPad(world, cx, cy + 14, cz + 4, Material.EMERALD_BLOCK);

        // Grand Finish Platform at (cx-2..cx+2, cy+14, cz+6..cz+8)
        for (int x = cx - 2; x <= cx + 2; x++) {
            for (int z = cz + 6; z <= cz + 8; z++) {
                boolean border = (x == cx - 2 || x == cx + 2 || z == cz + 6 || z == cz + 8);
                world.getBlockAt(x, cy + 14, z).setType(border ? Material.DIAMOND_BLOCK : Material.GOLD_BLOCK, false);
            }
        }
        finishPlateLocation = new Location(world, cx, cy + 15, cz + 7);
        finishPlateLocation.getBlock().setType(Material.LIGHT_WEIGHTED_PRESSURE_PLATE, false);
    }

    private void setPad(World world, int x, int y, int z, Material mat) {
        world.getBlockAt(x, y, z).setType(mat, false);
    }

    public void remove() {
        Location origin = config.getLocation("parkour_origin");
        World world = origin.getWorld();
        if (world == null) return;

        int cx = origin.getBlockX();
        int cy = origin.getBlockY() - 1;
        int cz = origin.getBlockZ();
        int r = 14;

        for (int x = cx - r; x <= cx + r; x++) {
            for (int z = cz - r; z <= cz + r; z++) {
                for (int y = cy - 1; y <= cy + 17; y++) {
                    world.getBlockAt(x, y, z).setType(Material.AIR, false);
                }
            }
        }
        finishPlateLocation = null;
    }

    public Location getFinishPlateLocation() {
        return finishPlateLocation;
    }
}
