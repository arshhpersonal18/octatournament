package com.octadevs.tournament.listeners;

import com.octadevs.tournament.npc.TournamentNpcManager;
import com.octadevs.tournament.tournament.TournamentManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.EquipmentSlot;

public class NpcListener implements Listener {
    private final TournamentNpcManager npcManager;
    private final TournamentManager tournamentManager;

    public NpcListener(TournamentNpcManager npcManager, TournamentManager tournamentManager) {
        this.npcManager = npcManager;
        this.tournamentManager = tournamentManager;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onNpcInteract(PlayerInteractEntityEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (!npcManager.isTournamentNpc(event.getRightClicked())) return;

        event.setCancelled(true);
        tournamentManager.handleNpcClick(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onNpcDamage(EntityDamageEvent event) {
        if (npcManager.isTournamentNpc(event.getEntity())) {
            event.setCancelled(true);
        }
    }
}

