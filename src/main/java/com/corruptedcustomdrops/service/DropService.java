package com.corruptedcustomdrops.service;

import com.corruptedcustomdrops.model.CustomDrop;
import com.corruptedcustomdrops.model.DropConfig;
import com.corruptedcustomdrops.model.DropMode;
import com.corruptedcustomdrops.model.XpMode;
import com.corruptedcustomdrops.serializer.ItemStackSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.OptionalInt;
import java.util.logging.Level;

public final class DropService {
    private final JavaPlugin plugin;
    private final ItemStackSerializer serializer;

    public DropService(JavaPlugin plugin, ItemStackSerializer serializer) {
        this.plugin = plugin;
        this.serializer = serializer;
    }

    public void processDrops(DropConfig config, Location location, Player player) {
        List<CustomDrop> selected = selectDrops(config);
        for (CustomDrop drop : selected) {
            dropItem(drop, location);
            executeCommand(drop, player, location);
        }
    }

    public OptionalInt rollXp(DropConfig config) {
        OptionalInt rolled = config.rollXp();
        return rolled.isPresent() && rolled.getAsInt() > 0 ? rolled : OptionalInt.of(0);
    }

    public XpMode configuredXpMode() {
        String raw = plugin.getConfig().getString("xp-mode", XpMode.DROP_XP_ORBS.name());
        try {
            return XpMode.valueOf(raw.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            return XpMode.DROP_XP_ORBS;
        }
    }

    public void deliverXp(Location location, Player player, int amount) {
        if (amount <= 0) {
            return;
        }
        XpMode mode = configuredXpMode();
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (mode == XpMode.GIVE_XP_TO_PLAYER && player != null && player.isOnline()) {
                player.giveExp(amount);
                debug("Gave " + amount + " XP directly to " + player.getName() + ".");
                return;
            }
            World world = location.getWorld();
            if (world != null) {
                ExperienceOrb orb = world.spawn(location, ExperienceOrb.class);
                orb.setExperience(amount);
                debug("Spawned " + amount + " XP at " + location.getBlockX() + ", " + location.getBlockY() + ", " + location.getBlockZ() + ".");
            }
        });
    }

    private List<CustomDrop> selectDrops(DropConfig config) {
        List<CustomDrop> enabled = config.getDrops().stream()
                .filter(CustomDrop::isEnabled)
                .filter(drop -> drop.getSerializedItem() != null && !drop.getSerializedItem().isBlank())
                .toList();
        if (config.getDropMode() == DropMode.DROP_ALL) {
            return enabled;
        }
        if (config.getDropMode() == DropMode.PER_ITEM_CHANCE) {
            return enabled.stream().filter(CustomDrop::rollsChance).toList();
        }
        List<CustomDrop> result = new ArrayList<>(1);
        for (CustomDrop drop : enabled) {
            if (drop.rollsChance()) {
                result.add(drop);
                break;
            }
        }
        return result;
    }

    private void dropItem(CustomDrop drop, Location location) {
        try {
            ItemStack item = serializer.deserialize(drop.getSerializedItem());
            item.setAmount(Math.min(item.getMaxStackSize(), drop.rollAmount()));
            World world = location.getWorld();
            if (world != null) {
                world.dropItemNaturally(location, item);
            }
        } catch (Exception exception) {
            plugin.getLogger().log(Level.WARNING, "Could not deserialize custom drop " + drop.getId(), exception);
        }
    }

    private void executeCommand(CustomDrop drop, Player player, Location location) {
        String command = drop.getCommand();
        if (command == null || command.isBlank()) {
            return;
        }
        String parsed = command.startsWith("/") ? command.substring(1) : command;
        parsed = parsed
                .replace("%player%", player == null ? "" : player.getName())
                .replace("%world%", location.getWorld() == null ? "" : location.getWorld().getName())
                .replace("%x%", String.valueOf(location.getBlockX()))
                .replace("%y%", String.valueOf(location.getBlockY()))
                .replace("%z%", String.valueOf(location.getBlockZ()));
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), parsed);
    }

    private void debug(String message) {
        if (plugin.getConfig().getBoolean("debug", false)) {
            plugin.getLogger().info("[Debug] " + message);
        }
    }
}
