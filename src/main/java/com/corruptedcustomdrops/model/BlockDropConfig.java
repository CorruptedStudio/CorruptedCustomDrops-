package com.corruptedcustomdrops.model;

import org.bukkit.Material;

public final class BlockDropConfig extends DropConfig {
    private Material material;
    private boolean silkTouch = false;

    public BlockDropConfig() {
    }

    public BlockDropConfig(Material material) {
        this.material = material;
    }

    public Material getMaterial() {
        return material;
    }

    public boolean isSilkTouch() {
        return silkTouch;
    }

    public void setSilkTouch(boolean silkTouch) {
        this.silkTouch = silkTouch;
    }

    @Override
    public String key() {
        return normalize(material.name());
    }
}
