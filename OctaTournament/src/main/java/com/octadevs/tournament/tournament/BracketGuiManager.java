package com.octadevs.tournament.tournament;

import com.octadevs.tournament.matches.Match;
import com.octadevs.tournament.matches.MatchManager;
import com.octadevs.tournament.utilities.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class BracketGuiManager {
    public static final String GUI_TITLE = "&b&lOCTA TOURNAMENT - BRACKET";

    public void openBracket(Player player, TournamentManager tm, MatchManager matchManager) {
        Inventory inv = Bukkit.createInventory(null, 54, MessageUtil.component(GUI_TITLE));

        // Top info item (slot 4)
        inv.setItem(4, createItem(Material.NETHER_STAR, "&b&lOCTA TOURNAMENT",
                Arrays.asList(
                        "&7Phase: &e" + tm.getPhase().getDisplayName(),
                        "&7Registered: &a" + tm.getRegisteredCount() + " / 50",
                        "&7Active Matches: &c" + matchManager.getActiveMatches().size(),
                        "&7Phase 3 Finalists: &6" + tm.getPlayersByState(PlayerState.PHASE_3).size()
                )));

        // Active Matches (slots 9..17)
        int slot = 9;
        for (Match m : matchManager.getActiveMatches()) {
            if (slot > 17) break;
            inv.setItem(slot++, createItem(Material.NETHERITE_SWORD,
                    "&c&l" + m.getPlayer1Name() + " &fvs &c&l" + m.getPlayer2Name(),
                    Arrays.asList(
                            "&7Type: &e" + (m.isChampionship() ? "Championship Bo3" : "Phase 2 (Arena #" + (m.getArenaIndex() + 1) + ")"),
                            "&7Score: &f" + m.getPlayer1Score() + " - " + m.getPlayer2Score(),
                            "&7State: &a" + m.getState().name(),
                            "&eClick to Spectate!"
                    )));
        }

        // Phase 3 Finalists (slots 18..26)
        slot = 18;
        for (TournamentPlayer tp : tm.getPlayersByState(PlayerState.PHASE_3)) {
            if (slot > 26) break;
            inv.setItem(slot++, createItem(Material.GOLD_INGOT, "&6&l[FINALIST] " + tp.getUsername(),
                    Arrays.asList(
                            "&7State: &6PHASE_3",
                            "&7BYE Used: &f" + (tp.hasReceivedBye() ? "Yes" : "No")
                    )));
        }

        // Phase 2 Qualified / Waiting (slots 27..44)
        slot = 27;
        for (TournamentPlayer tp : tm.getPlayersByState(PlayerState.PHASE_2)) {
            if (slot > 44) break;
            inv.setItem(slot++, createItem(Material.EMERALD, "&a[PHASE 2] " + tp.getUsername(),
                    Arrays.asList("&7Status: &aAwaiting Pairing")));
        }

        // Eliminated summary or players (slots 45..53)
        slot = 45;
        for (TournamentPlayer tp : tm.getPlayersByState(PlayerState.ELIMINATED)) {
            if (slot > 53) break;
            inv.setItem(slot++, createItem(Material.BARRIER, "&c[ELIMINATED] " + tp.getUsername(),
                    Arrays.asList("&7Round: &f" + (tp.getEliminatedRound() == null ? "N/A" : tp.getEliminatedRound()))));
        }

        player.openInventory(inv);
    }

    private ItemStack createItem(Material mat, String name, List<String> lore) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(MessageUtil.component(name));
            List<net.kyori.adventure.text.Component> loreComps = new ArrayList<>();
            for (String line : lore) {
                loreComps.add(MessageUtil.component(line));
            }
            meta.lore(loreComps);
            item.setItemMeta(meta);
        }
        return item;
    }
}
