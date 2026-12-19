package net.mangoclient.core;

public final class Colors {
	public static final int ORANGE = 0xFFFF8A1F;
	public static final int YELLOW = 0xFFFFD93B;

	private Colors() {}

	public static int alpha(int color, int a) {
		a = Math.max(0, Math.min(255, a));
		return (a << 24) | (color & 0xFFFFFF);
	}

	public static int lerp(int a, int b, float t) {
		t = Math.max(0f, Math.min(1f, t));
		int aa = (a >>> 24), ar = (a >> 16) & 255, ag = (a >> 8) & 255, ab = a & 255;
		int ba = (b >>> 24), br = (b >> 16) & 255, bg = (b >> 8) & 255, bb = b & 255;
		int ra = (int) (aa + (ba - aa) * t);
		int rr = (int) (ar + (br - ar) * t);
		int rg = (int) (ag + (bg - ag) * t);
		int rb = (int) (ab + (bb - ab) * t);
		return (ra << 24) | (rr << 16) | (rg << 8) | rb;
	}

	/** Slowly shifting orange <-> yellow. {@code offset} shifts the phase (use per-letter or per-row). */
	public static int mango(double offset) {
		double phase = System.currentTimeMillis() / 1300.0 + offset;
		float t = (float) (0.5 + 0.5 * Math.sin(phase));
		return lerp(ORANGE, YELLOW, t);
	}
}
