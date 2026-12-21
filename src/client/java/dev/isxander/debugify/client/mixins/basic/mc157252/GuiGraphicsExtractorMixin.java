/*
 * Copyright (C) 2026 The Debugify Contributors
 *
 * SPDX-License-Identifier: LGPL-3.0-or-later
 *
 * Based on Centered Crosshair by JustAlittleWolf (MIT).
 * https://github.com/JustAlittleWolf/centered-crosshair
 */
package dev.isxander.debugify.client.mixins.basic.mc157252;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import dev.isxander.debugify.client.helpers.mc157252.DrawContextFloatDrawTexture;
import dev.isxander.debugify.client.helpers.mc157252.SubpixelPositionedTexturedQuadGuiElementRenderState;
import dev.isxander.debugify.fixes.BugFix;
import dev.isxander.debugify.fixes.FixCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@BugFix(id = "MC-157252", category = FixCategory.BASIC, env = BugFix.Env.CLIENT,
        description = "Center the crosshair on the exact screen center")
@Mixin(GuiGraphicsExtractor.class)
public abstract class GuiGraphicsExtractorMixin implements DrawContextFloatDrawTexture {
    @Shadow
    @Final
    private TextureAtlas guiSprites;

    @Shadow
    @Final
    private GuiRenderState guiRenderState;

    @Shadow
    @Final
    private Minecraft minecraft;

    @Shadow
    @Final
    private Matrix3x2fStack pose;

    @Shadow
    @Final
    private GuiGraphicsExtractor.ScissorStack scissorStack;

    @Override
    @Unique
    public void debugify$blitSprite(RenderPipeline renderPipeline, Identifier location, float x, float y, int width, int height) {
        if (width == 0 || height == 0) return;

        TextureAtlasSprite sprite = this.guiSprites.getSprite(location);
        this.debugify$blitSprite(
                renderPipeline,
                sprite.atlasLocation(),
                x,
                x + width,
                y,
                y + height,
                sprite.getU0() + (1 / 32768f),
                sprite.getU1() + (1 / 32768f),
                sprite.getV0() - (1 / 32768f),
                sprite.getV1() - (1 / 32768f),
                -1
        );
    }

    @Unique
    private void debugify$blitSprite(RenderPipeline renderPipeline, Identifier location,
                                     float x1, float x2, float y1, float y2,
                                     float u1, float u2, float v1, float v2, int color) {
        AbstractTexture texture = this.minecraft.getTextureManager().getTexture(location);
        this.guiRenderState.addGuiElement(new SubpixelPositionedTexturedQuadGuiElementRenderState(
                renderPipeline,
                TextureSetup.singleTexture(texture.getTextureView(), texture.getSampler()),
                new Matrix3x2f(this.pose),
                x1, y1, x2, y2,
                u1, u2, v1, v2,
                color,
                this.scissorStack.peek()
        ));
    }
}
