package com.octadevs.tournament.maps;

import com.octadevs.tournament.OctaTournamentPlugin;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.*;

public class MapManager {
    private final OctaTournamentPlugin plugin;
    private final Map<String, ArenaMap> maps = new LinkedHashMap<>();

    public MapManager(OctaTournamentPlugin plugin) {
        this.plugin = plugin;
    }

    public void load() {
        maps.clear();
        File file = new File(plugin.getDataFolder(), "maps.yml");
        if (!file.exists()) {
            plugin.saveResource("maps.yml", false);
        }
        YamlConfiguration yml = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection sec = yml.getConfigurationSection("maps");
        if (sec == null) {
            plugin.getLogger().warning("No 'maps' section found in maps.yml!");
            return;
        }

        for (String id : sec.getKeys(false)) {
            ConfigurationSection mSec = sec.getConfigurationSection(id);
            if (mSec == null) continue;
            String mode = mSec.getString("mode", "PARKOUR").toUpperCase();
            String worldName = mSec.getString("world", "world");
            int minP = mSec.getInt("min_players", 2);
            int maxP = mSec.getInt("max_players", 50);

            List<Location> spawns = new ArrayList<>();
            for (String s : mSec.getStringList("spawns")) {
                Location loc = parseLocation(worldName, s);
                if (loc != null) spawns.add(loc);
            }

            Location minReg = parseLocation(worldName, mSec.getString("region.min"));
            Location maxReg = parseLocation(worldName, mSec.getString("region.max"));

            Map<String, Object> features = new HashMap<>();
            ConfigurationSection fSec = mSec.getConfigurationSection("features");
            if (fSec != null) {
                for (String fk : fSec.getKeys(false)) {
                    features.put(fk, fSec.get(fk));
                }
            }

            ArenaMap map = new ArenaMap(id, mode, worldName, minP, maxP, spawns, minReg, maxReg, features);
            maps.put(id.toLowerCase(), map);
        }
        plugin.getLogger().info("Loaded " + maps.size() + " maps from maps.yml.");
    }

    public ArenaMap getMap(String id) {
        return id == null ? null : maps.get(id.toLowerCase());
    }

    public Collection<ArenaMap> getAllMaps() {
        return Collections.unmodifiableCollection(maps.values());
    }

    public List<ArenaMap> getMapsForMode(String mode) {
        List<ArenaMap> list = new ArrayList<>();
        for (ArenaMap m : maps.values()) {
            if (m.getMode().equalsIgnoreCase(mode)) list.add(m);
        }
        return list;
    }

    /**
     * Generates a clean, playable arena shell for a map if its primary spawn stands on air.
     */
    public void ensureArenaBuilt(ArenaMap map) {
        if (map == null || !map.isValid()) return;
        Location primary = map.getPrimarySpawn();
        World w = primary.getWorld();
        if (w == null) return;

        int px = primary.getBlockX();
        int py = primary.getBlockY() - 1;
        int pz = primary.getBlockZ();

        // Build clean platform if air underneath primary spawn
        if (w.getBlockAt(px, py, pz).getType() == Material.AIR) {
            int r = 12;
            for (int x = px - r; x <= px + r; x++) {
                for (int z = pz - r; z <= pz + r; z++) {
                    boolean edge = (x == px - r || x == px + r || z == pz - r || z == pz + r);
                    w.getBlockAt(x, py, z).setType(edge ? Material.SMOOTH_QUARTZ : Material.POLISHED_DEEPSLATE, false);
                    for (int y = py + 1; y <= py + 6; y++) {
                        w.getBlockAt(x, y, z).setType(edge ? Material.LIGHT_BLUE_STAINED_GLASS : Material.AIR, false);
                    }
                }
            }
        }
    }

    public Location parseLocation(String worldName, String raw) {
        if (raw == null || raw.isBlank()) return null;
        String[] parts = raw.split(",");
        if (parts.length < 3) return null;
        World w = Bukkit.getWorld(worldName);
        if (w == null && !Bukkit.getWorlds().isEmpty()) {
            w = Bukkit.getWorlds().get(0);
        }
        try {
            double x = Double.parseDouble(parts[0].trim());
            double y = Double.parseDouble(parts[1].trim());
            double z = Double.parseDouble(parts[2].trim());
            float yaw = parts.length >= 4 ? Float.parseFloat(parts[3].trim()) : 0f;
            float pitch = parts.length >= 5 ? Float.parseFloat(parts[4].trim()) : 0f;
            return new Location(w, x, y, z, yaw, pitch);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
