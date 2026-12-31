package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.LeafParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.SlimeArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfCleansing;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.BronzeWatch;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Bundle;

import java.util.EnumMap;

public final class PlantPower {

	private PlantPower() {}

	// Slots are shared by the two armor rows. Save the plant name, never a sprite index.
	public enum Kind {
		ROTBERRY   (Rotberry.Seed.class,    0, 10, 20,  0.8f,   0f,     0.133f),
		FIREBLOOM  (Firebloom.Seed.class,   1, 15, 30,  1f,     0.498f, 0f),
		SWIFTTHISTLE(Swiftthistle.Seed.class,2,20, 50,  0.8f,   0.733f, 0f),
		SUNGRASS   (Sungrass.Seed.class,    3, 20, 100, 0.18f,  0.902f, 0.18f),
		ICECAP     (Icecap.Seed.class,      4, 15, 30,  0.4f,   0.702f, 1f),
		STORMVINE  (Stormvine.Seed.class,   5, 15, 30,  0.098f, 0.365f, 0.502f),
		SORROWMOSS (Sorrowmoss.Seed.class,  6, 15, 30,  0.631f, 0.361f, 0.898f),
		MAGEROYAL  (Mageroyal.Seed.class,   7, 15, 30,  1f,     0.302f, 0.824f),
		EARTHROOT  (Earthroot.Seed.class,   8, 20, 50,  0.404f, 0.345f, 0.239f),
		STARFLOWER (Starflower.Seed.class,  9,  5, 30,  0f,     0f,     0f),
		FADELEAF   (Fadeleaf.Seed.class,   10, 20, 50,  0.569f, 0.6f,   0.6f),
		BLINDWEED  (Blindweed.Seed.class,  11, 20, 50,  0.851f, 0.851f, 0.851f);

		public final int slot;
		final Class<? extends Plant.Seed> seed;
		final int duration, cooldown;
		final float red, green, blue;

		Kind(Class<? extends Plant.Seed> seed, int slot, int duration, int cooldown, float red, float green, float blue) {
			this.seed = seed;
			this.slot = slot;
			this.duration = duration;
			this.cooldown = cooldown;
			this.red = red;
			this.green = green;
			this.blue = blue;
		}

		public static Kind of(Plant.Seed item) {
			for (Kind kind : values()) if (kind.seed == item.getClass()) return kind;
			return null;
		}

		public String nameText() {
			return Messages.get(seed.getEnclosingClass(), "name");
		}

		public String armorText() {
			return Messages.get(seed.getEnclosingClass(), "slime_armor");
		}

		public Active active(Char ch) {
			if (!(ch instanceof Hero)) return null;
			Active first = ch.buff(Active.class);
			if (first == null || first.kind == this) return first;
			for (Active power : ch.buffs(Active.class)) if (power.kind == this) return power;
			return null;
		}
	}

	public static Kind current(Hero hero) {
		Growth growth = hero.buff(Growth.class);
		return growth == null || growth.waiting ? null : growth.kind;
	}

	public static boolean waiting(Hero hero) {
		Growth growth = hero.buff(Growth.class);
		return growth != null && growth.waiting;
	}

	public static int extraSight(Char ch) {
		Active blindweed = Kind.BLINDWEED.active(ch);
		return blindweed == null ? 0 : 1 + (blindweed.level + 1) / 2;
	}

	public static boolean grow(Hero hero, Plant.Seed seed, Kind kind, int delay) {
		Growth old = hero.buff(Growth.class);
		Growth growth = new Growth();
		growth.kind = kind;
		growth.waiting = delay > 0;
		if (!growth.attachTo(hero)) return false;
		if (seed.detach(hero.belongings.backpack) == null) {
			growth.detach();
			return false;
		}
		if (old != null) old.detach();
		growth.start(delay);
		return true;
	}

	public static void nourish(Hero hero) {
		int points = hero.pointsInTalent(Talent.SLIME_GREENHOUSE);
		if (points <= 0) return;
		Buff.affect(hero, Hunger.class).affectHunger(50 * points);
		if (hero.hasTalent(Talent.VEGETARIANISM)) {
			WellFed fed = Buff.affect(hero, WellFed.class);
			fed.reset();
			// Unlike a normal meal, sprouting or eating a seed leaves this turn available.
			fed.shortenDuration(1);
			if (hero.pointsInTalent(Talent.VEGETARIANISM) >= 2) {
				Buff.affect(hero, Healing.class).setHeal(hero.HT / 4, 0.25f, 0);
			}
		}
	}

