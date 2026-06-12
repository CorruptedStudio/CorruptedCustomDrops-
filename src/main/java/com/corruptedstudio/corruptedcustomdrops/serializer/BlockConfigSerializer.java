package com.corruptedstudio.corruptedcustomdrops.serializer;

import com.corruptedstudio.corruptedcustomdrops.model.*;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class BlockConfigSerializer {

    /**
     * Serialize a BlockConfig to JSON.
     */
    public static JsonObject serialize(BlockConfig config) {
        JsonObject json = new JsonObject();

        json.addProperty("material", config.getMaterial().name());
        json.addProperty("natural-drops", config.isNaturalDropsEnabled());
        json.addProperty("silk-touch", config.isSilkTouchEnabled());
        json.addProperty("drop-mode", config.getDropMode().name());
        json.addProperty("min-xp", config.getMinXp());
        json.addProperty("max-xp", config.getMaxXp());

        // Serialize drops
        JsonArray dropsArray = new JsonArray();
        for (CustomDrop drop : config.getCustomDrops()) {
            dropsArray.add(serializeCustomDrop(drop));
        }
        json.add("drops", dropsArray);

        return json;
    }

    /**
     * Deserialize JSON to BlockConfig.
     */
    public static BlockConfig deserialize(JsonObject json) {
        String materialName = json.get("material").getAsString().toUpperCase();
        Material material = Material.valueOf(materialName);

        boolean naturalDrops = json.has("natural-drops") ? json.get("natural-drops").getAsBoolean() : true;
        boolean silkTouch = json.has("silk-touch") ? json.get("silk-touch").getAsBoolean() : false;
        DropMode dropMode = DropMode.fromString(json.has("drop-mode") ? json.get("drop-mode").getAsString() : "DROP_ALL");
        int minXp = json.has("min-xp") ? json.get("min-xp").getAsInt() : 0;
        int maxXp = json.has("max-xp") ? json.get("max-xp").getAsInt() : minXp;

        List<CustomDrop> drops = new ArrayList<>();
        if (json.has("drops") && json.get("drops").isJsonArray()) {
            for (var element : json.getAsJsonArray("drops")) {
                if (element.isJsonObject()) {
                    drops.add(deserializeCustomDrop(element.getAsJsonObject()));
                }
            }
        }

        return new BlockConfig(material, naturalDrops, silkTouch, dropMode, minXp, maxXp, drops);
    }

    private static JsonObject serializeCustomDrop(CustomDrop drop) {
        JsonObject json = new JsonObject();

        json.addProperty("id", drop.getId().toString());
        json.addProperty("enabled", drop.isEnabled());
        json.addProperty("chance", drop.getChance());
        json.addProperty("amount-mode", drop.getAmountMode().name());
        json.addProperty("fixed-amount", drop.getFixedAmount());
        json.addProperty("min-amount", drop.getMinAmount());
        json.addProperty("max-amount", drop.getMaxAmount());
        json.addProperty("command", drop.getCommand());

        // Serialize item
        json.add("item", ItemStackSerializer.serialize(drop.getItem()));

        return json;
    }

    private static CustomDrop deserializeCustomDrop(JsonObject json) {
        UUID id = UUID.fromString(json.get("id").getAsString());
        boolean enabled = json.has("enabled") ? json.get("enabled").getAsBoolean() : true;
        double chance = json.has("chance") ? json.get("chance").getAsDouble() : 50.0;
        AmountMode amountMode = AmountMode.fromString(json.has("amount-mode") ? json.get("amount-mode").getAsString() : "FIXED");
        int fixedAmount = json.has("fixed-amount") ? json.get("fixed-amount").getAsInt() : 1;
        int minAmount = json.has("min-amount") ? json.get("min-amount").getAsInt() : 1;
        int maxAmount = json.has("max-amount") ? json.get("max-amount").getAsInt() : 1;
        String command = json.has("command") ? json.get("command").getAsString() : "";

        ItemStack item = ItemStackSerializer.deserialize(json.getAsJsonObject("item"));

        return new CustomDrop(id, item, chance, amountMode, fixedAmount, minAmount, maxAmount, command, enabled);
    }
}
