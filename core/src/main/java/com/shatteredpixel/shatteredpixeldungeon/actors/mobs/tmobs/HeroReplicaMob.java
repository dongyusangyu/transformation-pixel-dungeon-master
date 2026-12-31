package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tmobs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DeceptiveHeroTarget;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.TowerEquipmentRules;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingBonusProvider;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfAccuracy;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfEvasion;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfForce;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfFuror;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfHaste;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfSharpshooting;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfTenacity;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MirrorSprite;
import com.watabou.utils.Random;

import java.util.function.Supplier;

/** Shared combat implementation for hostile creatures which copy hero equipment. */
public abstract class HeroReplicaMob extends Mob implements DeceptiveHeroTarget, RingBonusProvider {

	protected final HeroEquipmentReplica replica = new HeroEquipmentReplica();

	protected abstract HeroEquipmentReplica.Scope replicaScope();

	protected HeroEquipmentReplica.EquipmentSource equipmentSource() {
		return HeroEquipmentReplica.dungeonHeroSource();
	}

	@Override public KindOfWeapon primaryWeapon() {
		return replica.weapon();
	}

	protected void refreshReplica() {
		replica.refresh(equipmentSource(), replicaScope());
		if (sprite instanceof MirrorSprite) {
			((MirrorSprite) sprite).updateArmor();
		}
	}

	@Override
	protected boolean act() {
		refreshReplica();
		return performReplicaBaseAct();
	}

	protected boolean performReplicaBaseAct() {
		return super.act();
	}

	@Override
	public int damageRoll() {
		KindOfWeapon weapon = replica.weapon();
		if (weapon != null) {
			if (weapon instanceof MissileWeapon) {
				MissileWeapon missile = (MissileWeapon) weapon;
				int aimBonus = replicaScope() == HeroEquipmentReplica.Scope.GUARD
						? replica.ringBonus(RingOfSharpshooting.Aim.class, true) : 0;
				return readEquipment(weapon, () -> missile.damageRollWithLevelBonus(this, aimBonus));
			}
			return readEquipment(weapon, () -> weapon.damageRoll(this)) + armedForceDamageBonus();
		}
		return unarmedDamageRoll();
	}

	protected int armedForceDamageBonus() {
		return RingOfForce.armedDamageBonus(this);
	}

	protected int unarmedDamageRoll() {
		int level = replica.ringBonus(RingOfForce.Force.class, true);
		if (replicaScope() != HeroEquipmentReplica.Scope.GUARD || level == 0) {
			return super.damageRoll();
		}

		float tier = Math.max(1f, (replica.strength() - 8) / 2f);
		if (tier > 5f) {
			tier = 5f + (tier - 5f) / 2f;
		}
		if (level <= 0) {
			tier = 1f;
		}
		int min = Math.max(0, Math.round(tier + level));
		int max = Math.max(0, Math.round(5f * (tier + 1f) + level * (tier + 1f)));
		return Random.NormalIntRange(min, max);
	}

	@Override
	public int attackSkill(Char target) {
		KindOfWeapon weapon = replica.weapon();
		float weaponAccuracy = weapon == null ? 1f : readEquipment(weapon, () -> weapon.accuracyFactor(this, target));
		return Math.round(40f * weaponAccuracy * accuracyRingMultiplier());
	}

	protected float accuracyRingMultiplier() {
		return RingOfAccuracy.accuracyMultiplier(this);
	}

	@Override
	public int defenseSkill(Char enemy) {
		if (surprisedBy(enemy)) return 0;

		Armor armor = replica.armor();
		float defense = armor == null ? 20f : readEquipment(armor, () -> armor.replicaEvasionFactor(this, 20f));
		return Math.round(defense * evasionRingMultiplier());
	}

	protected float evasionRingMultiplier() {
		return RingOfEvasion.evasionMultiplier(this);
	}

	@Override
	public float attackDelay() {
		float delay = super.attackDelay();
		KindOfWeapon weapon = replica.weapon();
		if (weapon != null) {
			delay *= readEquipment(weapon, () -> weaponAttackDelay(weapon));
		}
		return delay / furorRingMultiplier();
	}

	protected float furorRingMultiplier() {
		return RingOfFuror.attackSpeedMultiplier(this);
	}

	@Override
	public float speed() {
		float speed = super.speed() * hasteRingMultiplier();
		Armor armor = replica.armor();
		return armor == null ? speed : armor.replicaSpeedFactor(this, speed);
	}

	protected float hasteRingMultiplier() {
		return RingOfHaste.speedMultiplier(this);
	}

	@Override
	protected boolean canAttack(Char target) {
		KindOfWeapon weapon = replica.weapon();
		return weapon != null && readEquipment(weapon, () -> weapon.canReach(this, target.pos, 0)) || super.canAttack(target);
	}

	@Override
	public int drRoll() {
		int dr = baseDrRoll();
		Armor armor = replica.armor();
		if (armor != null) {
			dr += readEquipment(armor, () -> Random.NormalIntRange(armor.replicaDRMin(), armor.replicaDRMax()));
		}
		KindOfWeapon weapon = replica.weapon();
		if (weapon != null) {
			dr += rollWeaponDefense(Math.max(0, readEquipment(weapon, () -> weapon.defenseFactor(this))));
		}
		return dr;
	}

	protected int baseDrRoll() {
		return super.drRoll();
	}

	protected int rollWeaponDefense(int maximum) {
		return Random.NormalIntRange(0, maximum);
	}

	@Override
	public int attackProc(Char target, int damage, DamageTag... tags) {
		int processed = processBaseAttackProc(target, damage, tags);
		KindOfWeapon weapon = replica.weapon();
		return weapon == null ? processed : readEquipment(weapon, () -> weapon.proc(this, target, processed));
	}

	protected int processBaseAttackProc(Char target, int damage, DamageTag... tags) {
		return super.attackProc(target, damage, tags);
	}

	@Override
	public int defenseProc(Char enemy, int damage, DamageTag... tags) {
		int processed = processBaseDefenseProc(enemy, damage, tags);
		Armor armor = replica.armor();
		return armor == null ? processed : readEquipment(armor, () -> armor.proc(enemy, this, processed));
	}

	protected int processBaseDefenseProc(Char enemy, int damage, DamageTag... tags) {
		return super.defenseProc(enemy, damage, tags);
	}

	@Override
	public int glyphLevel(Class<? extends Armor.Glyph> glyph) {
		Armor armor = replica.armor();
		if (armor != null && armor.hasGlyph(glyph, this)) {
			return Math.max(super.glyphLevel(glyph), readEquipment(armor, armor::buffedLvl));
		}
		return super.glyphLevel(glyph);
	}

	@Override
	public void damage(int damage, Object source, DamageTag... tags) {
		damage = applyTenacity(damage, tags);
		super.damage(damage, source, tags);
	}

	protected int applyTenacity(int damage, DamageTag... tags) {
		if (tags != null) {
			for (DamageTag tag : tags) {
				if (tag == DamageTag.UNAVOIDABLE) return damage;
			}
		}
		return (int) Math.ceil(damage * tenacityRingMultiplier());
	}

	protected float tenacityRingMultiplier() {
		return RingOfTenacity.damageMultiplier(this);
	}

	@Override
	public int copiedRingBonus(Class<? extends Ring.RingBuff> type, boolean buffed) {
		return replica.ringBonus(type, buffed);
	}

	private <T> T readEquipment(Item item, Supplier<T> read) {
		return TowerEquipmentRules.readCopiedEquipment(this, item, read);
	}
}
