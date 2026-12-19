package net.mangoclient.module.render;

import net.mangoclient.core.*;
import net.mangoclient.core.Module;
import net.minecraft.block.entity.*;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.chunk.WorldChunk;

public class StorageEsp extends Module {
	private final ModeSetting style = mode("Style", "Box", "Box", "Rect");
	private final NumberSetting range = number("Range", 64, 16, 128, 8);
	private final BoolSetting barrels = bool("Barrels", true);
	private final BoolSetting shulkers = bool("Shulkers", true);

	public StorageEsp() {
		super("StorageESP", "Outline chests through walls", Category.RENDER);
	}

	private int colorFor(BlockEntity be) {
		if (be instanceof TrappedChestBlockEntity) return 0xFFEF4444;
		if (be instanceof ChestBlockEntity) return 0xFFFF9A1F;
		if (be instanceof EnderChestBlockEntity) return 0xFFA855F7;
		if (barrels.value && be instanceof BarrelBlockEntity) return 0xFFC08457;
		if (shulkers.value && be instanceof ShulkerBoxBlockEntity) return 0xFFF472B6;
		return 0;
	}

	@Override
	public void renderOverlay(DrawContext ctx, float tickProgress) {
		ClientPlayerEntity p = mc.player;
		double max = range.get();
		double max2 = max * max;
		int r = (int) (max / 16) + 1;
		int pcx = p.getBlockX() >> 4, pcz = p.getBlockZ() >> 4;

		for (int cx = pcx - r; cx <= pcx + r; cx++) {
			for (int cz = pcz - r; cz <= pcz + r; cz++) {
				WorldChunk chunk = mc.world.getChunkManager().getWorldChunk(cx, cz);
				if (chunk == null) continue;
				for (BlockEntity be : chunk.getBlockEntities().values()) {
					int color = colorFor(be);
					if (color == 0) continue;
					BlockPos pos = be.getPos();
					if (p.squaredDistanceTo(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) > max2) continue;
					Box box = new Box(pos.getX() + 0.06, pos.getY(), pos.getZ() + 0.06,
							pos.getX() + 0.94, pos.getY() + 0.88, pos.getZ() + 0.94);
					if (style.is("Rect")) Projection.rect2d(ctx, box, color);
					else Projection.box3d(ctx, box, color, 1);
				}
			}
		}
	}
}
