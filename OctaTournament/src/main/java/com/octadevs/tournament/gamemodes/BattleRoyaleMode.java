package com.octadevs.tournament.gamemodes;

import com.octadevs.tournament.OctaTournamentPlugin;
import com.octadevs.tournament.maps.ArenaMap;
import com.octadevs.tournament.utilities.MessageUtil;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Chest;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;
import java.util.Random;

public class BattleRoyaleMode extends SurvivalGamesMode {
    private final Random random = new Random();

    public BattleRoyaleMode(OctaTournamentPlugin plugin) {
        super(plugin);
    }

    @Override
    public String id() { return "BATTLE_ROYALE"; }

    @Override
    protected void onModeStart(ArenaMap arena, List<Player> participants) {
        super.onModeStart(arena, participants);
        Location center = arena.getPrimarySpawn();

        // Periodic supply drops every 45 seconds
        tasks.add(new BukkitRunnable() {
            @Override
            public void run() {
                if (!running || center.getWorld() == null) {
                    cancel();
                    return;
                }
                Location drop = center.clone().add(random.nextInt(31) - 15, 0, random.nextInt(31) - 15);
                drop.getBlock().setType(Material.CHEST, false);
                if (drop.getBlock().getState() instanceof Chest c) {
                    c.getBlockInventory().addItem(
                            new ItemStack(Material.DIAMOND_SWORD),
                            new ItemStack(Material.GOLDEN_APPLE, 4),
                            new ItemStack(Material.DIAMOND_CHESTPLATE)
                    );
                }
                Firework fw = center.getWorld().spawn(drop.clone().add(0, 1, 0), Firework.class);
                FireworkMeta fm = fw.getFireworkMeta();
                fm.addEffect(FireworkEffect.builder().withColor(Color.YELLOW).with(FireworkEffect.Type.STAR).build());
                fw.setFireworkMeta(fm);
                MessageUtil.broadcast("&6📦 &eSupply Drop landed near &b" + drop.getBlockX() + ", " + drop.getBlockZ() + "&e!");
            }
        }.runTaskTimer(plugin, 200L, 900L));

        MessageUtil.broadcast("&6&lBATTLE ROYALE! &fWatch for Supply Drops & shrinking zone!");
    }
}
