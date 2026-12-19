package net.mangoclient.gui;

import net.mangoclient.core.*;
import net.mangoclient.core.Module;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntConsumer;

public class MangoScreen extends Screen {
	private static final int W = 400, H = 250;
	private static final String[] TAB_NAMES = {"Movement", "Combat", "Render", "Binds"};
	private static final int[] TAB_COLORS = {0xFFFF8A1F, 0xFFEF4444, 0xFF3B82F6, 0xFF22C55E};
	private static final int CARD_W = 183, CARD_H = 34, GAP = 6;

	private record Hit(int x, int y, int w, int h, IntConsumer action) {
		boolean contains(int px, int py) {
			return px >= x && px < x + w && py >= y && py < y + h;
		}
	}

	private final List<Hit> hits = new ArrayList<>();
	private final Map<Module, Float> hover = new HashMap<>();
	private final Map<Integer, Float> tabHover = new HashMap<>();
	private final long openedAt = System.currentTimeMillis();

	private static int tab = 0; // remembered between openings
	private Module options;
	private Module listening;
	private int mx, my;

	public MangoScreen() {
		super(Text.literal("Mango Client"));
	}

	@Override
	public boolean shouldPause() {
		return false;
	}

	@Override
	public void close() {
		Config.save();
		super.close();
	}

	private int x0() {
		return (width - W) / 2;
	}

	private int y0() {
		return (height - H) / 2;
	}

	private boolean over(int x, int y, int w, int h) {
		return mx >= x && mx < x + w && my >= y && my < y + h;
	}

	// ------------------------------------------------------------------ rendering

	@Override
	public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
		mx = mouseX;
		my = mouseY;
		hits.clear();
		ctx.fill(0, 0, width, height, 0x55000000);

		int x0 = x0(), y0 = y0();
		int border = Colors.lerp(0xFF3A3A48, Colors.mango(0), 0.55f);
		Draw.rrectBorder(ctx, x0, y0, W, H, 8, border, 0xFF121218);

		Draw.gradientText(ctx, "Mango Client", x0 + 14, y0 + 11, 0.35, true);
		String hint = "Right-click a module for options";
		Draw.text(ctx, hint, x0 + W - 14 - Draw.textWidth(hint), y0 + 12, 0xFF6B7280, false);

		renderTabs(ctx, x0, y0);

