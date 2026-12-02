package com.octadevs.tournament.utilities;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.time.Duration;

@SuppressWarnings("deprecation")
public final class MessageUtil {
    private MessageUtil() {}

    public static String color(String text) {
        if (text == null) return "";
        return ChatColor.translateAlternateColorCodes('&', text);
    }

    public static Component component(String legacyText) {
        return LegacyComponentSerializer.legacyAmpersand().deserialize(legacyText == null ? "" : legacyText);
    }

    public static void send(CommandSender sender, String message) {
        sender.sendMessage(color(message));
    }

    public static void broadcast(String message) {
        Bukkit.broadcast(component(message));
    }

    public static void title(Player player, String title, String subtitle, int fadeInTicks, int stayTicks, int fadeOutTicks) {
        Title t = Title.title(
                component(title),
                component(subtitle),
                Title.Times.times(
                        Duration.ofMillis(fadeInTicks * 50L),
                        Duration.ofMillis(stayTicks * 50L),
                        Duration.ofMillis(fadeOutTicks * 50L)
                )
        );
        player.showTitle(t);
    }

    public static void broadcastTitle(String title, String subtitle, int fadeInTicks, int stayTicks, int fadeOutTicks) {
        for (Player p : Bukkit.getOnlinePlayers()) {
            title(p, title, subtitle, fadeInTicks, stayTicks, fadeOutTicks);
        }
    }
}
