package com.corruptedstudio.corruptedcustomdrops.model;

import org.bukkit.inventory.ItemStack;
import java.util.UUID;

public final class CustomDrop {

    private final UUID id;
    private final ItemStack item;
    private final double chance;
    private final AmountMode amountMode;
    private final int fixedAmount;
    private final int minAmount;
    private final int maxAmount;
    private final String command;
    private final boolean enabled;

    public CustomDrop(
            UUID id,
            ItemStack item,
            double chance,
            AmountMode amountMode,
            int fixedAmount,
            int minAmount,
            int maxAmount,
            String command,
            boolean enabled
    ) {
        this.id = id;
        this.item = item;
        this.chance = Math.max(0, Math.min(100, chance));
        this.amountMode = amountMode;
        this.fixedAmount = Math.max(1, fixedAmount);
        this.minAmount = Math.max(1, minAmount);
        this.maxAmount = Math.max(this.minAmount, maxAmount);
        this.command = command != null ? command : "";
        this.enabled = enabled;
    }

    public UUID getId() {
        return id;
    }

    public ItemStack getItem() {
        return item.clone();
    }

    public double getChance() {
        return chance;
    }

    public AmountMode getAmountMode() {
        return amountMode;
    }

    public int getFixedAmount() {
        return fixedAmount;
    }

    public int getMinAmount() {
        return minAmount;
    }

    public int getMaxAmount() {
        return maxAmount;
    }

    public String getCommand() {
        return command;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public int getRandomAmount() {
        if (amountMode == AmountMode.FIXED) {
            return fixedAmount;
        }
        return minAmount + (int) (Math.random() * (maxAmount - minAmount + 1));
    }
}
