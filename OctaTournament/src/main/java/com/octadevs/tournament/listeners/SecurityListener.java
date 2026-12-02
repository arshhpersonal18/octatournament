package com.octadevs.tournament.listeners;

import com.octadevs.tournament.configuration.ConfigManager;
import com.octadevs.tournament.matches.MatchManager;
import com.octadevs.tournament.tournament.BracketGuiManager;
import com.octadevs.tournament.tournament.TournamentManager;
import com.octadevs.tournament.utilities.MessageUtil;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerJoinEvent;

public class SecurityListener implements Listener {
    private final ConfigManager config;
    private final MatchManager matchManager;
    private final TournamentManager tm;

    public SecurityListener(ConfigManager config, MatchManager matchManager, TournamentManager tm) {
        this.config = config;
        this.matchManager = matchManager;
        this.tm = tm;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onEnvironmentalDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (!matchManager.isInMatch(player.getUniqueId())
                && !tm.getPracticeManager().isInPracticeDuel(player.getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onFoodChange(FoodLevelChangeEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (!matchManager.isInMatch(player.getUniqueId())
                && !tm.getPracticeManager().isInPracticeDuel(player.getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onDropItem(PlayerDropItemEvent event) {
        Player player = event.getPlayer();
        if (tm.isRunning() && !player.hasPermission("octa.admin")) {
            event.setCancelled(true);
        } else if (matchManager.isInMatch(player.getUniqueId()) || tm.getPracticeManager().isInPracticeDuel(player.getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        // Handle Bracket GUI clicks
        if (event.getView().title().equals(MessageUtil.component(BracketGuiManager.GUI_TITLE))) {
            event.setCancelled(true);
            if (event.getCurrentItem() != null && event.getCurrentItem().getType() == Material.NETHERITE_SWORD) {
                String raw = event.getCurrentItem().getItemMeta() != null
                        ? net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer.plainText()
                        .serialize(event.getCurrentItem().getItemMeta().displayName())
                        : "";
                String firstName = raw.split(" vs ")[0].trim();
                player.closeInventory();
                tm.getSpectatorManager().spectate(player, tm, firstName);
            }
            return;
        }

        if (matchManager.isInMatch(player.getUniqueId()) && !player.hasPermission("octa.admin")) {
            if (event.getSlot() >= 36 && event.getSlot() <= 39) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onBlockBreak(BlockBreakEvent event) {
        if (!event.getPlayer().hasPermission("octa.admin")) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onBlockPlace(BlockPlaceEvent event) {
        if (!event.getPlayer().hasPermission("octa.admin")) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onCommandPreprocess(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();
        if (player.hasPermission("octa.admin")) return;
        if (!matchManager.isInMatch(player.getUniqueId())) return;

        String msg = event.getMessage().toLowerCase();
        for (String allowed : config.getAllowedMatchCommands()) {
            if (msg.startsWith(allowed.toLowerCase())) {
                return;
            }
        }
        event.setCancelled(true);
        MessageUtil.send(player, config.getPrefix() + "&cYou cannot use commands during an active match!");
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if (tm.getPlayer(player.getUniqueId()) != null) {
            tm.getPlayer(player.getUniqueId()).setUsername(player.getName());
        }
        tm.applyColor(player);
    }
}
