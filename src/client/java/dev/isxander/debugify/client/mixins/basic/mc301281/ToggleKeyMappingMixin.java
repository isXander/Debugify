/*
 * Copyright (C) 2026 The Debugify Contributors
 *
 * SPDX-License-Identifier: LGPL-3.0-or-later
 */
package dev.isxander.debugify.client.mixins.basic.mc301281;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.platform.InputConstants;
import dev.isxander.debugify.fixes.BugFix;
import dev.isxander.debugify.fixes.FixCategory;
import net.minecraft.client.ToggleKeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@BugFix(id = "MC-301281", category = FixCategory.BASIC, env = BugFix.Env.CLIENT, description = "Restore mouse-bound toggle keys after closing a screen")
@Mixin(ToggleKeyMapping.class)
public abstract class ToggleKeyMappingMixin {
    @WrapOperation(
            method = "shouldRestoreStateOnScreenClosed",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/platform/InputConstants$Key;getType()Lcom/mojang/blaze3d/platform/InputConstants$Type;"
            )
    )
    private InputConstants.Type debugify$allowMouseToggleRestore(InputConstants.Key key, Operation<InputConstants.Type> original) {
        return InputConstants.Type.KEYBOARD;
    }
}
