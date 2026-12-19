package net.mangoclient.module.render;

import net.mangoclient.core.*;
import net.mangoclient.core.Module;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

public class Tracers extends Module {
	private final ModeSetting target = mode("Target", "Players", "Players", "Hostile", "Passive", "All");
	private final ModeSetting origin = mode("Origin", "Crosshair", "Crosshair", "Bottom");
	private final NumberSetting range = number("Range", 64, 16, 256, 16);
	private final NumberSetting width = number("Width", 1, 1, 3, 1);

	public Tracers() {
		super("Tracers", "Lines pointing at nearby entities", Category.RENDER);
	}

	private boolean wanted(Entity e) {
		if (!(e instanceof LivingEntity) || !e.isAlive()) return false;
		return switch (target.get()) {
			case "Players" -> e instanceof PlayerEntity;
			case "Hostile" -> e instanceof Monster;
			case "Passive" -> !(e instanceof Monster) && !(e instanceof PlayerEntity);
			default -> true;
		};
	}

	@Override
	public void renderOverlay(DrawContext ctx, float tickProgress) {
		double[] out = new double[2];
		float sx = Projection.width / 2f;
		float sy = origin.is("Bottom") ? Projection.height : Projection.height / 2f;
		double max2 = range.get() * range.get();

		for (Entity e : mc.world.getEntities()) {
			if (e == mc.player || !wanted(e)) continue;
			if (mc.player.squaredDistanceTo(e) > max2) continue;
			Vec3d c = e.getLerpedPos(tickProgress).add(0, e.getHeight() / 2.0, 0);
			if (!Projection.project(c.x, c.y, c.z, out)) continue;
			int color = e instanceof PlayerEntity ? 0xFF3BA7FF : (e instanceof Monster ? 0xFFEF4444 : 0xFF4ADE80);
			net.mangoclient.gui.Draw.line(ctx, sx, sy, (float) out[0], (float) out[1], width.getI(), color);
		}
	}
}
