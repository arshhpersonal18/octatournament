package com.octadevs.tournament.gamemodes;

import com.octadevs.tournament.OctaTournamentPlugin;
import com.octadevs.tournament.maps.ArenaMap;
import com.octadevs.tournament.utilities.MessageUtil;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Random;

public class LuckyBlocksMode extends AbstractArenaGameMode {
    private final Random random = new Random();

    public LuckyBlocksMode(OctaTournamentPlugin plugin) {
        super(plugin);
    }

    @Override
    public String id() { return "LUCKY_BLOCKS"; }

    @Override
    protected void onModeStart(ArenaMap arena, List<Player> participants) {
        Location center = arena.getPrimarySpawn();
        World w = center.getWorld();
        if (w != null) {
            for (int i = 0; i < 20; i++) {
                Location lb = center.clone().add(random.nextInt(17) - 8, 0, random.nextInt(17) - 8);
                lb.getBlock().setType(Material.SPONGE, false);
            }
        }
        for (Player p : participants) {
            if (p != null && p.isOnline()) {
                p.setGameMode(GameMode.SURVIVAL);
                p.getInventory().setItem(0, new ItemStack(Material.IRON_PICKAXE));
            }
        }
        MessageUtil.broadcast("&e&lLUCKY BLOCKS! &fBreak Sponge Lucky Blocks for random gear & chaos PvP!");
    }

    @EventHandler
    public void onBreak(BlockBreakEvent event) {
        if (!running || !alive.contains(event.getPlayer().getUniqueId())) return;
        if (event.getBlock().getType() != Material.SPONGE) return;
        event.setDropItems(false);
        Player p = event.getPlayer();
        int roll = random.nextInt(5);
        switch (roll) {
            case 0 -> p.getInventory().addItem(new ItemStack(Material.DIAMOND_SWORD));
            case 1 -> p.getInventory().addItem(new ItemStack(Material.GOLDEN_APPLE, 3));
            case 2 -> p.getInventory().addItem(new ItemStack(Material.IRON_CHESTPLATE));
            case 3 -> p.getWorld().strikeLightningEffect(p.getLocation());
            default -> p.getInventory().addItem(new ItemStack(Material.ENDER_PEARL, 2));
        }
        addPoints(p.getUniqueId(), 5);
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        if (!running || !alive.contains(event.getEntity().getUniqueId())) return;
        event.deathMessage(null);
        eliminatePlayer(event.getEntity(), "Eliminated in Lucky Blocks");
    }
}
