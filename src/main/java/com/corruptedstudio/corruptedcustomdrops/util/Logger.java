package com.corruptedstudio.corruptedcustomdrops.util;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.plugin.java.JavaPlugin;

public final class Logger {

    private static JavaPlugin plugin;

    public static void setPlugin(JavaPlugin p) {
        plugin = p;
    }

    public static void info(String message) {
        if (plugin == null) return;
        Bukkit.getLogger().info(colorize(message));
    }

    public static void warn(String message) {
        if (plugin == null) return;
        Bukkit.getLogger().warning(colorize(message));
    }

    public static void error(String message) {
        if (plugin == null) return;
        Bukkit.getLogger().severe(colorize(message));
    }

    public static void success(String message) {
        info("&a" + message);
    }

    public static void debug(String message) {
        if (plugin == null) return;
        info("&7[DEBUG] " + message);
    }

    private static String colorize(String message) {
        return ChatColor.translateAlternateColorCodes('&', message);
    }
}
