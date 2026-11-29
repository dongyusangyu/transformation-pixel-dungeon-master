package com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.SpellSprite;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HolyTome;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRecharging;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

public abstract class HolyCharge extends FlavourBuff {
	private static final int MAX_FREE_CASTS = 4;
	private static final int REFUND = 2;
	private int freeCasts;
	{ type = buffType.POSITIVE; }

	@Override public int icon() { return BuffIndicator.HOLY_CHARGE; }
	public int freeCasts() { return freeCasts; }

	void grantFreeCast() {
		freeCasts = Math.min(MAX_FREE_CASTS, freeCasts + 1);
		ActionIndicator.refresh();
	}

	void consumeFreeCast() {
		freeCasts = Math.max(0, freeCasts - 1);
		ActionIndicator.refresh();
	}

	@Override
	public boolean act() {
		if (freeCasts > 0 && target instanceof Hero && target.isAlive()) {
			HolyTome tome = ((Hero) target).belongings.getItem(HolyTome.class);
			if (tome != null) tome.directCharge(REFUND);
		}
		return super.act();
	}

	@Override
	public void detach() {
		freeCasts = 0;
		super.detach();
		ActionIndicator.refresh();
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put("free_casts", freeCasts);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		freeCasts = Math.max(0, Math.min(MAX_FREE_CASTS, bundle.getInt("free_casts")));
	}

	public static final class RadianceCharge extends HolyCharge {}
	public static final class SmiteCharge extends HolyCharge {
		void finishStrike(boolean free, boolean killedEnemy) {
			if (free) consumeFreeCast();
			if (killedEnemy) grantFreeCast();
		}
	}

	private abstract static class ChargeSpell extends ClericSpell {
		private final HeroSubClass subclass;
		private final Talent talent;
		private final Class<? extends HolyCharge> buffType;
		private final int baseDuration, durationPerRank, icon;

		ChargeSpell(HeroSubClass subclass, Talent talent, Class<? extends HolyCharge> buffType,
		            int baseDuration, int durationPerRank, int icon) {
			this.subclass = subclass;
			this.talent = talent;
			this.buffType = buffType;
			this.baseDuration = baseDuration;
			this.durationPerRank = durationPerRank;
			this.icon = icon;
		}

		private int duration(Hero hero) {
			return baseDuration + durationPerRank * (Math.max(1, Math.min(3, hero.pointsInTalent(talent))) - 1);
		}

		@Override public final int icon() { return icon; }
		@Override public final float chargeUse(Hero hero) { return 2; }

		@Override
		public final boolean canCast(Hero hero) {
			return hero.subClass.is(subclass) && hero.hasTalent(talent);
		}

		@Override
		public final String desc() {
			return Messages.get(this, "desc", duration(Dungeon.hero))
					+ "\n\n" + Messages.get(this, "charge_cost", (int) chargeUse(Dungeon.hero));
		}

		@Override
		public final void onCast(HolyTome tome, Hero hero) {
			Buff.prolong(hero, buffType, duration(hero)).grantFreeCast();
			ScrollOfRecharging.charge(hero);
			SpellSprite.show(hero, SpellSprite.CHARGE);
			Sample.INSTANCE.play(Assets.Sounds.CHARGEUP);
			hero.spend(1f);
			hero.busy();
			hero.sprite.operate(hero.pos);
			onSpellCast(tome, hero);
		}
	}

	public static final class EverlastingRadiance extends ChargeSpell {
		public static final EverlastingRadiance INSTANCE = new EverlastingRadiance();

		private EverlastingRadiance() {
			super(HeroSubClass.PRIEST, Talent.EVERLASTING_RADIANCE, RadianceCharge.class,
					6, 2, HeroIcon.EVERLASTING_RADIANCE);
		}
	}

	public static final class PurgeEvil extends ChargeSpell {
		public static final PurgeEvil INSTANCE = new PurgeEvil();

		private PurgeEvil() {
			super(HeroSubClass.PALADIN, Talent.PURGE_EVIL, SmiteCharge.class,
					20, 5, HeroIcon.PURGE_EVIL);
		}
	}
}
