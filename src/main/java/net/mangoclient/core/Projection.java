package net.mangoclient.core;

import net.mangoclient.mixin.GameRendererAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.mangoclient.gui.Draw;

/** Projects world positions to scaled GUI coordinates so ESP and tracers can be drawn behind the HUD. */
public final class Projection {
	private static double fx, fy, fz, rx, ry, rz, ux, uy, uz, scale;
	public static int width, height;

	private Projection() {}

	public static void begin(MinecraftClient mc, DrawContext ctx, float tickProgress) {
		double yaw = Math.toRadians(CameraState.camYaw);
		double pitch = Math.toRadians(CameraState.camPitch);
		double cp = Math.cos(pitch), sp = Math.sin(pitch), cy = Math.cos(yaw), sy = Math.sin(yaw);
		fx = -sy * cp;
		fy = -sp;
		fz = cy * cp;
		rx = -cy;
		ry = 0;
		rz = -sy;
		ux = ry * fz - rz * fy;
		uy = rz * fx - rx * fz;
		uz = rx * fy - ry * fx;
		width = ctx.getScaledWindowWidth();
		height = ctx.getScaledWindowHeight();
		float fov = ((GameRendererAccessor) mc.gameRenderer).invokeGetFov(mc.gameRenderer.getCamera(), tickProgress, true);
		scale = (height / 2.0) / Math.tan(Math.toRadians(fov) / 2.0);
	}

	/** Writes {x, y} into out and returns true if the point is in front of the camera. */
	public static boolean project(double x, double y, double z, double[] out) {
		double dx = x - CameraState.camX, dy = y - CameraState.camY, dz = z - CameraState.camZ;
		double depth = dx * fx + dy * fy + dz * fz;
		if (depth < 0.05) return false;
		double right = dx * rx + dy * ry + dz * rz;
		double up = dx * ux + dy * uy + dz * uz;
		out[0] = width / 2.0 + right / depth * scale;
		out[1] = height / 2.0 - up / depth * scale;
		return true;
	}

	private static final int[][] EDGES = {
			{0, 1}, {1, 3}, {3, 2}, {2, 0}, {4, 5}, {5, 7}, {7, 6}, {6, 4}, {0, 4}, {1, 5}, {2, 6}, {3, 7}
	};

	/** Draws the 12 edges of a world-space box. */
	public static void box3d(DrawContext ctx, Box b, int color, int thickness) {
		double[][] p = new double[8][2];
		boolean[] ok = new boolean[8];
		for (int i = 0; i < 8; i++) {
			double x = (i & 1) == 0 ? b.minX : b.maxX;
			double y = (i & 2) == 0 ? b.minY : b.maxY;
			double z = (i & 4) == 0 ? b.minZ : b.maxZ;
			ok[i] = project(x, y, z, p[i]);
		}
		for (int[] e : EDGES) {
			if (ok[e[0]] && ok[e[1]]) {
				Draw.line(ctx, (float) p[e[0]][0], (float) p[e[0]][1], (float) p[e[1]][0], (float) p[e[1]][1], thickness, color);
			}
		}
	}

	/** Draws the 2D screen rectangle that bounds a world-space box. Skips boxes with a corner behind the camera. */
	public static void rect2d(DrawContext ctx, Box b, int color) {
		double minX = Double.MAX_VALUE, minY = Double.MAX_VALUE, maxX = -Double.MAX_VALUE, maxY = -Double.MAX_VALUE;
		double[] p = new double[2];
		for (int i = 0; i < 8; i++) {
			double x = (i & 1) == 0 ? b.minX : b.maxX;
			double y = (i & 2) == 0 ? b.minY : b.maxY;
			double z = (i & 4) == 0 ? b.minZ : b.maxZ;
			if (!project(x, y, z, p)) return;
			minX = Math.min(minX, p[0]);
			maxX = Math.max(maxX, p[0]);
			minY = Math.min(minY, p[1]);
			maxY = Math.max(maxY, p[1]);
		}
		int x1 = (int) minX, y1 = (int) minY, x2 = (int) maxX, y2 = (int) maxY;
		ctx.fill(x1, y1, x2, y1 + 1, color);
		ctx.fill(x1, y2 - 1, x2, y2, color);
		ctx.fill(x1, y1, x1 + 1, y2, color);
		ctx.fill(x2 - 1, y1, x2, y2, color);
	}

	public static Vec3d center(Box b) {
		return b.getCenter();
	}
}
