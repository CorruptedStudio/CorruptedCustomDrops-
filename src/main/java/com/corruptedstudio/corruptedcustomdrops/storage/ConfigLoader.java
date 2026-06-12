package com.corruptedstudio.corruptedcustomdrops.storage;

import com.corruptedstudio.corruptedcustomdrops.model.*;
import com.corruptedstudio.corruptedcustomdrops.util.Logger;
import com.google.gson.*;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;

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

            String entityName = root.get("entity").getAsString().toUpperCase();
            EntityType entityType = EntityType.valueOf(entityName);

            boolean naturalDrops = root.has("natural-drops") ? root.get("natural-drops").getAsBoolean() : true;
            DropMode dropMode = DropMode.fromString(root.has("drop-mode") ? root.get("drop-mode").getAsString() : "DROP_ALL");
            int minXp = root.has("min-xp") ? root.get("min-xp").getAsInt() : 0;
            int maxXp = root.has("max-xp") ? root.get("max-xp").getAsInt() : minXp;

            List<CustomDrop> drops = new ArrayList<>();
            if (root.has("drops") && root.get("drops").isJsonArray()) {
                drops = parseDrops(root.getAsJsonArray("drops"));
            }

            return Optional.of(new MobConfig(entityType, naturalDrops, dropMode, minXp, maxXp, drops));
        } catch (Exception e) {
            Logger.warn("Error loading mob config from " + file.getName() + ": " + e.getMessage());
            return Optional.empty();
        }
    }

    public Optional<BlockConfig> loadBlockConfig() {
        try {
            loadJsonFile();
            if (root == null) return Optional.empty();

            String materialName = root.get("material").getAsString().toUpperCase();
            Material material = Material.valueOf(materialName);

            boolean naturalDrops = root.has("natural-drops") ? root.get("natural-drops").getAsBoolean() : true;
            boolean silkTouch = root.has("silk-touch") ? root.get("silk-touch").getAsBoolean() : false;
            DropMode dropMode = DropMode.fromString(root.has("drop-mode") ? root.get("drop-mode").getAsString() : "DROP_ALL");
            int minXp = root.has("min-xp") ? root.get("min-xp").getAsInt() : 0;
            int maxXp = root.has("max-xp") ? root.get("max-xp").getAsInt() : minXp;

            List<CustomDrop> drops = new ArrayList<>();
            if (root.has("drops") && root.get("drops").isJsonArray()) {
                drops = parseDrops(root.getAsJsonArray("drops"));
            }

            return Optional.of(new BlockConfig(material, naturalDrops, silkTouch, dropMode, minXp, maxXp, drops));
        } catch (Exception e) {
            Logger.warn("Error loading block config from " + file.getName() + ": " + e.getMessage());
            return Optional.empty();
        }
    }

    private List<CustomDrop> parseDrops(JsonArray dropsArray) {
        List<CustomDrop> drops = new ArrayList<>();
        for (JsonElement element : dropsArray) {
            if (!element.isJsonObject()) continue;
            JsonObject dropObj = element.getAsJsonObject();

            try {
                UUID id = UUID.fromString(dropObj.get("id").getAsString());
                double chance = dropObj.has("chance") ? dropObj.get("chance").getAsDouble() : 50.0;
                AmountMode amountMode = AmountMode.fromString(dropObj.has("amount-mode") ? dropObj.get("amount-mode").getAsString() : "FIXED");
                int fixedAmount = dropObj.has("fixed-amount") ? dropObj.get("fixed-amount").getAsInt() : 1;
                int minAmount = dropObj.has("min-amount") ? dropObj.get("min-amount").getAsInt() : 1;
                int maxAmount = dropObj.has("max-amount") ? dropObj.get("max-amount").getAsInt() : 1;
                String command = dropObj.has("command") ? dropObj.get("command").getAsString() : "";
                boolean enabled = dropObj.has("enabled") ? dropObj.get("enabled").getAsBoolean() : true;

                // Parse ItemStack (placeholder - will be extended in Phase 4)
                ItemStack item = new ItemStack(Material.PAPER);

                CustomDrop drop = new CustomDrop(id, item, chance, amountMode, fixedAmount, minAmount, maxAmount, command, enabled);
                drops.add(drop);
            } catch (Exception e) {
                Logger.warn("Failed to parse drop: " + e.getMessage());
            }
        }
        return drops;
    }

    private void loadJsonFile() throws IOException {
        String content = new String(Files.readAllBytes(Paths.get(file.getAbsolutePath())));
        root = JsonParser.parseString(content).getAsJsonObject();
    }
}
