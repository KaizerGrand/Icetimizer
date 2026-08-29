package dev.kaizer.icetimize.mixin;

import dev.kaizer.icetimize.IcetimizeConfig;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * IceView: lifts the effective render distance past the vanilla 32-chunk cap.
 * LevelRenderer polls this value every frame and rebuilds its section storage
 * automatically when it changes, so no other rendering patch is needed.
 * It is also what the client reports to the server, so servers with a high
 * view-distance limit will actually send the extra chunks.
 */
@Mixin(Options.class)
public abstract class OptionsMixin {
	@Inject(method = "getEffectiveRenderDistance", at = @At("RETURN"), cancellable = true)
	private void icetimize$extendRenderDistance(CallbackInfoReturnable<Integer> cir) {
		IcetimizeConfig cfg = IcetimizeConfig.get();
		if (cfg.enabled && cfg.extendedRenderDistance && cfg.renderDistanceChunks > cir.getReturnValue()) {
			cir.setReturnValue(cfg.renderDistanceChunks);
		}
	}
}
