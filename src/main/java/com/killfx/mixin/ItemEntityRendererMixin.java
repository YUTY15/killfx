package com.killfx.mixin;

import com.killfx.GroundTransform;
import com.killfx.KillFxClient;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntityRenderer.class)
public class ItemEntityRendererMixin {
	@Inject(method = "submit", at = @At("HEAD"))
	private void killfx$begin(CallbackInfo ci, @Local(argsOnly = true) PoseStack poseStack) {
		KillFxClient.hookGround = true;
		GroundTransform.begin(poseStack);
	}

	@Inject(method = "submit", at = @At("RETURN"))
	private void killfx$end(CallbackInfo ci) {
		GroundTransform.end();
	}
}
