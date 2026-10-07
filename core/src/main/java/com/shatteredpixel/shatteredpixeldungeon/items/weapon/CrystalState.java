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
	private float maxDurability = MAX_DURABILITY;
	private boolean exhausted;

	public CrystalState() {
	}

	public CrystalState(float durability) {
		resetTo(durability);
	}

	public CrystalState(float durability, float maxDurability) {
		this.maxDurability = validMaximum(maxDurability);
		resetTo(durability);
	}

	public float durability() {
		return durability;
	}

	public float visualDurability() {
		return visualDurability;
	}

	public float maxDurability() {
		return maxDurability;
	}

	public boolean exhausted() {
		return exhausted;
	}

	public CrystalState copy() {
		CrystalState copy = new CrystalState(durability, maxDurability);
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
		if (!wasExhausted && visualBefore > maxDurability / 2f
				&& visualDurability <= maxDurability / 2f) return Change.FLAWED;
		float crackedThreshold = crackedThreshold();
		if (!wasExhausted && visualBefore > crackedThreshold
				&& visualDurability <= crackedThreshold) return Change.CRACKED;
		return Change.NONE;
	}

	public Change repair(float amount) {
		if (Float.isNaN(amount) || Float.isInfinite(amount) || amount <= 0f) return Change.NONE;
		float before = durability;
		float visualBefore = visualDurability;
		boolean wasExhausted = exhausted;
		setDurability(durability + amount);
		float restoreThreshold = restoreThreshold();
		if (wasExhausted && durability >= restoreThreshold) {
			exhausted = false;
			visualDurability = durability;
			return durability >= maxDurability ? Change.FULL_REPAIR : Change.RECOVERED;
		}
		if (durability >= maxDurability) {
			visualDurability = maxDurability;
			return before < maxDurability ? Change.FULL_REPAIR : Change.NONE;
		}
		visualDurability = Math.min(durability, Math.max(visualDurability, durability - 10f));
		if (before < restoreThreshold && durability >= restoreThreshold) {
			visualDurability = Math.max(visualDurability, restoreThreshold);
		}
		if (maxDurability <= 50f) {
			if (visualBefore <= maxDurability / 2f && visualDurability > maxDurability / 2f) return Change.FLAW_REPAIRED;
			if (visualBefore <= crackedThreshold() && visualDurability > crackedThreshold()) return Change.CRACK_REPAIRED;
		} else {
			if (visualBefore < maxDurability / 2f && visualDurability >= maxDurability / 2f) return Change.FLAW_REPAIRED;
			if (visualBefore < crackedThreshold() && visualDurability >= crackedThreshold()) return Change.CRACK_REPAIRED;
		}
		return Change.NONE;
	}

	public void setDurability(float value) {
		if (Float.isNaN(value) || Float.isInfinite(value)) value = 0f;
		durability = Math.max(0f, Math.min(maxDurability, value));
		float restoreThreshold = restoreThreshold();
		if (Math.abs(durability - restoreThreshold) < 0.0001f) durability = restoreThreshold;
		if (Math.abs(durability - maxDurability) < 0.0001f) durability = maxDurability;
		if (Float.isNaN(visualDurability) || Float.isInfinite(visualDurability)) visualDurability = durability;
		visualDurability = Math.max(0f, Math.min(maxDurability, visualDurability));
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
		else if (exhausted && durability >= restoreThreshold()) {
			exhausted = false;
			visualDurability = durability;
		}
		visualDurability = Math.max(0f, Math.max(durability - 10f, Math.min(visualDurability, durability)));
	}

	/** Scales a saved state once when a weapon's durability model changes. */
	public void migrateToMaximum(float newMaximum) {
		newMaximum = validMaximum(newMaximum);
		if (Math.abs(maxDurability - newMaximum) < 0.0001f) return;
		float scale = newMaximum / maxDurability;
		durability *= scale;
		visualDurability *= scale;
		maxDurability = newMaximum;
		setDurability(durability);
	}

	public void clearExhausted() {
		exhausted = false;
	}

	private float restoreThreshold() {
		return maxDurability <= 50f ? Math.min(RESTORE_THRESHOLD, maxDurability / 5f) : RESTORE_THRESHOLD;
	}

	private float crackedThreshold() {
		return maxDurability <= 50f ? Math.min(3f, maxDurability / 5f) : RESTORE_THRESHOLD;
	}

	private static float validMaximum(float value) {
		return Float.isNaN(value) || Float.isInfinite(value) || value <= 0f
				? MAX_DURABILITY : value;
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		bundle.put("version", 2);
		bundle.put("durability", durability);
		bundle.put("visual_durability", visualDurability);
		bundle.put("max_durability", maxDurability);
		bundle.put("exhausted", exhausted);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		maxDurability = bundle.contains("max_durability")
				? validMaximum(bundle.getFloat("max_durability")) : MAX_DURABILITY;
		durability = bundle.contains("durability") ? bundle.getFloat("durability") : MAX_DURABILITY;
		visualDurability = bundle.contains("visual_durability")
				? bundle.getFloat("visual_durability") : durability;
		exhausted = bundle.getBoolean("exhausted");
		normalizeAfterLoad();
	}
}
