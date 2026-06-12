package com.corruptedcustomdrops.command;

import com.corruptedcustomdrops.gui.GuiManager;
import com.corruptedcustomdrops.model.BlockDropConfig;
import com.corruptedcustomdrops.model.MobDropConfig;
import com.corruptedcustomdrops.storage.DropConfigStorage;
import com.corruptedcustomdrops.util.Materials;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public final class CcdCommand implements CommandExecutor, TabCompleter {
    private static final List<String> ROOT = List.of("add", "edit", "remove", "gui", "reload");
    private static final List<String> TARGETS = List.of("mob", "block");

    private final DropConfigStorage storage;
    private final GuiManager guiManager;

    public CcdCommand(DropConfigStorage storage, GuiManager guiManager) {
        this.storage = storage;
        this.guiManager = guiManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("corruptedcustomdrops.admin")) {
            sender.sendMessage(ChatColor.RED + "You do not have permission to use this command.");
            return true;
        }
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }
        String action = args[0].toLowerCase(Locale.ROOT);
        if (action.equals("gui")) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage(ChatColor.RED + "Only players can open the GUI.");
                return true;
            }
            guiManager.openMain(player);
            return true;
        }
        if (action.equals("reload")) {
            storage.loadAll();
            sender.sendMessage(ChatColor.GREEN + "[CCD] Reloaded configs.");
            return true;
        }
        if (!List.of("add", "edit", "remove").contains(action) || args.length < 3) {
            sendHelp(sender);
            return true;
        }
        String target = args[1].toLowerCase(Locale.ROOT);
        String key = args[2];
        if (target.equals("mob")) {
            handleMob(sender, action, key);
        } else if (target.equals("block")) {
            handleBlock(sender, action, key);
        } else {
            sender.sendMessage(ChatColor.RED + "[CCD] Target must be mob or block.");
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission("corruptedcustomdrops.admin")) {
            return List.of();
        }
        if (args.length == 1) {
            return filter(ROOT, args[0]);
        }
        if (args.length == 2 && List.of("add", "edit", "remove").contains(args[0].toLowerCase(Locale.ROOT))) {
            return filter(TARGETS, args[1]);
        }
        if (args.length == 3) {
            String action = args[0].toLowerCase(Locale.ROOT);
            String target = args[1].toLowerCase(Locale.ROOT);
            if (target.equals("mob")) {
                if (action.equals("edit") || action.equals("remove")) {
                    return filter(storage.mobs().stream().map(config -> config.getEntityType().name().toLowerCase(Locale.ROOT)).toList(), args[2]);
                }
                return filter(Arrays.asList(Materials.livingEntityNames()), args[2]);
            }
            if (target.equals("block")) {
                if (action.equals("edit") || action.equals("remove")) {
                    return filter(storage.blocks().stream().map(config -> config.getMaterial().name().toLowerCase(Locale.ROOT)).toList(), args[2]);
                }
                return filter(Arrays.asList(Materials.blockNames()), args[2]);
            }
        }
        return List.of();
    }

    private void handleMob(CommandSender sender, String action, String key) {
        EntityType entityType = Materials.parseLivingEntity(key).orElse(null);
        if (entityType == null) {
            sender.sendMessage(ChatColor.RED + "[CCD] Unknown living entity: " + key);
            return;
        }
        if (action.equals("add")) {
            if (storage.findMob(entityType).isPresent()) {
                sender.sendMessage(ChatColor.RED + "[CCD] Mob config already exists.");
                return;
            }
            storage.createMob(entityType);
            sender.sendMessage(ChatColor.GREEN + "[CCD] Created mob config for " + entityType.name().toLowerCase(Locale.ROOT) + ".");
            return;
        }
        if (action.equals("remove")) {
            storage.removeMob(entityType);
            sender.sendMessage(ChatColor.GREEN + "[CCD] Removed mob config for " + entityType.name().toLowerCase(Locale.ROOT) + ".");
            return;
        }
        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "Only players can edit configs in the GUI.");
            return;
        }
        MobDropConfig config = storage.findMob(entityType).orElseGet(() -> storage.createMob(entityType));
        guiManager.openMobEditor(player, config);
    }

    private void handleBlock(CommandSender sender, String action, String key) {
        Material material = Materials.parseBlock(key).orElse(null);
        if (material == null) {
            sender.sendMessage(ChatColor.RED + "[CCD] Unknown block material: " + key);
            return;
        }
        if (action.equals("add")) {
            if (storage.findBlock(material).isPresent()) {
                sender.sendMessage(ChatColor.RED + "[CCD] Block config already exists.");
                return;
            }
            storage.createBlock(material);
            sender.sendMessage(ChatColor.GREEN + "[CCD] Created block config for " + material.name().toLowerCase(Locale.ROOT) + ".");
            return;
        }
        if (action.equals("remove")) {
            storage.removeBlock(material);
            sender.sendMessage(ChatColor.GREEN + "[CCD] Removed block config for " + material.name().toLowerCase(Locale.ROOT) + ".");
            return;
        }
        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "Only players can edit configs in the GUI.");
            return;
        }
        BlockDropConfig config = storage.findBlock(material).orElseGet(() -> storage.createBlock(material));
        guiManager.openBlockEditor(player, config);
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage(ChatColor.GOLD + "CorruptedCustomDrops commands:");
        sender.sendMessage(ChatColor.YELLOW + "/ccd add mob <entity>");
        sender.sendMessage(ChatColor.YELLOW + "/ccd edit mob <entity>");
        sender.sendMessage(ChatColor.YELLOW + "/ccd remove mob <entity>");
        sender.sendMessage(ChatColor.YELLOW + "/ccd add block <block>");
        sender.sendMessage(ChatColor.YELLOW + "/ccd edit block <block>");
        sender.sendMessage(ChatColor.YELLOW + "/ccd remove block <block>");
        sender.sendMessage(ChatColor.YELLOW + "/ccd gui");
        sender.sendMessage(ChatColor.YELLOW + "/ccd reload");
    }

    private List<String> filter(List<String> values, String prefix) {
        String lower = prefix.toLowerCase(Locale.ROOT);
        List<String> result = new ArrayList<>();
        for (String value : values) {
            if (value.startsWith(lower)) {
                result.add(value);
            }
        }
        return result;
    }
}
