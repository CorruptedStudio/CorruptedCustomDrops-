package com.corruptedstudio.corruptedcustomdrops.listener;

import com.corruptedstudio.corruptedcustomdrops.gui.GuiManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;

public final class InventoryClickListener implements Listener {

    private final GuiManager guiManager;

    public InventoryClickListener(GuiManager guiManager) {
        this.guiManager = guiManager;
    }

    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = false)
    public void onInventoryClick(InventoryClickEvent event) {
        // Placeholder - will be implemented in Phase 8
        // Handle GUI button clicks
    }
}
