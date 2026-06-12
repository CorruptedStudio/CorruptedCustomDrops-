package com.corruptedstudio.corruptedcustomdrops.gui;

import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class GuiManager {

    private final JavaPlugin plugin;
    private final Map<UUID, GuiSession> activeSessions;

    public GuiManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.activeSessions = new HashMap<>();
    }

    public void openMainMenu(Player player) {
        // Placeholder - will be implemented in Phase 8
    }

    public GuiSession getSession(Player player) {
        return activeSessions.get(player.getUniqueId());
    }

    public void createSession(Player player) {
        // Placeholder - will be implemented in Phase 8
    }

    public void closeSession(Player player) {
        activeSessions.remove(player.getUniqueId());
    }
}
