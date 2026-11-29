package com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.GreaterHaste;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HolyTome;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.watabou.noosa.audio.Sample;

public final class MadeInHeaven extends ClericSpell {
	public static final MadeInHeaven INSTANCE = new MadeInHeaven();

	private int duration(Hero hero) {
		int points = hero.pointsInTalent(Talent.MADE_IN_HEAVEN);
		return points >= 3 ? 10 : points == 2 ? 8 : 5;
	}

	@Override public int icon() { return HeroIcon.MADE_IN_HEAVEN; }
	@Override public float chargeUse(Hero hero) { return 3; }
	@Override protected boolean breaksInvisibility() { return false; }

	@Override
	public boolean canCast(Hero hero) {
		return hero.subClass.is(HeroSubClass.PRIEST) && hero.hasTalent(Talent.MADE_IN_HEAVEN);
	}

	@Override
	public String desc() {
		int duration = duration(Dungeon.hero);
		return Messages.get(this, "desc", duration, duration)
				+ "\n\n" + Messages.get(this, "charge_cost", (int) chargeUse(Dungeon.hero));
	}

	@Override
	public void onCast(HolyTome tome, Hero hero) {
		if (!tome.canCast(hero, this)) return;
		int turns = duration(hero);
		for (Buff buff : hero.buffs()) {
			buff.shortenDuration(turns);
		}
		Buff.affect(hero, GreaterHaste.class).extend(turns);
		onSpellCast(tome, hero);
		Sample.INSTANCE.play(Assets.Sounds.READ);
		CharSprite sprite = hero.sprite;
		if (sprite != null) {
			// The zero-time cast must not complete a later hero action when the animation ends.
			sprite.operate(hero.pos, sprite::finishOperateAnimation);
		}
		BuffIndicator.refreshHero();
	}
}
