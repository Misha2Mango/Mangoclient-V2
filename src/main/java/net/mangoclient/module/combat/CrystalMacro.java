package net.mangoclient.module.combat;

import net.mangoclient.core.*;
import net.mangoclient.core.Module;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;

public class CrystalMacro extends Module {
	private final ModeSetting mode = mode("Mode", "Place+Break", "Place+Break", "Break", "Place");
	private final NumberSetting delay = number("Delay", 1, 0, 10, 1);
	private int cooldown;

	public CrystalMacro() {
		super("CrystalMacro", "Place and break crystals as you aim", Category.COMBAT);
	}

	@Override
	public void onTick() {
		if (cooldown > 0) {
			cooldown--;
			return;
		}
		ClientPlayerEntity p = mc.player;
		if (mc.interactionManager == null || mc.currentScreen != null) return;
		HitResult hit = mc.crosshairTarget;
		if (hit == null) return;
		boolean breaking = !mode.is("Place");
		boolean placing = !mode.is("Break");

		if (breaking && hit instanceof EntityHitResult ehr && ehr.getEntity() instanceof EndCrystalEntity crystal) {
			mc.interactionManager.attackEntity(p, crystal);
			p.swingHand(Hand.MAIN_HAND);
			cooldown = delay.getI();
			return;
		}

		if (placing && hit.getType() == HitResult.Type.BLOCK && hit instanceof BlockHitResult bhr
				&& p.getMainHandStack().isOf(Items.END_CRYSTAL) && bhr.getSide() == Direction.UP) {
			BlockPos base = bhr.getBlockPos();
			Block block = mc.world.getBlockState(base).getBlock();
			if (block != Blocks.OBSIDIAN && block != Blocks.BEDROCK) return;
			BlockPos above = base.up();
			if (!mc.world.getBlockState(above).isAir()) return;
			Box space = new Box(above.getX(), above.getY(), above.getZ(), above.getX() + 1, above.getY() + 2, above.getZ() + 1);
			if (!mc.world.getOtherEntities(null, space).isEmpty()) return;
			mc.interactionManager.interactBlock(p, Hand.MAIN_HAND, bhr);
			p.swingHand(Hand.MAIN_HAND);
			cooldown = delay.getI();
		}
	}
}
