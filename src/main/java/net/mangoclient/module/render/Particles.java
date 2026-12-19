package net.mangoclient.module.render;

import net.mangoclient.core.*;
import net.mangoclient.core.Module;

import java.util.concurrent.ThreadLocalRandom;

public class Particles extends Module {
	private final ModeSetting mode = mode("Mode", "Reduced", "Normal", "Reduced", "Off");
	private final NumberSetting keep = number("Keep %", 30, 5, 95, 5);

	public Particles() {
		super("Particles", "Thin out or hide particles", Category.RENDER);
	}

	/** Called from ParticleManagerMixin for each particle about to spawn. */
	public boolean shouldDrop() {
		if (mode.is("Off")) return true;
		if (mode.is("Reduced")) return ThreadLocalRandom.current().nextInt(100) >= keep.getI();
		return false;
	}
}
