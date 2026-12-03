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
    public static final String NPC_MAIN = "main_tournament_npc";
    public static final String NPC_PRACTICE = "practice_npc";
    public static final String NPC_PRIZES = "prizes_npc";
    public static final String NPC_BRACKET = "bracket_npc";
    public static final String NPC_RULES = "rules_npc";

    private final OctaTournamentPlugin plugin;
    private final ConfigManager config;
    private final NamespacedKey npcKey;

    public TournamentNpcManager(OctaTournamentPlugin plugin, ConfigManager config) {
        this.plugin = plugin;
        this.config = config;
        this.npcKey = new NamespacedKey(plugin, "octa_tournament_npc");
    }

    public void spawnOrRefreshNpc() {
        Location mainLoc = config.getLocation("npc");
        World world = mainLoc.getWorld();
        if (world == null) return;

        // Remove any existing tournament NPCs to prevent duplicates
        for (Entity entity : world.getEntities()) {
            if (isTournamentNpc(entity)) {
                entity.remove();
            }
        }

        // 1. Main Tournament Registration NPC
        spawnNpc(mainLoc, NPC_MAIN, "&b&lOCTA TOURNAMENT", Villager.Profession.ARMORER);

        // 2. East Pavilion: Practice NPC
        spawnNpc(new Location(world, 13.5, 122.0, 0.5, 90.0f, 0.0f),
                NPC_PRACTICE, "&a&lPRACTICE ARENA", Villager.Profession.WEAPONSMITH);

        // 3. West Pavilion: Robux & VIP Prizes NPC
        spawnNpc(new Location(world, -12.5, 122.0, 0.5, -90.0f, 0.0f),
                NPC_PRIZES, "&6&lPRIZES & ROBUX", Villager.Profession.CARTOGRAPHER);

        // 4. South Pavilion: Bracket & Spectate NPC
        spawnNpc(new Location(world, 0.5, 122.0, 13.5, 180.0f, 0.0f),
                NPC_BRACKET, "&e&lBRACKET & SPECTATE", Villager.Profession.CLERIC);

        // 5. North Pavilion: Rules & Stats NPC
        spawnNpc(new Location(world, 0.5, 122.0, -12.5, 0.0f, 0.0f),
                NPC_RULES, "&f&lRULES & STATS", Villager.Profession.LIBRARIAN);
    }

    private void spawnNpc(Location loc, String id, String displayName, Villager.Profession prof) {
        World world = loc.getWorld();
        if (world == null) return;
        Chunk chunk = loc.getChunk();
        if (!chunk.isLoaded()) chunk.load();

        Villager npc = (Villager) world.spawnEntity(loc, EntityType.VILLAGER);
        npc.setAI(false);
        npc.setInvulnerable(true);
        npc.setSilent(true);
        npc.setCollidable(false);
        npc.setRemoveWhenFarAway(false);
        npc.setPersistent(true);
        npc.setProfession(prof);
        npc.setVillagerType(Villager.Type.PLAINS);
        npc.setVillagerLevel(5);
        npc.customName(MessageUtil.component(displayName));
        npc.setCustomNameVisible(false);
        npc.setRotation(loc.getYaw(), loc.getPitch());
        npc.getPersistentDataContainer().set(npcKey, PersistentDataType.STRING, id);
    }

    public boolean isTournamentNpc(Entity entity) {
        if (entity == null) return false;
        return entity.getPersistentDataContainer().has(npcKey, PersistentDataType.STRING);
    }

    public String getNpcId(Entity entity) {
        if (entity == null) return null;
        return entity.getPersistentDataContainer().get(npcKey, PersistentDataType.STRING);
    }

    public boolean isNpcAlive() {
        Location loc = config.getLocation("npc");
        World world = loc.getWorld();
        if (world == null) return false;
        for (Entity entity : world.getEntities()) {
            if (NPC_MAIN.equals(getNpcId(entity)) && !entity.isDead()) {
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
