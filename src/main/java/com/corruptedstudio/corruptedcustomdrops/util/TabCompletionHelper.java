package com.corruptedstudio.corruptedcustomdrops.util;

import org.bukkit.Material;
import org.bukkit.entity.EntityType;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public final class TabCompletionHelper {

    /**
     * Get all valid entity type names for tab completion.
     */
    public static List<String> getEntityTypes() {
        List<String> entities = new ArrayList<>();
        for (EntityType type : EntityType.values()) {
            entities.add(type.name().toLowerCase());
        }
        return entities;
    }

    /**
     * Get all valid material names for tab completion.
     */
    public static List<String> getMaterials() {
        List<String> materials = new ArrayList<>();
        for (Material material : Material.values()) {
            materials.add(material.name().toLowerCase());
        }
        return materials;
    }

    /**
     * Filter suggestions based on partial input.
     */
    public static List<String> filterSuggestions(String partial, List<String> suggestions) {
        String lowerPartial = partial.toLowerCase();
        return suggestions.stream()
                .filter(s -> s.startsWith(lowerPartial))
                .collect(Collectors.toList());
    }
}
