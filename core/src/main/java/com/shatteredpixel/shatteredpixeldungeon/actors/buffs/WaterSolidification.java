package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;

public class WaterSolidification extends Buff implements Char.HealingModifier {
	{
		type = buffType.POSITIVE;
		revivePersists = true;
	}

	private boolean blade;

	public static boolean bladeMode(Hero hero) {
		return hero.HP * 2 > hero.HT;
	}

	public static float bonus(Hero hero) {
		int points = hero.pointsInTalent(Talent.WATER_SOLIDIFICATION);
		if (points == 0) return 0f;
		Armor armor = hero.belongings.armor();
		return armor == null ? 0f : armor.tier * (points + 1) / 40f;
	}

	public static void sync(Hero hero, boolean announce) {
		WaterSolidification buff = hero.buff(WaterSolidification.class);
		if (bonus(hero) <= 0) {
			if (buff != null) buff.detach();
			return;
		}
		boolean blade = bladeMode(hero);
		if (buff != null && buff.blade == blade) return;
		if (buff == null) buff = Buff.affect(hero, WaterSolidification.class);
		buff.blade = blade;
		BuffIndicator.refreshHero();
		if (announce && hero.sprite != null && hero.HP > 0) {
			hero.sprite.showStatus(CharSprite.POSITIVE, buff.name());
		}
	}

	@Override public float incomingHealingReduction() { return 0; }
	@Override public void afterIncomingHealing(int requested, int actual) {
		if (actual > 0) sync((Hero) target, true);
	}

	@Override public int icon() {
		return blade ? BuffIndicator.SOLID_BLADE : BuffIndicator.SOLID_ARMOR;
	}

	@Override public String name() {
		return Messages.get(this, blade ? "blade_name" : "armor_name");
	}

	@Override public String desc() {
		return Messages.get(this, blade ? "blade_desc" : "armor_desc",
				Messages.decimalFormat("0.#", 100 * bonus((Hero) target)));
	}
}
