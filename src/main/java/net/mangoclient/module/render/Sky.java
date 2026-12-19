package net.mangoclient.module.render;

import net.mangoclient.core.*;
import net.mangoclient.core.Module;

public class Sky extends Module {
	private final ModeSetting time = mode("Time", "Day", "Day", "Noon", "Sunset", "Night", "Midnight");
	private final BoolSetting clear = bool("Clear Weather", true);

	public Sky() {
		super("Sky", "Pick the time of day and weather", Category.RENDER);
	}

	@Override
	public void onTick() {
		long t = switch (time.get()) {
			case "Noon" -> 6000L;
			case "Sunset" -> 12500L;
			case "Night" -> 14500L;
			case "Midnight" -> 18000L;
			default -> 1000L;
		};
		// Client-side only: your real world time is untouched.
		mc.world.setTimeOfDay(t);
		if (clear.value) {
			mc.world.setRainGradient(0f);
			mc.world.setThunderGradient(0f);
		}
	}
}
