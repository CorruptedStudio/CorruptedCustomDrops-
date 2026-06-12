package com.corruptedstudio.corruptedcustomdrops.serializer;

import com.google.gson.*;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.NamespacedKey;
import org.bukkit.Material;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;

public final class ItemStackSerializer {

    private static JavaPlugin plugin;

    public static void setPlugin(JavaPlugin p) {
        plugin = p;
    }

    /**
     * Serialize an ItemStack to JSON, preserving all metadata.
     */
    public static JsonObject serialize(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) {
            return new JsonObject();
        }

        JsonObject json = new JsonObject();
        
        // Basic properties
        json.addProperty("material", item.getType().name());
        json.addProperty("amount", item.getAmount());
        json.addProperty("max-stack-size", item.getMaxStackSize());

        // Item meta (display name, lore, enchantments, etc.)
        if (item.hasItemMeta()) {
            ItemMeta meta = item.getItemMeta();
            JsonObject metaJson = serializeItemMeta(meta);
            json.add("meta", metaJson);
        }

        return json;
    }

    /**
     * Deserialize a JsonObject back to an ItemStack.
     */
    public static ItemStack deserialize(JsonObject json) {
        if (json == null || json.size() == 0) {
            return new ItemStack(Material.AIR);
        }

        try {
            String materialName = json.has("material") ? json.get("material").getAsString() : "AIR";
            Material material = Material.valueOf(materialName.toUpperCase());
            int amount = json.has("amount") ? json.get("amount").getAsInt() : 1;

            ItemStack item = new ItemStack(material, amount);

            // Restore item meta
            if (json.has("meta")) {
                ItemMeta meta = deserializeItemMeta(json.getAsJsonObject("meta"), item);
                if (meta != null) {
                    item.setItemMeta(meta);
                }
            }

            return item;
        } catch (IllegalArgumentException e) {
            return new ItemStack(Material.PAPER);
        }
    }

    private static JsonObject serializeItemMeta(ItemMeta meta) {
        JsonObject json = new JsonObject();

        // Display name
        if (meta.hasDisplayName()) {
            json.addProperty("display-name", meta.getDisplayName());
        }

        // Lore
        if (meta.hasLore() && !meta.getLore().isEmpty()) {
            JsonArray loreArray = new JsonArray();
            for (String line : meta.getLore()) {
                loreArray.add(line);
            }
            json.add("lore", loreArray);
        }

        // Custom model data
        if (meta.hasCustomModelData()) {
            json.addProperty("custom-model-data", meta.getCustomModelData());
        }

        // Enchantments
        if (!meta.getEnchants().isEmpty()) {
            JsonObject enchantsJson = new JsonObject();
            for (Map.Entry<Enchantment, Integer> entry : meta.getEnchants().entrySet()) {
                enchantsJson.addProperty(entry.getKey().getKey().asString(), entry.getValue());
            }
            json.add("enchantments", enchantsJson);
        }

        // Unbreakable flag
        if (meta.isUnbreakable()) {
            json.addProperty("unbreakable", true);
        }

        // Persistent data container
        if (meta.getPersistentDataContainer().getKeys().size() > 0) {
            JsonObject pdc = serializePersistentDataContainer(meta.getPersistentDataContainer());
            json.add("persistent-data", pdc);
        }

        return json;
    }

    private static ItemMeta deserializeItemMeta(JsonObject json, ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return null;
        }

        // Display name
        if (json.has("display-name")) {
            meta.setDisplayName(json.get("display-name").getAsString());
        }

        // Lore
        if (json.has("lore")) {
            List<String> lore = new ArrayList<>();
            for (JsonElement element : json.getAsJsonArray("lore")) {
                lore.add(element.getAsString());
            }
            meta.setLore(lore);
        }

        // Custom model data
        if (json.has("custom-model-data")) {
            meta.setCustomModelData(json.get("custom-model-data").getAsInt());
        }

        // Enchantments
        if (json.has("enchantments")) {
            JsonObject enchantsJson = json.getAsJsonObject("enchantments");
            for (String key : enchantsJson.keySet()) {
                try {
                    Enchantment enchantment = Enchantment.getByKey(NamespacedKey.fromString(key));
                    if (enchantment != null) {
                        int level = enchantsJson.get(key).getAsInt();
                        meta.addEnchant(enchantment, level, true);
                    }
                } catch (Exception ignored) {
                }
            }
        }

        // Unbreakable flag
        if (json.has("unbreakable")) {
            meta.setUnbreakable(json.get("unbreakable").getAsBoolean());
        }

        // Persistent data container
        if (json.has("persistent-data")) {
            deserializePersistentDataContainer(json.getAsJsonObject("persistent-data"), meta.getPersistentDataContainer());
        }

        return meta;
    }

    private static JsonObject serializePersistentDataContainer(PersistentDataContainer pdc) {
        JsonObject json = new JsonObject();
        
        for (NamespacedKey key : pdc.getKeys()) {
            try {
                Object value = pdc.get(key, PersistentDataType.STRING);
                if (value != null) {
                    json.addProperty(key.asString(), (String) value);
                }
            } catch (Exception e) {
                // Try other data types if needed
            }
        }

        return json;
    }

    private static void deserializePersistentDataContainer(JsonObject json, PersistentDataContainer pdc) {
        for (String key : json.keySet()) {
            try {
                NamespacedKey nsKey = NamespacedKey.fromString(key);
                if (nsKey != null) {
                    String value = json.get(key).getAsString();
                    pdc.set(nsKey, PersistentDataType.STRING, value);
                }
            } catch (Exception ignored) {
            }
        }
    }
}
