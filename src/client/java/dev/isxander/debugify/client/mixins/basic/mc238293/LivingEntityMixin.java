/*
 * Copyright (C) 2026 The Debugify Contributors
 *
 * Adapted from Walksy/ShieldFixes (MIT); see LICENSES/Walksy-ShieldFixes-MIT.txt.
 * SPDX-License-Identifier: LGPL-3.0-or-later
 */
package dev.isxander.debugify.client.mixins.basic.mc238293;

import dev.isxander.debugify.fixes.BugFix;
import dev.isxander.debugify.fixes.FixCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@BugFix(id = "MC-238293", category = FixCategory.BASIC, env = BugFix.Env.CLIENT, description = "Remote players do not consistently display the shield blocking animation")
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin implements ILivingEntity {
    @Shadow
    protected ItemStack useItem;

    @Shadow
    protected int useItemRemaining;

    @Override
    public void debugify$setActiveItem(ItemStack stack) {
        this.useItem = stack;
    }

    @Override
    public void debugify$setItemUseTime(int time) {
        this.useItemRemaining = time;
    }
}
