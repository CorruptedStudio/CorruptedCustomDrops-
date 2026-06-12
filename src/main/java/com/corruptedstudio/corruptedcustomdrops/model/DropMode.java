package com.corruptedstudio.corruptedcustomdrops.model;

public enum DropMode {
    DROP_ALL("Drop all configured items"),
    PER_ITEM_CHANCE("Each item rolls independently"),
    RANDOM_PERCENTAGE("One random item based on chance");

    private final String description;

    DropMode(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public static DropMode fromString(String value) {
        try {
            return DropMode.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            return DROP_ALL;
        }
    }
}
