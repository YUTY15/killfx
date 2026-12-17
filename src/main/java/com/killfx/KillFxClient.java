package com.killfx;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class KillFxClient implements ClientModInitializer {
	public static final String MOD_ID = "killfx";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	/** Werden auf true gesetzt, sobald der jeweilige Hook im Spiel wirklich gelaufen ist (Anzeige im Menü). */
	public static volatile boolean hookTotem = false;
	public static volatile boolean hookHand = false;
	public static volatile boolean hookGround = false;

	private static KeyMapping openKey;

	/** Letztes Ziel, das ich geschlagen habe – für die Kill-Erkennung. */
	private static LivingEntity lastTarget = null;
	private static int lastTargetTicks = 0;

	@Override
	public void onInitializeClient() {
		KillFxConfig.load();

		KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"));
		openKey = KeyBindingHelper.registerKeyBinding(
				new KeyMapping("key.killfx.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, category));

		HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(MOD_ID, "totem_overlay"), TotemOverlay::render);

		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			while (openKey.consumeClick()) {
				mc.setScreen(new KillFxConfigScreen(mc.screen));
			}
			TotemOverlay.tick();
			EffectPlayer.tick();
			checkKill();
		});

		AttackEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
			if (level.isClientSide()) {
				onAttack(player, entity);
			}
			return InteractionResult.PASS;
		});

		LOGGER.info("KillFX geladen");
	}

	private static void onAttack(Player player, Entity target) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || player != mc.player || !(target instanceof LivingEntity living)) {
			return;
		}
		lastTarget = living;
		lastTargetTicks = 0;

		KillFxConfig cfg = KillFxConfig.get();
		if (cfg.maceEffect != EffectType.NONE && player.getMainHandItem().is(Items.MACE)) {
			boolean smash = player.fallDistance > 1.5;
			if (smash || !cfg.maceOnlySmash) {
				EffectPlayer.play(cfg.maceEffect, center(living));
			}
		}
	}

	private static void checkKill() {
		if (lastTarget == null) {
			return;
		}
		if (++lastTargetTicks > 100) {
			lastTarget = null;
			return;
		}
		if (lastTarget.isDeadOrDying()) {
			EffectPlayer.play(KillFxConfig.get().killEffect, center(lastTarget));
			lastTarget = null;
		}
	}

	private static Vec3 center(Entity e) {
		return new Vec3(e.getX(), e.getY() + e.getBbHeight() * 0.5, e.getZ());
	}

	/**
	 * Wird vom GameRenderer-Mixin aufgerufen, wenn eine Item-Animation startet.
	 *
	 * @return true = Vanilla-Animation unterdrücken (wir zeigen unsere eigene)
	 */
	public static boolean onItemActivation(ItemStack stack) {
		if (!stack.is(Items.TOTEM_OF_UNDYING)) {
			return false;
		}
		Minecraft mc = Minecraft.getInstance();
		KillFxConfig cfg = KillFxConfig.get();
		if (mc.player != null && cfg.totemEffect != EffectType.NONE) {
			EffectPlayer.play(cfg.totemEffect, new Vec3(mc.player.getX(), mc.player.getY() + mc.player.getBbHeight() * 0.5, mc.player.getZ()));
		}
		if (cfg.totemCustomOverlay) {
			TotemOverlay.start(stack);
			return true;
		}
		return false;
	}
}