		if (options != null) renderOptions(ctx, x0, y0);
		else if (tab == 3) renderBinds(ctx, x0, y0);
		else renderCards(ctx, x0, y0);
	}

	private void renderTabs(DrawContext ctx, int x0, int y0) {
		for (int i = 0; i < 4; i++) {
			int x = x0 + 14 + i * 90, y = y0 + 28, w = 84, h = 18;
			int accent = TAB_COLORS[i];
			boolean selected = tab == i;
			float hv = tabHover.getOrDefault(i, 0f);
			hv += ((over(x, y, w, h) ? 1f : 0f) - hv) * 0.3f;
			tabHover.put(i, hv);

			int bg = selected ? Colors.lerp(0xFF1A1A22, accent, 0.28f) : Colors.lerp(0xFF16161D, 0xFF24242E, hv);
			Draw.rrect(ctx, x, y, w, h, 5, bg);
			if (selected) Draw.rrect(ctx, x + 10, y + h - 3, w - 20, 2, 1, accent);
			int textColor = selected ? 0xFFFFFFFF : Colors.lerp(0xFF9CA3AF, accent, hv);
			Draw.textCentered(ctx, TAB_NAMES[i], x + w / 2, y + 5, textColor, false);
			final int index = i;
			hits.add(new Hit(x, y, w, h, b -> {
				tab = index;
				options = null;
				listening = null;
			}));
		}
	}

	private void renderCards(DrawContext ctx, int x0, int y0) {
		Category cat = Category.values()[tab];
		List<Module> list = ModuleManager.inCategory(cat);
		int cx = x0 + 14, cy = y0 + 54;
		long now = System.currentTimeMillis();

		for (int i = 0; i < list.size(); i++) {
			Module m = list.get(i);
			int x = cx + (i % 2) * (CARD_W + GAP);
			int y = cy + (i / 2) * (CARD_H + GAP);

			float hv = hover.getOrDefault(m, 0f);
			hv += ((over(x, y, CARD_W, CARD_H) ? 1f : 0f) - hv) * 0.25f;
			hover.put(m, hv);

			int accent = cat.color;
			int base = m.isEnabled() ? Colors.lerp(0xFF1B1B24, accent, 0.20f) : 0xFF1A1A22;
			int bg = Colors.lerp(base, 0xFF2C2C38, hv * 0.7f);
			int yy = y - Math.round(hv * 1.5f);

			Draw.rrect(ctx, x, yy, CARD_W, CARD_H, 6, bg);
			Draw.rrect(ctx, x + 1, yy + 7, 2, CARD_H - 14, 1, m.isEnabled() ? accent : 0xFF3A3A48);

			float flash = 1f - (now - m.toggledAt) / 260f;
			if (flash > 0f) {
				int fc = Colors.alpha(Colors.lerp(accent, 0xFFFFFFFF, 0.6f), (int) (flash * 120));
				Draw.rrect(ctx, x, yy, CARD_W, CARD_H, 6, fc);
			}

			Draw.text(ctx, m.name, x + 10, yy + 7, m.isEnabled() ? 0xFFFFFFFF : 0xFFD1D5DB, false);
			Draw.text(ctx, m.description, x + 10, yy + 19, 0xFF8A8F9C, false);
			Draw.rrect(ctx, x + CARD_W - 14, yy + CARD_H / 2 - 3, 6, 6, 3, m.isEnabled() ? accent : 0xFF3A3A48);

			hits.add(new Hit(x, y, CARD_W, CARD_H, b -> {
				if (b == 0) m.toggle();
				else if (b == 1) {
					options = m;
					listening = null;
				}
			}));
		}
	}

	private void renderBinds(DrawContext ctx, int x0, int y0) {
		int cx = x0 + 14, cy = y0 + 54;
		int accent = TAB_COLORS[3];
		List<Module> all = ModuleManager.MODULES;
		for (int i = 0; i < all.size(); i++) {
			Module m = all.get(i);
			int x = cx + (i / 9) * (CARD_W + GAP);
			int y = cy + (i % 9) * 20;
			Draw.rrect(ctx, x, y, CARD_W, 17, 4, 0xFF1A1A22);
			Draw.text(ctx, m.name, x + 8, y + 4, 0xFFD1D5DB, false);
			bindButton(ctx, m, x + CARD_W - 74, y + 1, 70, 15, accent);
		}
	}

	private void bindButton(DrawContext ctx, Module m, int x, int y, int w, int h, int accent) {
		boolean isListening = listening == m;
		boolean hv = over(x, y, w, h);
		int bg = isListening ? Colors.lerp(0xFF1A1A22, accent, 0.35f) : (hv ? 0xFF2C2C38 : 0xFF23232D);
		Draw.rrect(ctx, x, y, w, h, 4, bg);
		String label = isListening ? "Press key..." : keyName(m.key);
		Draw.textCentered(ctx, label, x + w / 2, y + (h - 8) / 2, isListening ? 0xFFFFFFFF : 0xFFB8BCC6, false);
		hits.add(new Hit(x, y, w, h, b -> {
			if (b == 0) listening = m;
			else if (b == 1) {
				m.key = -1;
				listening = null;
			}
		}));
	}

	private void renderOptions(DrawContext ctx, int x0, int y0) {
		Module m = options;
		int accent = m.category.color;
		int cx = x0 + 14, right = x0 + W - 14;

		boolean backHover = over(cx, y0 + 52, 46, 14);
		Draw.text(ctx, "< Back", cx, y0 + 55, backHover ? 0xFFFFFFFF : 0xFF9CA3AF, false);
		hits.add(new Hit(cx, y0 + 52, 46, 14, b -> {
			options = null;
			listening = null;
		}));
		Draw.text(ctx, m.name, cx + 56, y0 + 55, accent, true);
		Draw.text(ctx, m.description, right - Draw.textWidth(m.description), y0 + 55, 0xFF6B7280, false);
		ctx.fill(cx, y0 + 68, right, y0 + 69, 0xFF24242E);

		int y = y0 + 76;
		for (Setting s : m.settings) {
			Draw.text(ctx, s.name, cx, y + 5, 0xFFD1D5DB, false);
			if (s instanceof ModeSetting ms) {
				// chips, right-aligned
				int total = 0;
				for (String mode : ms.modes) total += Draw.textWidth(mode) + 14 + 4;
				int x = right - total + 4;
				for (int i = 0; i < ms.modes.size(); i++) {
					String mode = ms.modes.get(i);
					int w = Draw.textWidth(mode) + 14;
					chip(ctx, x, y, w, mode, ms.index() == i, accent);
					final int idx = i;
					hits.add(new Hit(x, y, w, 16, b -> ms.set(idx)));
					x += w + 4;
				}
			} else if (s instanceof BoolSetting bs) {
				int wOff = Draw.textWidth("Off") + 14, wOn = Draw.textWidth("On") + 14;
				int xOff = right - wOff, xOn = xOff - 4 - wOn;
				chip(ctx, xOn, y, wOn, "On", bs.value, accent);
				chip(ctx, xOff, y, wOff, "Off", !bs.value, accent);
				hits.add(new Hit(xOn, y, wOn, 16, b -> bs.value = true));
				hits.add(new Hit(xOff, y, wOff, 16, b -> bs.value = false));
			} else if (s instanceof NumberSetting ns) {
				int xPlus = right - 18, xVal = xPlus - 4 - 46, xMinus = xVal - 4 - 18;
				stepButton(ctx, xMinus, y, "-", accent);
				stepButton(ctx, xPlus, y, "+", accent);
				Draw.rrect(ctx, xVal, y, 46, 16, 4, 0xFF1F1F29);
				Draw.textCentered(ctx, ns.display(), xVal + 23, y + 4, 0xFFFFFFFF, false);
				hits.add(new Hit(xMinus, y, 18, 16, b -> {
					if (b == 0) ns.dec();
				}));
				hits.add(new Hit(xPlus, y, 18, 16, b -> {
					if (b == 0) ns.inc();
				}));
			}
			y += 24;
		}

		Draw.text(ctx, "Keybind", cx, y + 5, 0xFFD1D5DB, false);
		bindButton(ctx, m, right - 100, y, 100, 16, accent);
	}

	private void chip(DrawContext ctx, int x, int y, int w, String label, boolean selected, int accent) {
		boolean hv = over(x, y, w, 16);
		int bg = selected ? Colors.lerp(0xFF1A1A22, accent, 0.75f) : (hv ? 0xFF2C2C38 : 0xFF1F1F29);
		Draw.rrect(ctx, x, y, w, 16, 8, bg);
		Draw.textCentered(ctx, label, x + w / 2, y + 4, selected ? 0xFFFFFFFF : 0xFF9CA3AF, false);
	}

	private void stepButton(DrawContext ctx, int x, int y, String label, int accent) {
		boolean hv = over(x, y, 18, 16);
		Draw.rrect(ctx, x, y, 18, 16, 4, hv ? Colors.lerp(0xFF23232D, accent, 0.45f) : 0xFF23232D);
		Draw.textCentered(ctx, label, x + 9, y + 4, 0xFFFFFFFF, false);
	}

	// ------------------------------------------------------------------ input

	@Override
	public boolean mouseClicked(Click click, boolean doubled) {
		int button = click.button();
		for (int i = hits.size() - 1; i >= 0; i--) {
			Hit h = hits.get(i);
			if (h.contains(mx, my)) {
				h.action().accept(button);
				return true;
			}
		}
		// Right-click on empty space inside an options page goes back.
		if (button == 1 && options != null) {
			options = null;
			listening = null;
			return true;
		}
		listening = null;
		return true;
	}

	@Override
	public boolean keyPressed(KeyInput input) {
		int key = input.getKeycode();
		if (listening != null) {
			if (key == GLFW.GLFW_KEY_ESCAPE) {
				// cancel
			} else if (key == GLFW.GLFW_KEY_BACKSPACE || key == GLFW.GLFW_KEY_DELETE) {
				listening.key = -1;
			} else {
				listening.key = key;
			}
			listening = null;
			Config.save();
			return true;
		}
		if (key == GLFW.GLFW_KEY_ESCAPE) {
			if (options != null) options = null;
			else close();
			return true;
		}
		if (key == GLFW.GLFW_KEY_RIGHT_SHIFT) {
			if (System.currentTimeMillis() - openedAt > 300) close();
			return true;
		}
		return super.keyPressed(input);
	}

	// ------------------------------------------------------------------ helpers

	public static String keyName(int key) {
		if (key <= 0) return "None";
		if (key >= GLFW.GLFW_KEY_F1 && key <= GLFW.GLFW_KEY_F12) return "F" + (key - GLFW.GLFW_KEY_F1 + 1);
		switch (key) {
			case GLFW.GLFW_KEY_SPACE: return "Space";
			case GLFW.GLFW_KEY_LEFT_SHIFT: return "L-Shift";
			case GLFW.GLFW_KEY_RIGHT_SHIFT: return "R-Shift";
			case GLFW.GLFW_KEY_LEFT_CONTROL: return "L-Ctrl";
			case GLFW.GLFW_KEY_RIGHT_CONTROL: return "R-Ctrl";
			case GLFW.GLFW_KEY_LEFT_ALT: return "L-Alt";
			case GLFW.GLFW_KEY_RIGHT_ALT: return "R-Alt";
			case GLFW.GLFW_KEY_TAB: return "Tab";
			case GLFW.GLFW_KEY_ENTER: return "Enter";
			case GLFW.GLFW_KEY_UP: return "Up";
			case GLFW.GLFW_KEY_DOWN: return "Down";
			case GLFW.GLFW_KEY_LEFT: return "Left";
			case GLFW.GLFW_KEY_RIGHT: return "Right";
			case GLFW.GLFW_KEY_INSERT: return "Insert";
			case GLFW.GLFW_KEY_HOME: return "Home";
			case GLFW.GLFW_KEY_END: return "End";
			case GLFW.GLFW_KEY_PAGE_UP: return "PgUp";
			case GLFW.GLFW_KEY_PAGE_DOWN: return "PgDn";
			case GLFW.GLFW_KEY_CAPS_LOCK: return "Caps";
			default: break;
		}
		String n = GLFW.glfwGetKeyName(key, 0);
		return n != null ? n.toUpperCase() : "Key " + key;
	}
}
