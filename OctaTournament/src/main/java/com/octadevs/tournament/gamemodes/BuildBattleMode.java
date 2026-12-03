package com.octadevs.tournament.gamemodes;

import com.octadevs.tournament.OctaTournamentPlugin;
import com.octadevs.tournament.maps.ArenaMap;
import com.octadevs.tournament.utilities.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;

public class BuildBattleMode extends AbstractArenaGameMode {
    private static final List<String> THEMES = Arrays.asList(
            "Dragon", "Castle", "Spaceship", "Trophy", "Volcano", "Pirate Ship"
    );
    private final Set<UUID> voted = new HashSet<>();
    private boolean votingOpen = false;
    private String theme = "Trophy";

    public BuildBattleMode(OctaTournamentPlugin plugin) {
        super(plugin);
    }

    @Override
    public String id() { return "BUILD_BATTLE"; }

    @Override
    protected void onModeStart(ArenaMap arena, List<Player> participants) {
        voted.clear();
        votingOpen = false;
        theme = THEMES.get(new Random().nextInt(THEMES.size()));

        for (Player p : participants) {
            if (p != null && p.isOnline()) {
                p.setGameMode(GameMode.CREATIVE);
            }
        }
        MessageUtil.broadcast("&d&lBUILD BATTLE! &fTheme: &e&l" + theme + " &7— Build in the arena!");

        // Open community voting after 60s (or earlier if round ends)
        tasks.add(new BukkitRunnable() {
            @Override
            public void run() {
                if (!running) return;
                votingOpen = true;
                ItemStack voteStar = new ItemStack(Material.NETHER_STAR);
                ItemMeta meta = voteStar.getItemMeta();
                if (meta != null) {
                    meta.displayName(MessageUtil.component("&a&lVote Best Build (+10 pts)"));
                    voteStar.setItemMeta(meta);
                }
                for (UUID uid : activeParticipants) {
                    Player p = Bukkit.getPlayer(uid);
                    if (p != null) {
                        p.setGameMode(GameMode.ADVENTURE);
                        p.getInventory().setItem(4, voteStar.clone());
                    }
                }
                MessageUtil.broadcast("&e&lVOTING OPEN! &fRight-click the Nether Star looking at your favorite build!");
            }
        }.runTaskLater(plugin, 1200L));
    }

    @EventHandler
    public void onVote(PlayerInteractEvent event) {
        if (!running || !votingOpen || event.getItem() == null) return;
        if (event.getItem().getType() != Material.NETHER_STAR) return;
        Player voter = event.getPlayer();
        if (!voted.add(voter.getUniqueId())) return;

        // Award points to nearest player's build
        Player target = null;
        double bestDist = Double.MAX_VALUE;
        for (UUID uid : activeParticipants) {
            if (uid.equals(voter.getUniqueId())) continue;
            Player cand = Bukkit.getPlayer(uid);
            if (cand != null && cand.getWorld().equals(voter.getWorld())) {
                double d = cand.getLocation().distanceSquared(voter.getLocation());
                if (d < bestDist) {
                    bestDist = d;
                    target = cand;
                }
            }
        }
        if (target != null) {
            addPoints(target.getUniqueId(), 25);
            MessageUtil.send(voter, "&aVoted for &e" + target.getName() + "&a's build!");
        }
    }
}
