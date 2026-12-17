package com.killfx.mixin;

import com.killfx.HandTransform;
import com.killfx.KillFxClient;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.world.InteractionHand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public class ItemInHandRendererMixin {
	// Die Argumente der Zielmethode werden über @Local geholt, dadurch hängt der Hook nicht an der
	// genauen Parameterliste der Methode.
	@Inject(method = "renderArmWithItem", at = @At("HEAD"))
	private void killfx$begin(CallbackInfo ci,
							  @Local(argsOnly = true) PoseStack poseStack,
							  @Local(argsOnly = true) InteractionHand hand) {
		KillFxClient.hookHand = true;
		HandTransform.begin(poseStack, hand);
	}

	@Inject(method = "renderArmWithItem", at = @At("RETURN"))
	private void killfx$end(CallbackInfo ci) {
		HandTransform.end();
	}
}
