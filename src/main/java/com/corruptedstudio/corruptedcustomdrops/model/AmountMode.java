package com.corruptedstudio.corruptedcustomdrops.model;

public enum AmountMode {
    FIXED("Fixed amount"),
    RANGE("Random amount in range");

    private final String description;

    AmountMode(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public static AmountMode fromString(String value) {
        try {
            return AmountMode.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            return FIXED;
        }
    }
}
