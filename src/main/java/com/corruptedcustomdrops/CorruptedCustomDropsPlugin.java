package com.corruptedcustomdrops;

import com.corruptedcustomdrops.command.CcdCommand;
import com.corruptedcustomdrops.gui.ChatPromptManager;
import com.corruptedcustomdrops.gui.GuiManager;
import com.corruptedcustomdrops.listener.BlockDropListener;
import com.corruptedcustomdrops.listener.MobDropListener;
import com.corruptedcustomdrops.serializer.ItemStackSerializer;
import com.corruptedcustomdrops.service.DropService;
import com.corruptedcustomdrops.storage.DropConfigStorage;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class CorruptedCustomDropsPlugin extends JavaPlugin {
    private DropConfigStorage storage;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        saveResource("README.md", false);

        ItemStackSerializer serializer = new ItemStackSerializer();
        storage = new DropConfigStorage(this);
        storage.loadAll();

        DropService dropService = new DropService(this, serializer);
        ChatPromptManager prompts = new ChatPromptManager(this);
        GuiManager guiManager = new GuiManager(this, storage, serializer, prompts);

        getServer().getPluginManager().registerEvents(new MobDropListener(storage, dropService), this);
        getServer().getPluginManager().registerEvents(new BlockDropListener(storage, dropService), this);
        getServer().getPluginManager().registerEvents(prompts, this);
        getServer().getPluginManager().registerEvents(guiManager, this);

        CcdCommand ccdCommand = new CcdCommand(storage, guiManager);
        PluginCommand command = getCommand("ccd");
        if (command == null) {
            throw new IllegalStateException("Command ccd is missing from plugin.yml.");
        }
        command.setExecutor(ccdCommand);
        command.setTabCompleter(ccdCommand);

        getLogger().info("CorruptedCustomDrops enabled with " + storage.mobs().size() + " mob configs and " + storage.blocks().size() + " block configs.");
    }

    @Override
    public void onDisable() {
        if (storage != null) {
            storage.saveAll();
        }
    }
}
