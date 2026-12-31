package com.shatteredpixel.shatteredpixeldungeon.items.wands;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Adrenaline;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Rime;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.cleric.PowerOfMany.PowerBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.Stasis;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.FrostTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GuardianTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.EXItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.sprites.FrozenGuardianSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

public class WandOfFrostbinding extends DamageWand {
	private static final int BLUE = 0x245597;

	{ image = EXItemSpriteSheet.WAND_FROSTBINDING; }

	public static class Recipe extends CraftedWandRecipe {
		public Recipe() {
			super(WandOfLivingEarth.class, WandOfFrost.class, WandOfFrostbinding.class);
		}
	}

	static WandOfFrostbinding convert(Wand input, int cell) {
		if (Dungeon.level == null || cell < 0 || cell >= Dungeon.level.length()) return null;
		Trap trap = Dungeon.level.traps.get(cell);
		if (trap == null || !trap.active) return null;
		if (!(input.getClass() == WandOfLivingEarth.class && trap instanceof FrostTrap)
				&& !(input.getClass() == WandOfFrost.class && trap instanceof GuardianTrap)) return null;
		WandOfFrostbinding result = new WandOfFrostbinding();
		result.cursed = true;
		return result;
	}

	@Override public int min(int level) { return 4; }
	@Override public int max(int level) { return 6 + 3*level; }
	private static int cap(int level) { return 3 + (level+1)/2; }
	private static int health(int level) { return 12 + 6*level; }
	private static int block(int level) {
		return Dungeon.isChallenged(Challenges.NO_ARMOR) ? 2 + level : 3 + 3*level;
	}

	@Override public String upgradeStat2(int level) { return Integer.toString(2 + level); }
	@Override public String upgradeStat3(int level) { return Integer.toString(cap(level)); }
	@Override public String upgradeStat4(int level) { return Integer.toString(health(level)); }
	@Override public String upgradeStat5(int level) { return level + "-" + block(level); }

	@Override public void onZap(Ballistica bolt) {
		WandOfFrost.freezeImpact(bolt);
		Char user = caster();
		Char victim = Actor.findChar(bolt.collisionPos);
		if (victim == null) {
			Dungeon.level.pressCell(bolt.collisionPos);
			return;
		}
		if (victim.rejectsAttackDelivery(user)) return;
		int level = Math.max(0, buffedLvl());
		FrozenGuardian guardian = guardianOf(user);
		boolean hostile = Actor.isHostile(user, victim);
		boolean ready = layers(user) >= 2 && user.buff(Recovery.class) == null;
		boolean water = Dungeon.level.water[bolt.collisionPos];
		if (victim != guardian) {
			int damage = damageRoll(victim);
			wandProc(victim, chargesPerCast());
			victim.damage(damage, this, DamageTag.MAGICAL);
			if (victim.isAlive()) Buff.affect(victim, Rime.class, (water ? 4 : 2) + level);
			if (hasCastVisuals() && victim.sprite != null) victim.sprite.burst(0xFF245597, level/2 + 2);
		}
		Sample.INSTANCE.play(Assets.Sounds.HIT_MAGIC, 1, Random.Float(0.87f, 1.15f));
		if (!user.isAlive()) return;
		if (hostile) grant(user, level, 1);
		if (guardian != null && (hostile || victim == guardian)) {
			guardian.restoreHealth(level, 1f);
		} else if (guardian == null && hostile && ready) {
			int cell = WandOfLivingEarth.guardianCell(bolt.collisionPos, user);
			if (cell == -1) return;
			guardian = new FrozenGuardian();
			guardian.form(user, growthLevel(), level);
			guardian.pos = cell;
			addCastSummon(guardian, 1);
			FrostArmor armor = user.buff(FrostArmor.class);
			if (armor != null) armor.restorePower(guardian);
			Dungeon.level.occupyCell(guardian);
			attract(guardian, level);
		}
		if (guardian != null && guardian.isAlive() && hostile && victim.isAlive()
				&& Dungeon.level.mobs.contains(guardian)) guardian.aggro(victim);
	}

	@Override public void fx(Ballistica bolt, Callback callback) {
		if (!hasCastVisuals()) { callback.call(); return; }
		MagicMissile.boltFromChar(caster().sprite.parent, MagicMissile.FROSTBINDING,
				caster().sprite, bolt.collisionPos, callback);
		Sample.INSTANCE.play(Assets.Sounds.ZAP);
	}

	@Override public void staffFx(MagesStaff.StaffParticle particle) {
		particle.color(BLUE);
		particle.am = 0.6f;
		particle.setLifespan(2f);
		particle.speed.polar(Random.Float(PointF.PI2), 2f);
		particle.acc.set(0f, 1f);
		particle.setSize(0f, 1.5f);
		particle.radiateXY(Random.Float(1f));
	}

