package com.corruptedstudio.corruptedcustomdrops.service;

import com.corruptedstudio.corruptedcustomdrops.model.XpMode;
import org.bukkit.entity.Player;
import org.bukkit.World;

public final class XpService {

    /**
     * Award XP to player based on configured mode.
     */
    public static void awardXp(Player player, int xpAmount, XpMode mode) {
        if (xpAmount <= 0) {
            return;
        }

        switch (mode) {
            case DROP_XP_ORBS -> dropXpOrbs(player, xpAmount);
            case GIVE_XP_TO_PLAYER -> giveDirectXp(player, xpAmount);
        }
    }

    /**
     * Drop experience orbs at player location.
     */
    private static void dropXpOrbs(Player player, int xpAmount) {
        World world = player.getWorld();
        int orbSize = 50; // Standard XP orb size
        int orbsNeeded = xpAmount / orbSize;
        int remainder = xpAmount % orbSize;

        // Drop full orbs
        for (int i = 0; i < orbsNeeded; i++) {
            world.spawn(player.getLocation(), org.bukkit.entity.ExperienceOrb.class, orb -> {
                orb.setExperience(orbSize);
            });
        }

        // Drop remainder orb if needed
        if (remainder > 0) {
            world.spawn(player.getLocation(), org.bukkit.entity.ExperienceOrb.class, orb -> {
                orb.setExperience(remainder);
            });
        }
    }

    /**
     * Give XP directly to player.
     */
    private static void giveDirectXp(Player player, int xpAmount) {
        player.giveExp(xpAmount);
    }
}
