package com.killfx;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.IntConsumer;
import java.util.function.Supplier;

/** Einstellungsmenü (Taste K). Drei Seiten: Effekte, Totem, Items. */
public class KillFxConfigScreen extends Screen {
	private static final int W = 220;
	private static final int ROW = 24;

	private static int page = 0;

	private final Screen parent;

	public KillFxConfigScreen(Screen parent) {
		super(Component.literal("KillFX Einstellungen"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		int cx = this.width / 2;
		KillFxConfig c = KillFxConfig.get();

		// Seiten-Tabs
		String[] names = {"Effekte", "Totem", "Items"};
		for (int i = 0; i < names.length; i++) {
			final int target = i;
			Button tab = Button.builder(Component.literal((i == page ? "> " : "") + names[i]), b -> {
				page = target;
				this.rebuildWidgets();
			}).bounds(cx - 110 + i * 75, 28, 70, 20).build();
			this.addRenderableWidget(tab);
		}

		int x = cx - W / 2;
		int y = 60;

		switch (page) {
			case 0 -> {
				addEffectButton(x, y, "Kill-Effekt", () -> c.killEffect, v -> c.killEffect = v);
				y += ROW;
				addEffectButton(x, y, "Mace-Treffer-Effekt", () -> c.maceEffect, v -> c.maceEffect = v);
				y += ROW;
				addToggle(x, y, "Mace nur bei Smash", () -> c.maceOnlySmash, v -> c.maceOnlySmash = v);
				y += ROW;
				addEffectButton(x, y, "Totem-Pop-Effekt", () -> c.totemEffect, v -> c.totemEffect = v);
				y += ROW;
				addSlider(x, y, "Effekt-Größe", 25, 300, c.effectScale, v -> c.effectScale = v);
			}
			case 1 -> {
				addToggle(x, y, "Eigene Totem-Anzeige", () -> c.totemCustomOverlay, v -> c.totemCustomOverlay = v);
				y += ROW;
				addSlider(x, y, "Totem-Größe auf dem Bildschirm", 10, 300, c.totemScale, v -> c.totemScale = v);
				y += ROW;
				addPreview(x, y);
			}
			default -> {
				addSlider(x, y, "Hand-Item Größe", 10, 300, c.handScale, v -> c.handScale = v);
				y += ROW;
				addSlider(x, y, "Hand-Item links/rechts", -100, 100, c.handX, v -> c.handX = v);
				y += ROW;
				addSlider(x, y, "Hand-Item hoch/runter", -100, 100, c.handY, v -> c.handY = v);
				y += ROW;
				addSlider(x, y, "Hand-Item vor/zurück", -100, 100, c.handZ, v -> c.handZ = v);
				y += ROW + 6;
				addSlider(x, y, "Boden-Item Größe", 10, 400, c.groundScale, v -> c.groundScale = v);
			}
		}

		int by = this.height - 52;
		this.addRenderableWidget(Button.builder(Component.literal("Alles zurücksetzen"), b -> {
			KillFxConfig.reset();
			this.rebuildWidgets();
		}).bounds(cx - 110, by, 108, 20).build());
		this.addRenderableWidget(Button.builder(Component.literal("Fertig"), b -> this.onClose())
				.bounds(cx + 2, by, 108, 20).build());
	}

	private void addPreview(int x, int y) {
		this.addRenderableWidget(Button.builder(Component.literal("Totem-Pop testen"), b -> {
			net.minecraft.world.item.ItemStack totem = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.TOTEM_OF_UNDYING);
			KillFxConfig.save();
			TotemOverlay.start(totem);
			this.onClose();
		}).bounds(x, y, W, 20).build());
	}

	private void addEffectButton(int x, int y, String label, Supplier<EffectType> get, java.util.function.Consumer<EffectType> set) {
		Button button = Button.builder(Component.literal(label + ": " + get.get().label), b -> {
			EffectType next = get.get().next();
			set.accept(next);
			b.setMessage(Component.literal(label + ": " + next.label));
		}).bounds(x, y, W, 20).build();
		this.addRenderableWidget(button);
	}

	private void addToggle(int x, int y, String label, Supplier<Boolean> get, java.util.function.Consumer<Boolean> set) {
		Button button = Button.builder(Component.literal(label + ": " + (get.get() ? "An" : "Aus")), b -> {
			boolean next = !get.get();
			set.accept(next);
			b.setMessage(Component.literal(label + ": " + (next ? "An" : "Aus")));
		}).bounds(x, y, W, 20).build();
		this.addRenderableWidget(button);
	}

	private void addSlider(int x, int y, String label, int min, int max, int value, IntConsumer set) {
		this.addRenderableWidget(new IntSlider(x, y, W, 20, label, min, max, value, set));
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
		super.render(graphics, mouseX, mouseY, delta);
		graphics.drawCenteredString(this.font, this.title, this.width / 2, 10, 0xFFFFFFFF);

		String status = "Hooks aktiv: Totem " + mark(KillFxClient.hookTotem)
				+ "  Hand " + mark(KillFxClient.hookHand)
				+ "  Boden " + mark(KillFxClient.hookGround);
		graphics.drawCenteredString(this.font, Component.literal(status), this.width / 2, this.height - 22, 0xFFAAAAAA);
	}

	private static String mark(boolean ok) {
		return ok ? "✓" : "-";
	}

	@Override
	public void removed() {
		KillFxConfig.save();
	}

	@Override
	public void onClose() {
		this.minecraft.setScreen(parent);
	}

	private static final class IntSlider extends AbstractSliderButton {
		private final String label;
		private final int min;
		private final int max;
		private final IntConsumer setter;

		IntSlider(int x, int y, int w, int h, String label, int min, int max, int value, IntConsumer setter) {
			super(x, y, w, h, Component.empty(), (value - min) / (double) (max - min));
			this.label = label;
			this.min = min;
			this.max = max;
			this.setter = setter;
			updateMessage();
		}

		private int current() {
			return (int) Math.round(min + this.value * (max - min));
		}

		@Override
		protected void updateMessage() {
			boolean percent = min >= 0;
			this.setMessage(Component.literal(label + ": " + current() + (percent ? " %" : "")));
		}

		@Override
		protected void applyValue() {
			setter.accept(current());
		}
	}
}
