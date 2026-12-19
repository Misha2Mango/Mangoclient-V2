package net.mangoclient.module.movement;

import net.mangoclient.core.*;
import net.mangoclient.core.Module;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

public class NoFall extends Module {
	private final ModeSetting mode = mode("Mode", "Server", "Server", "Packet");

	public NoFall() {
		super("NoFall", "Take no fall damage", Category.MOVEMENT);
	}

	@Override
	public void onTick() {
		ClientPlayerEntity p = mc.player;
		boolean falling = !p.isOnGround() && p.getVelocity().y < -0.1 && !p.getAbilities().flying;
		if (!falling) return;

		if (mode.is("Server") && ServerSide.available()) {
			p.fallDistance = 0;
			ServerSide.withPlayer(sp -> sp.fallDistance = 0);
		} else if (p.fallDistance > 2.0 && mc.getNetworkHandler() != null) {
			mc.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.OnGroundOnly(true, p.horizontalCollision));
			p.fallDistance = 0;
		}
	}
}
