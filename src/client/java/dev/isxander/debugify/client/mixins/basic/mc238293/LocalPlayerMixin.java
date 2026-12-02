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
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@BugFix(id = "MC-238293", category = FixCategory.BASIC, env = BugFix.Env.CLIENT, description = "Remote players do not consistently display the shield blocking animation")
@Mixin(LocalPlayer.class)
public class LocalPlayerMixin {
    @Inject(method = "tick", at = @At("HEAD"))
    private void debugify$syncRemoteShieldUse(CallbackInfo ci) {
        ShieldStateManager.tick();
        ShieldStateManager.syncRemoteShieldUse();
    }
}
