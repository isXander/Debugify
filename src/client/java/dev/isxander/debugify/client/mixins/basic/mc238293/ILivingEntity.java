/*
 * Copyright (C) 2026 The Debugify Contributors
 *
 * SPDX-License-Identifier: LGPL-3.0-or-later
 */
package dev.isxander.debugify.client.mixins.basic.mc238293;

import net.minecraft.world.item.ItemStack;

public interface ILivingEntity {
    void debugify$setActiveItem(ItemStack stack);

    void debugify$setItemUseTime(int time);
}
