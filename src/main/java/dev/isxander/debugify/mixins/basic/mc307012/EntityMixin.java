/*
 * Copyright (C) 2026 The Debugify Contributors
 *
 * SPDX-License-Identifier: LGPL-3.0-or-later
 */
package dev.isxander.debugify.mixins.basic.mc307012;

import dev.isxander.debugify.fixes.BugFix;
import dev.isxander.debugify.fixes.FixCategory;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Scoreboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@SuppressWarnings("resource")
@BugFix(id = "MC-307012", category = FixCategory.BASIC, env = BugFix.Env.CLIENT, description = "Prevents entities without a score from displaying a zero below their name")
@Mixin(Entity.class)
public class EntityMixin {

    @Inject(at = @At("HEAD"), method = "belowNameDisplay", cancellable = true)
    public void belowNameDisplay(CallbackInfoReturnable<Component> ci) {
        Entity self = (Entity) (Object) this;
        if (self instanceof Avatar) {
            return;
        }
        Scoreboard scoreboard = self.level().getScoreboard();
        Objective objective = scoreboard.getDisplayObjective(DisplaySlot.BELOW_NAME);
        if (objective != null && scoreboard.getPlayerScoreInfo(self, objective) == null) {
            ci.setReturnValue(null);
            ci.cancel();
        }
    }

}
