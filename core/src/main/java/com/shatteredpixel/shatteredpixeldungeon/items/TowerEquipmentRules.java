package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.NewCycleChallenges;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;

import java.util.function.Supplier;

/** Converts committed upgrades into equipment benefits while the tower rule is active. */
public final class TowerEquipmentRules {

	private static final ThreadLocal<CopiedEquipmentRead> COPIED_EQUIPMENT = new ThreadLocal<>();

	private TowerEquipmentRules() {}

	public static int effectiveUpgradeLevel(int level) {
		if (level <= 5) return level;
		if (level <= 9) return 6 + (level - 6) / 2;
		return 8 + (level - 10) / 3;
	}

	public static boolean applies(Char owner) {
		return owner != null && owner == Dungeon.hero && Dungeon.isTowerChallenged(NewCycleChallenges.Option.NO_SCROLLS);
	}

	public static int levelForOwner(Char owner, Item equipment, int persistentLevel) {
		return applies(owner) ? reduce(equipment, persistentLevel) : persistentLevel;
	}

	public static int levelForHeroItem(Item equipment, int persistentLevel) {
		Hero hero = Dungeon.hero;
		if (!applies(hero) || equipment.trueLevel() <= 6) return persistentLevel;
		if (copiedRead(equipment) != null) return persistentLevel;
		return equipment.isEquipped(hero) || hero.belongings.contains(equipment)
				|| hero.belongings.attackingWeapon() == equipment
				? reduce(equipment, persistentLevel) : persistentLevel;
	}

	/** Hostile replicas read the same item instance through its usual combat methods. */
	public static <T> T readCopiedEquipment(Char reader, Item equipment, Supplier<T> read) {
		if (reader == Dungeon.hero || !applies(Dungeon.hero)) return read.get();
		CopiedEquipmentRead outer = COPIED_EQUIPMENT.get();
		COPIED_EQUIPMENT.set(new CopiedEquipmentRead(reader, equipment, outer));
		try {
			return read.get();
		} finally {
			if (outer == null) COPIED_EQUIPMENT.remove();
			else COPIED_EQUIPMENT.set(outer);
		}
	}

	/** Keeps the reader for an explicit parent/linked weapon's contribution. */
	public static int readLinkedLevel(Item equipment, Item linked) {
		CopiedEquipmentRead copy = applies(Dungeon.hero) ? copiedRead(equipment) : null;
		// Shared melee levels depend on which weapon receives the bonus.
		Supplier<Integer> read = linked instanceof MeleeWeapon
				? () -> ((MeleeWeapon) linked).buffedLvlFor(equipment) : linked::buffedLvl;
		return copy == null ? read.get() : readCopiedEquipment(copy.reader, linked, read);
	}

	private static CopiedEquipmentRead copiedRead(Item equipment) {
		for (CopiedEquipmentRead read = COPIED_EQUIPMENT.get(); read != null; read = read.outer) {
			if (read.equipment == equipment) return read;
		}
		return null;
	}

	private static final class CopiedEquipmentRead {
		final Char reader;
		final Item equipment;
		final CopiedEquipmentRead outer;

		CopiedEquipmentRead(Char reader, Item equipment, CopiedEquipmentRead outer) {
			this.reader = reader;
			this.equipment = equipment;
			this.outer = outer;
		}
	}

	private static int reduce(Item equipment, int persistentLevel) {
		int upgrades = equipment.trueLevel();
		return persistentLevel - (upgrades - effectiveUpgradeLevel(upgrades));
	}
}
