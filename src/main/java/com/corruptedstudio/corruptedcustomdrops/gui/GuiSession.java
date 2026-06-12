package com.corruptedstudio.corruptedcustomdrops.gui;

import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

public final class GuiSession {

    private final Player player;
    private final Map<String, Object> sessionData;

    public GuiSession(Player player) {
        this.player = player;
        this.sessionData = new HashMap<>();
    }

    public Player getPlayer() {
        return player;
    }

    public Object getData(String key) {
        return sessionData.get(key);
    }

    public void setData(String key, Object value) {
        sessionData.put(key, value);
    }

    public void clear() {
        sessionData.clear();
    }
}
