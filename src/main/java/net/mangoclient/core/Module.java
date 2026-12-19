package net.mangoclient.core;

import net.mangoclient.MangoClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;

public abstract class Module {
	protected static final MinecraftClient mc = MinecraftClient.getInstance();

	public final String name;
	public final String description;
	public final Category category;
	public final List<Setting> settings = new ArrayList<>();

	/** GLFW key code, or -1 for none. */
	public int key = -1;
	public boolean keyDown;
	/** Timestamp (ms) of the last toggle, used for the card flash animation. */
	public long toggledAt;

	private boolean enabled;

	protected Module(String name, String description, Category category) {
		this.name = name;
		this.description = description;
		this.category = category;
	}

	public boolean isEnabled() {
		return enabled;
	}

	public void toggle() {
		setEnabled(!enabled, true);
	}

	public void setEnabled(boolean value, boolean notify) {
		if (value == enabled) return;
		enabled = value;
		toggledAt = System.currentTimeMillis();
		try {
			if (value) onEnable();
			else onDisable();
		} catch (Throwable t) {
			MangoClient.LOGGER.error("Module " + name + " failed during toggle", t);
		}
		if (notify) Toasts.push(name + (value ? " enabled" : " disabled"), value);
	}

	protected void onEnable() {}

	protected void onDisable() {}

	/** Called at the start of every client tick while enabled and in a world. */
	public void onTick() {}

	/** Called every frame while enabled, behind the HUD. Use {@link Projection} for world-space drawing. */
	public void renderOverlay(DrawContext ctx, float tickProgress) {}

	protected NumberSetting number(String name, double def, double min, double max, double step) {
		NumberSetting s = new NumberSetting(name, def, min, max, step);
		settings.add(s);
		return s;
	}

	protected ModeSetting mode(String name, String def, String... modes) {
		ModeSetting s = new ModeSetting(name, def, modes);
		settings.add(s);
		return s;
	}

	protected BoolSetting bool(String name, boolean def) {
		BoolSetting s = new BoolSetting(name, def);
		settings.add(s);
		return s;
	}
}
