package com.octadevs.tournament.prizes;

import com.octadevs.tournament.OctaTournamentPlugin;
import com.octadevs.tournament.events.TournamentFinishedEvent;
import com.octadevs.tournament.utilities.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class PrizeManager {
    private final OctaTournamentPlugin plugin;
    private boolean enabled = true;
    private String currency = "Robux";
    private final Map<Integer, Integer> placementRobux = new LinkedHashMap<>();
    private final Map<Integer, String> placementLabels = new LinkedHashMap<>();
    private final Map<Integer, Integer> extraTokens = new LinkedHashMap<>();
    private final Map<Integer, String> extraCosmetics = new LinkedHashMap<>();
    private final Map<Integer, String> extraTags = new LinkedHashMap<>();
    private boolean broadcastOnFinish = true;
    private String broadcastTemplate = "&6🏆 &e%player% placed &6#%placement% &eand won &b%robux% Robux&e!";
    private String payoutMode = "MANUAL";
    private String webhookUrl = "";
    private boolean requireRobloxUsername = true;

    private final Map<UUID, String> robloxUsernames = new ConcurrentHashMap<>();
    private final List<TournamentResult> latestResults = new ArrayList<>();
    private File latestCsvFile;

    public PrizeManager(OctaTournamentPlugin plugin) {
        this.plugin = plugin;
    }

    public void load() {
        placementRobux.clear();
        placementLabels.clear();
        extraTokens.clear();
        extraCosmetics.clear();
        extraTags.clear();

        File file = new File(plugin.getDataFolder(), "prizes.yml");
        if (!file.exists()) {
            plugin.saveResource("prizes.yml", false);
        }
        YamlConfiguration yml = YamlConfiguration.loadConfiguration(file);
        this.enabled = yml.getBoolean("prizes.enabled", true);
        this.currency = yml.getString("prizes.currency", "Robux");
        this.broadcastOnFinish = yml.getBoolean("prizes.broadcast.on_finish", true);
        this.broadcastTemplate = yml.getString("prizes.broadcast.message", broadcastTemplate);
        this.payoutMode = yml.getString("prizes.payout.mode", "MANUAL");
        this.webhookUrl = yml.getString("prizes.payout.webhook_url", "");
        this.requireRobloxUsername = yml.getBoolean("prizes.payout.require_roblox_username", true);

        ConfigurationSection pSec = yml.getConfigurationSection("prizes.placements");
        if (pSec != null) {
            for (String k : pSec.getKeys(false)) {
                try {
                    int pos = Integer.parseInt(k);
                    placementRobux.put(pos, pSec.getInt(k + ".robux", 0));
                    placementLabels.put(pos, pSec.getString(k + ".label", "#" + pos));
                } catch (NumberFormatException ignored) {}
            }
        }
        ConfigurationSection eSec = yml.getConfigurationSection("prizes.extras");
        if (eSec != null) {
            for (String k : eSec.getKeys(false)) {
                try {
                    int pos = Integer.parseInt(k);
                    extraTokens.put(pos, eSec.getInt(k + ".tokens", 0));
                    extraCosmetics.put(pos, eSec.getString(k + ".cosmetic"));
                    extraTags.put(pos, eSec.getString(k + ".tag"));
                } catch (NumberFormatException ignored) {}
            }
        }
    }

    public void setRobloxUsername(UUID uuid, String robloxName) {
        if (robloxName != null && !robloxName.isBlank()) {
            robloxUsernames.put(uuid, robloxName.trim());
        }
    }

    public String getRobloxUsername(UUID uuid) {
        return robloxUsernames.getOrDefault(uuid, "");
    }

    public boolean isRequireRobloxUsername() { return requireRobloxUsername; }
    public boolean isEnabled() { return enabled; }
    public String getCurrency() { return currency; }
    public Map<Integer, Integer> getPlacementRobux() { return Collections.unmodifiableMap(placementRobux); }
    public Map<Integer, String> getPlacementLabels() { return Collections.unmodifiableMap(placementLabels); }
    public List<TournamentResult> getLatestResults() { return Collections.unmodifiableList(latestResults); }

    public String getPrizePoolSummary() {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<Integer, Integer> e : placementRobux.entrySet()) {
            if (!sb.isEmpty()) sb.append("/");
            sb.append(e.getValue());
        }
        return sb + " " + currency;
    }

    /**
     * Computes top-3 placements from final scores, writes payouts/pending_<date>.csv,
     * fires TournamentFinishedEvent, and optionally posts to Discord webhook.
     */
    public List<TournamentResult> processTournamentFinish(Map<UUID, Integer> finalScores) {
        latestResults.clear();
        if (!enabled) return latestResults;

        List<Map.Entry<UUID, Integer>> sorted = new ArrayList<>(finalScores.entrySet());
        sorted.sort((a, b) -> Integer.compare(b.getValue(), a.getValue()));

        long now = System.currentTimeMillis();
        int maxPlace = placementRobux.keySet().stream().mapToInt(Integer::intValue).max().orElse(3);

        for (int i = 0; i < Math.min(maxPlace, sorted.size()); i++) {
            int place = i + 1;
            UUID uid = sorted.get(i).getKey();
            int score = sorted.get(i).getValue();
            int robux = placementRobux.getOrDefault(place, 0);
            OfflinePlayer op = Bukkit.getOfflinePlayer(uid);
            String mcName = op.getName() != null ? op.getName() : uid.toString().substring(0, 8);
            String rblx = getRobloxUsername(uid);

            if (requireRobloxUsername && rblx.isEmpty()) {
                plugin.getLogger().warning("Winner " + mcName + " (#" + place + ") has no Roblox username set! Payout blocked until set.");
            }

            // Grant extras (tokens)
            int bonusTokens = extraTokens.getOrDefault(place, 0);
            if (bonusTokens > 0 && plugin.getBettingManager() != null) {
                plugin.getBettingManager().addTokens(uid, bonusTokens);
            }

            TournamentResult res = new TournamentResult(uid, mcName, rblx.isEmpty() ? "UNSET" : rblx, place, robux, score, "PENDING", now);
            latestResults.add(res);

            if (broadcastOnFinish) {
                String msg = broadcastTemplate
                        .replace("%player%", mcName)
                        .replace("%placement%", String.valueOf(place))
                        .replace("%robux%", String.valueOf(robux));
                MessageUtil.broadcast(msg);
            }
        }

        exportCsv();
        appendPayoutLog("EXPORTED " + latestResults.size() + " placement(s) to " + (latestCsvFile != null ? latestCsvFile.getName() : "N/A"));

        if ("WEBHOOK".equalsIgnoreCase(payoutMode) && webhookUrl != null && !webhookUrl.isBlank()) {
            postDiscordWebhook();
        } else {
            plugin.getLogger().info("Robux payout queue ready (MANUAL mode): " + latestResults.size() + " winner(s).");
        }

        Bukkit.getPluginManager().callEvent(new TournamentFinishedEvent(latestResults));
        return latestResults;
    }

    private void exportCsv() {
        File dir = new File(plugin.getDataFolder(), "payouts");
        if (!dir.exists()) dir.mkdirs();
        String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        latestCsvFile = new File(dir, "pending_" + stamp + ".csv");
        rewriteCsv(latestCsvFile);
    }

    private void rewriteCsv(File csv) {
        if (csv == null) return;
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(new FileOutputStream(csv), StandardCharsets.UTF_8))) {
            pw.println("placement,player,roblox_username,robux,status");
            for (TournamentResult r : latestResults) {
                pw.printf("%d,%s,%s,%d,%s%n", r.placement(), r.playerName(), r.robloxUsername(), r.robux(), r.status());
            }
        } catch (IOException e) {
            plugin.getLogger().warning("Failed to write payout CSV: " + e.getMessage());
        }
    }

    public boolean updatePayoutStatus(String playerName, int placement, String newStatus) {
        String normalized = newStatus.toUpperCase();
        if (!normalized.equals("PAID") && !normalized.equals("PENDING")) return false;
        for (int i = 0; i < latestResults.size(); i++) {
            TournamentResult r = latestResults.get(i);
            if (r.playerName().equalsIgnoreCase(playerName) && r.placement() == placement) {
                latestResults.set(i, new TournamentResult(
                        r.playerUuid(), r.playerName(), r.robloxUsername(),
                        r.placement(), r.robux(), r.score(), normalized, System.currentTimeMillis()
                ));
                rewriteCsv(latestCsvFile);
                appendPayoutLog("PAYOUT #" + placement + " " + r.playerName() + " (" + r.robloxUsername() + ") " + r.robux() + " Robux -> " + normalized);
                return true;
            }
        }
        return false;
    }

    private void appendPayoutLog(String line) {
        File logFile = new File(plugin.getDataFolder(), "payouts.log");
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(new FileOutputStream(logFile, true), StandardCharsets.UTF_8))) {
            pw.println("[" + LocalDateTime.now() + "] " + line);
        } catch (IOException ignored) {}
    }

    private void postDiscordWebhook() {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            try {
                StringBuilder desc = new StringBuilder();
                for (TournamentResult r : latestResults) {
                    desc.append("#").append(r.placement()).append(" ")
                        .append(r.playerName()).append(" (Roblox: ").append(r.robloxUsername())
                        .append(") - ").append(r.robux()).append(" ").append(currency).append("\\n");
                }
                String json = "{\"embeds\":[{\"title\":\"OCTA TOURNAMENT - Robux Payout Queue\",\"description\":\"" + desc + "\",\"color\":16766720}]}";
                HttpURLConnection conn = (HttpURLConnection) URI.create(webhookUrl).toURL().openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setDoOutput(true);
                try (OutputStream os = conn.getOutputStream()) {
                    os.write(json.getBytes(StandardCharsets.UTF_8));
                }
                conn.getResponseCode();
            } catch (Exception e) {
                plugin.getLogger().warning("Discord webhook post failed: " + e.getMessage());
            }
        });
    }
}
