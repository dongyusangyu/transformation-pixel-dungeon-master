package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.watabou.utils.Bundle;
import com.watabou.utils.Bundlable;

/** Pure, saveable data for one debuff captured by Eternal Power. */
public class EternalDebuffSnapshot implements Bundlable {

	public static final int VERSION = 1;

	public String className = "";
	public int storedTurns;
	public int intValue;
	public int intValue2;
	public float floatValue;
	public boolean booleanValue;

	public EternalDebuffSnapshot() {
	}

	public EternalDebuffSnapshot(String className, int storedTurns) {
		this.className = className;
		this.storedTurns = storedTurns;
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		bundle.put("version", VERSION);
		bundle.put("class", className);
		bundle.put("turns", storedTurns);
		bundle.put("int_value", intValue);
		bundle.put("int_value_2", intValue2);
		bundle.put("float_value", floatValue);
		bundle.put("boolean_value", booleanValue);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		int version = bundle.getInt("version");
		if (version > VERSION) {
			className = "";
			storedTurns = 0;
			return;
		}
		className = bundle.getString("class");
		storedTurns = Math.max(0, bundle.getInt("turns"));
		intValue = bundle.getInt("int_value");
		intValue2 = bundle.getInt("int_value_2");
		floatValue = bundle.getFloat("float_value");
		booleanValue = bundle.getBoolean("boolean_value");
	}

	@Override
	public boolean equals(Object other) {
		if (!(other instanceof EternalDebuffSnapshot)) return false;
		EternalDebuffSnapshot that = (EternalDebuffSnapshot) other;
		return storedTurns == that.storedTurns
				&& intValue == that.intValue
				&& intValue2 == that.intValue2
				&& Float.compare(floatValue, that.floatValue) == 0
				&& booleanValue == that.booleanValue
				&& className.equals(that.className);
	}

	@Override
	public int hashCode() {
		int result = className.hashCode();
		result = 31 * result + storedTurns;
		result = 31 * result + intValue;
		result = 31 * result + intValue2;
		result = 31 * result + Float.floatToIntBits(floatValue);
		result = 31 * result + (booleanValue ? 1 : 0);
		return result;
	}
}
