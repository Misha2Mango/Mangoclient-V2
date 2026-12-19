package net.mangoclient.module.movement;

import net.mangoclient.core.CameraState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.minecraft.util.math.Vec3d;

/** Shared movement input helpers. */
final class Move {
	private Move() {}

	static GameOptions opts() {
		return MinecraftClient.getInstance().options;
	}

	/** Horizontal direction from WASD relative to {@code yawDeg}. Zero vector if no keys are held. */
	static Vec3d dir(float yawDeg) {
		GameOptions o = opts();
		double f = (o.forwardKey.isPressed() ? 1 : 0) - (o.backKey.isPressed() ? 1 : 0);
		double s = (o.leftKey.isPressed() ? 1 : 0) - (o.rightKey.isPressed() ? 1 : 0);
		if (f == 0 && s == 0) return Vec3d.ZERO;
		double len = Math.sqrt(f * f + s * s);
		f /= len;
		s /= len;
		double rad = Math.toRadians(yawDeg);
		double sin = Math.sin(rad), cos = Math.cos(rad);
		return new Vec3d(-sin * f + cos * s, 0, cos * f + sin * s);
	}

	/** Same as {@link #dir} but returns zero while Freecam owns the keys. */
	static Vec3d playerDir(float yawDeg) {
		return CameraState.freecam ? Vec3d.ZERO : dir(yawDeg);
	}

	static boolean jump() {
		return opts().jumpKey.isPressed();
	}

	static boolean sneak() {
		return opts().sneakKey.isPressed();
	}

	static boolean descend() {
		return opts().sprintKey.isPressed();
	}
}
