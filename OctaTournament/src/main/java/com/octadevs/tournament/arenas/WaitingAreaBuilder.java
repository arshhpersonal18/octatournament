package com.octadevs.tournament.arenas;

import com.octadevs.tournament.configuration.ConfigManager;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;

public class WaitingAreaBuilder {
    private final ConfigManager config;

    public WaitingAreaBuilder(ConfigManager config) {
        this.config = config;
    }

    public void build() {
        Location center = config.getLocation("waiting_area");
        World world = center.getWorld();
        if (world == null) return;

        int cx = center.getBlockX();
        int cy = center.getBlockY() - 1; // Floor at y=120
        int cz = center.getBlockZ();
        int r = config.getWaitingRadius(); // 10 -> 21x21

        // Clear interior & build floor/walls/roof
        for (int x = cx - r; x <= cx + r; x++) {
            for (int z = cz - r; z <= cz + r; z++) {
                boolean isEdge = (x == cx - r || x == cx + r || z == cz - r || z == cz + r);
                boolean isInnerRing = (Math.abs(x - cx) == r - 2 || Math.abs(z - cz) == r - 2);

                // Floor
                Material floorMat = isEdge ? Material.SMOOTH_QUARTZ
                        : (isInnerRing ? Material.CYAN_CONCRETE : Material.POLISHED_DEEPSLATE);
                if ((Math.abs(x - cx) == 4 && Math.abs(z - cz) == 4) || (x == cx && z == cz)) {
                    floorMat = Material.SEA_LANTERN;
                }
                world.getBlockAt(x, cy, z).setType(floorMat, false);
                world.getBlockAt(x, cy - 1, z).setType(Material.DEEPSLATE_BRICKS, false);

                // Clear air inside (y+1 to y+6)
                for (int y = cy + 1; y <= cy + 6; y++) {
                    if (isEdge) {
                        if (y == cy + 1) {
                            world.getBlockAt(x, y, z).setType(Material.POLISHED_DEEPSLATE, false);
                        } else if (y <= cy + 4) {
                            world.getBlockAt(x, y, z).setType(Material.LIGHT_BLUE_STAINED_GLASS, false);
                        } else if (y == cy + 5) {
                            world.getBlockAt(x, y, z).setType(Material.QUARTZ_BLOCK, false);
                        } else {
                            world.getBlockAt(x, y, z).setType(Material.AIR, false);
                        }
                    } else {
                        world.getBlockAt(x, y, z).setType(Material.AIR, false);
                    }
                }
            }
        }

        // Corner pillars with lanterns
        int[][] corners = {
                {cx - r, cz - r}, {cx + r, cz - r},
                {cx - r, cz + r}, {cx + r, cz + r}
        };
        for (int[] c : corners) {
            for (int y = cy + 1; y <= cy + 5; y++) {
                world.getBlockAt(c[0], y, c[1]).setType(Material.QUARTZ_PILLAR, false);
            }
            world.getBlockAt(c[0], cy + 6, c[1]).setType(Material.SEA_LANTERN, false);
        }
    }
}

