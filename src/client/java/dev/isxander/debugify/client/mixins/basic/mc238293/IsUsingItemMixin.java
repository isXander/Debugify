/*
 * Copyright (C) 2026 The Debugify Contributors
 *
 * Adapted from Walksy/ShieldFixes (MIT); see LICENSES/Walksy-ShieldFixes-MIT.txt.
 * SPDX-License-Identifier: LGPL-3.0-or-later
 */
package dev.isxander.debugify.client.mixins.basic.mc238293;

import dev.isxander.debugify.client.fixes.mc238293.ShieldStateManager;
import dev.isxander.debugify.fixes.BugFix;
import dev.isxander.debugify.fixes.FixCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.conditional.IsUsingItem;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@BugFix(id = "MC-238293", category = FixCategory.BASIC, env = BugFix.Env.CLIENT, description = "Remote players do not consistently display the shield blocking animation")
@Mixin(IsUsingItem.class)
public class IsUsingItemMixin {
    @Inject(method = "get", at = @At("HEAD"), cancellable = true)
    private static void debugify$useRemoteShieldState(
            ItemStack itemStack,
            ClientLevel level,
            LivingEntity owner,
            int seed,
            ItemDisplayContext displayContext,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (owner == Minecraft.getInstance().player || !itemStack.is(Items.SHIELD)) {
            return;
        }

        if (owner instanceof Player player) {
            cir.setReturnValue(ShieldStateManager.isUsingShield(player));
        }
    }
}
