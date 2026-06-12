package com.corruptedstudio.corruptedcustomdrops.listener;

import com.corruptedstudio.corruptedcustomdrops.storage.StorageManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;

public final class EntityDeathListener implements Listener {

    private final StorageManager storageManager;

    public EntityDeathListener(StorageManager storageManager) {
        this.storageManager = storageManager;
    }

    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    public void onEntityDeath(EntityDeathEvent event) {
        // Placeholder - will be implemented in Phase 6
        // Check if entity has a custom mob config
        // Apply custom drops and XP handling
    }
}
