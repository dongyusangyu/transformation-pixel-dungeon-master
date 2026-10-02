package com.shatteredpixel.shatteredpixeldungeon.items.weapon;

import com.watabou.utils.Bundle;
import com.watabou.utils.Bundlable;

/** Per-weapon state for the crystal enchantment. */
public final class CrystalState implements Bundlable {

	public static final float MAX_DURABILITY = 100f;
	public static final float RESTORE_THRESHOLD = 10f;

	public enum Change {
		NONE, FLAWED, CRACKED, EXHAUSTED, RECOVERED, FULL_REPAIR, FLAW_REPAIRED, CRACK_REPAIRED
	}

	private float durability = MAX_DURABILITY;
	private float visualDurability = MAX_DURABILITY;
	private boolean exhausted;

	public CrystalState() {
	}

	public CrystalState(float durability) {
		resetTo(durability);
	}

	public float durability() {
		return durability;
	}

	public float visualDurability() {
		return visualDurability;
	}

	public boolean exhausted() {
		return exhausted;
	}

	public CrystalState copy() {
		CrystalState copy = new CrystalState(durability);
		copy.visualDurability = visualDurability;
		copy.exhausted = exhausted;
		return copy;
	}

	public Change wear(float amount) {
		if (Float.isNaN(amount) || Float.isInfinite(amount) || amount <= 0f) return Change.NONE;
		float visualBefore = visualDurability;
		boolean wasExhausted = exhausted;
		setDurability(durability - amount);
		visualDurability = Math.max(0f, Math.max(durability - 10f, Math.min(visualDurability, durability)));
		if (durability <= 0f) {
			exhausted = true;
			return wasExhausted ? Change.NONE : Change.EXHAUSTED;
		}
		if (!wasExhausted && visualBefore > 50f && visualDurability <= 50f) return Change.FLAWED;
		if (!wasExhausted && visualBefore >= 10f && visualDurability < 10f) return Change.CRACKED;
		return Change.NONE;
	}

	public Change repair(float amount) {
		if (Float.isNaN(amount) || Float.isInfinite(amount) || amount <= 0f) return Change.NONE;
		float before = durability;
		float visualBefore = visualDurability;
		boolean wasExhausted = exhausted;
		setDurability(durability + amount);
		if (wasExhausted && durability >= RESTORE_THRESHOLD) {
			exhausted = false;
			visualDurability = durability;
			return durability >= MAX_DURABILITY ? Change.FULL_REPAIR : Change.RECOVERED;
		}
		if (durability >= MAX_DURABILITY) {
			visualDurability = MAX_DURABILITY;
			return before < MAX_DURABILITY ? Change.FULL_REPAIR : Change.NONE;
		}
		visualDurability = Math.min(durability, Math.max(visualDurability, durability - 10f));
		if (before < RESTORE_THRESHOLD && durability >= RESTORE_THRESHOLD) {
			visualDurability = Math.max(visualDurability, RESTORE_THRESHOLD);
		}
		if (visualBefore < 50f && visualDurability >= 50f) return Change.FLAW_REPAIRED;
		if (visualBefore < RESTORE_THRESHOLD && visualDurability >= RESTORE_THRESHOLD) return Change.CRACK_REPAIRED;
		return Change.NONE;
	}

	public void setDurability(float value) {
		if (Float.isNaN(value) || Float.isInfinite(value)) value = 0f;
		durability = Math.max(0f, Math.min(MAX_DURABILITY, value));
		if (Math.abs(durability - RESTORE_THRESHOLD) < 0.0001f) durability = RESTORE_THRESHOLD;
		if (Math.abs(durability - MAX_DURABILITY) < 0.0001f) durability = MAX_DURABILITY;
		if (Float.isNaN(visualDurability) || Float.isInfinite(visualDurability)) visualDurability = durability;
		visualDurability = Math.max(0f, Math.min(MAX_DURABILITY, visualDurability));
	}

	public void resetTo(float value) {
		resetTo(value, false);
	}

	public void resetTo(float value, boolean wasExhausted) {
		setDurability(value);
		exhausted = durability <= 0f || (wasExhausted && durability < RESTORE_THRESHOLD);
		visualDurability = durability;
	}

	public void normalizeAfterLoad() {
		setDurability(durability);
		if (durability <= 0f) exhausted = true;
		else if (exhausted && durability >= RESTORE_THRESHOLD) {
			exhausted = false;
			visualDurability = durability;
		}
		visualDurability = Math.max(0f, Math.max(durability - 10f, Math.min(visualDurability, durability)));
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		bundle.put("version", 1);
		bundle.put("durability", durability);
		bundle.put("visual_durability", visualDurability);
		bundle.put("exhausted", exhausted);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		durability = bundle.contains("durability") ? bundle.getFloat("durability") : MAX_DURABILITY;
		visualDurability = bundle.contains("visual_durability")
				? bundle.getFloat("visual_durability") : durability;
		exhausted = bundle.getBoolean("exhausted");
		normalizeAfterLoad();
	}
}
