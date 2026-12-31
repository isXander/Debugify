/*
 * Copyright (C) 2026 The Debugify Contributors
 *
 * SPDX-License-Identifier: LGPL-3.0-or-later
 */
package dev.isxander.debugify.client.mixins.basic.mc308595;

import com.mojang.blaze3d.platform.InputConstants;
import dev.isxander.debugify.fixes.BugFix;
import dev.isxander.debugify.fixes.FixCategory;
import net.minecraft.client.ToggleKeyMapping;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.BooleanSupplier;

@BugFix(id = "MC-308595", category = FixCategory.BASIC, env = BugFix.Env.CLIENT, description = "The toggled sneaking/sprinting state is not restored after closing a GUI when bound to a mouse button")
@Mixin(ToggleKeyMapping.class)
public abstract class ToggleKeyMappingMixin {
	@Shadow @Final private BooleanSupplier needsToggle;
	@Shadow private boolean releasedByScreenWhenDown;
	@Shadow @Final private boolean shouldRestore;

	/**
	 * Vanilla only restores the toggled state when the currently bound key is a keyboard key,
	 * which excludes sneak/sprint bound to a mouse button. Also allow keys whose default binding
	 * is a keyboard key, while keeping mouse-default actions (attack/use) excluded as before.
	 */
	@Inject(method = "shouldRestoreStateOnScreenClosed", at = @At("HEAD"), cancellable = true)
	private void restoreToggleStateOnScreenClosed(CallbackInfoReturnable<Boolean> cir) {
		KeyMappingAccessor accessor = (KeyMappingAccessor) this;
		boolean restore = this.shouldRestore
				&& this.needsToggle.getAsBoolean()
				&& (isKeyboardKey(accessor.debugify$getKey()) || isKeyboardKey(accessor.debugify$getDefaultKey()))
				&& this.releasedByScreenWhenDown;
		this.releasedByScreenWhenDown = false;
		cir.setReturnValue(restore);
	}

	private static boolean isKeyboardKey(InputConstants.Key key) {
		return key.getType() == InputConstants.Type.KEYBOARD;
	}
}
