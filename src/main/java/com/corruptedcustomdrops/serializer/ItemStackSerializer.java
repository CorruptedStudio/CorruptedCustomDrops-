package com.corruptedcustomdrops.serializer;

import org.bukkit.inventory.ItemStack;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;

public final class ItemStackSerializer {
    public String serialize(ItemStack itemStack) throws IOException {
        if (itemStack == null || itemStack.getType().isAir()) {
            throw new IOException("Cannot serialize an empty item.");
        }
        try (ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
             BukkitObjectOutputStream objectStream = new BukkitObjectOutputStream(byteStream)) {
            objectStream.writeObject(itemStack.clone());
            return Base64.getEncoder().encodeToString(byteStream.toByteArray());
        }
    }

    public ItemStack deserialize(String serialized) throws IOException, ClassNotFoundException {
        if (serialized == null || serialized.isBlank()) {
            throw new IOException("Missing serialized item data.");
        }
        byte[] data = Base64.getDecoder().decode(serialized);
        try (ByteArrayInputStream byteStream = new ByteArrayInputStream(data);
             BukkitObjectInputStream objectStream = new BukkitObjectInputStream(byteStream)) {
            Object value = objectStream.readObject();
            if (!(value instanceof ItemStack itemStack)) {
                throw new IOException("Serialized data did not contain an ItemStack.");
            }
            return itemStack;
        }
    }
}
