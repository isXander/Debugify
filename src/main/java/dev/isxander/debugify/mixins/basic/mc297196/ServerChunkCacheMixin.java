/*
 * Copyright (C) 2026 The Debugify Contributors
 *
 * SPDX-License-Identifier: LGPL-3.0-or-later
 */
package dev.isxander.debugify.mixins.basic.mc297196;

import dev.isxander.debugify.fixes.BugFix;
import dev.isxander.debugify.fixes.FixCategory;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerChunkCache;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.function.BooleanSupplier;

@BugFix(id = "MC-297196", category = FixCategory.BASIC, env = BugFix.Env.SERVER, description = "Entity knockback is synchronized to clients with an inconsistent delay")
@Mixin(ServerChunkCache.class)
public abstract class ServerChunkCacheMixin implements ServerChunkCacheAccessor {
    @Shadow
    @Final
    private ChunkMap chunkMap;

    @Unique
    private BooleanSupplier debugify$haveTime;

    @Redirect(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ChunkMap;tick(Ljava/util/function/BooleanSupplier;)V"
            )
    )
    private void debugify$deferEntityTrackerTick(ChunkMap instance, BooleanSupplier haveTime) {
        this.debugify$haveTime = haveTime;
    }

    @Override
    @Unique
    public void debugify$tickEntityTracker() {
        this.chunkMap.tick(this.debugify$haveTime);
    }
}
