package net.mangoclient.mixin;

import net.mangoclient.core.CameraState;
import net.minecraft.client.input.KeyboardInput;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.Vec2f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
public abstract class KeyboardInputMixin {
	@Shadow public PlayerInput playerInput;
	@Shadow protected Vec2f movementVector;

	/** While Freecam is on the keys move the camera, not the player. */
	@Inject(method = "tick", at = @At("TAIL"))
	private void mango$freeze(CallbackInfo ci) {
		if (CameraState.freecam) {
			this.playerInput = PlayerInput.DEFAULT;
			this.movementVector = Vec2f.ZERO;
		}
	}
}
