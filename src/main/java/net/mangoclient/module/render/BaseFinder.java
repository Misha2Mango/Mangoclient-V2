package net.mangoclient.module.render;

import net.mangoclient.core.*;
import net.mangoclient.core.Module;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.math.Box;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;

import java.util.*;

/**
 * Looks for chunks packed with player-made blocks (chests, furnaces, beds, planks, glass...).
 * It is a heuristic: villages and other structures can score high too, so tune Min Score.
 */
public class BaseFinder extends Module {
	private record Result(int cx, int cz, int score, int y) {}

	private static final Map<Block, Integer> WEIGHTS = new IdentityHashMap<>();

	static {
		for (Block b : new Block[]{Blocks.CHEST, Blocks.TRAPPED_CHEST, Blocks.BARREL, Blocks.ENDER_CHEST,
				Blocks.FURNACE, Blocks.BLAST_FURNACE, Blocks.SMOKER, Blocks.HOPPER, Blocks.DISPENSER,
				Blocks.DROPPER, Blocks.CRAFTING_TABLE, Blocks.ENCHANTING_TABLE, Blocks.BREWING_STAND,
				Blocks.BEACON, Blocks.JUKEBOX, Blocks.BOOKSHELF, Blocks.TNT}) {
			WEIGHTS.put(b, 8);
		}
		WEIGHTS.put(Blocks.OBSIDIAN, 2);
		WEIGHTS.put(Blocks.GLASS, 2);
		WEIGHTS.put(Blocks.GLASS_PANE, 1);
		WEIGHTS.put(Blocks.BRICKS, 1);
		WEIGHTS.put(Blocks.STONE_BRICKS, 1);
		WEIGHTS.put(Blocks.TORCH, 1);
		WEIGHTS.put(Blocks.WALL_TORCH, 1);
		WEIGHTS.put(Blocks.LANTERN, 2);
	}

	private static int weight(BlockState s) {
		Integer w = WEIGHTS.get(s.getBlock());
		if (w != null) return w;
		if (s.isIn(BlockTags.BEDS) || s.isIn(BlockTags.SHULKER_BOXES)) return 8;
		if (s.isIn(BlockTags.ANVIL)) return 6;
		if (s.isIn(BlockTags.DOORS)) return 2;
		if (s.isIn(BlockTags.PLANKS) || s.isIn(BlockTags.WOOL)) return 1;
		return 0;
	}

	private final NumberSetting range = number("Range", 8, 2, 16, 1);
	private final NumberSetting minScore = number("Min Score", 100, 10, 500, 10);
	private final NumberSetting speed = number("Scan Speed", 4, 1, 16, 1);

	private final Map<Long, Result> results = new HashMap<>();
	private final ArrayDeque<int[]> queue = new ArrayDeque<>();

	public BaseFinder() {
		super("BaseFinder", "Spot chunks full of builds", Category.RENDER);
	}

	@Override
	protected void onDisable() {
		results.clear();
		queue.clear();
	}

	private static long key(int cx, int cz) {
		return ((long) cx << 32) ^ (cz & 0xFFFFFFFFL);
	}

	@Override
	public void onTick() {
		ClientPlayerEntity p = mc.player;
		int pcx = p.getBlockX() >> 4, pcz = p.getBlockZ() >> 4;
		int r = range.getI();

		if (queue.isEmpty()) {
			List<int[]> list = new ArrayList<>();
			for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++) list.add(new int[]{pcx + dx, pcz + dz});
			list.sort(Comparator.comparingInt(a -> (a[0] - pcx) * (a[0] - pcx) + (a[1] - pcz) * (a[1] - pcz)));
			queue.addAll(list);
			results.keySet().removeIf(k -> {
				Result res = results.get(k);
				return Math.abs(res.cx - pcx) > r + 2 || Math.abs(res.cz - pcz) > r + 2;
			});
		}

		for (int n = 0; n < speed.getI() && !queue.isEmpty(); n++) {
			int[] c = queue.poll();
			WorldChunk chunk = mc.world.getChunkManager().getWorldChunk(c[0], c[1]);
			if (chunk == null) {
				results.remove(key(c[0], c[1]));
				continue;
			}
			results.put(key(c[0], c[1]), scan(chunk, c[0], c[1]));
		}
	}

	private static Result scan(WorldChunk chunk, int cx, int cz) {
		ChunkSection[] sections = chunk.getSectionArray();
		int total = 0, best = 0, bestIndex = 0;
		for (int i = 0; i < sections.length; i++) {
			ChunkSection section = sections[i];
			if (section == null || section.isEmpty()) continue;
			if (!section.hasAny(s -> weight(s) > 0)) continue;
			int[] sum = {0};
			section.getBlockStateContainer().count((state, count) -> {
				int w = weight(state);
				if (w > 0) sum[0] += w * count;
			});
			total += sum[0];
			if (sum[0] > best) {
				best = sum[0];
				bestIndex = i;
			}
		}
		return new Result(cx, cz, total, chunk.getBottomY() + bestIndex * 16);
	}

	private List<Result> found() {
		ClientPlayerEntity p = mc.player;
		double px = p.getX(), pz = p.getZ();
		List<Result> out = new ArrayList<>();
		for (Result r : results.values()) if (r.score >= minScore.get()) out.add(r);
		out.sort(Comparator.comparingDouble(r -> dist2(r, px, pz)));
		return out;
	}

	private static double dist2(Result r, double px, double pz) {
		double dx = r.cx * 16 + 8 - px, dz = r.cz * 16 + 8 - pz;
		return dx * dx + dz * dz;
	}

	/** One line for the HUD, shown in red under the watermark. */
	public String statusLine() {
		List<Result> f = found();
		if (f.isEmpty()) return "BaseFinder: scanning... (" + results.size() + " chunks)";
		Result nearest = f.get(0);
		double d = Math.sqrt(dist2(nearest, mc.player.getX(), mc.player.getZ()));
		String more = f.size() > 1 ? "  +" + (f.size() - 1) + " more" : "";
		return String.format("BaseFinder: base near %d, %d  (%d blocks)%s", nearest.cx * 16 + 8, nearest.cz * 16 + 8, (int) d, more);
	}

	@Override
	public void renderOverlay(DrawContext ctx, float tickProgress) {
		List<Result> f = found();
		int shown = 0;
		for (Result r : f) {
			if (shown++ >= 6) break;
			Box box = new Box(r.cx * 16, r.y, r.cz * 16, r.cx * 16 + 16, r.y + 16, r.cz * 16 + 16);
			Projection.box3d(ctx, box, 0xFFFF4D4D, 1);
		}
	}
}
