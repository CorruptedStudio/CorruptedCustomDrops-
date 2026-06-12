package com.corruptedcustomdrops.model;

import org.bukkit.entity.EntityType;

public final class MobDropConfig extends DropConfig {
    private EntityType entityType;

    public MobDropConfig() {
    }

    public MobDropConfig(EntityType entityType) {
        this.entityType = entityType;
    }

    public EntityType getEntityType() {
        return entityType;
    }

    @Override
    public String key() {
        return normalize(entityType.name());
    }
}
