/*
 * Copyright (C) 2026 The Debugify Contributors
 *
 * SPDX-License-Identifier: LGPL-3.0-or-later
 */
package dev.isxander.debugify.client.fixes.mc238293;

import dev.isxander.debugify.client.mixins.basic.mc238293.ILivingEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class ShieldStateManager {
    private static final int IDLE_USE_TIME = 72_000;
    private static final Map<UUID, Integer> SHIELD_USE_TICKS = new HashMap<>();

    private ShieldStateManager() {
    }

    public static void tick() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            SHIELD_USE_TICKS.clear();
            return;
        }

        Set<UUID> present = new HashSet<>();
        for (Player player : minecraft.level.players()) {
            UUID uuid = player.getUUID();
            present.add(uuid);

            if (isUsingShieldItem(player)) {
                SHIELD_USE_TICKS.merge(uuid, 1, Integer::sum);
            } else {
                SHIELD_USE_TICKS.remove(uuid);
            }
        }

        SHIELD_USE_TICKS.keySet().retainAll(present);
    }

    public static void syncRemoteShieldUse() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }

        for (Player player : minecraft.level.players()) {
            if (player == minecraft.player || !isUsingShield(player)) {
                continue;
            }

            ((ILivingEntity) player).debugify$setActiveItem(player.getItemInHand(player.getUsedItemHand()));
            ((ILivingEntity) player).debugify$setItemUseTime(IDLE_USE_TIME - shieldUseTicks(player));
        }
    }

    public static boolean isUsingShield(Player player) {
        return SHIELD_USE_TICKS.getOrDefault(player.getUUID(), 0) > 0;
    }

    private static int shieldUseTicks(Player player) {
        return SHIELD_USE_TICKS.getOrDefault(player.getUUID(), 0);
    }

    private static boolean isUsingShieldItem(Player player) {
        return player.isUsingItem()
                && (player.getItemInHand(player.getUsedItemHand()).is(Items.SHIELD) || isHoldingUsableShield(player));
    }

    private static boolean isHoldingUsableShield(Player player) {
        ItemStack mainHand = player.getMainHandItem();
        boolean holdingShield = mainHand.is(Items.SHIELD) || player.getOffhandItem().is(Items.SHIELD);
        return holdingShield && (mainHand.is(Items.SHIELD) || mainHand.getUseDuration(player) == 0);
    }
}
