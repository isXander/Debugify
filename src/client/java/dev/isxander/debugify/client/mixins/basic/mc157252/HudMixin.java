/*
 * Copyright (C) 2026 The Debugify Contributors
 *
 * SPDX-License-Identifier: LGPL-3.0-or-later
 *
 * Based on Centered Crosshair by JustAlittleWolf (MIT).
 * https://github.com/JustAlittleWolf/centered-crosshair
 */
package dev.isxander.debugify.client.mixins.basic.mc157252;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import dev.isxander.debugify.client.helpers.mc157252.DrawContextFloatDrawTexture;
import dev.isxander.debugify.fixes.BugFix;
import dev.isxander.debugify.fixes.FixCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@BugFix(id = "MC-157252", category = FixCategory.BASIC, env = BugFix.Env.CLIENT,
        description = "Center the crosshair on the exact screen center")
@Mixin(Hud.class)
public abstract class HudMixin {
    @WrapOperation(
            method = "extractCrosshair",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V",
                    ordinal = 0
            )
    )
    private void debugify$centerCrosshair(GuiGraphicsExtractor instance, RenderPipeline renderPipeline,
                                          Identifier location, int x, int y, int width, int height,
                                          Operation<Void> original) {
        float scaleFactor = (float) Minecraft.getInstance().getWindow().getGuiScale();
        float scaledCenterX = (Minecraft.getInstance().getWindow().getWidth() / scaleFactor) / 2f;
        float scaledCenterY = (Minecraft.getInstance().getWindow().getHeight() / scaleFactor) / 2f;

        ((DrawContextFloatDrawTexture) instance).debugify$blitSprite(
                renderPipeline,
                location,
                Math.round((scaledCenterX - 7.5f) * 4) / 4f,
                Math.round((scaledCenterY - 7.5f) * 4) / 4f,
                15,
                15
        );
    }
}
