package com.killfx;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;

/**
 * Eigene Totem-Pop-Anzeige. Ersetzt die Vanilla-Animation, damit die Größe einstellbar ist.
 * 100 % ist ungefähr so groß wie das Vanilla-Totem.
 */
public final class TotemOverlay {
	private static final int DURATION = 40;

	private static ItemStack stack = ItemStack.EMPTY;
	private static int ticksLeft = 0;

	private TotemOverlay() {
	}

	public static void start(ItemStack totem) {
		stack = totem.copy();
		ticksLeft = DURATION;
	}

	public static void tick() {
		if (ticksLeft > 0) {
			ticksLeft--;
		}
	}

	public static void render(GuiGraphics graphics, DeltaTracker delta) {
		if (ticksLeft <= 0 || stack.isEmpty()) {
			return;
		}
		Minecraft mc = Minecraft.getInstance();
		if (mc.options.hideGui) {
			return;
		}
		float partial = delta.getGameTimeDeltaPartialTick(false);
		float t = ((DURATION - ticksLeft) + partial) / DURATION;
		t = Math.max(0f, Math.min(1f, t));

		// Pop-in (schnell, mit leichtem Überschwingen), halten, dann kleiner werden
		float anim;
		if (t < 0.15f) {
			float p = t / 0.15f;
			anim = 1.15f * (1f - (1f - p) * (1f - p));
		} else if (t < 0.25f) {
			anim = 1.15f - 0.15f * ((t - 0.15f) / 0.10f);
		} else if (t < 0.8f) {
			anim = 1f;
		} else {
			anim = 1f - (t - 0.8f) / 0.2f;
		}

		int w = graphics.guiWidth();
		int h = graphics.guiHeight();
		float pixelSize = h * 0.55f * (KillFxConfig.get().totemScale / 100f) * anim;
		float k = pixelSize / 16f;
		if (k <= 0.01f) {
			return;
		}

		graphics.pose().pushMatrix();
		graphics.pose().translate(w / 2f, h / 2f);
		graphics.pose().scale(k, k);
		graphics.pose().translate(-8f, -8f);
		graphics.renderItem(stack, 0, 0);
		graphics.pose().popMatrix();
	}
}
