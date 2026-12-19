package net.mangoclient.module.movement;

import net.mangoclient.core.*;
import net.mangoclient.core.Module;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerAbilities;
import net.minecraft.util.math.Vec3d;

public class Fly extends Module {
	private final ModeSetting mode = mode("Mode", "Creative", "Creative", "Velocity");
	private final NumberSetting speed = number("Speed", 1.5, 0.5, 10, 0.5);
	private int sync;

	public Fly() {
		super("Fly", "Fly freely through the air", Category.MOVEMENT);
	}

	@Override
	protected void onEnable() {
		sync = 0;
	}

	@Override
	protected void onDisable() {
		ClientPlayerEntity p = mc.player;
		if (p == null) return;
		PlayerAbilities a = p.getAbilities();
		if (!p.isCreative() && !p.isSpectator()) {
			a.allowFlying = false;
			a.flying = false;
		}
		a.setFlySpeed(0.05f);
		ServerSide.withPlayer(sp -> {
			PlayerAbilities sa = sp.getAbilities();
			if (!sp.isCreative() && !sp.isSpectator()) {
				sa.allowFlying = false;
				sa.flying = false;
			}
			sa.setFlySpeed(0.05f);
			sp.sendAbilitiesUpdate();
		});
	}

	@Override
	public void onTick() {
		ClientPlayerEntity p = mc.player;
		if (p.hasVehicle() || CameraState.freecam) return;

		if (mode.is("Creative")) {
			PlayerAbilities a = p.getAbilities();
			a.allowFlying = true;
			a.flying = true;
			a.setFlySpeed(0.05f * speed.getF());
			if (sync-- <= 0) {
				sync = 20;
				ServerSide.withPlayer(sp -> {
					sp.getAbilities().allowFlying = true;
					sp.getAbilities().flying = true;
					sp.sendAbilitiesUpdate();
				});
			}
		} else {
			double s = 0.55 * speed.get();
			Vec3d d = Move.playerDir(p.getYaw());
			double vy = Move.jump() ? s : (Move.sneak() ? -s : 0);
			p.setVelocity(d.x * s, vy, d.z * s);
			p.fallDistance = 0;
			ServerSide.withPlayer(sp -> sp.fallDistance = 0);
		}
	}
}