	public static void activate(Hero hero, Armor armor) {
		Kind kind = current(hero);
		if (kind == null || !hero.isAlive() || !armor.isEquipped(hero)) return;
		if (kind.active(hero) != null) {
			GLog.w(Messages.get(SlimeArmor.class, "active"));
			return;
		}
		for (Cooldown cooldown : hero.buffs(Cooldown.class)) {
			if (cooldown.kind == kind) {
				GLog.w(Messages.get(SlimeArmor.class, "cooling"));
				return;
			}
		}

		Active power = new Active();
		power.kind = kind;
		power.level = Math.max(0, armor.buffedLvl());
		power.tier = armor.tier;
		if (kind != Kind.ROTBERRY && kind != Kind.STARFLOWER) {
			power.hits = 2 + power.level;
			if (kind == Kind.SUNGRASS || kind == Kind.EARTHROOT) power.hits *= 2;
		}
		power.prepare();
		power.announced = true;
		if (!power.attachTo(hero)) return;
		power.start(BronzeWatch.adjustDuration(hero, kind.duration));
		Invisibility.dispel(hero);
		power.clearExisting();
		power.refreshSight();
		Emitter emitter = hero.sprite == null ? null : hero.sprite.emitter();
		if (emitter != null) emitter.burst(LeafParticle.GENERAL, 10);
	}

	// Resolve at the deadline before the hero can act, including instant activations.
	public abstract static class Timed extends FlavourBuff {
		Kind kind;

		{
			actPriority = HERO_PRIO + 1;
		}

		void start(int turns) {
			if (turns > 0) postpone(turns);
			else diactivate();
		}

		@Override public float getturns() { return Math.max(0, cooldown()); }
		@Override public float visualcooldown() { return getturns(); }
		@Override public String heroMessage() { return null; }
		@Override public int icon() {
			return kind == Kind.STARFLOWER ? BuffIndicator.STARFLOWER_TIME : BuffIndicator.TIME;
		}

		@Override public void tintIcon(Image icon) {
			if (kind != Kind.STARFLOWER) icon.hardlight(kind.red, kind.green, kind.blue);
		}

		@Override public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put("plant", kind);
		}

