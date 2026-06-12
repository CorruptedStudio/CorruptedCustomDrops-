package com.corruptedstudio.corruptedcustomdrops.service;

import com.corruptedstudio.corruptedcustomdrops.util.Logger;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public final class CommandExecutorService {

    /**
     * Execute a command with player context variable substitution.
     */
    public static void executeCommand(Player player, String commandTemplate) {
        if (commandTemplate == null || commandTemplate.isEmpty()) {
            return;
        }

        // Replace player placeholder
        String command = commandTemplate.replace("%player%", player.getName());

        try {
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command);
        } catch (Exception e) {
            Logger.warn("Failed to execute custom drop command: " + e.getMessage());
        }
    }

    /**
     * Validate command syntax before execution.
     */
    public static boolean isValidCommand(String command) {
        if (command == null || command.isEmpty()) {
            return true; // Empty command is valid (means no command)
        }

        // Basic validation: command should not contain invalid characters
        return !command.contains("\n") && !command.contains("\r");
    }
}
