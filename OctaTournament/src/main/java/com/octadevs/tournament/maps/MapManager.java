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

            maps.put(id.toLowerCase(), new ArenaMap(id, mode, worldName, minP, maxP, spawns, minReg, maxReg, features));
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
     * Ensures every map has a solid, enclosed, safe playable platform & spawn pads.
     */
    public void ensureArenaBuilt(ArenaMap map) {
        if (map == null || !map.isValid()) return;
        Location center = map.getCenter() != null ? map.getCenter() : map.getPrimarySpawn();
        World w = center.getWorld();
        if (w == null) return;

        int cx = center.getBlockX();
        int cy = map.getPrimarySpawn().getBlockY() - 1;
        int cz = center.getBlockZ();

        int r = switch (map.getMode()) {
            case "SURVIVAL_GAMES", "BATTLE_ROYALE" -> 26;
            case "END_WAR", "KING_OF_HILL" -> 16;
            case "SUMO" -> 8;
            default -> 14;
        };

        Material floorMat = switch (map.getMode()) {
            case "END_WAR" -> Material.END_STONE_BRICKS;
            case "SURVIVAL_GAMES", "BATTLE_ROYALE" -> Material.GRASS_BLOCK;
            case "KING_OF_HILL" -> Material.STONE_BRICKS;
            default -> Material.POLISHED_DEEPSLATE;
        };
        Material borderMat = "END_WAR".equals(map.getMode()) ? Material.OBSIDIAN : Material.SMOOTH_QUARTZ;

        // Build base platform if primary spawn is over air
        Location primary = map.getPrimarySpawn();
        if (w.getBlockAt(primary.getBlockX(), primary.getBlockY() - 1, primary.getBlockZ()).getType() == Material.AIR) {
            for (int x = cx - r; x <= cx + r; x++) {
                for (int z = cz - r; z <= cz + r; z++) {
                    boolean edge = (x == cx - r || x == cx + r || z == cz - r || z == cz + r);
                    w.getBlockAt(x, cy, z).setType(edge ? borderMat : floorMat, false);
                    if (!"SUMO".equals(map.getMode())) {
                        for (int y = cy + 1; y <= cy + 6; y++) {
                            w.getBlockAt(x, y, z).setType(edge ? Material.CYAN_STAINED_GLASS : Material.AIR, false);
                        }
                    }
                }
            }
            // Guarantee solid pads under every declared spawn
            for (Location sp : map.getSpawns()) {
                int sx = sp.getBlockX(), sy = sp.getBlockY() - 1, sz = sp.getBlockZ();
                for (int x = sx - 1; x <= sx + 1; x++) {
                    for (int z = sz - 1; z <= sz + 1; z++) {
                        w.getBlockAt(x, sy, z).setType(Material.SMOOTH_QUARTZ, false);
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
