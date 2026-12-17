package com.killfx;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Spielt die Effekte rein clientseitig ab (Partikel + Sounds).
 * Effekte, die über mehrere Ticks laufen (Schockwelle, Seelenflammen), werden hier getickt.
 */
public final class EffectPlayer {
	private static final int PURPLE = 0xA040FF;

	private static final class Active {
		final EffectType type;
		final Vec3 pos;
		final float scale;
		int age = 0;

		Active(EffectType type, Vec3 pos, float scale) {
			this.type = type;
			this.pos = pos;
			this.scale = scale;
		}
	}

	private static final List<Active> ACTIVE = new ArrayList<>();

	private EffectPlayer() {
	}

	public static void play(EffectType type, Vec3 pos) {
		if (type == null || type == EffectType.NONE) {
			return;
		}
		Minecraft mc = Minecraft.getInstance();
		ClientLevel level = mc.level;
		if (level == null) {
			return;
		}
		float scale = KillFxConfig.get().effectScale / 100f;

		switch (type) {
			case SHOCKWAVE -> {
				level.playLocalSound(pos.x, pos.y, pos.z, SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, SoundSource.PLAYERS, 0.8f, 0.7f, false);
				ACTIVE.add(new Active(type, pos, scale));
			}
			case LIGHTNING -> {
				level.playLocalSound(pos.x, pos.y, pos.z, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, 1.5f, 1.0f, false);
				lightning(level, pos, scale);
			}
			case FIREWORK -> {
				level.playLocalSound(pos.x, pos.y, pos.z, SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.PLAYERS, 1.0f, 1.0f, false);
				burst(level, ParticleTypes.FIREWORK, pos, Math.round(70 * scale), 0.35 * scale);
			}
			case SOUL -> ACTIVE.add(new Active(type, pos, scale));
			case EXPLOSION -> {
				level.playLocalSound(pos.x, pos.y, pos.z, SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.PLAYERS, 1.2f, 0.8f, false);
				level.addParticle(ParticleTypes.EXPLOSION_EMITTER, pos.x, pos.y, pos.z, 0, 0, 0);
			}
			default -> {
			}
		}
	}

	public static void tick() {
		Minecraft mc = Minecraft.getInstance();
		ClientLevel level = mc.level;
		if (level == null) {
			ACTIVE.clear();
			return;
		}
		Iterator<Active> it = ACTIVE.iterator();
		while (it.hasNext()) {
			Active a = it.next();
			switch (a.type) {
				case SHOCKWAVE -> {
					shockwaveTick(level, a);
					if (a.age >= 16) it.remove();
				}
				case SOUL -> {
					soulTick(level, a);
					if (a.age >= 24) it.remove();
				}
				default -> it.remove();
			}
			a.age++;
		}
	}

	// ---------- einzelne Effekte ----------

	/** Lila, expandierender Ring (mit leichtem Nachziehen) auf Bodenhöhe. */
	private static void shockwaveTick(ClientLevel level, Active a) {
		ParticleOptions dust = new DustParticleOptions(PURPLE, 1.4f);
		double radius = (0.5 + a.age * 0.55) * a.scale;
		int points = (int) Math.max(24, radius * 18);
		for (int i = 0; i < points; i++) {
			double angle = (Math.PI * 2 * i) / points;
			double x = a.pos.x + Math.cos(angle) * radius;
			double z = a.pos.z + Math.sin(angle) * radius;
			level.addParticle(dust, x, a.pos.y + 0.15, z, 0, 0.02, 0);
		}
		// zweiter, kleinerer Ring in heller Farbe
		if (a.age > 2) {
			ParticleOptions light = new DustParticleOptions(0xE0B0FF, 1.0f);
			double r2 = radius * 0.6;
			int p2 = (int) Math.max(16, r2 * 14);
			for (int i = 0; i < p2; i++) {
				double angle = (Math.PI * 2 * i) / p2;
				level.addParticle(light, a.pos.x + Math.cos(angle) * r2, a.pos.y + 0.2, a.pos.z + Math.sin(angle) * r2, 0, 0.03, 0);
			}
		}
	}

	private static void lightning(ClientLevel level, Vec3 pos, float scale) {
		ThreadLocalRandom r = ThreadLocalRandom.current();
		double height = 14 * scale;
		for (double y = 0; y < height; y += 0.3) {
			double ox = r.nextGaussian() * 0.12;
			double oz = r.nextGaussian() * 0.12;
			level.addParticle(ParticleTypes.ELECTRIC_SPARK, pos.x + ox, pos.y + y, pos.z + oz, 0, 0, 0);
			if (r.nextInt(3) == 0) {
				level.addParticle(ParticleTypes.END_ROD, pos.x + ox, pos.y + y, pos.z + oz, 0, 0, 0);
			}
		}
		burst(level, ParticleTypes.ELECTRIC_SPARK, pos, Math.round(40 * scale), 0.45 * scale);
	}

	private static void soulTick(ClientLevel level, Active a) {
		double radius = 0.9 * a.scale;
		double height = a.age * 0.12 * a.scale;
		for (int i = 0; i < 3; i++) {
			double angle = a.age * 0.5 + i * (Math.PI * 2 / 3);
			level.addParticle(ParticleTypes.SOUL_FIRE_FLAME,
					a.pos.x + Math.cos(angle) * radius, a.pos.y - 0.5 + height, a.pos.z + Math.sin(angle) * radius,
					0, 0.04, 0);
		}
	}

	private static void burst(ClientLevel level, net.minecraft.core.particles.SimpleParticleType type, Vec3 pos, long count, double speed) {
		ThreadLocalRandom r = ThreadLocalRandom.current();
		for (long i = 0; i < count; i++) {
			double dx = r.nextGaussian();
			double dy = r.nextGaussian();
			double dz = r.nextGaussian();
			double len = Math.max(0.0001, Math.sqrt(dx * dx + dy * dy + dz * dz));
			level.addParticle(type, pos.x, pos.y, pos.z, dx / len * speed, dy / len * speed, dz / len * speed);
		}
	}
}
