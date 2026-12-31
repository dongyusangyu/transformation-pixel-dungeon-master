package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Elemental;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Thief;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.food.FrozenCarpaccio;
import com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.food.SoulRoastMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.BronzeWatch;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

/** A separate fire debuff: normal Burning immunity and water do not extinguish it. */
public class CursedBurning extends Buff implements Hero.Doom, Buff.TotalDamage {

	public static final float DURATION = 4f;
	private static final String REMAINING = "remaining";
	private static final String NEXT_HITS = "next_hits";
	private static final String ITEM_BURN_IN = "item_burn_in";
	private float remaining;
	private int nextHits = 2;
	private int itemBurnIn = 2;

	{
		type = buffType.NEGATIVE;
		announced = true;
	}

	private static boolean canBurn(Char target) {
		// A downed ghoul is still alive while its partner holds the life link.
		return target != null && target.isAlive() && target.isActive()
				&& !target.isImmune(CursedBurning.class);
	}

	public static CursedBurning apply(Char target, float turns) {
		if (turns <= 0 || !canBurn(target)) return null;
		float duration = BronzeWatch.adjustDuration(target, turns)
				* target.resist(CursedBurning.class)
				* CursedFlameDamage.protectionFactor(target);
		// The ring's damage marker also controls debuff duration.
		duration *= target.resist(CursedFlameDamage.class);
		if (duration <= 0) return null;
		CursedBurning burn = target.buff(CursedBurning.class);
		if (burn == null) {
			burn = new CursedBurning();
			if (!burn.attachTo(target)) return null;
			burn.itemBurnIn = Random.IntRange(2, 3);
			burn.burnItem();
		}
		Buff.detach(target, Rime.class);
		burn.remaining = Math.max(burn.remaining, duration);
		if (burn.remaining <= 0) burn.detach();
		return burn;
	}

	public void extend(float duration) {
		remaining += BronzeWatch.adjustDuration(target, duration);
	}

	@Override
	public void shortenDuration(int turns) {
		remaining = shortenedDuration(remaining, turns);
	}

	public float remaining() { return remaining; }
	int nextHits() { return nextHits; }
	int itemBurnIn() { return itemBurnIn; }
	void restoreReplicationState(int nextHits, int itemBurnIn) {
		this.nextHits = nextHits == 1 ? 1 : 2;
		this.itemBurnIn = Math.max(1, itemBurnIn);
	}

	@Override
	public boolean act() {
		if (!canBurn(target)) {
			if (target != null && target.buff(CursedBurning.class) == this) detach();
			return true;
		}
		if (remaining > 0) {
			for (int i = 0; i < nextHits; i++) {
				CursedFlameDamage.apply(target, CursedFlameDamage.rollBurning(target), this);
				if (target == null || target.buff(CursedBurning.class) != this) return true;
				if (!target.isAlive() || !target.isActive()) {
					detach();
					return true;
				}
			}
			nextHits = nextHits == 2 ? 1 : 2;
			if (--itemBurnIn <= 0) {
				burnItem();
				itemBurnIn = Random.IntRange(2, 3);
			}
		}
		remaining -= TICK;
		if (remaining <= 0) detach();
		else spend(TICK);
		return true;
	}

	@Override
	public Buff.DamageEvent[] totalDamage() {
		Buff.DamageEvent[] next = nextTurnDamage();
		if (next.length == 0) return next;
		int ticks = (int)Math.ceil(remaining / TICK);
		int hits = (ticks / 2) * 3 + (ticks % 2) * nextHits;
		return Buff.repeatDamage(new Buff.DamageEvent[]{next[0]}, hits);
	}

