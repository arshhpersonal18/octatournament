package com.octadevs.tournament.npc;

import com.octadevs.tournament.OctaTournamentPlugin;
import com.octadevs.tournament.configuration.ConfigManager;
import com.octadevs.tournament.utilities.MessageUtil;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Villager;
import org.bukkit.persistence.PersistentDataType;

public class TournamentNpcManager {
    private final OctaTournamentPlugin plugin;
    private final ConfigManager config;
    private final NamespacedKey npcKey;

    public TournamentNpcManager(OctaTournamentPlugin plugin, ConfigManager config) {
        this.plugin = plugin;
        this.config = config;
        this.npcKey = new NamespacedKey(plugin, "octa_tournament_npc");
    }

    public void spawnOrRefreshNpc() {
        Location loc = config.getLocation("npc");
        World world = loc.getWorld();
        if (world == null) return;

        Chunk chunk = loc.getChunk();
        if (!chunk.isLoaded()) {
            chunk.load();
        }

        // Remove any existing tournament NPCs to prevent duplicates
        for (Entity entity : world.getEntities()) {
            if (isTournamentNpc(entity)) {
                entity.remove();
            }
        }

        Villager npc = (Villager) world.spawnEntity(loc, EntityType.VILLAGER);
        npc.setAI(false);
        npc.setInvulnerable(true);
        npc.setSilent(true);
        npc.setCollidable(false);
        npc.setRemoveWhenFarAway(false);
        npc.setPersistent(true);
        npc.setProfession(Villager.Profession.ARMORER);
        npc.setVillagerType(Villager.Type.PLAINS);
        npc.setVillagerLevel(5);
        npc.customName(MessageUtil.component("&b&lOCTA TOURNAMENT"));
        npc.setCustomNameVisible(false);
        npc.setRotation(loc.getYaw(), loc.getPitch());
        npc.getPersistentDataContainer().set(npcKey, PersistentDataType.STRING, "main_tournament_npc");
    }

    public boolean isTournamentNpc(Entity entity) {
        if (entity == null) return false;
        return entity.getPersistentDataContainer().has(npcKey, PersistentDataType.STRING);
    }

    public boolean isNpcAlive() {
        Location loc = config.getLocation("npc");
        World world = loc.getWorld();
        if (world == null) return false;
        for (Entity entity : world.getEntities()) {
            if (isTournamentNpc(entity) && !entity.isDead()) {
                return true;
            }
        }
        return false;
    }

    public void removeNpc() {
        Location loc = config.getLocation("npc");
        World world = loc.getWorld();
        if (world == null) return;
        for (Entity entity : world.getEntities()) {
            if (isTournamentNpc(entity)) {
                entity.remove();
            }
        }
    }
}

