package com.octadevs.tournament.gamemodes;

import com.octadevs.tournament.OctaTournamentPlugin;
import com.octadevs.tournament.maps.ArenaMap;
import com.octadevs.tournament.utilities.MessageUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;
import java.util.UUID;

public class EndWarMode extends AbstractArenaGameMode {
    private UUID eggHolder;
    private Location eggBlock;

    public EndWarMode(OctaTournamentPlugin plugin) {
        super(plugin);
    }

    @Override
    public String id() { return "END_WAR"; }

    @Override
    protected void onModeStart(ArenaMap arena, List<Player> participants) {
        eggHolder = null;
        eggBlock = plugin.getMapManager().parseLocation(arena.getWorldName(), arena.getStringFeature("egg_location", null));
        if (eggBlock == null) eggBlock = arena.getCenter();
        if (eggBlock != null) {
            eggBlock.getBlock().setType(Material.DRAGON_EGG, false);
        }

        for (Player p : participants) {
            if (p != null && p.isOnline()) {
                plugin.getKitManager().giveNetheritePvPKit(p);
            }
        }

        tasks.add(new BukkitRunnable() {
            @Override
            public void run() {
                if (!running) { cancel(); return; }
                if (eggHolder != null && alive.contains(eggHolder)) {
                    addPoints(eggHolder, 5);
                }
            }
        }.runTaskTimer(plugin, 20L, 20L));

        MessageUtil.broadcast("&5&lEND WAR! &fClick & capture the &dDragon Egg &fto score objective points!");
    }

    @EventHandler
    public void onClickEgg(PlayerInteractEvent event) {
        if (!running || event.getClickedBlock() == null) return;
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK && event.getAction() != Action.LEFT_CLICK_BLOCK) return;
        if (event.getClickedBlock().getType() != Material.DRAGON_EGG) return;
        if (!alive.contains(event.getPlayer().getUniqueId())) return;

        event.setCancelled(true);
        event.getClickedBlock().setType(Material.AIR, false);
        eggHolder = event.getPlayer().getUniqueId();
        event.getPlayer().getInventory().addItem(new ItemStack(Material.DRAGON_EGG));
        addPoints(eggHolder, 25);
        MessageUtil.broadcast("&d🥚 &e" + event.getPlayer().getName() + " &dcaptured the Dragon Egg!");
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        if (!running || !alive.contains(event.getEntity().getUniqueId())) return;
        event.deathMessage(null);
        if (event.getEntity().getUniqueId().equals(eggHolder) && eggBlock != null) {
            eggHolder = null;
            eggBlock.getBlock().setType(Material.DRAGON_EGG, false);
            MessageUtil.broadcast("&d🥚 The Dragon Egg has returned to the center!");
        }
        eliminatePlayer(event.getEntity(), "Fell in End War");
    }
}
