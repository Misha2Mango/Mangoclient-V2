package net.mangoclient.core;

import net.minecraft.util.math.MathHelper;

/** Shared camera data for Freecam, Freelook and the world-space overlay projection. */
public final class CameraState {
	// Freecam
	public static boolean freecam;
	public static double fx, fy, fz, pfx, pfy, pfz;
	public static float fcYaw, fcPitch;

	// Freelook
	public static boolean freelook;
	public static float lookYaw, lookPitch;

	// Actual camera used for the last rendered frame (written by CameraMixin)
	public static double camX, camY, camZ;
	public static float camYaw, camPitch;

	private CameraState() {}

	/** Returns true if the mouse movement was consumed (the player should not turn). */
	public static boolean onMouse(double dx, double dy) {
		float yawDelta = (float) dx * 0.15f;
		float pitchDelta = (float) dy * 0.15f;
		if (freecam) {
			fcYaw += yawDelta;
			fcPitch = MathHelper.clamp(fcPitch + pitchDelta, -90f, 90f);
			return true;
		}
		if (freelook) {
			lookYaw += yawDelta;
			lookPitch = MathHelper.clamp(lookPitch + pitchDelta, -90f, 90f);
			return true;
		}
		return false;
	}
}
