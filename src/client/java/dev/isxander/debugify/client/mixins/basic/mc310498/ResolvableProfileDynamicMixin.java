package dev.isxander.debugify.client.mixins.basic.mc310498;

import com.mojang.authlib.GameProfile;
import com.mojang.datafixers.util.Either;
import dev.isxander.debugify.fixes.BugFix;
import dev.isxander.debugify.fixes.FixCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.server.players.ProfileResolver;
import net.minecraft.util.Util;
import net.minecraft.world.item.component.ResolvableProfile;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@BugFix(id = "MC-310498", category = FixCategory.BASIC, env = BugFix.Env.CLIENT, description = "Mannequins, skulls, and player sprite components can crash when resolving profiles from username while another player joins or leaves the server.")
@Mixin(ResolvableProfile.Dynamic.class)
public class ResolvableProfileDynamicMixin {
	@Shadow
	@Final
	private Either<String, UUID> nameOrId;

	// Need to completely reimplement the method to wrap optionals in completablefutures in order to resolve the different steps in the correct threads
	@Inject(method = "resolveProfile", at = @At("HEAD"), cancellable = true)
	private void avoidCme(ProfileResolver profileResolver, CallbackInfoReturnable<CompletableFuture<GameProfile>> cir) {
		cir.setReturnValue(this.nameOrId.map(
			this::resolveByName,
			this::resolveByUuid
		));
	}

	/// @see ResolvableProfile.Dynamic#resolveProfile(ProfileResolver)
	/// @see ProfileResolver#fetchByNameOrId(Either)
	@Unique
	private CompletableFuture<GameProfile> resolveByName(String name) {
		ResolvableProfile thisAsParent = (ResolvableProfile) (Object) this;
		@Nullable ClientPacketListener connection = Minecraft.getInstance().getConnection();

		// resolve by connection, needs to be main thread
		CompletableFuture<Optional<GameProfile>> byConnection = connection != null
			? CompletableFuture.supplyAsync(() -> resolveNameByConnection(name, connection), Minecraft.getInstance())
			: CompletableFuture.completedFuture(Optional.empty());

		// resolve by api call, use io pool
		return byConnection.thenApplyAsync(opt -> opt.orElseGet(
			() -> resolveNameBySessionServer(name, thisAsParent.partialProfile())
		), Util.nonCriticalIoPool());
	}

	/// @see net.minecraft.client.player.LocalPlayerResolver#fetchByName(String)
	@Unique
	private Optional<GameProfile> resolveNameByConnection(String name, ClientPacketListener connection) {
		PlayerInfo playerInfo = connection.getPlayerInfoIgnoreCase(name);
		return playerInfo != null ? Optional.of(playerInfo.getProfile()) : Optional.empty();
	}

	@Unique
	private GameProfile resolveNameBySessionServer(String name, GameProfile fallback) {
		return Minecraft.getInstance().services().profileResolver().fetchByName(name).orElse(fallback);
	}

	@Unique
	private CompletableFuture<GameProfile> resolveByUuid(UUID uuid) {
		ResolvableProfile thisAsParent = (ResolvableProfile) (Object) this;
		@Nullable ClientPacketListener connection = Minecraft.getInstance().getConnection();

		// resolve by connection, needs to be main thread
		CompletableFuture<Optional<GameProfile>> byConnection = connection != null
			? CompletableFuture.supplyAsync(() -> resolveUuidByConnection(uuid, connection), Minecraft.getInstance())
			: CompletableFuture.completedFuture(Optional.empty());

		// resolve by api call, use io pool
		return byConnection.thenApplyAsync(opt -> opt.orElseGet(
			() -> resolveUuidBySessionServer(uuid, thisAsParent.partialProfile())
		), Util.nonCriticalIoPool());
	}

	/// @see net.minecraft.client.player.LocalPlayerResolver#fetchById(UUID)
	@Unique
	private Optional<GameProfile> resolveUuidByConnection(UUID uuid, ClientPacketListener connection) {
		PlayerInfo playerInfo = connection.getPlayerInfo(uuid);
		return playerInfo != null ? Optional.of(playerInfo.getProfile()) : Optional.empty();
	}

	@Unique
	private GameProfile resolveUuidBySessionServer(UUID uuid, GameProfile fallback) {
		return Minecraft.getInstance().services().profileResolver().fetchById(uuid).orElse(fallback);
	}
}
