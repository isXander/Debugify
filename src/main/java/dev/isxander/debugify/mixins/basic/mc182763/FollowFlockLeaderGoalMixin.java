/*
 * Copyright (C) 2026 The Debugify Contributors
 *
 * SPDX-License-Identifier: LGPL-3.0-or-later
 *
 * Adapted from Fish No Stuck by Wasinthorn Suksri:
 * https://github.com/SteveKunG/FishNoStuck
 * The original implementation is MIT licensed; see the packaged license notice.
 */
package dev.isxander.debugify.mixins.basic.mc182763;

import dev.isxander.debugify.fixes.BugFix;
import dev.isxander.debugify.fixes.FixCategory;
import net.minecraft.world.entity.ai.goal.FollowFlockLeaderGoal;
import net.minecraft.world.entity.animal.fish.AbstractSchoolingFish;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.function.Predicate;

@BugFix(
        id = "MC-182763",
        category = FixCategory.BASIC,
        env = BugFix.Env.SERVER,
        description = "Prevents fish that already have followers from being selected as followers"
)
@Mixin(FollowFlockLeaderGoal.class)
public abstract class FollowFlockLeaderGoalMixin {
    @ModifyArg(
            method = "canUse",
            at = @At(
                    value = "INVOKE",
                    target = "java/util/stream/Stream.filter(Ljava/util/function/Predicate;)Ljava/util/stream/Stream;",
                    ordinal = 1,
                    remap = false
            )
    )
    private Predicate<AbstractSchoolingFish> debugify$excludeFishWithFollowers(
            Predicate<AbstractSchoolingFish> original
    ) {
        return original.and(Predicate.not(AbstractSchoolingFish::hasFollowers));
    }
}
