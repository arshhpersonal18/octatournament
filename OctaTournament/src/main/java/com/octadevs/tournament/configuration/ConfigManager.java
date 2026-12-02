package com.octadevs.tournament.configuration;

import com.octadevs.tournament.OctaTournamentPlugin;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.List;

public class ConfigManager {
    private final OctaTournamentPlugin plugin;
    private FileConfiguration config;

    public ConfigManager(OctaTournamentPlugin plugin) {
        this.plugin = plugin;
        plugin.saveDefaultConfig();
        this.config = plugin.getConfig();
    }

    public void reload() {
        plugin.reloadConfig();
        this.config = plugin.getConfig();
    }

    public FileConfiguration getConfig() {
        return config;
    }

    public String getTournamentName() { return config.getString("tournament.name", "OCTA TOURNAMENT"); }
    public int getMaxPlayers() { return config.getInt("tournament.max_players", 50); }
    public int getMaxByesPerPlayer() { return config.getInt("tournament.maximum_byes_per_player", 1); }
    public int getCountdownSeconds() { return config.getInt("tournament.countdown_seconds", 5); }
    public boolean isDisconnectForfeit() { return config.getBoolean("tournament.disconnect_forfeit", true); }
    public String getRewardName() { return config.getString("rewards.reward_name", "VIP RANK"); }
    public String getRewardServer() { return config.getString("rewards.reward_server", "play.octadevs.fun"); }
    public boolean isRequireOpConfirmation() { return config.getBoolean("rewards.require_op_confirmation", true); }

    public Location getLocation(String path) {
        String worldName = config.getString("locations." + path + ".world",
                config.getString("worlds.default_world", "world"));
        World world = Bukkit.getWorld(worldName);
        if (world == null && !Bukkit.getWorlds().isEmpty()) {
            world = Bukkit.getWorlds().get(0);
        }
        double x = config.getDouble("locations." + path + ".x", 0.5);
        double y = config.getDouble("locations." + path + ".y", 121.0);
        double z = config.getDouble("locations." + path + ".z", 0.5);
        float yaw = (float) config.getDouble("locations." + path + ".yaw", 0.0);
        float pitch = (float) config.getDouble("locations." + path + ".pitch", 0.0);
        return new Location(world, x, y, z, yaw, pitch);
    }

    public int getPvpArenaCount() { return config.getInt("arenas.pvp_arena_count", 4); }
    public int getPvpArenaSpacing() { return config.getInt("arenas.pvp_arena_spacing", 34); }

    public Location getPvpArenaCenter(int index) {
        Location base = getLocation("pvp_arena_center");
        return base.clone().add(index * getPvpArenaSpacing(), 0, 0);
    }

    public Location getPvpSpawn1(int index) {
        Location c = getPvpArenaCenter(index);
        Location s = c.clone().add(-6.0, 0.0, 0.0);
        s.setYaw(-90.0f);
        s.setPitch(0.0f);
        return s;
    }

    public Location getPvpSpawn2(int index) {
        Location c = getPvpArenaCenter(index);
        Location s = c.clone().add(6.0, 0.0, 0.0);
        s.setYaw(90.0f);
        s.setPitch(0.0f);
        return s;
    }

    public Location getPvpSpectatorLocation(int index) {
        Location c = getPvpArenaCenter(index);
        Location s = c.clone().add(0.0, 4.0, 11.0);
        s.setYaw(180.0f);
        s.setPitch(20.0f);
        return s;
    }

    public Location getChampionshipSpectatorLocation() {
        Location c = getLocation("championship_arena_center");
        Location s = c.clone().add(0.0, 5.0, 15.0);
        s.setYaw(180.0f);
        s.setPitch(20.0f);
        return s;
    }

    public int getWaitingRadius() { return config.getInt("arenas.waiting_radius", 10); }
    public int getParkourSize() { return config.getInt("arenas.parkour_size", 22); }
    public int getPvpSize() { return config.getInt("arenas.pvp_size", 18); }
    public int getChampionshipSize() { return config.getInt("arenas.championship_size", 25); }

    public boolean isShieldEnabled() { return config.getBoolean("kit.shield_enabled", true); }
    public int getGoldenApples() { return config.getInt("kit.golden_apples", 8); }
    public int getCookedBeef() { return config.getInt("kit.cooked_beef", 16); }
    public int getArmorProtectionLevel() { return config.getInt("kit.armor_protection_level", 3); }
    public int getArmorUnbreakingLevel() { return config.getInt("kit.armor_unbreaking_level", 3); }
    public int getSwordSharpnessLevel() { return config.getInt("kit.sword_sharpness_level", 3); }
    public int getSwordUnbreakingLevel() { return config.getInt("kit.sword_unbreaking_level", 3); }

    public List<String> getAllowedMatchCommands() { return config.getStringList("pvp_rules.allowed_commands_in_match"); }
    public String getPrefix() { return config.getString("messages.prefix", "&b&lOCTA TOURNAMENT &8» &r"); }
    public String getMessage(String key, String def) { return config.getString("messages." + key, def); }
    public String getSoundName(String key, String def) { return config.getString("sounds." + key, def); }
    public List<String> getNpcHologramLines() { return config.getStringList("holograms.npc"); }
    public String getWaitingTitle() { return config.getString("holograms.waiting_title", "&b&lOCTA TOURNAMENT"); }
    public String getWaitingSubtitle() { return config.getString("holograms.waiting_subtitle", "&e&lPLAYERS REGISTERED"); }
}
