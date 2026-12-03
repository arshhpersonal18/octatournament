package com.octadevs.tournament.gamemodes;

import com.octadevs.tournament.OctaTournamentPlugin;
import com.octadevs.tournament.events.PlayerWinEvent;
import com.octadevs.tournament.maps.ArenaMap;
import com.octadevs.tournament.utilities.MessageUtil;
import com.octadevs.tournament.utilities.SoundUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class ParkourMode extends AbstractArenaGameMode {
    private final Set<UUID> finishedPlayers = new HashSet<>();
    private Location finishPlate;

    public ParkourMode(OctaTournamentPlugin plugin) {
        super(plugin);
    }

    @Override
    public String id() { return "PARKOUR"; }

    @Override
    protected void onModeStart(ArenaMap arena, List<Player> participants) {
        finishedPlayers.clear();
        Location spawn = arena.getPrimarySpawn();
        World w = spawn.getWorld();
        finishPlate = plugin.getMapManager().parseLocation(arena.getWorldName(), arena.getStringFeature("finish_plate", null));
        if (w != null && finishPlate == null) {
            finishPlate = spawn.clone().add(0, 8, 12);
        }
        if (w != null && finishPlate != null) {
            // Ensure a simple parkour bridge & finish plate exists on the map
            int sx = spawn.getBlockX(), sy = spawn.getBlockY() - 1, sz = spawn.getBlockZ();
            for (int i = 1; i <= 4; i++) {
                w.getBlockAt(sx, sy + i, sz + (i * 3)).setType(Material.QUARTZ_BLOCK, false);
            }
            finishPlate.clone().add(0, -1, 0).getBlock().setType(Material.GOLD_BLOCK, false);
            finishPlate.getBlock().setType(Material.LIGHT_WEIGHTED_PRESSURE_PLATE, false);
        }
        MessageUtil.broadcast("&b&lPARKOUR! &fReach the &6Gold Pressure Plate &ffirst for maximum points!");
    }

    @EventHandler
    public void onFinish(PlayerInteractEvent event) {
        if (!running || event.getAction() != Action.PHYSICAL || event.getClickedBlock() == null) return;
        if (!activeParticipants.contains(event.getPlayer().getUniqueId())) return;
        if (event.getClickedBlock().getType() != Material.LIGHT_WEIGHTED_PRESSURE_PLATE) return;
        if (finishPlate != null && event.getClickedBlock().getLocation().distanceSquared(finishPlate) > 9) return;

        Player p = event.getPlayer();
        if (!finishedPlayers.add(p.getUniqueId())) return;

        int place = finishedPlayers.size();
        int pts = Math.max(25, 200 - (place - 1) * 20);
        scores.put(p.getUniqueId(), pts);
        MessageUtil.broadcast("&a#" + place + " &e" + p.getName() + " &afinished Parkour! (&e+" + pts + " pts&a)");
        SoundUtil.play(p, "UI_TOAST_CHALLENGE_COMPLETE", 1.0f, 1.2f);
        if (place == 1) {
            Bukkit.getPluginManager().callEvent(new PlayerWinEvent(p, id(), pts));
        }
        if (finishedPlayers.size() >= activeParticipants.size()) {
            this.finished = true;
        }
    }
}
