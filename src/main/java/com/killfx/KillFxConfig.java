package com.killfx;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Alle Einstellungen. Werden in config/killfx.json gespeichert. */
public final class KillFxConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("killfx.json");

	// ---- Effekte ----
	public EffectType killEffect = EffectType.SHOCKWAVE;
	public EffectType maceEffect = EffectType.LIGHTNING;
	public EffectType totemEffect = EffectType.FIREWORK;
	/** Mace-Effekt nur bei einem echten Smash-Treffer (Fallhöhe) */
	public boolean maceOnlySmash = false;
	/** Größe der Effekte in Prozent */
	public int effectScale = 100;

	// ---- Totem-Pop ----
	/** true = eigene Totem-Animation (Größe einstellbar), false = Vanilla */
	public boolean totemCustomOverlay = true;
	/** Größe des Totems auf dem Bildschirm in Prozent */
	public int totemScale = 100;

	// ---- Items in der Hand ----
	public int handScale = 100;
	/** Verschiebung in 1/100 Block: X = rechts/links, Y = hoch/runter, Z = vor/zurück */
	public int handX = 0;
	public int handY = 0;
	public int handZ = 0;

	// ---- Items auf dem Boden ----
	public int groundScale = 100;

	private static KillFxConfig instance = new KillFxConfig();

	public static KillFxConfig get() {
		return instance;
	}

	public static void load() {
		try {
			if (Files.exists(FILE)) {
				KillFxConfig loaded = GSON.fromJson(Files.readString(FILE), KillFxConfig.class);
				if (loaded != null) {
					instance = loaded;
				}
			}
		} catch (Exception e) {
			KillFxClient.LOGGER.warn("Konnte killfx.json nicht lesen, nutze Standardwerte", e);
		}
		instance.clamp();
		save();
	}

	public static void save() {
		instance.clamp();
		try {
			Files.writeString(FILE, GSON.toJson(instance));
		} catch (IOException e) {
			KillFxClient.LOGGER.warn("Konnte killfx.json nicht speichern", e);
		}
	}

	public static void reset() {
		instance = new KillFxConfig();
		save();
	}

	private void clamp() {
		if (killEffect == null) killEffect = EffectType.SHOCKWAVE;
		if (maceEffect == null) maceEffect = EffectType.LIGHTNING;
		if (totemEffect == null) totemEffect = EffectType.FIREWORK;
		effectScale = Math.clamp(effectScale, 25, 300);
		totemScale = Math.clamp(totemScale, 10, 300);
		handScale = Math.clamp(handScale, 10, 300);
		handX = Math.clamp(handX, -100, 100);
		handY = Math.clamp(handY, -100, 100);
		handZ = Math.clamp(handZ, -100, 100);
		groundScale = Math.clamp(groundScale, 10, 400);
	}
}
