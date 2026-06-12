package com.corruptedcustomdrops.listener;

import com.corruptedcustomdrops.service.DropService;
import com.corruptedcustomdrops.storage.DropConfigStorage;
import org.bukkit.Location;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;

import java.util.OptionalInt;

public final class BlockDropListener implements Listener {
    private final DropConfigStorage storage;
    private final DropService dropService;

    public BlockDropListener(DropConfigStorage storage, DropService dropService) {
        this.storage = storage;
        this.dropService = dropService;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        storage.findBlock(event.getBlock().getType()).ifPresent(config -> {
            if (config.isSilkTouch() && hasSilkTouch(event.getPlayer().getInventory().getItemInMainHand())) {
                return;
            }
            Location location = event.getBlock().getLocation().add(0.5D, 0.5D, 0.5D);
            if (!config.isNaturalDrops()) {
                event.setDropItems(false);
            }
            if (!config.isNaturalXp()) {
                OptionalInt xp = dropService.rollXp(config);
                event.setExpToDrop(0);
                dropService.deliverXp(location, event.getPlayer(), xp.orElse(0));
            }
            dropService.processDrops(config, location, event.getPlayer());
        });
    }

    private boolean hasSilkTouch(ItemStack itemStack) {
        return itemStack != null && itemStack.containsEnchantment(Enchantment.SILK_TOUCH);
    }
}
