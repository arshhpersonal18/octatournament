package com.octadevs.tournament.gamemodes;

import com.octadevs.tournament.OctaTournamentPlugin;
import com.octadevs.tournament.maps.ArenaMap;
import com.octadevs.tournament.utilities.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;
import java.util.UUID;

public class KingOfHillMode extends AbstractArenaGameMode {
    private Location hillCenter;
    private int hillRadius = 4;

    public KingOfHillMode(OctaTournamentPlugin plugin) {
        super(plugin);
    }

    @Override
    public String id() { return "KING_OF_HILL"; }

    @Override
    protected void onModeStart(ArenaMap arena, List<Player> participants) {
        hillCenter = plugin.getMapManager().parseLocation(arena.getWorldName(), arena.getStringFeature("hill_center", null));
        if (hillCenter == null) hillCenter = arena.getCenter();
        hillRadius = arena.getIntFeature("hill_radius", 4);

        if (hillCenter != null && hillCenter.getWorld() != null) {
            World w = hillCenter.getWorld();
            int cx = hillCenter.getBlockX(), cy = hillCenter.getBlockY() - 1, cz = hillCenter.getBlockZ();
            for (int x = cx - hillRadius; x <= cx + hillRadius; x++) {
                for (int z = cz - hillRadius; z <= cz + hillRadius; z++) {
                    if ((x - cx) * (x - cx) + (z - cz) * (z - cz) <= hillRadius * hillRadius) {
                        w.getBlockAt(x, cy, z).setType(Material.GOLD_BLOCK, false);
                    }
                }
            }
        }

        for (Player p : participants) {
            if (p != null && p.isOnline()) {
                p.setGameMode(org.bukkit.GameMode.ADVENTURE);
                p.getInventory().setItem(0, new ItemStack(Material.STONE_SWORD));
                p.getInventory().setItem(1, new ItemStack(Material.GOLDEN_APPLE, 3));
            }
        }

        tasks.add(new BukkitRunnable() {
            @Override
            public void run() {
                if (!running || hillCenter == null) {
                    cancel();
                    return;
                }
                for (UUID uid : alive) {
                    Player p = Bukkit.getPlayer(uid);
                    if (p != null && p.isOnline() && p.getWorld().equals(hillCenter.getWorld())
                            && p.getLocation().distanceSquared(hillCenter) <= hillRadius * hillRadius) {
                        addPoints(uid, 2);
                    }
                }
            }
        }.runTaskTimer(plugin, 20L, 20L));

        MessageUtil.broadcast("&6&lKING OF THE HILL! &fHold the Gold Zone to earn points!");
    }
}
