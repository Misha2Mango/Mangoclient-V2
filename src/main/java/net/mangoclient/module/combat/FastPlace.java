package net.mangoclient.module.combat;

import net.mangoclient.core.*;
import net.mangoclient.core.Module;
import net.mangoclient.mixin.MinecraftClientAccessor;
import net.minecraft.item.BlockItem;

public class FastPlace extends Module {
	private final NumberSetting delay = number("Delay", 0, 0, 4, 1);
	private final ModeSetting items = mode("Items", "All", "All", "Blocks");

	public FastPlace() {
		super("FastPlace", "Place and use items faster", Category.COMBAT);
	}

	@Override
	public void onTick() {
		if (items.is("Blocks") && !(mc.player.getMainHandStack().getItem() instanceof BlockItem)) return;
		MinecraftClientAccessor acc = (MinecraftClientAccessor) mc;
		if (acc.getItemUseCooldown() > delay.getI()) acc.setItemUseCooldown(delay.getI());
	}
}