		@Override public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			kind = bundle.getEnum("plant", Kind.class);
		}
	}

	// The mature plant belongs to the hero, not to a replaceable armor instance.
	public static class Growth extends Timed {
		boolean waiting;

		{ revivePersists = true; }

		@Override public int icon() { return waiting ? super.icon() : BuffIndicator.NONE; }
		@Override public String name() { return Messages.get(this, "name", Messages.get(kind.seed, "name")); }
		@Override public String desc() { return Messages.get(this, "desc", dispTurns()); }

		@Override public boolean act() {
			if (waiting) {
				waiting = false;
				GLog.p(Messages.get(SlimeArmor.class, "mature", kind.nameText()));
				BuffIndicator.refreshHero();
				Item.updateQuickslot();
			}
			diactivate();
			return true;
		}

		@Override public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put("waiting", waiting);
		}

		@Override public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			waiting = bundle.getBoolean("waiting");
		}
	}

	public static class Cooldown extends Timed {
		{ revivePersists = true; }

		@Override public String name() { return Messages.get(this, "name", kind.nameText()); }
		@Override public String desc() { return Messages.get(this, "desc", dispTurns()); }
	}

	public static class Active extends Timed {
		public int level, tier;
		int hits;

		{ type = buffType.POSITIVE; }

		private void prepare() {
			switch (kind) {
				case ROTBERRY:
					immunities.add(Corrosion.class);
					break;
				case ICECAP:
					immunities.add(Chill.class);
					immunities.add(Rime.class);
					immunities.add(Frost.class);
					break;
				case FIREBLOOM:
					immunities.add(Burning.class);
					break;
				case SORROWMOSS:
					immunities.add(Poison.class);
					immunities.add(Neurotoxin.class);
					immunities.add(ToxicGas.class);
					break;
			}
		}

		private void clearExisting() {
			if (immunities.isEmpty()) return;
			for (Buff b : target.buffs()) {
				if (immunities.contains(b.getClass())) b.detach();
			}
		}

		private void refreshSight() {
			if ((kind == Kind.FADELEAF || kind == Kind.BLINDWEED)
					&& target == Dungeon.hero && Dungeon.level != null && Dungeon.level.heroFOV != null) {
				Dungeon.observe();
				GameScene.updateFog();
			}
		}

		@Override public int icon() {
			return kind == Kind.STARFLOWER ? BuffIndicator.STARFLOWER_POWER : BuffIndicator.PLANT_POWER;
		}

		@Override public String name() {
			return Messages.get(this, "name", kind.nameText());
		}

		@Override public String desc() {
			String text = Messages.get(kind.seed.getEnclosingClass(), "slime_power", dispTurns());
			if (hits > 0) text += Messages.get(this, "hits", hits);
			return text;
		}

		@Override public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put("level", level);
			bundle.put("tier", tier);
			bundle.put("hits", hits);
		}

		@Override public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			level = bundle.getInt("level");
			tier = bundle.getInt("tier");
			hits = bundle.getInt("hits");
			prepare();
		}

		// Only real expiry or the final hit grants end effects, never generic buff cleanup.
		@Override public boolean act() {
			if (kind.active(target) != this) {
				detach();
				return true;
			}
			detach();
			if (!target.isAlive()) return true;
			Cooldown cooldown = new Cooldown();
			cooldown.kind = kind;
			if (cooldown.attachTo(target)) cooldown.start(BronzeWatch.adjustDuration(target, kind.cooldown));
			if (kind == Kind.MAGEROYAL) {
				// Cleanse acts after the hero. Only count this turn if the hero can still act.
				float duration = PotionOfCleansing.Cleanse.DURATION + level;
				if (target.cooldown() <= 0) duration -= TICK;
				Buff.prolong(target, PotionOfCleansing.Cleanse.class, duration);
			}
			refreshSight();
			return true;
		}

		private void react(Hero hero, Char attacker, int damage, int origin) {
			switch (kind) {
				case ROTBERRY:
					if (attacker.buff(RotberryLock.class) == null && attacker.isAlive()) {
						Corrosion acid = Buff.affect(attacker, Corrosion.class);
						if (acid.target == attacker) {
							acid.set(5, 2 + level, Rotberry.class, hero.id(), false, hero.id());
							Buff.append(attacker, RotberryLock.class, 5);
						}
					}
					break;
				case SUNGRASS:
					int healing = Math.max(1, damage / 10);
					if (hero.hasTalent(Talent.ORIGINAL_MONSTER)) healing += healing / 2;
					Buff.affect(hero, Sungrass.Health.class).boost(healing, hero.HT / 4);
					break;
				case ICECAP:
					if (attacker.isAlive()) Buff.prolong(attacker, Frost.class, 5 + level);
					break;
				case FIREBLOOM:
					if (attacker.isAlive()) Buff.affect(attacker, Burning.class).reignite(attacker, 3 + level);
					break;
				case SORROWMOSS:
					if (attacker.isAlive()) Buff.affect(attacker, Poison.class).set(5 + 2 * level);
					break;
				case SWIFTTHISTLE:
					if (attacker.isAlive()) Buff.prolong(attacker, Slow.class, 3);
					break;
				case BLINDWEED:
					if (attacker.isAlive()) {
						Buff.prolong(attacker, Blindness.class, 3);
						Buff.prolong(attacker, Cripple.class, 3);
					}
					break;
				case STORMVINE:
					Buff.prolong(hero, Levitation.class, 5 + level);
					for (Char ch : Actor.chars()) {
						if (ch != hero && ch.isAlive() && Dungeon.level.distance(origin, ch.pos) <= 1 + level / 2) {
							Buff.prolong(ch, Levitation.class, 5 + level);
						}
					}
					break;
				case EARTHROOT:
					if (attacker.isAlive()) Buff.prolong(attacker, Roots.class, 3);
					break;
				case MAGEROYAL:
					for (Buff b : hero.buffs()) {
						if (b.type == buffType.NEGATIVE && !(b instanceof AllyBuff) && !(b instanceof LostInventory)) b.detach();
					}
					break;
			}
		}
	}

	// Snapshot only for physical hits, so all powers see the same pre-armor damage and origin.
	public static class Hit {
		private final EnumMap<Kind, Active> powers = new EnumMap<>(Kind.class);
		private final Hero hero;
		private final int damage, origin;

		public Hit(Hero hero, int damage) {
			this.hero = hero;
			this.damage = damage;
			origin = hero.pos;
			for (Active power : hero.buffs(Active.class)) powers.put(power.kind, power);
		}

		public int beforeArmor() {
			Active fade = powers.get(Kind.FADELEAF);
			if (fade != null && ScrollOfTeleportation.teleportChar(hero)) {
				return Math.round(damage * Math.max(0f, 0.75f - 0.05f * fade.level));
			}
			return damage;
		}

		public void afterAttack(Char attacker) {
			for (Active power : powers.values()) {
				if (!hero.isAlive() || power.kind.active(hero) != power) continue;
				power.react(hero, attacker, damage, origin);
				if (power.hits > 0 && --power.hits == 0) power.act();
			}
		}
	}

	public static class RotberryLock extends FlavourBuff {
		{ actPriority = HERO_PRIO + 1; }
	}

	// Both directions are independent. A new activation invalidates old marks even across floors.
	public static class StarMark extends FlavourBuff {
		private int activation;
		private boolean attacked, dodged;

		@Override public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put("activation", activation);
			bundle.put("attacked", attacked);
			bundle.put("dodged", dodged);
		}

		@Override public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			activation = bundle.getInt("activation");
			attacked = bundle.getBoolean("attacked");
			dodged = bundle.getBoolean("dodged");
		}

		public static boolean first(Char hero, Char enemy, boolean attacking) {
			if (enemy.alignment != Char.Alignment.ENEMY) return false;
			Active star = Kind.STARFLOWER.active(hero);
			if (star == null) return false;
			StarMark mark = Buff.affect(enemy, StarMark.class);
			if (mark.target != enemy) return false;
			if (mark.activation != star.id()) {
				mark.activation = star.id();
				mark.attacked = mark.dodged = false;
			}
			mark.postpone(star.cooldown());
			boolean used = attacking ? mark.attacked : mark.dodged;
			if (attacking) mark.attacked = true;
			else mark.dodged = true;
			return !used;
		}
	}
}
