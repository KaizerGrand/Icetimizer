package dev.kaizer.icetimize.mixin;

import dev.kaizer.icetimize.IcetimizeConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ClientboundForgetLevelChunkPacket;
import net.minecraft.world.level.ChunkPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Bobby-lite chunk retention: when the server tells the client to forget a
 * chunk that is still within the IceView radius, ignore it. The chunk stays
 * in the (widened) client chunk cache and keeps rendering, so terrain you
 * have already explored remains visible far beyond the server view distance.
 * Retained chunks are naturally dropped once you move far enough away, or
 * when you change dimension / disconnect.
 */
@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {
	@Inject(method = "handleForgetLevelChunk", at = @At("HEAD"), cancellable = true)
	private void icetimize$retainChunks(ClientboundForgetLevelChunkPacket packet, CallbackInfo ci) {
		IcetimizeConfig cfg = IcetimizeConfig.get();
		if (!cfg.enabled || !cfg.chunkRetention) {
			return;
		}
		LocalPlayer player = Minecraft.getInstance().player;
		if (player == null) {
			return;
		}
		ChunkPos pos = packet.pos();
		ChunkPos playerPos = player.chunkPosition();
		int chebyshev = Math.max(Math.abs(pos.x - playerPos.x), Math.abs(pos.z - playerPos.z));
		if (chebyshev <= cfg.renderDistanceChunks) {
			ci.cancel();
		}
	}
}
