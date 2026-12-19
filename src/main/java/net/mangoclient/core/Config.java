package net.mangoclient.core;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import net.mangoclient.MangoClient;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Saves keybinds and settings (not the on/off state) to config/mangoclient.json. */
public final class Config {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	private Config() {}

	private static Path path() {
		return FabricLoader.getInstance().getConfigDir().resolve("mangoclient.json");
	}

	public static void save() {
		try {
			JsonObject root = new JsonObject();
			for (Module m : ModuleManager.MODULES) {
				JsonObject o = new JsonObject();
				o.addProperty("key", m.key);
				JsonObject s = new JsonObject();
				for (Setting set : m.settings) s.add(set.name, set.save());
				o.add("settings", s);
				root.add(m.name, o);
			}
			Files.writeString(path(), GSON.toJson(root));
		} catch (IOException | RuntimeException e) {
			MangoClient.LOGGER.warn("Could not save config", e);
		}
	}

	public static void load() {
		Path p = path();
		if (!Files.exists(p)) return;
		try {
			JsonObject root = JsonParser.parseString(Files.readString(p)).getAsJsonObject();
			for (Module m : ModuleManager.MODULES) {
				if (!root.has(m.name)) continue;
				JsonObject o = root.getAsJsonObject(m.name);
				if (o.has("key")) m.key = o.get("key").getAsInt();
				if (o.has("settings")) {
					JsonObject s = o.getAsJsonObject("settings");
					for (Setting set : m.settings) if (s.has(set.name)) set.load(s.get(set.name));
				}
			}
		} catch (IOException | RuntimeException e) {
			MangoClient.LOGGER.warn("Could not read config, using defaults", e);
		}
	}
}
