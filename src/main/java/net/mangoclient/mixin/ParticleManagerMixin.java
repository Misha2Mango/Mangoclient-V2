package net.mangoclient.mixin;

import net.mangoclient.core.ModuleManager;
import net.mangoclient.module.render.Particles;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleManager.class)
public abstract class ParticleManagerMixin {
	@Inject(method = "addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)Lnet/minecraft/client/particle/Particle;",
			at = @At("HEAD"), cancellable = true)
	private void mango$filter(ParticleEffect effect, double x, double y, double z, double vx, double vy, double vz,
							  CallbackInfoReturnable<Particle> cir) {
		Particles module = ModuleManager.get(Particles.class);
		if (module == null || !module.isEnabled()) return;
		// Firework code dereferences the returned particle, so never hand it null.
		if (effect.getType() == ParticleTypes.FIREWORK) return;
		if (module.shouldDrop()) cir.setReturnValue(null);
	}
}
