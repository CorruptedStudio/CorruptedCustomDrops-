package com.corruptedstudio.corruptedcustomdrops.service;

import com.corruptedstudio.corruptedcustomdrops.model.CustomDrop;
import com.corruptedstudio.corruptedcustomdrops.model.DropMode;
import org.bukkit.inventory.ItemStack;

import java.util.*;

public final class DropService {

    /**
     * Calculate which drops should occur based on drop mode and chances.
     */
    public static List<CustomDrop> calculateDrops(List<CustomDrop> enabledDrops, DropMode mode) {
        List<CustomDrop> resultDrops = new ArrayList<>();

        switch (mode) {
            case DROP_ALL -> resultDrops.addAll(dropAll(enabledDrops));
            case PER_ITEM_CHANCE -> resultDrops.addAll(perItemChance(enabledDrops));
            case RANDOM_PERCENTAGE -> {
                CustomDrop drop = randomPercentage(enabledDrops);
                if (drop != null) {
                    resultDrops.add(drop);
                }
            }
        }

        return resultDrops;
    }

    /**
     * DROP_ALL: All drops that pass their chance check are included.
     */
    private static List<CustomDrop> dropAll(List<CustomDrop> drops) {
        List<CustomDrop> result = new ArrayList<>();
        for (CustomDrop drop : drops) {
            if (Math.random() * 100 <= drop.getChance()) {
                result.add(drop);
            }
        }
        return result;
    }

    /**
     * PER_ITEM_CHANCE: Each item independently rolls against its chance.
     */
    private static List<CustomDrop> perItemChance(List<CustomDrop> drops) {
        List<CustomDrop> result = new ArrayList<>();
        for (CustomDrop drop : drops) {
            if (Math.random() * 100 <= drop.getChance()) {
                result.add(drop);
            }
        }
        return result;
    }

    /**
     * RANDOM_PERCENTAGE: Select one item based on chance pool. 
     * Total chances are normalized to 100%.
     */
    private static CustomDrop randomPercentage(List<CustomDrop> drops) {
        if (drops.isEmpty()) {
            return null;
        }

        double totalChance = drops.stream().mapToDouble(CustomDrop::getChance).sum();
        if (totalChance <= 0) {
            return null;
        }

        double roll = Math.random() * 100;
        double accumulated = 0;

        for (CustomDrop drop : drops) {
            double normalizedChance = (drop.getChance() / totalChance) * 100;
            accumulated += normalizedChance;

            if (roll <= accumulated) {
                return drop;
            }
        }

        // Fallback to last item if rounding errors occur
        return drops.get(drops.size() - 1);
    }

    /**
     * Generate drops as ItemStacks with proper amounts.
     */
    public static List<ItemStack> generateDropItems(List<CustomDrop> dropsToProcess) {
        List<ItemStack> items = new ArrayList<>();

        for (CustomDrop drop : dropsToProcess) {
            int amount = drop.getRandomAmount();
            ItemStack item = drop.getItem().clone();
            item.setAmount(amount);
            items.add(item);
        }

        return items;
    }
}
