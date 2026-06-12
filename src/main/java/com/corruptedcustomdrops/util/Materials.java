package com.corruptedcustomdrops.util;

import org.bukkit.Material;
import org.bukkit.entity.EntityType;

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;

public final class Materials {
    private Materials() {
    }

    public static Optional<EntityType> parseLivingEntity(String value) {
        try {
            EntityType type = EntityType.valueOf(value.toUpperCase(Locale.ROOT));
            return type.isAlive() ? Optional.of(type) : Optional.empty();
        } catch (IllegalArgumentException exception) {
            return Optional.empty();
        }
    }

    public static Optional<Material> parseBlock(String value) {
        Material material = Material.matchMaterial(value);
        return material != null && material.isBlock() ? Optional.of(material) : Optional.empty();
    }

    public static Optional<EntityType> spawnEggToEntity(Material material) {
        String name = material.name();
        if (!name.endsWith("_SPAWN_EGG")) {
            return Optional.empty();
        }
        String entityName = name.substring(0, name.length() - "_SPAWN_EGG".length());
        return parseLivingEntity(entityName);
    }

    public static String[] livingEntityNames() {
        return Arrays.stream(EntityType.values())
                .filter(EntityType::isAlive)
                .map(type -> type.name().toLowerCase(Locale.ROOT))
                .sorted()
                .toArray(String[]::new);
    }

    public static String[] blockNames() {
        return Arrays.stream(Material.values())
                .filter(Material::isBlock)
                .map(material -> material.name().toLowerCase(Locale.ROOT))
                .sorted()
                .toArray(String[]::new);
    }
}
