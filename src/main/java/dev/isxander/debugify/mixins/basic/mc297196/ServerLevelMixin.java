/*
 * Copyright (C) 2026 The Debugify Contributors
 *
 * SPDX-License-Identifier: LGPL-3.0-or-later
 */
package dev.isxander.debugify.mixins.basic.mc297196;

import dev.isxander.debugify.fixes.BugFix;
import dev.isxander.debugify.fixes.FixCategory;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@BugFix(id = "MC-297196", category = FixCategory.BASIC, env = BugFix.Env.SERVER, description = "Entity knockback is synchronized to clients with an inconsistent delay")
@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {
    @Shadow
    @Final
    private ServerChunkCache chunkSource;

    @Inject(method = "tick", at = @At("TAIL"))
    private void debugify$tickEntityTrackerAfterEntities(CallbackInfo ci) {
        ((ServerChunkCacheAccessor) this.chunkSource).debugify$tickEntityTracker();
    }
}
