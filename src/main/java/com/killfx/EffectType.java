package com.killfx;

/** Alle Effekte, die man für Kill / Mace / Totem auswählen kann. */
public enum EffectType {
	NONE("Aus"),
	SHOCKWAVE("Schockwelle (lila)"),
	LIGHTNING("Blitz"),
	FIREWORK("Feuerwerk"),
	SOUL("Seelenflammen"),
	EXPLOSION("Explosion");

	public final String label;

	EffectType(String label) {
		this.label = label;
	}

	public EffectType next() {
		EffectType[] all = values();
		return all[(ordinal() + 1) % all.length];
	}
}
