package net.mangoclient.core;

import net.mangoclient.MangoClient;
import net.mangoclient.gui.MangoScreen;
import net.mangoclient.module.combat.AutoTotem;
import net.mangoclient.module.combat.CrystalMacro;
import net.mangoclient.module.combat.FastPlace;
import net.mangoclient.module.movement.*;
import net.mangoclient.module.render.*;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ModuleManager {
	public static final List<Module> MODULES = new ArrayList<>();
	private static final Map<Class<?>, Module> BY_CLASS = new HashMap<>();
	private static boolean menuKeyDown = true;

	private ModuleManager() {}

	public static void init() {
		// Movement
		register(new Fly());
		register(new Speed());
		register(new Sprint());
		register(new NoFall());
		register(new BoatFly());
		register(new BoatNoClip());
		register(new Freecam());
		// Combat
		register(new AutoTotem());
		register(new CrystalMacro());
		register(new FastPlace());
		// Render
		register(new Fullbright());
		register(new StorageEsp());
		register(new BaseFinder());
		register(new Tracers());
		register(new Freelook());
		register(new ViewModel());
		register(new Particles());
		register(new Sky());
	}

	private static void register(Module m) {
		MODULES.add(m);
		BY_CLASS.put(m.getClass(), m);
	}

	@SuppressWarnings("unchecked")
	public static <T extends Module> T get(Class<T> type) {
		return (T) BY_CLASS.get(type);
	}

	public static List<Module> inCategory(Category c) {
		List<Module> out = new ArrayList<>();
		for (Module m : MODULES) if (m.category == c) out.add(m);
		return out;
	}

	public static void disableAll() {
		for (Module m : MODULES) m.setEnabled(false, false);
	}

	private static boolean down(long window, int key) {
		return key > 0 && GLFW.glfwGetKey(window, key) == GLFW.GLFW_PRESS;
	}

	public static void tick(MinecraftClient mc) {
		if (mc.player == null || mc.world == null) return;
		long window = mc.getWindow().getHandle();

		boolean menu = down(window, GLFW.GLFW_KEY_RIGHT_SHIFT);
		if (menu && !menuKeyDown && mc.currentScreen == null) mc.setScreen(new MangoScreen());
		menuKeyDown = menu;

		for (Module m : MODULES) {
			boolean d = down(window, m.key);
			if (d && !m.keyDown && mc.currentScreen == null) m.toggle();
			m.keyDown = d;
		}

		for (Module m : MODULES) {
			if (!m.isEnabled()) continue;
			try {
				m.onTick();
			} catch (Throwable t) {
				MangoClient.LOGGER.error("Module " + m.name + " crashed, disabling it", t);
				m.setEnabled(false, true);
			}
		}
	}
}
