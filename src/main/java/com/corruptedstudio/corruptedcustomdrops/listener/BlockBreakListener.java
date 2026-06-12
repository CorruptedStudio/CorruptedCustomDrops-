package com.corruptedstudio.corruptedcustomdrops.listener;

import com.corruptedstudio.corruptedcustomdrops.storage.StorageManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;

public final class BlockBreakListener implements Listener {

    private final StorageManager storageManager;

    public BlockBreakListener(StorageManager storageManager) {
        this.storageManager = storageManager;
    }

    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        // Placeholder - will be implemented in Phase 7
        // Check if block has a custom block config
        // Apply custom drops and XP handling
    }
}
