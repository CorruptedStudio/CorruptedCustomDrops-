package com.corruptedstudio.corruptedcustomdrops.util;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class PermissionChecker {

    public static boolean hasPermission(CommandSender sender, String permission) {
        if (sender.hasPermission(permission) || sender.isOp()) {
            return true;
        }
        sender.sendMessage(colorize(Constants.NO_PERMISSION));
        return false;
    }

    public static boolean isPlayer(CommandSender sender) {
        if (sender instanceof Player) {
            return true;
        }
        sender.sendMessage(colorize("&cOnly players can execute this command."));
        return false;
    }

    private static String colorize(String message) {
        return org.bukkit.ChatColor.translateAlternateColorCodes('&', message);
    }
}
