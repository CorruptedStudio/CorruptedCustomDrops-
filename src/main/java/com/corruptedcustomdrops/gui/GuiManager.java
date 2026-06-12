package com.corruptedcustomdrops.gui;

import com.corruptedcustomdrops.model.AmountMode;
import com.corruptedcustomdrops.model.BlockDropConfig;
import com.corruptedcustomdrops.model.CustomDrop;
import com.corruptedcustomdrops.model.DropConfig;
import com.corruptedcustomdrops.model.DropMode;
import com.corruptedcustomdrops.model.MobDropConfig;
import com.corruptedcustomdrops.serializer.ItemStackSerializer;
import com.corruptedcustomdrops.storage.DropConfigStorage;
import com.corruptedcustomdrops.util.Items;
import com.corruptedcustomdrops.util.Materials;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class GuiManager implements Listener {
    private static final String MAIN = "CCD Main";
    private static final String MOB_SELECT = "CCD Select Mob";
    private static final String BLOCK_SELECT = "CCD Select Block";
    private static final String MOB_EDITOR = "CCD Mob Editor";
    private static final String BLOCK_EDITOR = "CCD Block Editor";
    private static final String DROP_LIST = "CCD Drops";
    private static final String DROP_EDITOR = "CCD Drop Editor";

    private final JavaPlugin plugin;
    private final DropConfigStorage storage;
    private final ItemStackSerializer serializer;
    private final ChatPromptManager prompts;
    private final Map<UUID, DropConfig> activeConfig = new HashMap<>();
    private final Map<UUID, CustomDrop> activeDrop = new HashMap<>();

    public GuiManager(JavaPlugin plugin, DropConfigStorage storage, ItemStackSerializer serializer, ChatPromptManager prompts) {
        this.plugin = plugin;
        this.storage = storage;
        this.serializer = serializer;
        this.prompts = prompts;
    }

    public void openMain(Player player) {
        Inventory inventory = Bukkit.createInventory(player, 36, MAIN);
        inventory.setItem(11, Items.button(Material.ZOMBIE_HEAD, "Mob Configs", "Click to select a mob."));
        inventory.setItem(15, Items.button(Material.DIAMOND_ORE, "Block Configs", "Click to select a block."));
        inventory.setItem(22, Items.button(Material.CLOCK, "Reload", "Reload JSON files from disk."));
        inventory.setItem(31, Items.button(Material.LIME_DYE, "Save", "Save loaded configs."));
        player.openInventory(inventory);
    }

    public void openMobSelector(Player player) {
        Inventory inventory = Bukkit.createInventory(player, 27, MOB_SELECT);
        inventory.setItem(13, Items.button(Material.ZOMBIE_SPAWN_EGG, "Place Spawn Egg", "Click a spawn egg in your inventory."));
        player.openInventory(inventory);
    }

    public void openBlockSelector(Player player) {
        Inventory inventory = Bukkit.createInventory(player, 27, BLOCK_SELECT);
        inventory.setItem(13, Items.button(Material.STONE, "Place Block Item", "Click a block item in your inventory."));
        player.openInventory(inventory);
    }

    public void openMobEditor(Player player, MobDropConfig config) {
        activeConfig.put(player.getUniqueId(), config);
        openEditor(player, MOB_EDITOR, config);
    }

    public void openBlockEditor(Player player, BlockDropConfig config) {
        activeConfig.put(player.getUniqueId(), config);
        openEditor(player, BLOCK_EDITOR, config);
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        String title = event.getView().getTitle();
        if (!title.startsWith("CCD ")) {
            return;
        }
        event.setCancelled(true);
        if (MAIN.equals(title)) {
            handleMain(player, event.getRawSlot());
        } else if (MOB_SELECT.equals(title)) {
            handleMobSelect(player, event);
        } else if (BLOCK_SELECT.equals(title)) {
            handleBlockSelect(player, event);
        } else if (MOB_EDITOR.equals(title) || BLOCK_EDITOR.equals(title)) {
            handleEditor(player, event.getRawSlot());
        } else if (DROP_LIST.equals(title)) {
            handleDropList(player, event);
        } else if (DROP_EDITOR.equals(title)) {
            handleDropEditor(player, event);
        }
    }

    private void handleMain(Player player, int slot) {
        if (slot == 11) {
            openMobSelector(player);
        } else if (slot == 15) {
            openBlockSelector(player);
        } else if (slot == 22) {
            storage.loadAll();
            player.sendMessage(ChatColor.GREEN + "[CCD] Reloaded configs.");
            openMain(player);
        } else if (slot == 31) {
            storage.saveAll();
            player.sendMessage(ChatColor.GREEN + "[CCD] Saved configs.");
            openMain(player);
        }
    }

    private void handleMobSelect(Player player, InventoryClickEvent event) {
        if (event.getClickedInventory() == null || event.getClickedInventory().equals(event.getView().getTopInventory())) {
            return;
        }
        ItemStack item = event.getCurrentItem();
        if (item == null) {
            return;
        }
        Materials.spawnEggToEntity(item.getType()).ifPresentOrElse(type -> {
            MobDropConfig config = storage.findMob(type).orElseGet(() -> storage.createMob(type));
            openMobEditor(player, config);
        }, () -> player.sendMessage(ChatColor.RED + "[CCD] Click a valid spawn egg."));
    }

    private void handleBlockSelect(Player player, InventoryClickEvent event) {
        if (event.getClickedInventory() == null || event.getClickedInventory().equals(event.getView().getTopInventory())) {
            return;
        }
        ItemStack item = event.getCurrentItem();
        if (item == null || !item.getType().isBlock()) {
            player.sendMessage(ChatColor.RED + "[CCD] Click a valid block item.");
            return;
        }
        BlockDropConfig config = storage.findBlock(item.getType()).orElseGet(() -> storage.createBlock(item.getType()));
        openBlockEditor(player, config);
    }

    private void openEditor(Player player, String title, DropConfig config) {
        Inventory inventory = Bukkit.createInventory(player, 36, title);
        inventory.setItem(10, Items.button(config.isNaturalDrops() ? Material.LIME_DYE : Material.GRAY_DYE,
                "Natural Drops: " + onOff(config.isNaturalDrops()), "Click to toggle."));
        inventory.setItem(11, Items.button(config.isNaturalXp() ? Material.LIME_DYE : Material.GRAY_DYE,
                "Natural XP: " + onOff(config.isNaturalXp()), "Click to toggle."));
        if (config instanceof BlockDropConfig blockConfig) {
            inventory.setItem(12, Items.button(blockConfig.isSilkTouch() ? Material.LIME_DYE : Material.GRAY_DYE,
                    "Silk Touch: " + onOff(blockConfig.isSilkTouch()), "Click to toggle."));
        } else {
            inventory.setItem(12, Items.button(Material.BARRIER, "Silk Touch", "Blocks only."));
        }
        String xp = config.hasCustomXp() ? config.getXpMin() + "-" + config.getXpMax() : "vanilla";
        inventory.setItem(14, Items.button(Material.EXPERIENCE_BOTTLE, "XP: " + xp, "Click to type off, 5, or 5-8."));
        inventory.setItem(16, Items.button(Material.COMPARATOR, "Mode: " + config.getDropMode(), "Click to cycle."));
        inventory.setItem(22, Items.button(Material.CHEST, "Drops", config.getDrops().size() + " configured drops."));
        inventory.setItem(31, Items.button(Material.LIME_DYE, "Save", "Write this config to JSON."));
        inventory.setItem(35, Items.button(Material.ARROW, "Back", "Return to main menu."));
        player.openInventory(inventory);
    }

    private void handleEditor(Player player, int slot) {
        DropConfig config = activeConfig.get(player.getUniqueId());
        if (config == null) {
            openMain(player);
            return;
        }
        if (slot == 10) {
            config.setNaturalDrops(!config.isNaturalDrops());
            reopenEditor(player, config);
        } else if (slot == 11) {
            config.setNaturalXp(!config.isNaturalXp());
            reopenEditor(player, config);
        } else if (slot == 12 && config instanceof BlockDropConfig blockConfig) {
            blockConfig.setSilkTouch(!blockConfig.isSilkTouch());
            reopenEditor(player, config);
        } else if (slot == 14) {
            prompts.prompt(player, "Enter XP as off, 5, or 5-8.", value -> {
                applyXpInput(player, config, value);
                reopenEditor(player, config);
            });
        } else if (slot == 16) {
            DropMode[] values = DropMode.values();
            config.setDropMode(values[(config.getDropMode().ordinal() + 1) % values.length]);
            reopenEditor(player, config);
        } else if (slot == 22) {
            openDropList(player, config);
        } else if (slot == 31) {
            save(config);
            player.sendMessage(ChatColor.GREEN + "[CCD] Saved.");
            reopenEditor(player, config);
        } else if (slot == 35) {
            openMain(player);
        }
    }

    private void openDropList(Player player, DropConfig config) {
        Inventory inventory = Bukkit.createInventory(player, 54, DROP_LIST);
        List<CustomDrop> drops = config.getDrops();
        for (int index = 0; index < Math.min(45, drops.size()); index++) {
            CustomDrop drop = drops.get(index);
            ItemStack icon = iconForDrop(drop);
            inventory.setItem(index, icon);
        }
        inventory.setItem(45, Items.button(Material.ARROW, "Back", "Return to editor."));
        inventory.setItem(49, Items.button(Material.HOPPER, "Add Drop", "Click an item in your inventory to add it."));
        player.openInventory(inventory);
    }

    private void handleDropList(Player player, InventoryClickEvent event) {
        DropConfig config = activeConfig.get(player.getUniqueId());
        if (config == null) {
            openMain(player);
            return;
        }
        if (event.getClickedInventory() != null && !event.getClickedInventory().equals(event.getView().getTopInventory())) {
            addDropFromItem(player, config, event.getCurrentItem());
            return;
        }
        int slot = event.getRawSlot();
        if (slot == 45) {
            reopenEditor(player, config);
        } else if (slot == 49) {
            player.sendMessage(ChatColor.YELLOW + "[CCD] Click an item in your inventory to add it as a drop.");
        } else if (slot >= 0 && slot < Math.min(45, config.getDrops().size())) {
            CustomDrop drop = config.getDrops().get(slot);
            if (event.getClick() == ClickType.RIGHT) {
                config.getDrops().remove(drop);
                save(config);
                openDropList(player, config);
            } else {
                activeDrop.put(player.getUniqueId(), drop);
                openDropEditor(player, drop);
            }
        }
    }

    private void openDropEditor(Player player, CustomDrop drop) {
        Inventory inventory = Bukkit.createInventory(player, 36, DROP_EDITOR);
        inventory.setItem(10, iconForDrop(drop));
        inventory.setItem(12, Items.button(Material.GOLD_NUGGET, "Chance: " + drop.getChancePercent() + "%", "Click to type 0-100."));
        inventory.setItem(14, Items.button(Material.REPEATER, "Amount Mode: " + drop.getAmountMode(), "Click to toggle."));
        String amount = drop.getAmountMode() == AmountMode.FIXED ? String.valueOf(drop.getFixedAmount()) : drop.getMinAmount() + "-" + drop.getMaxAmount();
        inventory.setItem(16, Items.button(Material.ANVIL, "Amount: " + amount, "Click to type 1 or 1-4."));
        inventory.setItem(20, Items.button(Material.COMMAND_BLOCK, "Command", drop.getCommand() == null ? "None" : drop.getCommand()));
        inventory.setItem(22, Items.button(drop.isEnabled() ? Material.LIME_DYE : Material.GRAY_DYE, "Enabled: " + onOff(drop.isEnabled()), "Click to toggle."));
        inventory.setItem(31, Items.button(Material.LIME_DYE, "Save", "Save and return to drops."));
        inventory.setItem(35, Items.button(Material.ARROW, "Back", "Return to drops."));
        player.openInventory(inventory);
    }

    private void handleDropEditor(Player player, InventoryClickEvent event) {
        DropConfig config = activeConfig.get(player.getUniqueId());
        CustomDrop drop = activeDrop.get(player.getUniqueId());
        if (config == null || drop == null) {
            openMain(player);
            return;
        }
        if (event.getClickedInventory() != null && !event.getClickedInventory().equals(event.getView().getTopInventory())) {
            setDropItem(player, drop, event.getCurrentItem());
            openDropEditor(player, drop);
            return;
        }
        int slot = event.getRawSlot();
        if (slot == 12) {
            prompts.prompt(player, "Enter chance percent from 0 to 100.", value -> {
                parseDouble(value, 0.0D, 100.0D).ifPresentOrElse(drop::setChancePercent, () -> invalid(player));
                openDropEditor(player, drop);
            });
        } else if (slot == 14) {
            drop.setAmountMode(drop.getAmountMode() == AmountMode.FIXED ? AmountMode.RANGE : AmountMode.FIXED);
            openDropEditor(player, drop);
        } else if (slot == 16) {
            prompts.prompt(player, "Enter amount as 1 or 1-4.", value -> {
                applyAmountInput(player, drop, value);
                openDropEditor(player, drop);
            });
        } else if (slot == 20) {
            prompts.prompt(player, "Enter command, or off to remove it.", value -> {
                drop.setCommand(value.equalsIgnoreCase("off") ? null : value);
                openDropEditor(player, drop);
            });
        } else if (slot == 22) {
            drop.setEnabled(!drop.isEnabled());
            openDropEditor(player, drop);
        } else if (slot == 31 || slot == 35) {
            save(config);
            openDropList(player, config);
        }
    }

    private void addDropFromItem(Player player, DropConfig config, ItemStack itemStack) {
        if (itemStack == null || itemStack.getType().isAir()) {
            player.sendMessage(ChatColor.RED + "[CCD] Click a real item.");
            return;
        }
        CustomDrop drop = new CustomDrop();
        setDropItem(player, drop, itemStack);
        config.getDrops().add(drop);
        activeDrop.put(player.getUniqueId(), drop);
        save(config);
        openDropEditor(player, drop);
    }

    private void setDropItem(Player player, CustomDrop drop, ItemStack itemStack) {
        if (itemStack == null || itemStack.getType().isAir()) {
            player.sendMessage(ChatColor.RED + "[CCD] Click a real item.");
            return;
        }
        try {
            ItemStack clone = itemStack.clone();
            clone.setAmount(1);
            drop.setSerializedItem(serializer.serialize(clone));
            player.sendMessage(ChatColor.GREEN + "[CCD] Stored exact item data.");
        } catch (IOException exception) {
            player.sendMessage(ChatColor.RED + "[CCD] Could not serialize that item.");
        }
    }

    private ItemStack iconForDrop(CustomDrop drop) {
        try {
            ItemStack item = serializer.deserialize(drop.getSerializedItem());
            item.setAmount(1);
            return item;
        } catch (Exception exception) {
            return Items.button(Material.BARRIER, "Invalid Item", "Left-click edit, right-click delete.");
        }
    }

    private void applyXpInput(Player player, DropConfig config, String value) {
        if (value.equalsIgnoreCase("off")) {
            config.setXpRange(null, null);
            return;
        }
        parseRange(value).ifPresentOrElse(range -> config.setXpRange(range.min(), range.max()), () -> invalid(player));
    }

    private void applyAmountInput(Player player, CustomDrop drop, String value) {
        parseRange(value).ifPresentOrElse(range -> {
            if (range.min() == range.max()) {
                drop.setAmountMode(AmountMode.FIXED);
                drop.setFixedAmount(range.min());
            } else {
                drop.setAmountMode(AmountMode.RANGE);
                drop.setMinAmount(range.min());
                drop.setMaxAmount(range.max());
            }
        }, () -> invalid(player));
    }

    private java.util.Optional<Range> parseRange(String value) {
        String[] parts = value.trim().split("-", 2);
        try {
            int min = Integer.parseInt(parts[0].trim());
            int max = parts.length == 1 ? min : Integer.parseInt(parts[1].trim());
            if (min < 0 || max < min) {
                return java.util.Optional.empty();
            }
            return java.util.Optional.of(new Range(min, max));
        } catch (NumberFormatException exception) {
            return java.util.Optional.empty();
        }
    }

    private java.util.Optional<Double> parseDouble(String value, double min, double max) {
        try {
            double parsed = Double.parseDouble(value.trim());
            if (parsed < min || parsed > max) {
                return java.util.Optional.empty();
            }
            return java.util.Optional.of(parsed);
        } catch (NumberFormatException exception) {
            return java.util.Optional.empty();
        }
    }

    private void reopenEditor(Player player, DropConfig config) {
        if (config instanceof MobDropConfig mobConfig) {
            openMobEditor(player, mobConfig);
        } else if (config instanceof BlockDropConfig blockConfig) {
            openBlockEditor(player, blockConfig);
        }
    }

    private void save(DropConfig config) {
        if (config instanceof MobDropConfig mobConfig) {
            storage.saveMob(mobConfig);
        } else if (config instanceof BlockDropConfig blockConfig) {
            storage.saveBlock(blockConfig);
        }
    }

    private void invalid(Player player) {
        player.sendMessage(ChatColor.RED + "[CCD] Invalid value.");
    }

    private String onOff(boolean value) {
        return value ? "ON" : "OFF";
    }

    private record Range(int min, int max) {
    }
}
