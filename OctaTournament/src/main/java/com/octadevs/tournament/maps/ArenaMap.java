package com.octadevs.tournament.maps;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

import java.util.Collections;
import java.util.List;
import java.util.Map;

public class ArenaMap {
    private final String id;
    private final String mode;
    private final String worldName;
    private final int minPlayers;
    private final int maxPlayers;
    private final List<Location> spawns;
    private final Location minRegion;
    private final Location maxRegion;
    private final Map<String, Object> features;

    public ArenaMap(String id, String mode, String worldName, int minPlayers, int maxPlayers,
                    List<Location> spawns, Location minRegion, Location maxRegion, Map<String, Object> features) {
        this.id = id;
        this.mode = mode;
        this.worldName = worldName;
        this.minPlayers = minPlayers;
        this.maxPlayers = maxPlayers;
        this.spawns = spawns;
        this.minRegion = minRegion;
        this.maxRegion = maxRegion;
        this.features = features != null ? features : Collections.emptyMap();
    }

    public String getId() { return id; }
    public String getMode() { return mode; }
    public String getWorldName() { return worldName; }
    public World getWorld() { return Bukkit.getWorld(worldName); }
    public int getMinPlayers() { return minPlayers; }
    public int getMaxPlayers() { return maxPlayers; }
    public List<Location> getSpawns() { return spawns; }
    public Location getPrimarySpawn() { return spawns.isEmpty() ? null : spawns.get(0); }
    public Location getMinRegion() { return minRegion; }
    public Location getMaxRegion() { return maxRegion; }
    public Map<String, Object> getFeatures() { return features; }

    public int getIntFeature(String key, int def) {
        Object val = features.get(key);
        return val instanceof Number n ? n.intValue() : def;
    }

    public boolean getBooleanFeature(String key, boolean def) {
        Object val = features.get(key);
        return val instanceof Boolean b ? b : def;
    }

    public String getStringFeature(String key, String def) {
        Object val = features.get(key);
        return val != null ? String.valueOf(val) : def;
    }

    public Location getCenter() {
        if (minRegion != null && maxRegion != null) {
            return new Location(
                    getWorld(),
                    (minRegion.getX() + maxRegion.getX()) / 2.0,
                    (minRegion.getY() + maxRegion.getY()) / 2.0,
                    (minRegion.getZ() + maxRegion.getZ()) / 2.0
            );
        }
        return getPrimarySpawn();
    }

    public boolean isValid() {
        return getWorld() != null && !spawns.isEmpty();
    }
}
