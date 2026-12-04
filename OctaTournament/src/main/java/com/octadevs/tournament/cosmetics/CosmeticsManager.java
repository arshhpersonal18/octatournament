package com.octadevs.tournament.cosmetics;

import com.octadevs.tournament.OctaTournamentPlugin;
import com.octadevs.tournament.events.PlayerWinEvent;
import com.octadevs.tournament.utilities.MessageUtil;
import org.bukkit.Particle;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.io.File;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class CosmeticsManager implements Listener {
    private final OctaTournamentPlugin plugin;
    private boolean enabled = true;
    private final Set<UUID> particlesDisabled = ConcurrentHashMap.newKeySet();
    private final Map<UUID, Integer> roundWins = new ConcurrentHashMap<>();

    public CosmeticsManager(OctaTournamentPlugin plugin) {
        this.plugin = plugin;
    }

    public void load() {
        File cosFile = new File(plugin.getDataFolder(), "cosmetics.yml");
        if (!cosFile.exists()) plugin.saveResource("cosmetics.yml", false);
        YamlConfiguration yml = YamlConfiguration.loadConfiguration(cosFile);
        this.enabled = yml.getBoolean("enabled", true);

        File objFile = new File(plugin.getDataFolder(), "objectives.yml");
        if (!objFile.exists()) plugin.saveResource("objectives.yml", false);
    }

    public boolean toggleParticles(Player p) {
        if (particlesDisabled.remove(p.getUniqueId())) return true;
        particlesDisabled.add(p.getUniqueId());
        return false;
    }

    @EventHandler
    public void onPlayerWin(PlayerWinEvent event) {
        if (!enabled) return;
        Player p = event.getPlayer();
        if (p == null || !p.isOnline()) return;

        if (!particlesDisabled.contains(p.getUniqueId())) {
            p.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, p.getLocation().add(0, 1, 0), 30, 0.5, 0.8, 0.5, 0.1);
        }

        int wins = roundWins.merge(p.getUniqueId(), 1, Integer::sum);
        if (wins == 3 && plugin.getBettingManager() != null) {
            plugin.getBettingManager().addTokens(p.getUniqueId(), 150);
            MessageUtil.send(p, "&6★ Objective Complete: &eDuelist &7(+150 Tokens)!");
        }
    }
}
