package com.killfx;

import com.mojang.blaze3d.vertex.PoseStack;

/** Wendet die Größe von Items an, die auf dem Boden liegen. */
public final class GroundTransform {
	private static PoseStack active = null;

	private GroundTransform() {
	}

	public static void begin(PoseStack poseStack) {
		if (active != null) {
			return;
		}
		int percent = KillFxConfig.get().groundScale;
		if (percent == 100) {
			return;
		}
		float s = percent / 100f;
		active = poseStack;
		poseStack.pushPose();
		poseStack.scale(s, s, s);
	}

	public static void end() {
		if (active != null) {
			active.popPose();
			active = null;
		}
	}
}
