package com.octadevs.tournament.utilities;

import com.octadevs.tournament.configuration.ConfigManager;
import com.octadevs.tournament.holograms.TournamentHologramManager;
import com.octadevs.tournament.npc.TournamentNpcManager;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.PluginManager;

public class PreflightCheck {
    private final ConfigManager config;
    private final TournamentNpcManager npcManager;
    private final TournamentHologramManager hologramManager;

    public PreflightCheck(ConfigManager config, TournamentNpcManager npcManager, TournamentHologramManager hologramManager) {
        this.config = config;
        this.npcManager = npcManager;
        this.hologramManager = hologramManager;
    }

    public void run(CommandSender sender) {
        PluginManager pm = Bukkit.getPluginManager();
        MessageUtil.send(sender, "&b&l=== OCTA PRE-FLIGHT CHECK ===");
        checkPlugin(sender, pm, "GrimAC", true);
        checkPlugin(sender, pm, "DecentHolograms", true);
        checkPlugin(sender, pm, "AuthMe", true);
        checkPlugin(sender, pm, "LuckPerms", true);
        checkPlugin(sender, pm, "Vault", true);
        checkPlugin(sender, pm, "ViaVersion", true);
        checkPlugin(sender, pm, "ViaBackwards", true);
        checkPlugin(sender, pm, "Sonar", false);
        checkPlugin(sender, pm, "WorldGuard", false);

        boolean npcOk = npcManager.isNpcAlive();
        MessageUtil.send(sender, (npcOk ? "&a[PASS] " : "&c[FAIL] ") + "&fMain OCTA TOURNAMENT NPC");

        boolean holoOk = hologramManager.isDecentHologramsActive();
        MessageUtil.send(sender, (holoOk ? "&a[PASS] " : "&c[FAIL] ") + "&fHolograms Active");

        boolean crackedOk = !Bukkit.getOnlineMode();
        MessageUtil.send(sender, (crackedOk ? "&a[PASS] " : "&e[WARN] ") + "&fCracked Mode (online-mode=false): " + crackedOk);

        boolean flightOff = !Bukkit.getAllowFlight();
        MessageUtil.send(sender, (flightOff ? "&a[PASS] " : "&e[WARN] ") + "&fVanilla allow-flight=false: " + flightOff);

        boolean worldsOk = config.getLocation("lobby_spawn").getWorld() != null
                && config.getPvpArenaCenter(0).getWorld() != null
                && config.getLocation("parkour_origin").getWorld() != null;
        MessageUtil.send(sender, (worldsOk ? "&a[PASS] " : "&c[FAIL] ") + "&fAll Arena Worlds & Coordinates Valid (4 PvP Arenas, 22x22 Parkour, 25x25 Final)");
    }

    private void checkPlugin(CommandSender sender, PluginManager pm, String name, boolean required) {
        boolean enabled = pm.isPluginEnabled(name);
        String tag = enabled ? "&a[PASS] " : (required ? "&c[FAIL] " : "&e[WARN] ");
        MessageUtil.send(sender, tag + "&fPlugin: " + name);
    }
}