	@Override public void onHit(MagesStaff staff, Char attacker, Char defender, int damage) {
		float power = procChanceMultiplier(attacker);
		Frost frozen = defender.buff(Frost.class);
		if (defender.buff(Rime.class) != null) Buff.affect(defender, Chill.class, 3f * power);
		if (frozen != null) {
			int level = Math.max(0, buffedLvl());
			Buff.affect(defender, Rime.class, Math.max(0, frozen.cooldown()));
			grant(attacker, level, (int)power);
			FrozenGuardian guardian = guardianOf(attacker);
			if (guardian != null) guardian.restoreHealth(level, power);
		}
	}

	private static void attract(Char ch, int level) {
		if (ch.sprite == null || ch.sprite.parent == null) return;
		Emitter emitter = ch.sprite.centerEmitter();
		if (emitter != null) emitter.burst(MagicMissile.EarthParticle.FROST_ATTRACT, 8 + level/2);
	}

	private static int layers(Char user) {
		FrostArmor armor = user.buff(FrostArmor.class);
		return armor == null ? 0 : armor.layers;
	}

	private static void grant(Char user, int level, int count) {
		FrostArmor armor = Buff.affect(user, FrostArmor.class);
		if (armor.target == null) return;
		armor.level = Math.max(level, armor.level);
		armor.layers = Math.min(cap(armor.level), armor.layers + count);
		attract(user, level);
		BuffIndicator.refreshHero();
	}

	public static FrozenGuardian guardianOf(Char owner) {
		if (Dungeon.level != null && Dungeon.level.mobs != null) {
			for (Mob mob : Dungeon.level.mobs) {
				if (mob instanceof FrozenGuardian && mob.isAlive() && ((FrozenGuardian)mob).owner() == owner)
					return (FrozenGuardian)mob;
			}
		}
		Char held = Stasis.getStasisAlly();
		return held instanceof FrozenGuardian && held.isAlive() && ((FrozenGuardian)held).owner() == owner
				? (FrozenGuardian)held : null;
	}

	public static class Recovery extends FlavourBuff {
		{ type = buffType.NEUTRAL; }
		@Override public int icon() { return BuffIndicator.TIME; }
		@Override public void tintIcon(Image icon) { icon.hardlight(0.204f, 0.373f, 0.459f); }
	}

	public static class FrostArmor extends Buff {
		private int layers, level;
		// Only store a deadline while the guardian is absent. Its live buff can be extended.
		private float powerUntil;
		private Emitter snow;
		{
			type = buffType.POSITIVE;
			immunities.add(Rime.class);
			immunities.add(Chill.class);
			immunities.add(Frost.class);
		}

		@Override public boolean attachTo(Char target) {
			if (!super.attachTo(target)) return false;
			Buff.detach(target, Frost.class);
			Buff.detach(target, Chill.class);
			Buff.detach(target, Rime.class);
			Buff.detach(target, Rime.FreezeAfterHit.class);
			return true;
		}

		public int absorb(Char attacker, int damage) {
			if (layers <= 0 || damage <= 0 || attacker == null) return damage;
			int turns = 3 + layers;
			int result = absorb(damage, Actor.isHostile(target, attacker));
			if (attacker.isAlive()) Chill.fromFrostArmor(attacker, turns);
			return result;
		}

		public int absorbPrick(int damage) {
			// A confirmed sacrifice costs a layer even if earlier defenses absorbed the hit.
			return layers > 0 ? absorb(damage, true) : damage;
		}

		private int absorb(int damage, boolean allowGuardian) {
			int result = damage <= 0 ? damage : Math.max(1, (int)Math.ceil(damage * Math.pow(0.85, layers)));
			FrozenGuardian guardian = layers <= 3 && allowGuardian ? guardianOf(target) : null;
			if (guardian != null && guardian != Stasis.getStasisAlly()) {
				guardian.damage((guardian.HT + 4)/5, this, DamageTag.UNAVOIDABLE, DamageTag.NO_ARMOR);
			} else if (--layers == 0) detach();
			BuffIndicator.refreshHero();
			return result;
		}

		@Override public int icon() { return BuffIndicator.FROSTBOUND_ARMOR; }
		@Override public String iconTextDisplay() { return Integer.toString(layers); }
		private float powerRemaining() {
			FrozenGuardian guardian = target == null ? null : guardianOf(target);
			if (guardian == null) return Math.max(0, powerUntil - Actor.absoluteTime());
			PowerBuff power = guardian.buff(PowerBuff.class);
			return power == null ? 0 : Math.max(0, power.cooldown());
		}

		public boolean isEmpowered() { return powerRemaining() > 0; }

		private void restorePower(FrozenGuardian guardian) {
			float remaining = powerUntil - Actor.absoluteTime();
			powerUntil = 0;
			if (remaining > 0) Buff.affectUnadjusted(guardian, PowerBuff.class, remaining);
		}

		@Override public void tintIcon(Image icon) {
			if (isEmpowered()) icon.hardlight(1.8f, 1.8f, 0.6f);
			else icon.resetColor();
		}

		@Override public String desc() {
			String desc = Messages.get(this, "desc", Messages.decimalFormat("#.##", (1 - Math.pow(0.85, layers))*100),
					layers, cap(level));
			float remaining = powerRemaining();
			if (remaining > 0) desc += "\n\n" + Messages.get(this, "desc_many", (int)Math.ceil(remaining));
			return desc;
		}

