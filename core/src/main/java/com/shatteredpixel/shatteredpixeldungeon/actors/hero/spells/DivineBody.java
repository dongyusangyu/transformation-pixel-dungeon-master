package com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HolyTome;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

public final class DivineBody extends ClericSpell {
	public static final DivineBody INSTANCE = new DivineBody();
	private static final float DURATION = 30f;

	private static int reductionPercent(Hero hero) {
		return 10 + 5 * Math.max(1, Math.min(3, hero.pointsInTalent(Talent.DIVINE_BODY)));
	}

	@Override public int icon() { return HeroIcon.DIVINE_BODY; }
	@Override public float chargeUse(Hero hero) { return 2; }

	@Override
	public boolean canCast(Hero hero) {
		return hero.subClass.is(HeroSubClass.PRIEST) && hero.hasTalent(Talent.DIVINE_BODY);
	}

	@Override
	public String desc() {
		return Messages.get(this, "desc", reductionPercent(Dungeon.hero))
				+ "\n\n" + Messages.get(this, "charge_cost", (int) chargeUse(Dungeon.hero));
	}

	@Override
	public void onCast(HolyTome tome, Hero hero) {
		Buff.prolong(hero, DivineBodyBuff.class, DURATION).reduction = reductionPercent(hero);
		Sample.INSTANCE.play(Assets.Sounds.READ);
		hero.spend(1f);
		hero.busy();
		hero.sprite.operate(hero.pos);
		onSpellCast(tome, hero);
	}

	public static float damageMultiplier(Char defender, Object source) {
		DivineBodyBuff body = defender.buff(DivineBodyBuff.class);
		return body == null ? 1f : damageMultiplier(body, resolveAttacker(defender, source));
	}

	public static int onDamage(Hero defender, int damage, Object source, boolean applyReduction) {
		DivineBodyBuff body = defender.buff(DivineBodyBuff.class);
		if (body == null) return damage;

		Char attacker = resolveAttacker(defender, source);
		if (attacker != null && attacker != defender && attacker.isAlive()
				&& damage >= 0 && defender.isAlive() && defender.subClass.is(HeroSubClass.PRIEST)
				&& !defender.isInvulnerable(source.getClass())) {
			Buff.affect(attacker, GuidingLight.Illuminated.class);
			Buff.affect(attacker, GuidingLight.WasIlluminatedTracker.class);
		}

		return applyReduction ? Math.round(damage * damageMultiplier(body, attacker)) : damage;
	}

	private static Char resolveAttacker(Char defender, Object source) {
		if (source instanceof Char) {
			return (Char) source;
		} else if (source instanceof Char.DeathAttribution && !(source instanceof Buff)) {
			return ((Char.DeathAttribution) source).responsibleChar(defender);
		}
		return null;
	}

	private static float damageMultiplier(DivineBodyBuff body, Char attacker) {
		int reduction = body.reduction;
		if (attacker != null && (Char.hasProp(attacker, Char.Property.UNDEAD)
				|| Char.hasProp(attacker, Char.Property.DEMONIC))) {
			reduction *= 2;
		}
		return (100 - reduction) / 100f;
	}

	public static final class DivineBodyBuff extends FlavourBuff {
		int reduction = 15;
		{ type = buffType.POSITIVE; }

		@Override public int icon() { return BuffIndicator.DIVINE_BODY; }
		@Override public String desc() { return Messages.get(this, "desc", reduction, dispTurns()); }
		@Override public float iconFadePercent() { return Math.max(0f, 1f - visualcooldown() / DURATION); }

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put("reduction", reduction);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			if (bundle.contains("reduction")) reduction = bundle.getInt("reduction");
		}
	}
}
