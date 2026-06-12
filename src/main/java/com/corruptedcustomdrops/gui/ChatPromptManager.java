package com.corruptedcustomdrops.gui;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public final class ChatPromptManager implements Listener {
    private final JavaPlugin plugin;
    private final Map<UUID, Consumer<String>> prompts = new ConcurrentHashMap<>();

    public ChatPromptManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void prompt(Player player, String message, Consumer<String> consumer) {
        prompts.put(player.getUniqueId(), consumer);
        player.closeInventory();
        player.sendMessage(ChatColor.GOLD + "[CCD] " + ChatColor.YELLOW + message);
        player.sendMessage(ChatColor.GRAY + "Type cancel to abort.");
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onChat(AsyncPlayerChatEvent event) {
        Consumer<String> consumer = prompts.remove(event.getPlayer().getUniqueId());
        if (consumer == null) {
            return;
        }
        event.setCancelled(true);
        String message = event.getMessage();
        if (message.equalsIgnoreCase("cancel")) {
            event.getPlayer().sendMessage(ChatColor.RED + "[CCD] Cancelled.");
            return;
        }
        Bukkit.getScheduler().runTask(plugin, () -> consumer.accept(message));
    }
}
