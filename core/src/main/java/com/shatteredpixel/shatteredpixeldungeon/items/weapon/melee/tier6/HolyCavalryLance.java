package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.tier6;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Stamina;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.SpeedLance;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.EXItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

public class HolyCavalryLance extends SpeedLance {

	{
		tier = 6;
		image = EXItemSpriteSheet.HOLY_CAVALRY_LANCE;
	}

	@Override
	public int max(int level) {
		return 30 + 6 * level;
	}

	@Override
	protected float damagePerExcessSpeed() {
		return 0.75f;
	}

	@Override
	public void activate(Char owner) {
		super.activate(owner);
		syncCharge(owner);
	}

	@Override
	public void onHeroStep(Hero hero, int from, int to) {
		if (from != to && hero.primaryWeapon() == this) onOrdinaryStep(hero);
	}

	@Override
	protected void duelistAbility(Hero hero, Integer cell) {
		if (!isEquipped(hero) || !canUseWeaponAbilityAction(hero) || effectiveEncumbrance(hero) > 0
				|| !canPayAbilityCost(hero, Buff.affect(hero, Charger.class), abilityChargeUse(hero, null))) return;
		boolean mainHand = hero.primaryWeapon() == this;
		Charge charge = mainHand ? syncCharge(hero) : null;
		if (mainHand && charge == null) return;
		beforeAbilityUsed(hero, null);
		try {
			if (charge != null) charge.steps = Charge.MAX_STEPS;
			int duration = abilityDuration(level());
			// Instant abilities include the current turn in the displayed duration.
			if (duration > 0) Buff.prolong(hero, Stamina.class, duration - 1);
			if (hero.sprite != null) hero.sprite.operate(hero.pos, hero.sprite::finishOperateAnimation);
			BuffIndicator.refreshHero();
		} finally {
			afterAbilityUsed(hero);
		}
		// No spend: the player can act immediately after preparing the charge.
		hero.next();
	}

	@Override
	public String statsInfo() {
		return Messages.get(this, "stats_desc");
	}

	@Override
	public String abilityInfo() {
		boolean identified = isIdentified();
		return Messages.get(this, identified ? "ability_desc" : "typical_ability_desc",
				abilityDuration(identified ? level() : 0));
	}

	@Override
	public ArrayList<UpgradeAbilityStat> upgradeAbilityStats(int level) {
		ArrayList<UpgradeAbilityStat> stats = new ArrayList<>();
		stats.add(abilityStat(UpgradeAbilityStatType.DURATION,
				Integer.toString(abilityDuration(isIdentified() ? level : Math.max(0, Math.min(1, level))))));
		return stats;
	}

	private static int abilityDuration(int level) {
		return Math.max(0, 2 + level);
	}

	public static Charge syncCharge(Char owner) {
		KindOfWeapon weapon = owner.primaryWeapon();
		Charge charge = owner.buff(Charge.class);
		if (!(weapon instanceof HolyCavalryLance)) {
			if (charge != null) charge.detach();
			return null;
		}
		if (charge != null && charge.weapon != null && charge.weapon != weapon) {
			charge.detach();
			charge = null;
		}
		if (charge == null) {
			charge = Buff.affect(owner, Charge.class);
			if (owner.buff(Charge.class) != charge) return null;
		}
		charge.weapon = weapon;
		return charge;
	}

	private static Charge activeCharge(Char owner, KindOfWeapon weapon) {
		if (!(weapon instanceof HolyCavalryLance)) return null;
		Charge charge = owner.buff(Charge.class);
		return charge != null && (charge.weapon == null || charge.weapon == weapon) ? charge : null;
	}

	public static float movementMultiplier(Char owner) {
		KindOfWeapon weapon = owner.primaryWeapon();
		Charge charge = activeCharge(owner, weapon);
		if (charge != null) return 1f + charge.bonusTenthsOfPercent() / 1000f;
		return weapon instanceof HolyCavalryLance ? 1.25f : 1f;
	}

	public static void onOrdinaryStep(Char owner) {
		Charge charge = syncCharge(owner);
		if (charge == null) return;
		charge.steps = Math.min(Charge.MAX_STEPS, charge.steps + 1);
		if (owner instanceof Hero) BuffIndicator.refreshHero();
	}

	public static void afterAttack(Char owner) {
		Charge charge = activeCharge(owner, owner.primaryWeapon());
		if (charge == null || charge.steps == 0) return;
		charge.steps = 0;
		if (owner instanceof Hero) BuffIndicator.refreshHero();
	}

	public static class Charge extends Buff {

		private static final int MAX_STEPS = 10;
		private static final String STEPS = "steps";

		private transient KindOfWeapon weapon;
		private int steps;

		{
			type = buffType.POSITIVE;
		}

		private int bonusTenthsOfPercent() {
			return 250 + 75 * steps;
		}

		@Override
		public int icon() {
			return BuffIndicator.HOLY_LANCE_CHARGE;
		}

		@Override
		public void tintIcon(Image icon) {
			int bonus = bonusTenthsOfPercent();
			icon.hardlight(bonus <= 400 ? 0x00FF00 : bonus <= 550 ? 0xFFFF00
					: bonus <= 775 ? 0xFF9900 : 0xFF0000);
		}

		@Override
		public String desc() {
			int bonus = bonusTenthsOfPercent();
			String value = Integer.toString(bonus / 10) + (bonus % 10 == 0 ? "" : ".5");
			return Messages.get(this, "desc", value);
		}

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(STEPS, steps);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			steps = Math.max(0, Math.min(MAX_STEPS, bundle.getInt(STEPS)));
		}
	}
}
