/*
 * Copyright (C) 2026 The Debugify Contributors
 *
 * SPDX-License-Identifier: LGPL-3.0-or-later
 */
package dev.isxander.debugify.client.mixins.basic.mc207091;

import dev.isxander.debugify.client.fixes.mc207091.ScreenshotCompression;
import dev.isxander.debugify.fixes.BugFix;
import dev.isxander.debugify.fixes.FixCategory;
import com.mojang.blaze3d.platform.NativeImage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.File;

@BugFix(
	id = "MC-207091",
	category = FixCategory.BASIC,
	env = BugFix.Env.CLIENT,
	enabled = false,
	description = "Re-compresses saved PNG screenshots without changing their dimensions or pixel data"
)
@Mixin(NativeImage.class)
public class NativeImageMixin {
	@Inject(method = "writeToFile(Ljava/io/File;)V", at = @At("RETURN"))
	private void debugify$compressScreenshot(File file, CallbackInfo ci) {
		ScreenshotCompression.compress(file);
	}
}
