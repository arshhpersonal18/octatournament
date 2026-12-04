package com.octadevs.tournament.integrations;

import com.octadevs.tournament.OctaTournamentPlugin;
import org.bukkit.Bukkit;
import org.bukkit.plugin.PluginManager;

import java.util.LinkedHashMap;
import java.util.Map;

public class IntegrationManager {
    private final OctaTournamentPlugin plugin;
    private final Map<String, Boolean> hooks = new LinkedHashMap<>();

    public IntegrationManager(OctaTournamentPlugin plugin) {
        this.plugin = plugin;
    }

    public void detect() {
        PluginManager pm = Bukkit.getPluginManager();
        String[] optional = {"PvPBracket", "RadiantPvP", "EventHorizon", "LuckyBlockBattle", "EndWar"};
        for (String name : optional) {
            boolean present = pm.isPluginEnabled(name);
            hooks.put(name, present);
            if (present) {
                plugin.getLogger().info("[Integrations] Hooked optional plugin: " + name);
            } else {
                plugin.getLogger().info("[Integrations] Optional plugin '" + name + "' not found; using built-in module.");
            }
        }
    }

    public boolean isHooked(String pluginName) {
        return hooks.getOrDefault(pluginName, false);
    }

    public Map<String, Boolean> getHooks() {
        return hooks;
    }
}
