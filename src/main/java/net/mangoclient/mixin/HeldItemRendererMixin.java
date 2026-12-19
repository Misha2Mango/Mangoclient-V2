package net.mangoclient.mixin;

import net.mangoclient.core.ModuleManager;
import net.mangoclient.module.render.ViewModel;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public abstract class HeldItemRendererMixin {
	@Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
	private void mango$viewModel(AbstractClientPlayerEntity player, float tickProgress, float pitch, Hand hand,
								 float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices,
								 OrderedRenderCommandQueue queue, int light, CallbackInfo ci) {
		ViewModel vm = ModuleManager.get(ViewModel.class);
		if (vm != null && vm.isEnabled()) vm.apply(matrices, hand);
	}
}
