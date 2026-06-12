package com.corruptedcustomdrops.storage;

import com.corruptedcustomdrops.model.BlockDropConfig;
import com.corruptedcustomdrops.model.MobDropConfig;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.logging.Level;

public final class DropConfigStorage {
    private final JavaPlugin plugin;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private final Path mobsPath;
    private final Path blocksPath;
    private final Map<EntityType, MobDropConfig> mobs = new HashMap<>();
    private final Map<Material, BlockDropConfig> blocks = new HashMap<>();

    public DropConfigStorage(JavaPlugin plugin) {
        this.plugin = plugin;
        Path dataPath = plugin.getDataFolder().toPath();
        this.mobsPath = dataPath.resolve("mobs");
        this.blocksPath = dataPath.resolve("blocks");
    }

    public void loadAll() {
        ensureDirectories();
        mobs.clear();
        blocks.clear();
        loadMobs();
        loadBlocks();
    }

    public void saveAll() {
        mobs.values().forEach(this::saveMob);
        blocks.values().forEach(this::saveBlock);
    }

    public Optional<MobDropConfig> findMob(EntityType entityType) {
        return Optional.ofNullable(mobs.get(entityType));
    }

    public Optional<BlockDropConfig> findBlock(Material material) {
        return Optional.ofNullable(blocks.get(material));
    }

    public Collection<MobDropConfig> mobs() {
        return Collections.unmodifiableCollection(mobs.values());
    }

    public Collection<BlockDropConfig> blocks() {
        return Collections.unmodifiableCollection(blocks.values());
    }

    public MobDropConfig createMob(EntityType entityType) {
        MobDropConfig config = new MobDropConfig(entityType);
        mobs.put(entityType, config);
        saveMob(config);
        return config;
    }

    public BlockDropConfig createBlock(Material material) {
        BlockDropConfig config = new BlockDropConfig(material);
        blocks.put(material, config);
        saveBlock(config);
        return config;
    }

    public void saveMob(MobDropConfig config) {
        if (config == null || config.getEntityType() == null) {
            return;
        }
        write(mobsPath.resolve(fileName(config.key())), config);
        mobs.put(config.getEntityType(), config);
    }

    public void saveBlock(BlockDropConfig config) {
        if (config == null || config.getMaterial() == null) {
            return;
        }
        write(blocksPath.resolve(fileName(config.key())), config);
        blocks.put(config.getMaterial(), config);
    }

    public boolean removeMob(EntityType entityType) {
        mobs.remove(entityType);
        return delete(mobsPath.resolve(fileName(entityType.name().toLowerCase(Locale.ROOT))));
    }

    public boolean removeBlock(Material material) {
        blocks.remove(material);
        return delete(blocksPath.resolve(fileName(material.name().toLowerCase(Locale.ROOT))));
    }

    private void ensureDirectories() {
        try {
            Files.createDirectories(mobsPath);
            Files.createDirectories(blocksPath);
        } catch (IOException exception) {
            throw new IllegalStateException("Could not create CorruptedCustomDrops data folders.", exception);
        }
    }

    private void loadMobs() {
        readJsonFiles(mobsPath).forEach(path -> {
            try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                MobDropConfig config = gson.fromJson(reader, MobDropConfig.class);
                if (config == null || config.getEntityType() == null || !config.getEntityType().isAlive()) {
                    warnInvalid(path, "missing or invalid entityType");
                    return;
                }
                mobs.put(config.getEntityType(), config);
            } catch (IOException | JsonParseException exception) {
                warnInvalid(path, exception.getMessage());
            }
        });
    }

    private void loadBlocks() {
        readJsonFiles(blocksPath).forEach(path -> {
            try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                BlockDropConfig config = gson.fromJson(reader, BlockDropConfig.class);
                if (config == null || config.getMaterial() == null || !config.getMaterial().isBlock()) {
                    warnInvalid(path, "missing or invalid material");
                    return;
                }
                blocks.put(config.getMaterial(), config);
            } catch (IOException | JsonParseException exception) {
                warnInvalid(path, exception.getMessage());
            }
        });
    }

    private Collection<Path> readJsonFiles(Path directory) {
        try (var stream = Files.list(directory)) {
            return stream
                    .filter(path -> Files.isRegularFile(path) && path.getFileName().toString().endsWith(".json"))
                    .sorted(Comparator.comparing(path -> path.getFileName().toString()))
                    .toList();
        } catch (IOException exception) {
            plugin.getLogger().log(Level.WARNING, "Could not read " + directory, exception);
            return Collections.emptyList();
        }
    }

    private void write(Path path, Object value) {
        try {
            Files.createDirectories(path.getParent());
            try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                gson.toJson(value, writer);
            }
        } catch (IOException exception) {
            plugin.getLogger().log(Level.SEVERE, "Could not save " + path.getFileName(), exception);
        }
    }

    private boolean delete(Path path) {
        try {
            return Files.deleteIfExists(path);
        } catch (IOException exception) {
            plugin.getLogger().log(Level.WARNING, "Could not delete " + path.getFileName(), exception);
            return false;
        }
    }

    private void warnInvalid(Path path, String reason) {
        if (plugin.getConfig().getBoolean("log-invalid-files", true)) {
            plugin.getLogger().warning("Skipping invalid drop config " + path.getFileName() + ": " + reason);
        }
    }

    private String fileName(String key) {
        return key.toLowerCase(Locale.ROOT) + ".json";
    }
}
