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
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

public class SumoMode extends AbstractArenaGameMode {
    private int eliminateY = 118;

    public SumoMode(OctaTournamentPlugin plugin) {
        super(plugin);
    }

    @Override
    public String id() { return "SUMO"; }

    @Override
    protected void onModeStart(ArenaMap arena, List<Player> participants) {
        Location center = arena.getCenter() != null ? arena.getCenter() : arena.getPrimarySpawn();
        World w = center.getWorld();
        int radius = arena.getIntFeature("platform_radius", 6);
        eliminateY = arena.getIntFeature("eliminate_y", center.getBlockY() - 5);
        int cx = center.getBlockX(), cy = center.getBlockY() - 1, cz = center.getBlockZ();

        if (w != null) {
            for (int x = cx - radius; x <= cx + radius; x++) {
                for (int z = cz - radius; z <= cz + radius; z++) {
                    if ((x - cx) * (x - cx) + (z - cz) * (z - cz) <= radius * radius) {
                        w.getBlockAt(x, cy, z).setType(Material.SMOOTH_QUARTZ, false);
                    }
                }
            }
        }

        ItemStack stick = new ItemStack(Material.STICK);
        ItemMeta meta = stick.getItemMeta();
        if (meta != null) {
            meta.displayName(MessageUtil.component("&6&lSumo Knockback Stick"));
            meta.addEnchant(Enchantment.KNOCKBACK, 2, true);
            stick.setItemMeta(meta);
        }
        for (Player p : participants) {
            if (p != null && p.isOnline()) {
                p.getInventory().setItem(0, stick.clone());
            }
        }
        MessageUtil.broadcast("&6&lSUMO! &fKnock opponents off the platform!");
    }

    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        if (!running || !(event.getEntity() instanceof Player p)) return;
        if (alive.contains(p.getUniqueId())) {
            event.setDamage(0.0); // Zero HP loss, pure knockback
        }
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        if (!running || !alive.contains(event.getPlayer().getUniqueId())) return;
        if (event.getTo().getY() < eliminateY) {
            eliminatePlayer(event.getPlayer(), "Knocked off platform");
        }
    }
}
