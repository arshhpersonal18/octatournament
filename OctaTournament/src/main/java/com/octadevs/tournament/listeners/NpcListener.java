package com.octadevs.tournament.listeners;

import com.octadevs.tournament.OctaTournamentPlugin;
import com.octadevs.tournament.npc.TournamentNpcManager;
import com.octadevs.tournament.tournament.TournamentManager;
import com.octadevs.tournament.utilities.MessageUtil;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.EquipmentSlot;

public class NpcListener implements Listener {
    private final OctaTournamentPlugin plugin;
    private final TournamentNpcManager npcManager;
    private final TournamentManager tournamentManager;

    public NpcListener(OctaTournamentPlugin plugin, TournamentNpcManager npcManager, TournamentManager tournamentManager) {
        this.plugin = plugin;
        this.npcManager = npcManager;
        this.tournamentManager = tournamentManager;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onNpcInteract(PlayerInteractEntityEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        String npcId = npcManager.getNpcId(event.getRightClicked());
        if (npcId == null) return;

        event.setCancelled(true);
        Player player = event.getPlayer();

        switch (npcId) {
            case TournamentNpcManager.NPC_MAIN -> tournamentManager.handleNpcClick(player);
            case TournamentNpcManager.NPC_PRACTICE -> player.performCommand("octa practice parkour");
            case TournamentNpcManager.NPC_PRIZES -> player.performCommand("octa prizes");
            case TournamentNpcManager.NPC_BRACKET -> player.performCommand("octa bracket");
            case TournamentNpcManager.NPC_RULES -> {
                player.performCommand("octa stats");
                MessageUtil.send(player, "&7Use &e/octa help &7for all commands | Server: &btournament.octadevs.fun");
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onNpcDamage(EntityDamageEvent event) {
        if (npcManager.isTournamentNpc(event.getEntity())) {
            event.setCancelled(true);
        }
    }
}