	@Override
	public Buff.DamageEvent[] nextTurnDamage() {
		if (remaining <= 0 || !canBurn(target) || target.isImmune(CursedFlameDamage.class)) {
			return new Buff.DamageEvent[0];
		}
		int floor = Dungeon.branch == com.shatteredpixel.shatteredpixeldungeon.levels.towers.TowerLevel.BRANCH
				? Dungeon.depth : Dungeon.scalingDepth();
		int max = CursedFlameDamage.maxBurningDamageForDepth(floor);
		float expectedRaw = (1 + max) / 2f;
		if (target instanceof Elemental.FrostElemental) {
			expectedRaw = Math.round(target.HT * 0.55f);
		}
		float adjusted = Math.max(0f, expectedRaw
				* target.resist(CursedFlameDamage.class)
				* CursedFlameDamage.protectionFactor(target));
		if (adjusted <= 0) return new Buff.DamageEvent[0];
		Buff.DamageEvent[] events = new Buff.DamageEvent[nextHits];
		for (int i = 0; i < events.length; i++) {
			events[i] = new Buff.DamageEvent(adjusted, this,
					com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag.PHYSICAL,
					com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag.CURSED_FIRE,
					com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag.FIRE,
					com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag.CURSED_FIRE_RESOLVED);
		}
		return events;
	}

	private void burnItem() {
		if (target instanceof Hero) {
			Hero hero = (Hero) target;
			if (hero.belongings == null || hero.belongings.backpack == null
					|| hero.belongings.lostInventory()) return;
			ArrayList<Item> candidates = new ArrayList<>();
			for (Item item : hero.belongings.backpack.items) {
				if (!item.unique && (item instanceof Scroll || item instanceof MysteryMeat
						|| item instanceof FrozenCarpaccio)) {
					candidates.add(item);
				}
			}
			if (candidates.isEmpty()) return;
			Item burned = Random.element(candidates).detach(hero.belongings.backpack);
			if (burned == null) return;
			if (Dungeon.level != null) {
				GLog.w(Messages.capitalize(Messages.get(this, "burnsup", burned.title())));
			}
			if (burned instanceof MysteryMeat || burned instanceof FrozenCarpaccio) {
				SoulRoastMeat cooked = SoulRoastMeat.cook(burned, burned.quantity());
				if (Dungeon.level == null) {
					hero.belongings.backpack.items.add(cooked);
				} else if (!cooked.collect(hero.belongings.backpack)) {
					Dungeon.level.drop(cooked, hero.pos).sprite.drop();
				}
			}
		} else if (target instanceof Thief) {
			Thief thief = (Thief) target;
			Item item = thief.item;
			if (item == null || item.unique) return;
			if (item instanceof Scroll) {
				if (item.quantity() > 1) item.quantity(item.quantity() - 1);
				else thief.item = null;
			}
			else if (item instanceof MysteryMeat || item instanceof FrozenCarpaccio) {
				if (item.quantity() == 1) {
					thief.item = SoulRoastMeat.cook(item, 1);
				} else if (Dungeon.level != null) {
					item.quantity(item.quantity() - 1);
					Dungeon.level.drop(SoulRoastMeat.cook(item, 1), thief.pos).sprite.drop();
				}
			}
		}
	}

	@Override public int icon() { return BuffIndicator.CURSE_BURNING; }
	@Override public void fx(boolean on) {
		if (on) target.sprite.add(CharSprite.State.CURSED_BURNING);
		else target.sprite.remove(CharSprite.State.CURSED_BURNING);
	}
	@Override public String iconTextDisplay() { return Integer.toString((int)Math.ceil(remaining)); }
	@Override public float iconFadePercent() { return Math.max(0, (DURATION - remaining)/DURATION); }
	@Override public String desc() { return Messages.get(this, "desc", dispTurns(remaining)); }

	@Override
	public void onDeath() {
		Badges.validateDeathFromFire();
		if (Dungeon.fail(this)) {
			GLog.n(Messages.get(this, "ondeath"));
		}
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(REMAINING, remaining);
		bundle.put(NEXT_HITS, nextHits);
		bundle.put(ITEM_BURN_IN, itemBurnIn);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		remaining = bundle.getFloat(REMAINING);
		nextHits = bundle.getInt(NEXT_HITS);
		itemBurnIn = bundle.getInt(ITEM_BURN_IN);
	}
}
