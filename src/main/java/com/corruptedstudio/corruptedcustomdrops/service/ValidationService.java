package com.corruptedstudio.corruptedcustomdrops.service;

import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import com.corruptedstudio.corruptedcustomdrops.model.AmountMode;
import com.corruptedstudio.corruptedcustomdrops.model.DropMode;
import com.corruptedstudio.corruptedcustomdrops.model.XpMode;

public final class ValidationService {

    /**
     * Validate that an entity type name is valid.
     */
    public static boolean isValidEntityType(String entityName) {
        try {
            EntityType.valueOf(entityName.toUpperCase());
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * Validate that a material name is valid.
     */
    public static boolean isValidMaterial(String materialName) {
        try {
            Material.valueOf(materialName.toUpperCase());
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * Validate that a drop mode is valid.
     */
    public static boolean isValidDropMode(String modeName) {
        try {
            DropMode.valueOf(modeName.toUpperCase());
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * Validate that an amount mode is valid.
     */
    public static boolean isValidAmountMode(String modeName) {
        try {
            AmountMode.valueOf(modeName.toUpperCase());
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * Validate that an XP mode is valid.
     */
    public static boolean isValidXpMode(String modeName) {
        try {
            XpMode.valueOf(modeName.toUpperCase());
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * Validate XP range.
     */
    public static boolean isValidXpRange(int minXp, int maxXp) {
        return minXp >= 0 && maxXp >= minXp;
    }

    /**
     * Validate chance percentage.
     */
    public static boolean isValidChance(double chance) {
        return chance >= 0 && chance <= 100;
    }

    /**
     * Validate amount value.
     */
    public static boolean isValidAmount(int amount) {
        return amount > 0 && amount <= 64;
    }

    /**
     * Validate amount range.
     */
    public static boolean isValidAmountRange(int minAmount, int maxAmount) {
        return minAmount > 0 && maxAmount >= minAmount && maxAmount <= 64;
    }
}
