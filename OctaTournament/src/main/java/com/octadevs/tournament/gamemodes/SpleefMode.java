package com.octadevs.tournament.gamemodes;

import com.octadevs.tournament.OctaTournamentPlugin;
import com.octadevs.tournament.maps.ArenaMap;
import com.octadevs.tournament.utilities.MessageUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

public class SpleefMode extends AbstractArenaGameMode {
    private int minY = 115;

    public SpleefMode(OctaTournamentPlugin plugin) {
        super(plugin);
    }

    @Override
    public String id() { return "SPLEEF"; }

    @Override
    protected void onModeStart(ArenaMap arena, List<Player> participants) {
        Location center = arena.getPrimarySpawn();
        World w = center.getWorld();
        int layers = arena.getIntFeature("layered_floor", 3);
        int cx = center.getBlockX(), cy = center.getBlockY() - 1, cz = center.getBlockZ();
        minY = cy - (layers * 5) - 2;

        if (w != null) {
            for (int l = 0; l < layers; l++) {
                int y = cy - (l * 5);
                for (int x = cx - 10; x <= cx + 10; x++) {
                    for (int z = cz - 10; z <= cz + 10; z++) {
                        w.getBlockAt(x, y, z).setType(Material.SNOW_BLOCK, false);
                    }
                }
            }
        }

        ItemStack shovel = new ItemStack(Material.DIAMOND_SHOVEL);
        ItemMeta meta = shovel.getItemMeta();
        if (meta != null) {
            meta.addEnchant(Enchantment.EFFICIENCY, 5, true);
            meta.setUnbreakable(true);
            shovel.setItemMeta(meta);
        }

        for (Player p : participants) {
            if (p != null && p.isOnline()) {
                p.setGameMode(org.bukkit.GameMode.SURVIVAL);
                p.getInventory().setItem(0, shovel.clone());
                p.getInventory().setItem(1, new ItemStack(Material.SNOWBALL, 16));
            }
        }
        MessageUtil.broadcast("&b&lSPLEEF! &fDig snow beneath opponents — last player standing wins!");
    }

    @EventHandler
    public void onBreak(BlockBreakEvent event) {
        if (!running || !alive.contains(event.getPlayer().getUniqueId())) return;
        if (event.getBlock().getType() == Material.SNOW_BLOCK) {
            event.setDropItems(false);
            addPoints(event.getPlayer().getUniqueId(), 1);
        } else {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        if (!running || !alive.contains(event.getPlayer().getUniqueId())) return;
        if (event.getTo().getY() < minY) {
            eliminatePlayer(event.getPlayer(), "Fell into the pit");
        }
    }
}
