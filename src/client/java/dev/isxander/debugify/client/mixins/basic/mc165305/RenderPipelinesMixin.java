/*
 * Copyright (C) 2026 The Debugify Contributors
 *
 * SPDX-License-Identifier: LGPL-3.0-or-later
 */
package dev.isxander.debugify.client.mixins.basic.mc165305;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.isxander.debugify.fixes.BugFix;
import dev.isxander.debugify.fixes.FixCategory;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@BugFix(id = "MC-165306", category = FixCategory.BASIC, env = BugFix.Env.CLIENT, description = "Beacon beams are transparent from the inside")
@Mixin(RenderPipelines.class)
public class RenderPipelinesMixin {
	// the per-parameter builder customiser inside RenderPipelines#beaconBeam
	@Inject(method = "lambda$beaconBeam$1", at = @At("TAIL"))
	private static void disableCullForOpaque(RenderPipelines.BeaconBeamParameters params, RenderPipeline.Builder builder, CallbackInfo ci) {
		if (!params.translucent()) {
			builder.withCull(false);
		}
	}
}
