package com.octadevs.tournament.listeners;

import com.octadevs.tournament.arenas.ArenaManager;
import com.octadevs.tournament.phases.Phase1ParkourManager;
import com.octadevs.tournament.tournament.TournamentManager;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;

public class ParkourListener implements Listener {
    private final ArenaManager arenaManager;
    private final Phase1ParkourManager phase1;
    private final TournamentManager tm;

    public ParkourListener(ArenaManager arenaManager, Phase1ParkourManager phase1, TournamentManager tm) {
        this.arenaManager = arenaManager;
        this.phase1 = phase1;
        this.tm = tm;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPressurePlate(PlayerInteractEvent event) {
        if (event.getAction() != Action.PHYSICAL) return;
        if (!phase1.isActive() && !tm.getPracticeManager().isPracticingParkour(event.getPlayer().getUniqueId())) {
            return;
        }

        Block block = event.getClickedBlock();
        if (block == null || block.getType() != Material.LIGHT_WEIGHTED_PRESSURE_PLATE) return;

        Location finishLoc = arenaManager.getParkourFinishPlate();
        if (finishLoc == null) return;

        if (block.getWorld().equals(finishLoc.getWorld())
                && block.getX() == finishLoc.getBlockX()
                && block.getY() == finishLoc.getBlockY()
                && block.getZ() == finishLoc.getBlockZ()) {
            phase1.handleFinish(tm, event.getPlayer());
        }
    }
}
