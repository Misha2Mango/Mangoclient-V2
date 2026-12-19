package net.mangoclient.gui;

import net.mangoclient.core.Colors;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import org.joml.Matrix3x2fStack;

public final class Draw {
	private Draw() {}

	private static TextRenderer tr() {
		return MinecraftClient.getInstance().textRenderer;
	}

	public static int textWidth(String s) {
		return tr().getWidth(s);
	}

	public static void text(DrawContext ctx, String s, int x, int y, int color, boolean shadow) {
		ctx.drawText(tr(), s, x, y, color, shadow);
	}

	public static void textCentered(DrawContext ctx, String s, int cx, int y, int color, boolean shadow) {
		ctx.drawText(tr(), s, cx - tr().getWidth(s) / 2, y, color, shadow);
	}

	/** Draws text with the shifting mango gradient, one letter at a time. Returns the width. */
	public static int gradientText(DrawContext ctx, String s, int x, int y, double spread, boolean shadow) {
		TextRenderer t = tr();
		int cx = x;
		for (int i = 0; i < s.length(); i++) {
			String ch = String.valueOf(s.charAt(i));
			ctx.drawText(t, ch, cx, y, Colors.mango(i * spread), shadow);
			cx += t.getWidth(ch);
		}
		return cx - x;
	}

	/** Rounded rectangle built from horizontal strips. */
	public static void rrect(DrawContext c, int x, int y, int w, int h, int r, int color) {
		r = Math.min(r, Math.min(w, h) / 2);
		if (r <= 0) {
			c.fill(x, y, x + w, y + h, color);
			return;
		}
		c.fill(x, y + r, x + w, y + h - r, color);
		for (int i = 0; i < r; i++) {
			double dy = r - i - 0.5;
			int inset = r - (int) Math.round(Math.sqrt(r * r - dy * dy));
			c.fill(x + inset, y + i, x + w - inset, y + i + 1, color);
			c.fill(x + inset, y + h - 1 - i, x + w - inset, y + h - i, color);
		}
	}

	/** Rounded rectangle with a 1 pixel border. {@code fill} should be opaque. */
	public static void rrectBorder(DrawContext c, int x, int y, int w, int h, int r, int border, int fill) {
		rrect(c, x, y, w, h, r, border);
		rrect(c, x + 1, y + 1, w - 2, h - 2, Math.max(0, r - 1), fill);
	}

	/** Draws a line as a rotated, filled rectangle. */
	public static void line(DrawContext c, float x1, float y1, float x2, float y2, int thickness, int color) {
		float dx = x2 - x1, dy = y2 - y1;
		float len = (float) Math.sqrt(dx * dx + dy * dy);
		if (len < 0.5f || len > 6000f) return;
		Matrix3x2fStack m = c.getMatrices();
		m.pushMatrix();
		m.translate(x1, y1);
		m.rotate((float) Math.atan2(dy, dx));
		int t = Math.max(1, thickness);
		c.fill(0, -(t / 2), (int) Math.ceil(len), t - (t / 2), color);
		m.popMatrix();
	}

	private static final String[] MANGO = {
			".....gg..",
			"....ggg..",
			"..ooogo..",
			".oyyooooo",
			"oyyoooooo",
			"oyooooorr",
			"oooooorro",
			".oooooooo",
			"..ooooo.."
	};

	/** Pixel-art mango: orange body, yellow highlight, red blush, green leaf. */
	public static void mangoIcon(DrawContext c, int x, int y, int scale) {
		for (int row = 0; row < MANGO.length; row++) {
			String line = MANGO[row];
			for (int col = 0; col < line.length(); col++) {
				int color;
				switch (line.charAt(col)) {
					case 'o' -> color = 0xFFFF9A1F;
					case 'y' -> color = 0xFFFFE066;
					case 'r' -> color = 0xFFE5484D;
					case 'g' -> color = 0xFF4CAF50;
					default -> {
						continue;
					}
				}
				c.fill(x + col * scale, y + row * scale, x + (col + 1) * scale, y + (row + 1) * scale, color);
			}
		}
	}
}
