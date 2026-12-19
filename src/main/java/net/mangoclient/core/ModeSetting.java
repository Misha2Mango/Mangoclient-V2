package net.mangoclient.core;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import java.util.List;

public class ModeSetting extends Setting {
	public final List<String> modes;
	private int index;

	public ModeSetting(String name, String def, String... modes) {
		super(name);
		this.modes = List.of(modes);
		set(def);
	}

	public String get() {
		return modes.get(index);
	}

	public boolean is(String mode) {
		return get().equalsIgnoreCase(mode);
	}

	public int index() {
		return index;
	}

	public void set(int i) {
		if (i >= 0 && i < modes.size()) index = i;
	}

	public void set(String mode) {
		int i = modes.indexOf(mode);
		if (i >= 0) index = i;
	}

	@Override
	public JsonElement save() {
		return new JsonPrimitive(get());
	}

	@Override
	public void load(JsonElement e) {
		if (e != null && e.isJsonPrimitive()) set(e.getAsString());
	}
}
