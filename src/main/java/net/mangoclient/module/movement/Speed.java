package net.mangoclient.module.movement;

import net.mangoclient.core.*;
import net.mangoclient.core.Module;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Vec3d;

public class Speed extends Module {
	private final ModeSetting mode = mode("Mode", "Strafe", "Strafe", "Bhop");
	private final NumberSetting speed = number("Speed", 0.45, 0.1, 2.0, 0.05);

	public Speed() {
		super("Speed", "Move faster on the ground", Category.MOVEMENT);
	}

	@Override
	public void onTick() {
		ClientPlayerEntity p = mc.player;
		if (p.hasVehicle() || p.isGliding() || p.getAbilities().flying) return;
		Vec3d d = Move.playerDir(p.getYaw());
		if (d.lengthSquared() == 0) return;
		if (mode.is("Bhop") && p.isOnGround()) p.jump();
		Vec3d v = p.getVelocity();
		p.setVelocity(d.x * speed.get(), v.y, d.z * speed.get());
	}
}
