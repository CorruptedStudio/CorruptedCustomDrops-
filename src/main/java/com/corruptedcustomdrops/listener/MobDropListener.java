package com.corruptedcustomdrops.listener;

import com.corruptedcustomdrops.service.DropService;
import com.corruptedcustomdrops.storage.DropConfigStorage;
import org.bukkit.Location;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;

import java.util.OptionalInt;

public final class MobDropListener implements Listener {
    private final DropConfigStorage storage;
    private final DropService dropService;

    public MobDropListener(DropConfigStorage storage, DropService dropService) {
        this.storage = storage;
        this.dropService = dropService;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityDeath(EntityDeathEvent event) {
        storage.findMob(event.getEntityType()).ifPresent(config -> {
            Location location = event.getEntity().getLocation();
            if (!config.isNaturalDrops()) {
                event.getDrops().clear();
            }
            if (!config.isNaturalXp()) {
                OptionalInt xp = dropService.rollXp(config);
                event.setDroppedExp(0);
                dropService.deliverXp(location, event.getEntity().getKiller(), xp.orElse(0));
            }
            dropService.processDrops(config, location, event.getEntity().getKiller());
        });
    }
}
