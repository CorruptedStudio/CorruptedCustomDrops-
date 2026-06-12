package com.corruptedcustomdrops.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.OptionalInt;
import java.util.concurrent.ThreadLocalRandom;

public abstract class DropConfig {
    private boolean naturalDrops = true;
    private boolean naturalXp = true;
    private Integer xpMin;
    private Integer xpMax;
    private DropMode dropMode = DropMode.PER_ITEM_CHANCE;
    private List<CustomDrop> drops = new ArrayList<>();

    public abstract String key();

    public boolean isNaturalDrops() {
        return naturalDrops;
    }

    public void setNaturalDrops(boolean naturalDrops) {
        this.naturalDrops = naturalDrops;
    }

    public boolean isNaturalXp() {
        return naturalXp;
    }

    public void setNaturalXp(boolean naturalXp) {
        this.naturalXp = naturalXp;
    }

    public Integer getXpMin() {
        return xpMin;
    }

    public Integer getXpMax() {
        return xpMax;
    }

    public boolean hasCustomXp() {
        return xpMin != null && xpMax != null;
    }

    public OptionalInt rollXp() {
        if (!hasCustomXp()) {
            return OptionalInt.empty();
        }
        int min = Math.max(0, xpMin);
        int max = Math.max(min, xpMax);
        return OptionalInt.of(ThreadLocalRandom.current().nextInt(min, max + 1));
    }

    public void setXpRange(Integer xpMin, Integer xpMax) {
        if (xpMin == null || xpMax == null) {
            this.xpMin = null;
            this.xpMax = null;
            return;
        }
        this.xpMin = Math.max(0, xpMin);
        this.xpMax = Math.max(this.xpMin, xpMax);
    }

    public DropMode getDropMode() {
        return dropMode == null ? DropMode.PER_ITEM_CHANCE : dropMode;
    }

    public void setDropMode(DropMode dropMode) {
        this.dropMode = dropMode == null ? DropMode.PER_ITEM_CHANCE : dropMode;
    }

    public List<CustomDrop> getDrops() {
        if (drops == null) {
            drops = new ArrayList<>();
        }
        drops.removeIf(Objects::isNull);
        drops.forEach(CustomDrop::ensureId);
        return drops;
    }

    protected static String normalize(String value) {
        return value.toLowerCase(Locale.ROOT);
    }
}
