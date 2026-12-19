package net.mangoclient.core;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public class NumberSetting extends Setting {
	public final double min, max, step;
	private double value;

	public NumberSetting(String name, double def, double min, double max, double step) {
		super(name);
		this.min = min;
		this.max = max;
		this.step = step;
		set(def);
	}

	public double get() {
		return value;
	}

	public float getF() {
		return (float) value;
	}

	public int getI() {
		return (int) Math.round(value);
	}

	public void set(double v) {
		double snapped = Math.round(v / step) * step;
		snapped = Math.round(snapped * 10000.0) / 10000.0;
		value = Math.max(min, Math.min(max, snapped));
	}

	public void inc() {
		set(value + step);
	}

	public void dec() {
		set(value - step);
	}

	public String display() {
		if (step >= 1.0) return String.valueOf(Math.round(value));
		if (step >= 0.1) return String.format("%.1f", value);
		return String.format("%.2f", value);
	}

	@Override
	public JsonElement save() {
		return new JsonPrimitive(value);
	}

	@Override
	public void load(JsonElement e) {
		if (e != null && e.isJsonPrimitive() && e.getAsJsonPrimitive().isNumber()) set(e.getAsDouble());
	}
}
