package com.corruptedstudio.corruptedcustomdrops.storage;

import com.corruptedstudio.corruptedcustomdrops.util.Logger;
import com.google.gson.JsonObject;
import com.google.gson.GsonBuilder;
import com.google.gson.Gson;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class FileManager {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final DateTimeFormatter BACKUP_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

    /**
     * Write JSON to file with pretty printing.
     */
    public static boolean writeJsonFile(File file, JsonObject json) {
        try {
            // Ensure parent directories exist
            file.getParentFile().mkdirs();

            // Create backup if file exists
            if (file.exists()) {
                createBackup(file);
            }

            // Write file
            try (FileWriter writer = new FileWriter(file)) {
                GSON.toJson(json, writer);
            }

            return true;
        } catch (IOException e) {
            Logger.error("Failed to write file " + file.getName() + ": " + e.getMessage());
            return false;
        }
    }

    /**
     * Read JSON from file.
     */
    public static JsonObject readJsonFile(File file) {
        try {
            if (!file.exists()) {
                return null;
            }

            String content = new String(Files.readAllBytes(Paths.get(file.getAbsolutePath())));
            return com.google.gson.JsonParser.parseString(content).getAsJsonObject();
        } catch (IOException e) {
            Logger.error("Failed to read file " + file.getName() + ": " + e.getMessage());
            return null;
        }
    }

    /**
     * Create backup of file before overwriting.
     */
    private static void createBackup(File originalFile) {
        try {
            String timestamp = LocalDateTime.now().format(BACKUP_FORMAT);
            String backupName = originalFile.getName() + ".backup." + timestamp;
            File backupDir = new File(originalFile.getParent(), ".backups");
            backupDir.mkdirs();

            File backupFile = new File(backupDir, backupName);
            Files.copy(Paths.get(originalFile.getAbsolutePath()), Paths.get(backupFile.getAbsolutePath()));

            Logger.debug("Created backup: " + backupFile.getName());
        } catch (IOException e) {
            Logger.warn("Failed to create backup: " + e.getMessage());
        }
    }

    /**
     * Delete file safely.
     */
    public static boolean deleteFile(File file) {
        if (!file.exists()) {
            return false;
        }

        try {
            // Backup before deletion
            createBackup(file);
            return file.delete();
        } catch (Exception e) {
            Logger.error("Failed to delete file " + file.getName() + ": " + e.getMessage());
            return false;
        }
    }

    /**
     * Check if directory is empty.
     */
    public static boolean isDirectoryEmpty(File directory) {
        if (!directory.isDirectory()) {
            return false;
        }
        File[] files = directory.listFiles();
        return files == null || files.length == 0;
    }

    /**
     * Get all JSON files in directory.
     */
    public static File[] getJsonFiles(File directory) {
        if (!directory.exists()) {
            return new File[0];
        }
        return directory.listFiles((dir, name) -> name.endsWith(".json"));
    }
}
