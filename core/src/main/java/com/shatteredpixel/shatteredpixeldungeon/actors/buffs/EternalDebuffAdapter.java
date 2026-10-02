package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.watabou.utils.Bundle;
import com.watabou.utils.Reflection;

import java.util.HashSet;
import java.util.Set;

/**
 * Converts eligible negative buffs to pure data and rebuilds them later.
 * Custom buffs use their existing bundle fields; live Buff instances are never
 * retained by the saved state.
 */
public final class EternalDebuffAdapter {

	private static final Set<Class<? extends Buff>> SUPPORTED = new HashSet<>();

	static {
		// Non-FlavourBuff debuffs need explicit state adapters.
		SUPPORTED.add(Dread.class);
		SUPPORTED.add(Ooze.class);
		SUPPORTED.add(Poison.class);
		SUPPORTED.add(Burning.class);
		SUPPORTED.add(Corrosion.class);
		SUPPORTED.add(CursedBurning.class);
		SUPPORTED.add(Neurotoxin.class);
	}

	private EternalDebuffAdapter() {
	}

	public static EternalDebuffSnapshot capture(Buff buff) {
		if (buff == null || buff.type != Buff.buffType.NEGATIVE || !isSupported(buff.getClass())) {
			return null;
		}

		float remaining = remainingTurns(buff);
		if (remaining < 1f) return null;
		int storedTurns = (int) Math.floor(remaining / 2f);
		if (storedTurns < 1) return null;

		EternalDebuffSnapshot snapshot = new EternalDebuffSnapshot(
				buff.getClass().getName(), storedTurns);
		Bundle state = new Bundle();
		buff.storeInBundle(state);
		if (buff instanceof Poison) {
			snapshot.floatValue = state.getFloat("left");
		} else if (buff instanceof Neurotoxin) {
			snapshot.floatValue = ((Neurotoxin) buff).remaining();
		} else if (buff instanceof Burning) {
			snapshot.floatValue = state.getFloat("left");
			snapshot.booleanValue = state.getBoolean("acted");
			snapshot.intValue = state.getInt("burnIncrement");
		} else if (buff instanceof CursedBurning) {
			CursedBurning burning = (CursedBurning) buff;
			snapshot.floatValue = burning.remaining();
			snapshot.intValue = burning.nextHits();
			snapshot.intValue2 = burning.itemBurnIn();
		} else if (buff instanceof Corrosion) {
			snapshot.floatValue = state.getFloat("damage");
		} else if (buff instanceof Ooze) {
			snapshot.booleanValue = state.getBoolean("acted");
		} else if (buff instanceof Charm) {
			snapshot.intValue = state.getInt("object");
			snapshot.booleanValue = state.getBoolean("ignore_allies");
		} else if (buff instanceof Dread) {
			snapshot.intValue = state.getInt("object");
		}
		return snapshot;
	}

	public static float remainingTurns(Buff buff) {
		if (buff instanceof CursedBurning) {
			return ((CursedBurning) buff).remaining();
		}
		if (buff instanceof Neurotoxin) {
			return ((Neurotoxin) buff).remaining();
		}
		if (buff instanceof Poison || buff instanceof Burning
				|| buff instanceof Corrosion || buff instanceof Ooze || buff instanceof Dread) {
			Bundle state = new Bundle();
			buff.storeInBundle(state);
			return state.getFloat("left");
		}
		if (buff instanceof FlavourBuff) {
			return ((FlavourBuff) buff).getturns();
		}
		return 0f;
	}

	public static boolean apply(Char target, Char source, EternalDebuffSnapshot snapshot) {
		if (target == null || snapshot == null || snapshot.storedTurns < 1) return false;
		Class<?> resolved = Reflection.forName(snapshot.className);
		if (resolved == null || !Buff.class.isAssignableFrom(resolved)
				|| !isSupported(resolved)) {
			return false;
		}
		@SuppressWarnings("unchecked")
		Class<? extends Buff> buffClass = (Class<? extends Buff>) resolved;
		if (target.isImmune(buffClass)) return false;
		if (buffClass == Neurotoxin.class) {
			return Neurotoxin.applyUnadjusted(target, snapshot.storedTurns) != null;
		}
		if (buffClass == CursedBurning.class) {
			CursedBurning burning = CursedBurning.apply(target, snapshot.storedTurns);
			if (burning == null) return false;
			burning.restoreReplicationState(snapshot.intValue, snapshot.intValue2);
			return true;
		}

		float effectiveTurns = Math.max(0f, snapshot.storedTurns * target.resist(buffClass));
		Buff current = target.buff(buffClass);

		if (current == null) current = Buff.affect(target, buffClass);
		if (current == null) return false;

		if (current instanceof Poison) {
			((Poison) current).setUnadjusted(effectiveTurns);
		} else if (current instanceof Burning) {
			((Burning) current).setUnadjusted(effectiveTurns,
					snapshot.booleanValue, snapshot.intValue);
		} else if (current instanceof Corrosion) {
			((Corrosion) current).setUnadjusted(effectiveTurns,
					Math.max(1f, snapshot.floatValue));
		} else if (current instanceof Ooze) {
			((Ooze) current).setUnadjusted(effectiveTurns, snapshot.booleanValue);
		} else if (current instanceof Dread) {
			Dread dread = (Dread) current;
			dread.setUnadjusted(effectiveTurns, source == null ? snapshot.intValue : source.id());
		} else {
			@SuppressWarnings("unchecked")
			Class<? extends FlavourBuff> flavourClass = (Class<? extends FlavourBuff>) buffClass;
			Buff.affectUnadjusted(target, flavourClass, snapshot.storedTurns);
			if (current instanceof Charm && source != null) {
				Charm charm = (Charm) current;
				charm.object = source.id();
				charm.ignoreHeroAllies = snapshot.booleanValue;
			}
		}
		return true;
	}

	private static boolean isSupported(Class<?> buffClass) {
		return buffClass != null && (FlavourBuff.class.isAssignableFrom(buffClass)
				|| SUPPORTED.contains(buffClass));
	}
}
