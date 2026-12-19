package net.mangoclient.module.render;

import net.mangoclient.core.*;
import net.mangoclient.core.Module;
import net.minecraft.client.option.Perspective;

public class Freelook extends Module {
	private final ModeSetting camera = mode("Camera", "Third person", "Third person", "First person");
	private Perspective previous;

	public Freelook() {
		super("Freelook", "Look around without turning", Category.RENDER);
	}

	@Override
	protected void onEnable() {
		if (mc.player == null) return;
		CameraState.lookYaw = mc.player.getYaw();
		CameraState.lookPitch = mc.player.getPitch();
		CameraState.freelook = true;
		if (camera.is("Third person")) {
			previous = mc.options.getPerspective();
			mc.options.setPerspective(Perspective.THIRD_PERSON_BACK);
		}
	}

	@Override
	protected void onDisable() {
		CameraState.freelook = false;
		if (previous != null && mc.options != null) {
			mc.options.setPerspective(previous);
			previous = null;
		}
	}
}
