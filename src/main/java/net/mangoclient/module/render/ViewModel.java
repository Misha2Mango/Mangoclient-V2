package net.mangoclient.module.render;

import net.mangoclient.core.*;
import net.mangoclient.core.Module;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Hand;

public class ViewModel extends Module {
	private final NumberSetting x = number("X", 0, -1.5, 1.5, 0.05);
	private final NumberSetting y = number("Y", 0, -1.5, 1.5, 0.05);
	private final NumberSetting z = number("Z", 0, -1.5, 1.5, 0.05);
	private final NumberSetting scale = number("Scale", 1.0, 0.2, 2.0, 0.05);
	private final ModeSetting hands = mode("Hand", "Both", "Both", "Main", "Off");

	public ViewModel() {
		super("ViewModel", "Move and resize your held item", Category.RENDER);
	}

	/** Called from HeldItemRendererMixin right before a hand is drawn. */
	public void apply(MatrixStack matrices, Hand hand) {
		if (hands.is("Main") && hand != Hand.MAIN_HAND) return;
		if (hands.is("Off") && hand != Hand.OFF_HAND) return;
		matrices.translate(x.get(), y.get(), z.get());
		float s = scale.getF();
		matrices.scale(s, s, s);
	}
}
