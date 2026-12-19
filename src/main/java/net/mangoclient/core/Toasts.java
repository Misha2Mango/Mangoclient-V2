package net.mangoclient.core;

import net.mangoclient.gui.Draw;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class Toasts {
	private record Toast(String text, boolean on, long start) {}

	private static final List<Toast> LIST = new ArrayList<>();
	private static final long FADE_IN = 160, HOLD = 1500, FADE_OUT = 380;

	private Toasts() {}

	public static void push(String text, boolean on) {
		LIST.add(new Toast(text, on, System.currentTimeMillis()));
		if (LIST.size() > 4) LIST.remove(0);
	}

	public static void render(DrawContext ctx) {
		MinecraftClient mc = MinecraftClient.getInstance();
		long now = System.currentTimeMillis();
		int cx = ctx.getScaledWindowWidth() / 2;
		int row = 0;
		for (Iterator<Toast> it = LIST.iterator(); it.hasNext(); ) {
			Toast t = it.next();
			long age = now - t.start;
			if (age > FADE_IN + HOLD + FADE_OUT) {
				it.remove();
				continue;
			}
			float a;
			if (age < FADE_IN) a = age / (float) FADE_IN;
			else if (age < FADE_IN + HOLD) a = 1f;
			else a = 1f - (age - FADE_IN - HOLD) / (float) FADE_OUT;
			a = Math.max(0f, Math.min(1f, a));

			int tw = mc.textRenderer.getWidth(t.text);
			int w = tw + 26, h = 16;
			int slide = (int) ((1f - a) * -4);
			int x = cx - w / 2, y = 10 + row * 20 + slide;
			Draw.rrect(ctx, x, y, w, h, 5, Colors.alpha(0xFF14141C, (int) (a * 215)));
			int dot = t.on ? 0xFF4ADE80 : 0xFFF87171;
			Draw.rrect(ctx, x + 6, y + 5, 6, 6, 3, Colors.alpha(dot, (int) (a * 255)));
			Draw.text(ctx, t.text, x + 16, y + 4, Colors.alpha(0xFFFFFFFF, (int) (a * 255)), true);
			row++;
		}
	}
}
