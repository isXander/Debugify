/*
 * Copyright (C) 2026 The Debugify Contributors
 *
 * SPDX-License-Identifier: LGPL-3.0-or-later
 */
package dev.isxander.debugify.client.mixins.basic.mc301281;

import com.mojang.blaze3d.platform.InputConstants;
import dev.isxander.debugify.fixes.BugFix;
import dev.isxander.debugify.fixes.FixCategory;
import java.util.Map;
import net.minecraft.client.KeyMapping;
import org.lwjgl.sdl.SDLMouse;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@BugFix(id = "MC-301281", category = FixCategory.BASIC, env = BugFix.Env.CLIENT, description = "Restore mouse button states after closing screens")
@Mixin(KeyMapping.class)
public abstract class KeyMappingMixin {
    @Shadow
    @Final
    private static Map<String, KeyMapping> ALL;

    @Inject(method = "restoreToggleStatesOnScreenClosed", at = @At("HEAD"))
    private static void debugify$restoreMouseButtonStates(CallbackInfo ci) {
        int buttons = SDLMouse.SDL_GetMouseState(null, null);
        for (KeyMapping mapping : ALL.values()) {
            InputConstants.Key key = ((KeyMappingAccessor) mapping).debugify$getKey();
            if (key.getType() != InputConstants.Type.MOUSE) continue;

            int mask = 1 << (key.getValue() - 1);
            mapping.setDown((buttons & mask) != 0);
        }
    }
}
