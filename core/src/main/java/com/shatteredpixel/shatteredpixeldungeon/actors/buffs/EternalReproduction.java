package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Bundle;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Reflection;
import com.watabou.noosa.Image;

import java.util.ArrayList;
import java.util.LinkedHashMap;

/** Stores debuffs captured by Eternal Power without a ticking duration. */
public class EternalReproduction extends Buff {

	private static final String SNAPSHOTS = "snapshots";
	private ArrayList<EternalDebuffSnapshot> snapshots = new ArrayList<>();

	{
		type = buffType.POSITIVE;
	}

	@Override
	public int icon() {
		return BuffIndicator.WEAPON;
	}

	@Override
	public void tintIcon(Image icon) {
		icon.hardlight(0.4157f, 0.1373f, 0.8824f);
	}

	@Override
	public String desc() {
		StringBuilder details = new StringBuilder();
		for (EternalDebuffSnapshot snapshot : snapshots) {
			if (details.length() > 0) details.append("\n");
			Class<?> type = Reflection.forName(snapshot.className);
			String name = type == null ? snapshot.className : Messages.get(type, "name");
			details.append(Messages.get(this, "stored_effect", name, snapshot.storedTurns));
		}
		return Messages.get(this, "desc", snapshotCount(), details.toString());
	}

	@Override
	public boolean act() {
		diactivate();
		return true;
	}

	public boolean hasSnapshots() {
		return !snapshots.isEmpty();
	}

	public int snapshotCount() {
		return snapshots.size();
	}

	public ArrayList<EternalDebuffSnapshot> snapshots() {
		return new ArrayList<>(snapshots);
	}

	public void replace(ArrayList<EternalDebuffSnapshot> replacement) {
		snapshots = replacement == null ? new ArrayList<>() : new ArrayList<>(replacement);
		if (snapshots.isEmpty() && target != null) detach();
	}

	public void applyTo(Char target, Char source) {
		if (target == null || source == null || target.alignment == source.alignment || !hasSnapshots()) {
			return;
		}
		ArrayList<EternalDebuffSnapshot> pending = snapshots();
		snapshots.clear();
		for (EternalDebuffSnapshot snapshot : pending) {
			EternalDebuffAdapter.apply(target, source, snapshot);
		}
		detach();
	}

	public static ArrayList<EternalDebuffSnapshot> capture(Char target) {
		LinkedHashMap<String, EternalDebuffSnapshot> unique = new LinkedHashMap<>();
		if (target == null) return new ArrayList<>();
		for (Buff buff : target.buffs()) {
			EternalDebuffSnapshot snapshot = EternalDebuffAdapter.capture(buff);
			if (snapshot == null) continue;
			EternalDebuffSnapshot previous = unique.get(snapshot.className);
			if (previous == null || previous.storedTurns < snapshot.storedTurns) {
				unique.put(snapshot.className, snapshot);
			}
		}
		return new ArrayList<>(unique.values());
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(SNAPSHOTS, snapshots);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		snapshots = new ArrayList<>();
		for (Bundlable object : bundle.getCollection(SNAPSHOTS)) {
			if (object instanceof EternalDebuffSnapshot) {
				EternalDebuffSnapshot snapshot = (EternalDebuffSnapshot) object;
				if (snapshot.storedTurns > 0 && snapshot.className != null
						&& !snapshot.className.isEmpty()) {
					snapshots.add(snapshot);
				}
			}
		}
	}
}
