package com.corruptedstudio.corruptedcustomdrops.storage;

import com.corruptedstudio.corruptedcustomdrops.model.MobConfig;
import com.corruptedstudio.corruptedcustomdrops.serializer.MobConfigSerializer;
import com.corruptedstudio.corruptedcustomdrops.util.Logger;
import com.google.gson.JsonObject;
import org.bukkit.entity.EntityType;

import java.io.File;
import java.util.Optional;

public final class MobConfigStorage {

    private final File mobsFolder;

    public MobConfigStorage(File mobsFolder) {
        this.mobsFolder = mobsFolder;
        mobsFolder.mkdirs();
    }

    /**
     * Save a mob configuration to file.
     */
    public boolean saveMobConfig(MobConfig config) {
        try {
            File file = getConfigFile(config.getEntityType());
            JsonObject json = MobConfigSerializer.serialize(config);
            boolean success = FileManager.writeJsonFile(file, json);

            if (success) {
                Logger.success("Saved mob config: " + config.getEntityType().name());
            }

            return success;
        } catch (Exception e) {
            Logger.error("Error saving mob config: " + e.getMessage());
            return false;
        }
    }

    /**
     * Load a mob configuration from file.
     */
    public Optional<MobConfig> loadMobConfig(EntityType entityType) {
        try {
            File file = getConfigFile(entityType);
            JsonObject json = FileManager.readJsonFile(file);

            if (json == null) {
                return Optional.empty();
            }

            return Optional.of(MobConfigSerializer.deserialize(json));
        } catch (Exception e) {
            Logger.warn("Error loading mob config for " + entityType.name() + ": " + e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Delete a mob configuration file.
     */
    public boolean deleteMobConfig(EntityType entityType) {
        try {
            File file = getConfigFile(entityType);
            boolean success = FileManager.deleteFile(file);

            if (success) {
                Logger.success("Deleted mob config: " + entityType.name());
            }

            return success;
        } catch (Exception e) {
            Logger.error("Error deleting mob config: " + e.getMessage());
            return false;
        }
    }

    /**
     * Check if a mob configuration exists.
     */
    public boolean configExists(EntityType entityType) {
        return getConfigFile(entityType).exists();
    }

    private File getConfigFile(EntityType entityType) {
        return new File(mobsFolder, entityType.name().toLowerCase() + ".json");
    }
}
