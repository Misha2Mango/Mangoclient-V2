package net.mangoclient.module.combat;

import net.mangoclient.core.*;
import net.mangoclient.core.Module;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;

public class AutoTotem extends Module {
	private final ModeSetting mode = mode("Mode", "Always", "Always", "Low HP");
	private final NumberSetting health = number("Health", 10, 1, 19, 1);
	private final NumberSetting delay = number("Delay", 1, 0, 10, 1);
	private int wait;

	public AutoTotem() {
		super("AutoTotem", "Keeps a totem in your off-hand", Category.COMBAT);
	}

	@Override
	public void onTick() {
		ClientPlayerEntity p = mc.player;
		if (mc.interactionManager == null) return;
		if (p.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) {
			wait = delay.getI();
			return;
		}
		if (mode.is("Low HP") && p.getHealth() > health.getF()) return;
		if (wait-- > 0) return;

		PlayerInventory inv = p.getInventory();
		for (int i = 0; i < 36; i++) {
			if (!inv.getStack(i).isOf(Items.TOTEM_OF_UNDYING)) continue;
			// Inventory index 0-8 is the hotbar (screen slots 36-44), 9-35 map straight across.
			int slot = i < 9 ? 36 + i : i;
			// Button 40 swaps the clicked slot with the off-hand.
			mc.interactionManager.clickSlot(p.playerScreenHandler.syncId, slot, 40, SlotActionType.SWAP, p);
			wait = delay.getI();
			return;
		}
	}
}
