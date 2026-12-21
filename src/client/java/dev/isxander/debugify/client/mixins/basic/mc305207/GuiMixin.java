/*
 * Copyright 2023 - 2026 dima_dencep.
 *
 * Adapted from Remove Reloading Screen (RRLS):
 * https://github.com/dima-dencep/rrls
 *
 * Licensed under the Open Software License, Version 3.0.
 * https://spdx.org/licenses/OSL-3.0.txt
 */

package dev.isxander.debugify.client.mixins.basic.mc305207;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.isxander.debugify.fixes.BugFix;
import dev.isxander.debugify.fixes.FixCategory;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.client.gui.screens.Overlay;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Keeps the loading overlay's update logic running while clipping its rendered
 * output, allowing the existing screen to remain visible during resource reloads.
 */
@BugFix(
        id = "MC-305207",
        category = FixCategory.BASIC,
        env = BugFix.Env.CLIENT,
        enabled = false,
        description = "Keeps the current screen visible while resources reload"
)
@Mixin(Gui.class)
public abstract class GuiMixin {
    @WrapOperation(
            method = "extractRenderState",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/screens/Overlay;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V"
            )
    )
    private void debugify$hideReloadingOverlay(
            Overlay overlay,
            GuiGraphicsExtractor graphics,
            int mouseX,
            int mouseY,
            float partialTick,
            Operation<Void> original
    ) {
        if (!(overlay instanceof LoadingOverlay)) {
            original.call(overlay, graphics, mouseX, mouseY, partialTick);
            return;
        }

        // Let LoadingOverlay advance its progress/fade state, but clip its pixels.
        graphics.enableScissor(0, 0, 0, 0);
        try {
            original.call(overlay, graphics, mouseX, mouseY, partialTick);
        } finally {
            graphics.disableScissor();
        }
    }

    @WrapOperation(
            method = "handleKeybinds",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/gui/Gui;overlay:Lnet/minecraft/client/gui/screens/Overlay;",
                    opcode = Opcodes.GETFIELD
            )
    )
    private Overlay debugify$allowKeybindsDuringReload(Gui instance, Operation<Overlay> original) {
        Overlay overlay = original.call(instance);
        return overlay instanceof LoadingOverlay ? null : overlay;
    }
}
