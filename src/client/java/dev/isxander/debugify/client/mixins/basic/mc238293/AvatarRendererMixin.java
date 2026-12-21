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
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@BugFix(id = "MC-238293", category = FixCategory.BASIC, env = BugFix.Env.CLIENT, description = "Remote players do not consistently display the shield blocking animation")
@Mixin(AvatarRenderer.class)
public class AvatarRendererMixin {
    @Inject(
            method = "getArmPose(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/client/model/HumanoidModel$ArmPose;",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void debugify$showRemoteShieldBlock(
            Avatar avatar,
            ItemStack stack,
            InteractionHand hand,
            CallbackInfoReturnable<HumanoidModel.ArmPose> cir
    ) {
        if (avatar == Minecraft.getInstance().player || !(avatar instanceof Player player)) {
            return;
        }

        if (stack.is(Items.SHIELD) && player.getUsedItemHand() == hand && ShieldStateManager.isUsingShield(player)) {
            cir.setReturnValue(HumanoidModel.ArmPose.BLOCK);
        }
    }
}
