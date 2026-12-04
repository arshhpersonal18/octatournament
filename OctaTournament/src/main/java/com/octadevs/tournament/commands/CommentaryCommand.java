package com.octadevs.tournament.commands;

import com.octadevs.tournament.tournament.SpectatorManager;
import com.octadevs.tournament.utilities.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class CommentaryCommand implements CommandExecutor {
    private final SpectatorManager spectatorManager;

    public CommentaryCommand(SpectatorManager spectatorManager) {
        this.spectatorManager = spectatorManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("octatournament.commentary") && !sender.isOp()) {
            MessageUtil.send(sender, "&cYou do not have permission to broadcast commentary.");
            return true;
        }
        if (args.length == 0) {
            MessageUtil.send(sender, "&eUsage: /tc <message>");
            return true;
        }
        String msg = String.join(" ", args);
        String formatted = "&c&l[LIVE] &e" + sender.getName() + "&7: &f" + msg;
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (spectatorManager.isSpectating(p.getUniqueId()) || p.hasPermission("octatournament.commentary")) {
                MessageUtil.send(p, formatted);
            }
        }
        return true;
    }
}
