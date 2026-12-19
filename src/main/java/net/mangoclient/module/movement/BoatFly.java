package net.mangoclient.module.movement;

import net.mangoclient.core.*;
import net.mangoclient.core.Module;
import net.minecraft.entity.vehicle.AbstractBoatEntity;
import net.minecraft.util.math.Vec3d;

public class BoatFly extends Module {
	private final NumberSetting horizontal = number("Horizontal", 0.8, 0.1, 4.0, 0.1);
	private final NumberSetting vertical = number("Vertical", 0.5, 0.1, 3.0, 0.1);

	public BoatFly() {
		super("BoatFly", "Fly boats through the sky", Category.MOVEMENT);
	}

	/** Steers a boat: WASD along your view, Space up, Ctrl down, hover when idle. */
	static void drive(AbstractBoatEntity boat, double h, double v) {
		float yaw = mc.player.getYaw();
		boat.setYaw(yaw);
		Vec3d d = Move.dir(yaw);
		double vy = Move.jump() ? v : (Move.descend() ? -v : 0);
		boat.setNoGravity(true);
		// The boat multiplies horizontal velocity by 0.9 each tick, so pre-compensate.
		boat.setVelocity(d.x * h / 0.9, vy, d.z * h / 0.9);
	}

	@Override
	public void onTick() {
		if (mc.player.getVehicle() instanceof AbstractBoatEntity boat) {
			drive(boat, horizontal.get(), vertical.get());
		}
	}

	@Override
	protected void onDisable() {
		if (mc.player != null && mc.player.getVehicle() instanceof AbstractBoatEntity boat) {
			boat.setNoGravity(false);
		}
	}
}
