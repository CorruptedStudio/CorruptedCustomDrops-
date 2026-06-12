package com.corruptedstudio.corruptedcustomdrops.model;

import org.bukkit.entity.EntityType;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class MobConfig {

    private final EntityType entityType;
    private final boolean naturalDropsEnabled;
    private final DropMode dropMode;
    private final int minXp;
    private final int maxXp;
    private final List<CustomDrop> customDrops;

    public MobConfig(
            EntityType entityType,
            boolean naturalDropsEnabled,
            DropMode dropMode,
            int minXp,
            int maxXp,
            List<CustomDrop> customDrops
    ) {
        this.entityType = entityType;
        this.naturalDropsEnabled = naturalDropsEnabled;
        this.dropMode = dropMode;
        this.minXp = Math.max(0, minXp);
        this.maxXp = Math.max(this.minXp, maxXp);
        this.customDrops = new ArrayList<>(customDrops != null ? customDrops : new ArrayList<>());
    }

    public EntityType getEntityType() {
        return entityType;
    }

    public boolean isNaturalDropsEnabled() {
        return naturalDropsEnabled;
    }

    public DropMode getDropMode() {
        return dropMode;
    }

    public int getMinXp() {
        return minXp;
    }

    public int getMaxXp() {
        return maxXp;
    }

    public int getRandomXp() {
        if (minXp == maxXp) {
            return minXp;
        }
        return minXp + (int) (Math.random() * (maxXp - minXp + 1));
    }

    public List<CustomDrop> getCustomDrops() {
        return Collections.unmodifiableList(customDrops);
    }

    public List<CustomDrop> getEnabledDrops() {
        return customDrops.stream()
                .filter(CustomDrop::isEnabled)
                .toList();
    }
}
