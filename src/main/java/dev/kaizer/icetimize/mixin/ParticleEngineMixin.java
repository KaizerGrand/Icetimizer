package dev.kaizer.icetimize.mixin;

import dev.kaizer.icetimize.IcetimizeConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Skips spawning particles that are too far away to matter.
 * Vanilla already returns null from createParticle in some cases, so callers are null-safe.
 */
@Mixin(ParticleEngine.class)
public abstract class ParticleEngineMixin {
	@Inject(
			method = "createParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)Lnet/minecraft/client/particle/Particle;",
			at = @At("HEAD"),
			cancellable = true
	)
	private void icetimize$cullFarParticles(ParticleOptions particleData, double x, double y, double z,
			double xSpeed, double ySpeed, double zSpeed, CallbackInfoReturnable<Particle> cir) {
		IcetimizeConfig cfg = IcetimizeConfig.get();
		if (!cfg.enabled || !cfg.cullParticles) {
			return;
		}
		Entity camera = Minecraft.getInstance().getCameraEntity();
		if (camera == null) {
			return;
		}
		double max = cfg.particleCullDistance;
		if (camera.distanceToSqr(x, y, z) > max * max) {
			cir.setReturnValue(null);
		}
	}
}
