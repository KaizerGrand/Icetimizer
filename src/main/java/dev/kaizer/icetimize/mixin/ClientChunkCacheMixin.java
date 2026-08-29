package dev.kaizer.icetimize.mixin;

import dev.kaizer.icetimize.IcetimizeConfig;
import net.minecraft.client.multiplayer.ClientChunkCache;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Widens the client chunk storage so it can hold chunks past the server's
 * view distance. Without this, retained chunks (Bobby-lite) would be thrown
 * away because the vanilla storage ring is sized to the server view distance.
 */
@Mixin(ClientChunkCache.class)
public abstract class ClientChunkCacheMixin {
	@ModifyVariable(method = "<init>", at = @At("HEAD"), ordinal = 0, argsOnly = true)
	private static int icetimize$expandInitialRadius(int viewDistance) {
		return icetimize$targetRadius(viewDistance);
	}

	@ModifyVariable(method = "updateViewRadius", at = @At("HEAD"), ordinal = 0, argsOnly = true)
	private int icetimize$expandUpdatedRadius(int viewDistance) {
		return icetimize$targetRadius(viewDistance);
	}

	private static int icetimize$targetRadius(int serverViewDistance) {
		IcetimizeConfig cfg = IcetimizeConfig.get();
		if (cfg.enabled && (cfg.chunkRetention || cfg.extendedRenderDistance)) {
			return Math.max(serverViewDistance, cfg.renderDistanceChunks);
		}
		return serverViewDistance;
	}
}
