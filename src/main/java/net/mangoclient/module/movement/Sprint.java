package net.mangoclient.module.movement;

import net.mangoclient.core.*;
import net.mangoclient.core.Module;
import net.minecraft.client.network.ClientPlayerEntity;

public class Sprint extends Module {
	private final ModeSetting mode = mode("Mode", "Forward", "Forward", "Omni");
	private final BoolSetting hunger = bool("Hunger Check", true);

	public Sprint() {
		super("Sprint", "Always keep sprinting", Category.MOVEMENT);
	}

	@Override
	public void onTick() {
		ClientPlayerEntity p = mc.player;
		if (CameraState.freecam) return;
		boolean fwd = Move.opts().forwardKey.isPressed();
		boolean any = fwd || Move.opts().backKey.isPressed() || Move.opts().leftKey.isPressed()
				|| Move.opts().rightKey.isPressed();
		boolean moving = mode.is("Omni") ? any : fwd;
		boolean fed = !hunger.value || p.getHungerManager().getFoodLevel() > 6 || p.getAbilities().allowFlying;
		if (moving && fed && !p.isSneaking() && !p.isUsingItem() && !p.horizontalCollision) {
			p.setSprinting(true);
		}
	}
}
