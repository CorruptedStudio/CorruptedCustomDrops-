package com.corruptedcustomdrops.model;

import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public final class CustomDrop {
    private String id = UUID.randomUUID().toString();
    private boolean enabled = true;
    private String serializedItem;
    private double chancePercent = 100.0D;
    private AmountMode amountMode = AmountMode.FIXED;
    private int fixedAmount = 1;
    private int minAmount = 1;
    private int maxAmount = 1;
    private String command;

    public String getId() {
        return id;
    }

    public void ensureId() {
        if (id == null || id.isBlank()) {
            id = UUID.randomUUID().toString();
        }
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getSerializedItem() {
        return serializedItem;
    }

    public void setSerializedItem(String serializedItem) {
        this.serializedItem = serializedItem;
    }

    public double getChancePercent() {
        return chancePercent;
    }

    public void setChancePercent(double chancePercent) {
        this.chancePercent = Math.max(0.0D, Math.min(100.0D, chancePercent));
    }

    public AmountMode getAmountMode() {
        return amountMode == null ? AmountMode.FIXED : amountMode;
    }

    public void setAmountMode(AmountMode amountMode) {
        this.amountMode = amountMode == null ? AmountMode.FIXED : amountMode;
    }

    public int getFixedAmount() {
        return Math.max(1, fixedAmount);
    }

    public void setFixedAmount(int fixedAmount) {
        this.fixedAmount = Math.max(1, fixedAmount);
    }

    public int getMinAmount() {
        return Math.max(1, minAmount);
    }

    public void setMinAmount(int minAmount) {
        this.minAmount = Math.max(1, minAmount);
    }

    public int getMaxAmount() {
        return Math.max(getMinAmount(), maxAmount);
    }

    public void setMaxAmount(int maxAmount) {
        this.maxAmount = Math.max(1, maxAmount);
    }

    public String getCommand() {
        return command;
    }

    public void setCommand(String command) {
        this.command = command == null || command.isBlank() ? null : command.trim();
    }

    public int rollAmount() {
        if (getAmountMode() == AmountMode.FIXED) {
            return getFixedAmount();
        }
        return ThreadLocalRandom.current().nextInt(getMinAmount(), getMaxAmount() + 1);
    }

    public boolean rollsChance() {
        return ThreadLocalRandom.current().nextDouble(100.0D) < getChancePercent();
    }
}
