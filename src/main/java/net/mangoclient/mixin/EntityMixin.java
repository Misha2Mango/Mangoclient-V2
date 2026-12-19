package net.mangoclient.mixin;

import net.mangoclient.core.CameraState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityMixin {
	/** Redirects mouse movement to the Freecam / Freelook camera instead of turning the player. */
	@Inject(method = "changeLookDirection", at = @At("HEAD"), cancellable = true)
	private void mango$mouse(double cursorDeltaX, double cursorDeltaY, CallbackInfo ci) {
		if ((Object) this != MinecraftClient.getInstance().player) return;
		if (CameraState.onMouse(cursorDeltaX, cursorDeltaY)) ci.cancel();
	}
}
