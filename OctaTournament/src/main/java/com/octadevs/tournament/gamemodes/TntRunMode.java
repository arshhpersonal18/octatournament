package com.octadevs.tournament.gamemodes;

import com.octadevs.tournament.OctaTournamentPlugin;
import com.octadevs.tournament.maps.ArenaMap;
import com.octadevs.tournament.utilities.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerMoveEvent;

import java.util.List;

public class TntRunMode extends AbstractArenaGameMode {
    private int minY = 115;

    public TntRunMode(OctaTournamentPlugin plugin) {
        super(plugin);
    }

    @Override
    public String id() { return "TNT_RUN"; }

    @Override
    protected void onModeStart(ArenaMap arena, List<Player> participants) {
        Location center = arena.getPrimarySpawn();
        World w = center.getWorld();
        int cx = center.getBlockX(), cy = center.getBlockY() - 1, cz = center.getBlockZ();
        minY = cy - 12;

        if (w != null) {
            for (int l = 0; l < 2; l++) {
                int y = cy - (l * 6);
                for (int x = cx - 10; x <= cx + 10; x++) {
                    for (int z = cz - 10; z <= cz + 10; z++) {
                        w.getBlockAt(x, y - 1, z).setType(Material.TNT, false);
                        w.getBlockAt(x, y, z).setType(Material.SAND, false);
                    }
                }
            }
        }
        MessageUtil.broadcast("&c&lTNT RUN! &fKeep moving — blocks disappear under your feet!");
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        if (!running || !alive.contains(event.getPlayer().getUniqueId())) return;
        Player p = event.getPlayer();
        if (event.getTo().getY() < minY) {
            eliminatePlayer(p, "Fell out of TNT Run");
            return;
        }
        Block under = event.getTo().clone().add(0, -1, 0).getBlock();
        if (under.getType() == Material.SAND || under.getType() == Material.GRAVEL) {
            Block tnt = under.getRelative(0, -1, 0);
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (running) {
                    under.setType(Material.AIR, false);
                    if (tnt.getType() == Material.TNT) tnt.setType(Material.AIR, false);
                }
            }, 6L);
        }
    }
}
