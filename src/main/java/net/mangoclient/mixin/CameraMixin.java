package net.mangoclient.mixin;

import net.mangoclient.core.CameraState;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {
	@Shadow private Vec3d pos;
	@Shadow private float yaw;
	@Shadow private float pitch;
	@Shadow private boolean thirdPerson;

	@Shadow protected abstract void setRotation(float yaw, float pitch);

	@Shadow protected abstract void setPos(double x, double y, double z);

	@Shadow protected abstract void moveBy(float x, float y, float z);

	@Shadow protected abstract float clipToSpace(float distance);

	@Inject(method = "update", at = @At("TAIL"))
	private void mango$update(World area, Entity focusedEntity, boolean thirdPersonArg, boolean inverseView,
							  float tickProgress, CallbackInfo ci) {
		if (CameraState.freecam) {
			double x = MathHelper.lerp(tickProgress, CameraState.pfx, CameraState.fx);
			double y = MathHelper.lerp(tickProgress, CameraState.pfy, CameraState.fy);
			double z = MathHelper.lerp(tickProgress, CameraState.pfz, CameraState.fz);
			this.setRotation(CameraState.fcYaw, CameraState.fcPitch);
			this.setPos(x, y, z);
			this.thirdPerson = true; // makes the real player model render
		} else if (CameraState.freelook && focusedEntity != null) {
			Vec3d eye = focusedEntity.getCameraPosVec(tickProgress);
			this.setRotation(CameraState.lookYaw, CameraState.lookPitch);
			this.setPos(eye.x, eye.y, eye.z);
			if (thirdPersonArg) {
				this.moveBy(-this.clipToSpace(4.0F), 0.0F, 0.0F);
			}
		}
		CameraState.camX = this.pos.x;
		CameraState.camY = this.pos.y;
		CameraState.camZ = this.pos.z;
		CameraState.camYaw = this.yaw;
		CameraState.camPitch = this.pitch;
	}
}
