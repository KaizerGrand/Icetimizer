package dev.kaizer.icetimize.mixin;

import dev.kaizer.icetimize.IcetimizeConfig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Distance-based entity render culling.
 * Entities beyond the configured distance are skipped by the renderer.
 * Players are never culled so PvP/visibility is unaffected.
 */
@Mixin(Entity.class)
public abstract class EntityRenderCullMixin {
	@Inject(method = "shouldRenderAtSqrDistance", at = @At("HEAD"), cancellable = true)
	private void icetimize$cullFarEntities(double distance, CallbackInfoReturnable<Boolean> cir) {
		IcetimizeConfig cfg = IcetimizeConfig.get();
		if (!cfg.enabled || !cfg.cullEntities) {
			return;
		}
		Entity self = (Entity) (Object) this;
		if (self instanceof Player) {
			return;
		}
		double max = cfg.entityCullDistance;
		if (distance > max * max) {
			cir.setReturnValue(false);
		}
	}
}
