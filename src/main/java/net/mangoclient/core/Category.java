package net.mangoclient.core;

public enum Category {
	MOVEMENT("Movement", 0xFFFF8A1F),
	COMBAT("Combat", 0xFFEF4444),
	RENDER("Render", 0xFF3B82F6);

	public final String label;
	public final int color;

	Category(String label, int color) {
		this.label = label;
		this.color = color;
	}
}
