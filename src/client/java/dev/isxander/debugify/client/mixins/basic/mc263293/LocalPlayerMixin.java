/*
 * Copyright (C) 2026 The Debugify Contributors
 *
 * SPDX-License-Identifier: LGPL-3.0-or-later
 */
package dev.isxander.debugify.client.mixins.basic.mc263293;

import dev.isxander.debugify.fixes.BugFix;
import dev.isxander.debugify.fixes.FixCategory;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@BugFix(id = "MC-263293", category = FixCategory.BASIC, env = BugFix.Env.CLIENT, description = "Dying causes toggle sprint and toggle sneak to untoggle")
@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {
	@Inject(method = "respawn", at = @At("HEAD"))
	private void debugify$beginRespawn(CallbackInfo ci) {
		MC263293.respawning = true;
	}

	@Inject(method = "respawn", at = @At("TAIL"))
	private void debugify$endRespawn(CallbackInfo ci) {
		MC263293.respawning = false;
	}
}
