package com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HolyTome;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;

public final class KnightsLance extends ClericSpell {
	public static final KnightsLance INSTANCE = new KnightsLance();
	private static final int ALLY_RADIUS = 2;

	private static int duration(Hero hero) {
		return 20 + 10 * Math.max(1, Math.min(3, hero.pointsInTalent(Talent.KNIGHTS_LANCE)));
	}

	@Override public int icon() { return HeroIcon.KNIGHTS_LANCE; }
	@Override public float chargeUse(Hero hero) { return 2; }

	@Override
	public boolean canCast(Hero hero) {
		return hero.subClass.is(HeroSubClass.PALADIN) && hero.hasTalent(Talent.KNIGHTS_LANCE);
	}

	@Override
	public String desc() {
		return Messages.get(this, "desc", duration(Dungeon.hero))
				+ "\n\n" + Messages.get(this, "charge_cost", (int) chargeUse(Dungeon.hero));
	}

	@Override
	public void onCast(HolyTome tome, Hero hero) {
		applyCharge(hero);
		flashArea(hero);
		Sample.INSTANCE.play(Assets.Sounds.READ);
		hero.spend(1f);
		hero.busy();
		hero.sprite.operate(hero.pos);
		onSpellCast(tome, hero);
	}

	static void applyCharge(Hero hero) {
		int duration = duration(hero);
		Buff.prolong(hero, HolyChargeMovement.class, duration);
		for (Char ally : Actor.chars()) {
			if (ally != hero && ally.alignment == Char.Alignment.ALLY && ally.isAlive()
					&& Dungeon.level.distance(hero.pos, ally.pos) <= ALLY_RADIUS) {
				Buff.prolong(ally, HolyChargeMovement.class, duration);
			}
		}
	}

	private void flashArea(Hero hero) {
		int width = Dungeon.level.width();
		int x = hero.pos % width, y = hero.pos / width;
		for (int row = Math.max(0, y - ALLY_RADIUS); row <= Math.min(Dungeon.level.height() - 1, y + ALLY_RADIUS); row++) {
			for (int col = Math.max(0, x - ALLY_RADIUS); col <= Math.min(width - 1, x + ALLY_RADIUS); col++) {
				CellEmitter.center(row * width + col).burst(Speck.factory(Speck.YELLOW_LIGHT), 1);
			}
		}
	}

	public static int reachBonus(Char owner) {
		return owner.buff(HolyChargeMovement.class) != null ? 1 : 0;
	}

	public static final class HolyChargeMovement extends FlavourBuff {
		private Emitter particles;
		{ type = buffType.POSITIVE; }

		@Override public int icon() { return BuffIndicator.HOLY_CHARGE_MOVEMENT; }

		@Override
		public void fx(boolean on) {
			if (on && target.sprite != null && (particles == null || particles.parent == null)) {
				particles = target.sprite.emitter();
				if (particles != null) particles.pour(Speck.factory(Speck.YELLOW_LIGHT), 0.2f);
			} else if (!on && particles != null) {
				particles.on = false;
				particles = null;
			}
		}
	}
}
