package net.mangoclient.gui;

import net.mangoclient.core.Colors;
import net.mangoclient.core.Module;
import net.mangoclient.core.ModuleManager;
import net.mangoclient.core.Projection;
import net.mangoclient.core.Toasts;
import net.mangoclient.module.movement.BoatFly;
import net.mangoclient.module.movement.BoatNoClip;
import net.mangoclient.module.render.BaseFinder;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.vehicle.AbstractBoatEntity;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class Hud {
	private Hud() {}

	/** Behind the vanilla HUD: ESP boxes and tracers. */
	public static void renderWorld(DrawContext ctx, RenderTickCounter counter) {
		MinecraftClient mc = MinecraftClient.getInstance();
		if (mc.player == null || mc.world == null) return;
		float tp = counter.getTickProgress(false);
		Projection.begin(mc, ctx, tp);
		for (Module m : ModuleManager.MODULES) {
			if (m.isEnabled()) m.renderOverlay(ctx, tp);
		}
	}

	/** On top of the vanilla HUD: watermark, module list, status lines, toasts. */
	public static void renderHud(DrawContext ctx, RenderTickCounter counter) {
		MinecraftClient mc = MinecraftClient.getInstance();
		if (mc.player == null || mc.world == null || mc.options.hudHidden) return;

		watermark(ctx);
		moduleList(ctx, mc);
		baseFinderStatus(ctx, mc);
		boatDebug(ctx, mc);
		Toasts.render(ctx);
	}

	private static void watermark(DrawContext ctx) {
		String label = "Mango Client";
		int tw = Draw.textWidth(label);
		int w = 5 + 9 + 4 + tw + 7, h = 15;
		Draw.rrect(ctx, 4, 4, w, h, 5, 0xB4101018);
		Draw.mangoIcon(ctx, 9, 7, 1);
		Draw.gradientText(ctx, label, 22, 7, 0.4, true);
	}

	private static void moduleList(DrawContext ctx, MinecraftClient mc) {
		List<Module> active = new ArrayList<>();
		for (Module m : ModuleManager.MODULES) if (m.isEnabled()) active.add(m);
		active.sort(Comparator.comparingInt((Module m) -> Draw.textWidth(m.name)).reversed());

		int screenW = ctx.getScaledWindowWidth();
		int y = mc.player.getStatusEffects().isEmpty() ? 4 : 30;
		for (int i = 0; i < active.size(); i++) {
			Module m = active.get(i);
			int tw = Draw.textWidth(m.name);
			int w = tw + 11, h = 13;
			int x = screenW - 4 - w;
			int color = Colors.mango(i * 0.55);
			Draw.rrect(ctx, x, y, w, h, 4, 0xA0101018);
			Draw.rrect(ctx, x + w - 3, y + 2, 2, h - 4, 1, color);
			Draw.text(ctx, m.name, x + 4, y + 3, color, true);
			y += h + 2;
		}
	}

	private static void baseFinderStatus(DrawContext ctx, MinecraftClient mc) {
		BaseFinder bf = ModuleManager.get(BaseFinder.class);
		if (bf == null || !bf.isEnabled()) return;
		String s = bf.statusLine();
		int w = Draw.textWidth(s) + 10;
		Draw.rrect(ctx, 4, 23, w, 13, 4, 0xB4101018);
		Draw.text(ctx, s, 9, 26, 0xFFFF5555, true);
	}

	private static void boatDebug(DrawContext ctx, MinecraftClient mc) {
		BoatFly fly = ModuleManager.get(BoatFly.class);
		BoatNoClip clip = ModuleManager.get(BoatNoClip.class);
		boolean any = (fly != null && fly.isEnabled()) || (clip != null && clip.isEnabled());
		if (!any || !(mc.player.getVehicle() instanceof AbstractBoatEntity boat)) return;
		String s = String.format("Boat  x: %.1f  y: %.1f  z: %.1f  speed: %.2f%s",
				boat.getX(), boat.getY(), boat.getZ(), boat.getVelocity().length(),
				(clip != null && clip.isEnabled()) ? "  [noclip]" : "");
		Draw.text(ctx, s, 4, ctx.getScaledWindowHeight() - 12, 0xFF9CA3AF, false);
	}
}
