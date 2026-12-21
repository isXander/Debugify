/*
 * Copyright (C) 2026 The Debugify Contributors
 *
 * SPDX-License-Identifier: LGPL-3.0-or-later
 *
 * Based on Centered Crosshair by JustAlittleWolf (MIT).
 * https://github.com/JustAlittleWolf/centered-crosshair
 */
package dev.isxander.debugify.client.helpers.mc157252;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.resources.Identifier;

public interface DrawContextFloatDrawTexture {
    default void debugify$blitSprite(RenderPipeline renderPipeline, Identifier location, float x, float y, int width, int height) {}
}
