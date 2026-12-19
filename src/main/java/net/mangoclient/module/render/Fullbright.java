package net.mangoclient.module.render;

import net.mangoclient.core.*;
import net.mangoclient.core.Module;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

public class Fullbright extends Module {
	public Fullbright() {
		super("Fullbright", "See clearly in the dark", Category.RENDER);
	}

	@Override
	public void onTick() {
		StatusEffectInstance current = mc.player.getStatusEffect(StatusEffects.NIGHT_VISION);
		if (current == null || current.getDuration() < 2000) {
			// Client-side only: the effect is never sent to or checked by the server.
			mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 1_000_000, 0, false, false, false));
		}
	}

	@Override
	protected void onDisable() {
		if (mc.player != null) mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
	}
}
