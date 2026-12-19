package net.mangoclient.module.movement;

import net.mangoclient.core.*;
import net.mangoclient.core.Module;
import net.minecraft.entity.vehicle.AbstractBoatEntity;

public class BoatNoClip extends Module {
	private final NumberSetting horizontal = number("Horizontal", 0.5, 0.1, 4.0, 0.1);
	private final NumberSetting vertical = number("Vertical", 0.4, 0.1, 3.0, 0.1);
	private final BoolSetting protect = bool("Anti-Suffocate", true);
	private boolean protecting;

	public BoatNoClip() {
		super("BoatNoClip", "Ghost boat through blocks", Category.MOVEMENT);
	}

	@Override
	public void onTick() {
		if (!(mc.player.getVehicle() instanceof AbstractBoatEntity boat)) {
			release();
			return;
		}

		// Let BoatFly steer if it is on, otherwise steer here so the boat does not just fall through the world.
		BoatFly fly = ModuleManager.get(BoatFly.class);
		if (fly == null || !fly.isEnabled()) BoatFly.drive(boat, horizontal.get(), vertical.get());

		boat.noClip = true;
		double x = boat.getX(), y = boat.getY(), z = boat.getZ();
		// Keep the server-side boat in step with the client one so the server does not push it back out of blocks.
		ServerSide.withEntity(boat, e -> {
			e.noClip = true;
			e.setNoGravity(true);
			e.setPosition(x, y, z);
		});

		if (protect.value) {
			protecting = true;
			ServerSide.withPlayer(sp -> sp.setInvulnerable(true));
		} else if (protecting) {
			release();
		}
	}

	private void release() {
		if (protecting) {
			protecting = false;
			ServerSide.withPlayer(sp -> sp.setInvulnerable(false));
		}
	}

	@Override
	protected void onDisable() {
		release();
		if (mc.player != null && mc.player.getVehicle() instanceof AbstractBoatEntity boat) {
			boat.noClip = false;
			boat.setNoGravity(false);
			ServerSide.withEntity(boat, e -> {
				e.noClip = false;
				e.setNoGravity(false);
			});
		}
	}
}
