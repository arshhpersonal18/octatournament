package com.octadevs.tournament.gamemodes;

import com.octadevs.tournament.OctaTournamentPlugin;
import com.octadevs.tournament.maps.ArenaMap;
import com.octadevs.tournament.utilities.MessageUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.WorldBorder;
import org.bukkit.block.Chest;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Random;

public class SurvivalGamesMode extends AbstractArenaGameMode {
    private final Random random = new Random();
    private World world;

    public SurvivalGamesMode(OctaTournamentPlugin plugin) {
        super(plugin);
    }

    @Override
    public String id() { return "SURVIVAL_GAMES"; }

    @Override
    protected void onModeStart(ArenaMap arena, List<Player> participants) {
        Location center = arena.getPrimarySpawn();
        this.world = center.getWorld();
        int borderSize = arena.getIntFeature("border_size", 90);
        int chests = arena.getIntFeature("chest_spawns", 24);

        if (world != null) {
            if (arena.getBooleanFeature("border_shrink", true)) {
                WorldBorder wb = world.getWorldBorder();
                wb.setCenter(center);
                wb.setSize(borderSize);
                wb.setSize(16.0, 180L);
            }
            populateLootChests(center, chests);
        }

        for (Player p : participants) {
            if (p != null && p.isOnline()) {
                p.setGameMode(org.bukkit.GameMode.SURVIVAL);
                p.getInventory().setItem(0, new ItemStack(Material.WOODEN_SWORD));
                p.getInventory().setItem(1, new ItemStack(Material.COOKED_BEEF, 4));
            }
        }
        MessageUtil.broadcast("&2&lSURVIVAL GAMES! &fLoot chests, survive the shrinking border, and eliminate rivals!");
    }

    protected void populateLootChests(Location center, int count) {
        ItemStack[] pool = {
                new ItemStack(Material.IRON_SWORD), new ItemStack(Material.STONE_SWORD),
                new ItemStack(Material.IRON_CHESTPLATE), new ItemStack(Material.IRON_HELMET),
                new ItemStack(Material.GOLDEN_APPLE, 2), new ItemStack(Material.BOW),
                new ItemStack(Material.ARROW, 12), new ItemStack(Material.COOKED_BEEF, 6)
        };
        for (int i = 0; i < count; i++) {
            int dx = random.nextInt(41) - 20;
            int dz = random.nextInt(41) - 20;
            Location loc = center.clone().add(dx, 0, dz);
            loc.getBlock().setType(Material.CHEST, false);
            if (loc.getBlock().getState() instanceof Chest chest) {
                Inventory inv = chest.getBlockInventory();
                inv.clear();
                for (int s = 0; s < 3; s++) {
                    inv.setItem(random.nextInt(inv.getSize()), pool[random.nextInt(pool.length)].clone());
                }
            }
        }
    }

    @Override
    protected void onModeStop() {
        if (world != null) {
            world.getWorldBorder().reset();
        }
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        if (!running || !alive.contains(event.getEntity().getUniqueId())) return;
        event.deathMessage(null);
        Player killer = event.getEntity().getKiller();
        if (killer != null && alive.contains(killer.getUniqueId())) {
            addPoints(killer.getUniqueId(), 30);
        }
        eliminatePlayer(event.getEntity(), "Eliminated in Survival Games");
    }
}
