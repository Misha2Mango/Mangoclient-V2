package net.mangoclient;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.mangoclient.core.Config;
import net.mangoclient.core.ModuleManager;
import net.mangoclient.gui.Hud;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MangoClient implements ClientModInitializer {
	public static final Logger LOGGER = LoggerFactory.getLogger("MangoClient");

	@Override
	public void onInitializeClient() {
		ModuleManager.init();
		Config.load();

		ClientTickEvents.START_CLIENT_TICK.register(ModuleManager::tick);
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ModuleManager.disableAll());

		// Drawn first = behind every vanilla HUD element (ESP, tracers).
		HudElementRegistry.addFirst(Identifier.of("mangoclient", "world_overlay"), Hud::renderWorld);
		// Drawn last = on top (watermark, module list, toasts).
		HudElementRegistry.addLast(Identifier.of("mangoclient", "hud"), Hud::renderHud);

		Runtime.getRuntime().addShutdownHook(new Thread(Config::save));
		LOGGER.info("Mango Client loaded. Press Right Shift in a world to open the menu.");
	}
}
