package com.corruptedstudio.corruptedcustomdrops.storage;

import com.corruptedstudio.corruptedcustomdrops.model.*;
import com.corruptedstudio.corruptedcustomdrops.serializer.MobConfigSerializer;
import com.corruptedstudio.corruptedcustomdrops.serializer.BlockConfigSerializer;
import com.corruptedstudio.corruptedcustomdrops.util.Logger;
import com.google.gson.*;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

public final class ConfigLoader {

    private final java.io.File file;
    private JsonObject root;

    public ConfigLoader(java.io.File file) {
        this.file = file;
    }

    public Optional<MobConfig> loadMobConfig() {
        try {
            loadJsonFile();
            if (root == null) return Optional.empty();

            // Validate required fields
            if (!root.has("entity")) {
                Logger.warn("Mob config missing 'entity' field: " + file.getName());
                return Optional.empty();
            }

            String entityName = root.get("entity").getAsString().toUpperCase();
            try {
                EntityType.valueOf(entityName);
            } catch (IllegalArgumentException e) {
                Logger.warn("Invalid entity type in " + file.getName() + ": " + entityName);
                return Optional.empty();
            }

            return Optional.of(MobConfigSerializer.deserialize(root));
        } catch (Exception e) {
            Logger.warn("Error loading mob config from " + file.getName() + ": " + e.getMessage());
            return Optional.empty();
        }
    }

    public Optional<BlockConfig> loadBlockConfig() {
        try {
            loadJsonFile();
            if (root == null) return Optional.empty();

            // Validate required fields
            if (!root.has("material")) {
                Logger.warn("Block config missing 'material' field: " + file.getName());
                return Optional.empty();
            }

            String materialName = root.get("material").getAsString().toUpperCase();
            try {
                Material.valueOf(materialName);
            } catch (IllegalArgumentException e) {
                Logger.warn("Invalid material type in " + file.getName() + ": " + materialName);
                return Optional.empty();
            }

            return Optional.of(BlockConfigSerializer.deserialize(root));
        } catch (Exception e) {
            Logger.warn("Error loading block config from " + file.getName() + ": " + e.getMessage());
            return Optional.empty();
        }
    }

    private void loadJsonFile() throws IOException {
        String content = new String(Files.readAllBytes(Paths.get(file.getAbsolutePath())));
        root = JsonParser.parseString(content).getAsJsonObject();
    }
}
