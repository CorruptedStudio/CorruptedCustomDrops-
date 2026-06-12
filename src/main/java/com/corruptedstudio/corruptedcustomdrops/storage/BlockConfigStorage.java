package com.corruptedstudio.corruptedcustomdrops.storage;

import com.corruptedstudio.corruptedcustomdrops.model.BlockConfig;
import com.corruptedstudio.corruptedcustomdrops.serializer.BlockConfigSerializer;
import com.corruptedstudio.corruptedcustomdrops.util.Logger;
import com.google.gson.JsonObject;
import org.bukkit.Material;

import java.io.File;
import java.util.Optional;

public final class BlockConfigStorage {

    private final File blocksFolder;

    public BlockConfigStorage(File blocksFolder) {
        this.blocksFolder = blocksFolder;
        blocksFolder.mkdirs();
    }

    /**
     * Save a block configuration to file.
     */
    public boolean saveBlockConfig(BlockConfig config) {
        try {
            File file = getConfigFile(config.getMaterial());
            JsonObject json = BlockConfigSerializer.serialize(config);
            boolean success = FileManager.writeJsonFile(file, json);

            if (success) {
                Logger.success("Saved block config: " + config.getMaterial().name());
            }

            return success;
        } catch (Exception e) {
            Logger.error("Error saving block config: " + e.getMessage());
            return false;
        }
    }

    /**
     * Load a block configuration from file.
     */
    public Optional<BlockConfig> loadBlockConfig(Material material) {
        try {
            File file = getConfigFile(material);
            JsonObject json = FileManager.readJsonFile(file);

            if (json == null) {
                return Optional.empty();
            }

            return Optional.of(BlockConfigSerializer.deserialize(json));
        } catch (Exception e) {
            Logger.warn("Error loading block config for " + material.name() + ": " + e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Delete a block configuration file.
     */
    public boolean deleteBlockConfig(Material material) {
        try {
            File file = getConfigFile(material);
            boolean success = FileManager.deleteFile(file);

            if (success) {
                Logger.success("Deleted block config: " + material.name());
            }

            return success;
        } catch (Exception e) {
            Logger.error("Error deleting block config: " + e.getMessage());
            return false;
        }
    }

    /**
     * Check if a block configuration exists.
     */
    public boolean configExists(Material material) {
        return getConfigFile(material).exists();
    }

    private File getConfigFile(Material material) {
        return new File(blocksFolder, material.name().toLowerCase() + ".json");
    }
}
