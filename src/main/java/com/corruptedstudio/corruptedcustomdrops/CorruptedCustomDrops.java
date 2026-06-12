package com.corruptedstudio.corruptedcustomdrops;

import com.corruptedstudio.corruptedcustomdrops.command.CommandHandler;
import com.corruptedstudio.corruptedcustomdrops.listener.BlockBreakListener;
import com.corruptedstudio.corruptedcustomdrops.listener.EntityDeathListener;
import com.corruptedstudio.corruptedcustomdrops.listener.InventoryClickListener;
import com.corruptedstudio.corruptedcustomdrops.serializer.ItemStackSerializer;
import com.corruptedstudio.corruptedcustomdrops.storage.StorageManager;
import com.corruptedstudio.corruptedcustomdrops.gui.GuiManager;
import com.corruptedstudio.corruptedcustomdrops.util.Logger;
import org.bukkit.plugin.java.JavaPlugin;

public class CorruptedCustomDrops extends JavaPlugin {

    private static CorruptedCustomDrops instance;
    private StorageManager storageManager;
    private GuiManager guiManager;
    private CommandHandler commandHandler;

    @Override
    public void onEnable() {
        instance = this;
        Logger.setPlugin(this);
        ItemStackSerializer.setPlugin(this);
        
        Logger.info("&b===================================================");
        Logger.info("&eCorruptedCustomDrops&b v" + getDescription().getVersion());
        Logger.info("&b===================================================");

        // Initialize storage
        this.storageManager = new StorageManager(this);
        storageManager.initialize();
        Logger.success("Storage initialized");

        // Initialize GUI system
        this.guiManager = new GuiManager(this);
        Logger.success("GUI system initialized");

        // Register listeners
        getServer().getPluginManager().registerEvents(new EntityDeathListener(storageManager), this);
        getServer().getPluginManager().registerEvents(new BlockBreakListener(storageManager), this);
        getServer().getPluginManager().registerEvents(new InventoryClickListener(guiManager), this);
        Logger.success("Listeners registered");

        // Register commands
        this.commandHandler = new CommandHandler(this, storageManager, guiManager);
        getCommand("ccd").setExecutor(commandHandler);
        getCommand("ccd").setTabCompleter(commandHandler);
        Logger.success("Commands registered");

        Logger.info("&b===================================================");
        Logger.info("&aPlugin loaded successfully!");
        Logger.info("&b===================================================");
    }

    @Override
    public void onDisable() {
        if (storageManager != null) {
            storageManager.shutdown();
        }
        Logger.info("&cCorruptedCustomDrops disabled");
    }

    public static CorruptedCustomDrops getInstance() {
        return instance;
    }

    public StorageManager getStorageManager() {
        return storageManager;
    }

    public GuiManager getGuiManager() {
        return guiManager;
    }
}
