package com.corruptedstudio.corruptedcustomdrops.storage;

import com.corruptedstudio.corruptedcustomdrops.model.BlockConfig;
import com.corruptedstudio.corruptedcustomdrops.model.MobConfig;
import com.corruptedstudio.corruptedcustomdrops.util.Constants;
import com.corruptedstudio.corruptedcustomdrops.util.Logger;
import org.bukkit.entity.EntityType;
import org.bukkit.Material;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class StorageManager {

    private final JavaPlugin plugin;
    private final File dataFolder;
    private final File mobsFolder;
    private final File blocksFolder;
    private final MobConfigStorage mobConfigStorage;
    private final BlockConfigStorage blockConfigStorage;
    private final Map<String, MobConfig> mobConfigs;
    private final Map<String, BlockConfig> blockConfigs;

    public StorageManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.dataFolder = new File(plugin.getDataFolder(), "");
        this.mobsFolder = new File(dataFolder, Constants.MOBS_FOLDER);
        this.blocksFolder = new File(dataFolder, Constants.BLOCKS_FOLDER);
        this.mobConfigStorage = new MobConfigStorage(mobsFolder);
        this.blockConfigStorage = new BlockConfigStorage(blocksFolder);
        this.mobConfigs = new HashMap<>();
        this.blockConfigs = new HashMap<>();
    }

    public void initialize() {
        // Create directories if they don't exist
        dataFolder.mkdirs();
        mobsFolder.mkdirs();
        blocksFolder.mkdirs();

        // Load all configurations
        loadAllConfigs();
    }

    public void shutdown() {
        mobConfigs.clear();
        blockConfigs.clear();
    }

    private void loadAllConfigs() {
        loadMobConfigs();
        loadBlockConfigs();
        Logger.info("&aLoaded " + mobConfigs.size() + " mob configs and " + blockConfigs.size() + " block configs");
    }

    private void loadMobConfigs() {
        if (!mobsFolder.exists()) return;

        File[] files = FileManager.getJsonFiles(mobsFolder);
        if (files == null) return;

        for (File file : files) {
            try {
                ConfigLoader loader = new ConfigLoader(file);
                Optional<MobConfig> config = loader.loadMobConfig();
                if (config.isPresent()) {
                    String key = config.get().getEntityType().name().toLowerCase();
                    mobConfigs.put(key, config.get());
                }
            } catch (Exception e) {
                Logger.warn("Failed to load mob config: " + file.getName() + " - " + e.getMessage());
            }
        }
    }

    private void loadBlockConfigs() {
        if (!blocksFolder.exists()) return;

        File[] files = FileManager.getJsonFiles(blocksFolder);
        if (files == null) return;

        for (File file : files) {
            try {
                ConfigLoader loader = new ConfigLoader(file);
                Optional<BlockConfig> config = loader.loadBlockConfig();
                if (config.isPresent()) {
                    String key = config.get().getMaterial().name().toLowerCase();
                    blockConfigs.put(key, config.get());
                }
            } catch (Exception e) {
                Logger.warn("Failed to load block config: " + file.getName() + " - " + e.getMessage());
            }
        }
    }

    // Mob Config Operations
    public Optional<MobConfig> getMobConfig(EntityType entityType) {
        return Optional.ofNullable(mobConfigs.get(entityType.name().toLowerCase()));
    }

    public boolean saveMobConfig(MobConfig config) {
        boolean success = mobConfigStorage.saveMobConfig(config);
        if (success) {
            mobConfigs.put(config.getEntityType().name().toLowerCase(), config);
        }
        return success;
    }

    public boolean deleteMobConfig(EntityType entityType) {
        boolean success = mobConfigStorage.deleteMobConfig(entityType);
        if (success) {
            mobConfigs.remove(entityType.name().toLowerCase());
        }
        return success;
    }

    public boolean mobConfigExists(EntityType entityType) {
        return mobConfigStorage.configExists(entityType);
    }

    // Block Config Operations
    public Optional<BlockConfig> getBlockConfig(Material material) {
        return Optional.ofNullable(blockConfigs.get(material.name().toLowerCase()));
    }

    public boolean saveBlockConfig(BlockConfig config) {
        boolean success = blockConfigStorage.saveBlockConfig(config);
        if (success) {
            blockConfigs.put(config.getMaterial().name().toLowerCase(), config);
        }
        return success;
    }

    public boolean deleteBlockConfig(Material material) {
        boolean success = blockConfigStorage.deleteBlockConfig(material);
        if (success) {
            blockConfigs.remove(material.name().toLowerCase());
        }
        return success;
    }

    public boolean blockConfigExists(Material material) {
        return blockConfigStorage.configExists(material);
    }

    // Read-only Access
    public Map<String, MobConfig> getAllMobConfigs() {
        return new HashMap<>(mobConfigs);
    }

    public Map<String, BlockConfig> getAllBlockConfigs() {
        return new HashMap<>(blockConfigs);
    }

    public File getMobsFolder() {
        return mobsFolder;
    }

    public File getBlocksFolder() {
        return blocksFolder;
    }

    public void reloadAll() {
        mobConfigs.clear();
        blockConfigs.clear();
        loadAllConfigs();
        Logger.success("Configuration reload complete");
    }
}
