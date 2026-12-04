package com.octadevs.tournament.gamemodes;

import com.octadevs.tournament.OctaTournamentPlugin;
import com.octadevs.tournament.maps.ArenaMap;
import com.octadevs.tournament.utilities.MessageUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;

public class BlockPartyMode extends AbstractArenaGameMode {
    private static final Material[] COLORS = {
            Material.RED_CONCRETE, Material.BLUE_CONCRETE, Material.LIME_CONCRETE,
            Material.YELLOW_CONCRETE, Material.MAGENTA_CONCRETE, Material.CYAN_CONCRETE
    };
    private final Random random = new Random();
    private int eliminateY = 117;

    public BlockPartyMode(OctaTournamentPlugin plugin) {
        super(plugin);
    }

    @Override
    public String id() { return "BLOCK_PARTY"; }

    @Override
    protected void onModeStart(ArenaMap arena, List<Player> participants) {
        Location center = arena.getPrimarySpawn();
        World w = center.getWorld();
        int r = arena.getIntFeature("grid_radius", 10);
        eliminateY = arena.getIntFeature("eliminate_y", center.getBlockY() - 5);
        int cx = center.getBlockX(), cy = center.getBlockY() - 1, cz = center.getBlockZ();

        buildColorGrid(w, cx, cy, cz, r);

        tasks.add(new BukkitRunnable() {
            @Override
            public void run() {
                if (!running || w == null) { cancel(); return; }
                Material target = COLORS[random.nextInt(COLORS.length)];
                for (UUID uid : alive) {
                    Player p = org.bukkit.Bukkit.getPlayer(uid);
                    if (p != null) p.getInventory().setItem(4, new ItemStack(target));
                }
                MessageUtil.broadcast("&d&lBLOCK PARTY! &fStand on: &e&l" + target.name().replace("_CONCRETE", ""));

                new BukkitRunnable() {
                    @Override
                    public void run() {
                        if (!running) return;
                        for (int x = cx - r; x <= cx + r; x++) {
                            for (int z = cz - r; z <= cz + r; z++) {
                                if (w.getBlockAt(x, cy, z).getType() != target) {
                                    w.getBlockAt(x, cy, z).setType(Material.AIR, false);
                                }
                            }
                        }
                        new BukkitRunnable() {
                            @Override
                            public void run() {
                                if (running) buildColorGrid(w, cx, cy, cz, r);
                            }
                        }.runTaskLater(plugin, 50L);
                    }
                }.runTaskLater(plugin, 80L); // 4s to reach color
            }
        }.runTaskTimer(plugin, 60L, 180L));
    }

    private void buildColorGrid(World w, int cx, int cy, int cz, int r) {
        if (w == null) return;
        for (int x = cx - r; x <= cx + r; x++) {
            for (int z = cz - r; z <= cz + r; z++) {
                w.getBlockAt(x, cy, z).setType(COLORS[random.nextInt(COLORS.length)], false);
            }
        }
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        if (!running || !alive.contains(event.getPlayer().getUniqueId())) return;
        if (event.getTo().getY() < eliminateY) {
            eliminatePlayer(event.getPlayer(), "Missed the color block");
        }
    }
}
