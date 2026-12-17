package com.killfx;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;

/** Wendet Größe und Position der Items in der Hand (Ego-Perspektive) an. */
public final class HandTransform {
	private static PoseStack active = null;

	private HandTransform() {
	}

	public static void begin(PoseStack poseStack, InteractionHand hand) {
		if (active != null) {
			return;
		}
		KillFxConfig c = KillFxConfig.get();
		if (c.handScale == 100 && c.handX == 0 && c.handY == 0 && c.handZ == 0) {
			return;
		}
		float side = 1f;
		if (Minecraft.getInstance().player != null) {
			HumanoidArm arm = hand == InteractionHand.MAIN_HAND
					? Minecraft.getInstance().player.getMainArm()
					: Minecraft.getInstance().player.getMainArm().getOpposite();
			side = arm == HumanoidArm.RIGHT ? 1f : -1f;
		}
		float s = c.handScale / 100f;
		// Position: X rechts/links, Y hoch/runter, Z vor/zurück (in 1/100 Block)
		active = poseStack;
		poseStack.pushPose();
		poseStack.translate(c.handX / 100f, c.handY / 100f, c.handZ / 100f);
		// Skalieren um die Stelle, an der das Item normalerweise sitzt, damit es nicht zur Bildmitte wandert
		float ax = 0.56f * side;
		float ay = -0.5f;
		float az = -0.7f;
		poseStack.translate(ax, ay, az);
		poseStack.scale(s, s, s);
		poseStack.translate(-ax, -ay, -az);
	}

	public static void end() {
		if (active != null) {
			active.popPose();
			active = null;
		}
	}
}
