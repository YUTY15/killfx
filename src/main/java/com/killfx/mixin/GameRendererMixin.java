package com.killfx.mixin;

import com.killfx.KillFxClient;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
	/** Wird aufgerufen, wenn eine Item-Animation (z. B. Totem-Pop) angezeigt werden soll. */
	@Inject(method = "displayItemActivation", at = @At("HEAD"), cancellable = true)
	private void killfx$onItemActivation(ItemStack stack, CallbackInfo ci) {
		KillFxClient.hookTotem = true;
		if (KillFxClient.onItemActivation(stack)) {
			ci.cancel();
		}
	}
}
