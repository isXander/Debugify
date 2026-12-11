/*
 * Copyright (C) 2026 The Debugify Contributors
 *
 * SPDX-License-Identifier: LGPL-3.0-or-later
 */
package dev.isxander.debugify.client.mixins.basic.mc577;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.isxander.debugify.fixes.BugFix;
import dev.isxander.debugify.fixes.FixCategory;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@BugFix(id = "MC-577", category = FixCategory.BASIC, env = BugFix.Env.CLIENT, description = "Mouse buttons block all inventory controls that are not default")
@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin extends Screen {
	@Shadow
	protected abstract void slotClicked(SlotWidget slotWidget, int slotId, int buttonNum, ContainerInput containerInput);

	protected AbstractContainerScreenMixin(Component title) {
		super(title);
	}

	@ModifyExpressionValue(
			method = "mouseClicked",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/gui/screens/Screen;mouseClicked(Lnet/minecraft/client/input/MouseButtonEvent;Z)Z"
			)
	)
	private boolean shouldReturn(boolean original, MouseButtonEvent event) {
		return original || mouseInventoryClose(event);
	}

	@Definition(id = "getHoveredSlot", method = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;getHoveredSlot()Lnet/minecraft/client/gui/components/inventory/SlotWidget;")
	@Expression("? = this.getHoveredSlot()")
	@Inject(
			method = "mouseClicked",
			at = @At(
					value = "MIXINEXTRAS:EXPRESSION",
					shift = At.Shift.AFTER
			),
			cancellable = true
	)
	private void dropWithMouse(
			MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir,
			@Local(name = "slotWidget") SlotWidget slotWidget
	) {
		if (minecraft.options.keyDrop.matchesMouse(event)) {
			if (slotWidget == null) return;
			slotClicked(slotWidget, slotWidget.slot().index, event.hasControlDown() ? 1 : 0, ContainerInput.THROW);
			cir.setReturnValue(true);
		}
	}

	@Unique private boolean mouseInventoryClose(MouseButtonEvent button) {
		if (minecraft.options.keyInventory.matchesMouse(button)) {
			onClose();
			return true;
		}

		return false;
	}
}
