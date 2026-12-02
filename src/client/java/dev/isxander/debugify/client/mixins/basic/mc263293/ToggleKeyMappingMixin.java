/*
 * Copyright (C) 2026 The Debugify Contributors
 *
 * SPDX-License-Identifier: LGPL-3.0-or-later
 */
package dev.isxander.debugify.client.mixins.basic.mc263293;

import dev.isxander.debugify.fixes.BugFix;
import dev.isxander.debugify.fixes.FixCategory;
import net.minecraft.client.ToggleKeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@BugFix(id = "MC-263293", category = FixCategory.BASIC, env = BugFix.Env.CLIENT, description = "Dying causes toggle sprint and toggle sneak to untoggle")
@Mixin(ToggleKeyMapping.class)
public abstract class ToggleKeyMappingMixin {
	@Inject(method = "reset", at = @At("HEAD"), cancellable = true)
	private void debugify$preserveToggleStateDuringRespawn(CallbackInfo ci) {
		if (MC263293.respawning) {
			ci.cancel();
		}
	}
}