		@Override public void fx(boolean on) {
			if (snow != null) { snow.on = false; snow = null; }
			if (!on || target.sprite == null) return;
			snow = target.sprite.emitter();
			if (snow != null) snow.pour(new Emitter.Factory() {
				@Override public void emit(Emitter emitter, int index, float x, float y) {
					Speck p = (Speck)emitter.recycle(Speck.class);
					p.reset(index, x, y, Speck.FROST_ARMOR);
					p.hardlight(layers >= 3 ? BLUE : layers == 2 ? 0x00E5FF : 0xFFFFFF);
				}
			}, 0.2f);
		}

		@Override public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put("layers", layers);
			bundle.put("wand_level", level);
			bundle.put("power_until", powerUntil);
		}

		@Override public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			level = bundle.getInt("wand_level");
			layers = bundle.getInt("layers");
			powerUntil = bundle.getFloat("power_until");
		}
	}


	public static class FrozenGuardian extends NPC {
		private int casterId, wandLevel, accuracy;

		{
			spriteClass = FrozenGuardianSprite.class;
			alignment = Alignment.ALLY;
			intelligentAlly = true;
			state = HUNTING;
			WANDERING = new Wandering();
			actPriority = MOB_PRIO + 1;
			viewDistance = 8;
			properties.add(Property.INORGANIC);
			properties.add(Property.ICY);
			immunities.add(AllyBuff.class);
			immunities.add(Rime.class);
			immunities.add(WandOfFrost.class);
			immunities.add(WandOfLivingEarth.class);
			immunities.add(WandOfFrostbinding.class);
		}

		private Char owner() {
			Actor actor = casterId == 0 ? Dungeon.hero : Actor.findById(casterId);
			return actor instanceof Char ? (Char)actor : null;
		}

		private void form(Char user, int growthLevel, int level) {
			casterId = user == Dungeon.hero ? 0 : user.id();
			alignment = user.alignment;
			wandLevel = level;
			HP = HT = health(level);
			accuracy = growthLevel + 9;
			defenseSkill = (growthLevel + 4)/2;
		}

		private void restoreHealth(int level, float power) {
			wandLevel = Math.max(level, wandLevel);
			HT = health(wandLevel);
			restoreHealth((int)Math.ceil(HT * power / 5));
		}

		public void restoreHealth(int amount) {
			if (amount <= 0 || !isAlive()) return;
			heal(amount, sprite != null);
			attract(this, wandLevel);
		}

		@Override public int attackSkill(Char target) { return accuracy; }
		@Override public int damageRoll() { return Random.NormalIntRange(2, 4 + Dungeon.scalingDepth()/2); }
		@Override public int drRoll() { return super.drRoll() + Random.NormalIntRange(wandLevel, block(wandLevel)); }

		@Override public int attackProc(Char enemy, int damage, DamageTag... tags) {
			if (enemy instanceof Mob) ((Mob)enemy).aggro(this);
			Buff.affect(enemy, Chill.class, 3);
			return super.attackProc(enemy, damage, tags);
		}

		@Override public String description() {
			String desc = Messages.get(this, "desc");
			if (Actor.chars().contains(this)) desc += "\n\n" + Messages.get(this, "wand_info", wandLevel, block(wandLevel));
			return desc;
		}

		@Override public void destroy() {
			Char user = owner();
			PowerBuff power = buff(PowerBuff.class);
			FrostArmor armor = user == null ? null : user.buff(FrostArmor.class);
			if (armor != null && power != null && power.cooldown() > 0) {
				armor.powerUntil = Actor.absoluteTime() + power.cooldown();
			}
			super.destroy();
		}

		@Override public void die(Object cause) {
			Char user = owner();
			super.die(cause);
			if (isAlive() || user == null || !user.isAlive()) return;
			if (user == Dungeon.hero && Dungeon.hero.hasTalent(Talent.BEHEST)) {
				Buff.affect(user, Adrenaline.class, 5 * Dungeon.hero.pointsInTalent(Talent.BEHEST));
			}
			if (layers(user) > 0) {
				Buff.affectUnadjusted(user, Recovery.class, 5 * Math.min(5, layers(user)));
			}
		}

		private class Wandering extends Mob.Wandering {
			@Override public boolean act(boolean enemyInFOV, boolean justAlerted) {
				if (enemyInFOV) return super.act(true, justAlerted);
				Char user = owner();
				if (isAlive() && user != null && user.isAlive()) grant(user, wandLevel, 1);
				destroy();
				if (sprite != null) sprite.die();
				return true;
			}
		}

		@Override public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put("caster_id", casterId);
			bundle.put("wand_level", wandLevel);
			bundle.put("accuracy", accuracy);
			bundle.put("defense", defenseSkill);
		}

		@Override public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			casterId = bundle.getInt("caster_id");
			wandLevel = bundle.getInt("wand_level");
			accuracy = bundle.getInt("accuracy");
			defenseSkill = bundle.getInt("defense");
		}
	}
}
