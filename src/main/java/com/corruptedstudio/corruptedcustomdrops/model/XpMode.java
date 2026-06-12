package com.corruptedstudio.corruptedcustomdrops.model;

public enum XpMode {
    DROP_XP_ORBS("Drop experience orbs"),
    GIVE_XP_TO_PLAYER("Give XP directly to player");

    private final String description;

    XpMode(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public static XpMode fromString(String value) {
        try {
            return XpMode.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            return DROP_XP_ORBS;
        }
    }
}
