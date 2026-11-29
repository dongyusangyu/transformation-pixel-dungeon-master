package com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.CounterBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.Enchanting;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HolyTome;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfKing;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfEnchantment;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.watabou.noosa.audio.Sample;

public final class SacredRunes extends InventoryClericSpell {
	public static final SacredRunes INSTANCE = new SacredRunes();
	private static final int CASTS_PER_CYCLE = 3;

	@Override public int icon() { return HeroIcon.SACRED_RUNES; }

	@Override
	public float chargeUse(Hero hero) {
		return 5 - Math.max(1, Math.min(3, hero.pointsInTalent(Talent.SACRED_RUNES)));
	}

	@Override
	public boolean canCast(Hero hero) {
		return hero.subClass.is(HeroSubClass.PALADIN) && hero.hasTalent(Talent.SACRED_RUNES)
				&& remainingUses(hero) > 0;
	}

	private static int remainingUses(Hero hero) {
		RunesUses uses = hero.buff(RunesUses.class);
		return uses == null ? CASTS_PER_CYCLE : Math.max(0, CASTS_PER_CYCLE - (int) uses.count());
	}

	public static void refill(Hero hero) {
		RunesUses uses = hero.buff(RunesUses.class);
		if (uses != null) {
			uses.countDown(uses.count());
		}
	}

	@Override
	public String desc() {
		Hero hero = Dungeon.hero;
		int remaining = remainingUses(hero);
		String details = Messages.get(this, remaining == 0 ? "desc_cooldown" : "desc", remaining);
		return details + "\n\n" + Messages.get(this, "charge_cost", (int) chargeUse(hero));
	}

	@Override
	protected boolean usableOnItem(Item item) {
		return (item instanceof Weapon || item instanceof Armor || item instanceof RingOfKing)
				&& ScrollOfEnchantment.enchantable(item);
	}

	@Override
	protected String inventoryPrompt() {
		return Messages.get(this, "prompt", remainingUses(Dungeon.hero));
	}

	@Override
	public void onCast(HolyTome tome, Hero hero) {
		if (tome.canCast(hero, this)) super.onCast(tome, hero);
	}

	@Override
	protected void onItemSelected(HolyTome tome, Hero hero, Item item) {
		if (!usableOnItem(item) || !hero.isAlive() || !hero.belongings.contains(item)
				|| !tome.canCast(hero, this)) return;

		if (item instanceof RingOfKing) {
			RingOfKing ring = (RingOfKing) item;
			GameScene.show(ring.randomRuneWindow(hero, Messages.titleCase(name()),
					() -> !tome.cursed && tome.canCast(hero, this),
					() -> finishCast(tome, hero, ring)));
			return;
		} else if (item instanceof Weapon) {
			((Weapon) item).enchant();
		} else {
			((Armor) item).inscribe();
		}
		finishCast(tome, hero, item);
	}

	private void finishCast(HolyTome tome, Hero hero, Item item) {
		Buff.affect(hero, RunesUses.class).countUp(1f);
		onSpellCast(tome, hero);
		Sample.INSTANCE.play(Assets.Sounds.READ);
		if (hero.sprite != null) {
			hero.sprite.emitter().start(Speck.factory(Speck.LIGHT), 0.1f, 5);
			Enchanting.show(hero, item);
			hero.spend(1f);
			hero.busy();
			hero.sprite.operate(hero.pos);
		} else {
			hero.spendAndNext(1f);
		}
	}

	public static final class RunesUses extends CounterBuff {
		{ revivePersists = true; }
	}
}
