package net.mangoclient.module.movement;

import net.mangoclient.core.*;
import net.mangoclient.core.Module;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Vec3d;

public class Freecam extends Module {
	private final NumberSetting speed = number("Speed", 0.6, 0.1, 4.0, 0.1);

	public Freecam() {
		super("Freecam", "Detach the camera from your body", Category.MOVEMENT);
	}

	@Override
	protected void onEnable() {
		ClientPlayerEntity p = mc.player;
		if (p == null) return;
		Vec3d eye = p.getEyePos();
		CameraState.fx = CameraState.pfx = eye.x;
		CameraState.fy = CameraState.pfy = eye.y;
		CameraState.fz = CameraState.pfz = eye.z;
		CameraState.fcYaw = p.getYaw();
		CameraState.fcPitch = p.getPitch();
		CameraState.freecam = true;
	}

	@Override
	protected void onDisable() {
		CameraState.freecam = false;
	}

	@Override
	public void onTick() {
		CameraState.pfx = CameraState.fx;
		CameraState.pfy = CameraState.fy;
		CameraState.pfz = CameraState.fz;

		double yaw = Math.toRadians(CameraState.fcYaw), pitch = Math.toRadians(CameraState.fcPitch);
		double cp = Math.cos(pitch);
		Vec3d look = new Vec3d(-Math.sin(yaw) * cp, -Math.sin(pitch), Math.cos(yaw) * cp);
		Vec3d left = new Vec3d(Math.cos(yaw), 0, Math.sin(yaw));

		var o = Move.opts();
		double f = (o.forwardKey.isPressed() ? 1 : 0) - (o.backKey.isPressed() ? 1 : 0);
		double s = (o.leftKey.isPressed() ? 1 : 0) - (o.rightKey.isPressed() ? 1 : 0);
		double u = (Move.jump() ? 1 : 0) - (Move.sneak() ? 1 : 0);

		Vec3d move = look.multiply(f).add(left.multiply(s)).add(0, u, 0);
		if (move.lengthSquared() > 0) {
			move = move.normalize().multiply(speed.get());
			CameraState.fx += move.x;
			CameraState.fy += move.y;
			CameraState.fz += move.z;
		}
	}
}
