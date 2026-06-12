package com.corruptedstudio.corruptedcustomdrops.command;

import com.corruptedstudio.corruptedcustomdrops.gui.GuiManager;
import com.corruptedstudio.corruptedcustomdrops.storage.StorageManager;
import com.corruptedstudio.corruptedcustomdrops.util.Constants;
import com.corruptedstudio.corruptedcustomdrops.util.Logger;
import com.corruptedstudio.corruptedcustomdrops.util.PermissionChecker;
import org.bukkit.command.*;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Arrays;
import java.util.List;

public final class CommandHandler implements CommandExecutor, TabCompleter {

    private final JavaPlugin plugin;
    private final StorageManager storageManager;
    private final GuiManager guiManager;

    public CommandHandler(JavaPlugin plugin, StorageManager storageManager, GuiManager guiManager) {
        this.plugin = plugin;
        this.storageManager = storageManager;
        this.guiManager = guiManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!PermissionChecker.hasPermission(sender, Constants.PERM_ADMIN)) {
            return true;
        }

        if (args.length == 0) {
            showHelp(sender);
            return true;
        }

        String action = args[0].toLowerCase();

        switch (action) {
            case "gui" -> handleGui(sender);
            case "reload" -> handleReload(sender);
            case "add", "edit", "remove" -> handleEntityCommand(sender, args);
            case "help" -> showHelp(sender);
            default -> sender.sendMessage("&cUnknown command. Type &b/ccd help&c for help.");
        }

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        if (!sender.hasPermission(Constants.PERM_ADMIN)) {
            return List.of();
        }

        if (args.length == 1) {
            return Arrays.asList("gui", "reload", "add", "edit", "remove", "help");
        }

        if (args.length == 2) {
            return Arrays.asList("mob", "block");
        }

        return List.of();
    }

    private void handleGui(CommandSender sender) {
        if (!PermissionChecker.isPlayer(sender)) {
            return;
        }
        if (!PermissionChecker.hasPermission(sender, Constants.PERM_GUI)) {
            return;
        }
        Logger.info("GUI handler placeholder - GUI will be implemented in Phase 8");
    }

    private void handleReload(CommandSender sender) {
        if (!PermissionChecker.hasPermission(sender, Constants.PERM_RELOAD)) {
            return;
        }
        try {
            storageManager.reloadAll();
            sender.sendMessage(colorize(Constants.CONFIGS_RELOADED));
        } catch (Exception e) {
            sender.sendMessage(colorize(Constants.RELOAD_ERROR.replace("%s", e.getMessage())));
        }
    }

    private void handleEntityCommand(CommandSender sender, String[] args) {
        if (args.length < 2) {
            showHelp(sender);
            return;
        }
        Logger.info("Entity command handler placeholder - will be implemented in later phases");
    }

    private void showHelp(CommandSender sender) {
        sender.sendMessage(colorize("&b========== CorruptedCustomDrops Help =========="));
        sender.sendMessage(colorize("&e/ccd gui&7 - Open the GUI editor"));
        sender.sendMessage(colorize("&e/ccd reload&7 - Reload all configurations"));
        sender.sendMessage(colorize("&e/ccd add mob <entity>&7 - Create a mob config"));
        sender.sendMessage(colorize("&e/ccd add block <material>&7 - Create a block config"));
        sender.sendMessage(colorize("&e/ccd edit mob <entity>&7 - Edit a mob config"));
        sender.sendMessage(colorize("&e/ccd edit block <material>&7 - Edit a block config"));
        sender.sendMessage(colorize("&e/ccd remove mob <entity>&7 - Delete a mob config"));
        sender.sendMessage(colorize("&e/ccd remove block <material>&7 - Delete a block config"));
        sender.sendMessage(colorize("&b============================================="));
    }

    private String colorize(String message) {
        return org.bukkit.ChatColor.translateAlternateColorCodes('&', message);
    }
}
