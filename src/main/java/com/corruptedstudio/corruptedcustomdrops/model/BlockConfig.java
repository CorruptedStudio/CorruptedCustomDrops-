package com.corruptedstudio.corruptedcustomdrops.model;

import org.bukkit.Material;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class BlockConfig {

    private final Material material;
    private final boolean naturalDropsEnabled;
    private final boolean silkTouchEnabled;
    private final DropMode dropMode;
    private final int minXp;
    private final int maxXp;
    private final List<CustomDrop> customDrops;

    public BlockConfig(
            Material material,
            boolean naturalDropsEnabled,
            boolean silkTouchEnabled,
            DropMode dropMode,
            int minXp,
            int maxXp,
            List<CustomDrop> customDrops
    ) {
        this.material = material;
        this.naturalDropsEnabled = naturalDropsEnabled;
        this.silkTouchEnabled = silkTouchEnabled;
        this.dropMode = dropMode;
        this.minXp = Math.max(0, minXp);
        this.maxXp = Math.max(this.minXp, maxXp);
        this.customDrops = new ArrayList<>(customDrops != null ? customDrops : new ArrayList<>());
    }

    public Material getMaterial() {
        return material;
    }

    public boolean isNaturalDropsEnabled() {
        return naturalDropsEnabled;
    }

    public boolean isSilkTouchEnabled() {
        return silkTouchEnabled;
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
