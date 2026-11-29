package com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.BodyForm;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.CrystalState;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfKing;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

/** The crystal enchantment's combat effect; wear is saved on its weapon. */
public class Crystal extends Weapon.Enchantment {

	private static final ItemSprite.Glowing LIGHT_BLUE = new ItemSprite.Glowing(0x0088FF);
	private static final ItemSprite.Glowing FLAW = new ItemSprite.Glowing(0x0088FF, 0.5f);
	private static final ItemSprite.Glowing CRACK = new ItemSprite.Glowing(0x0088FF, 0.25f);

	public static float wearResistance(int weaponLevel) {
		float level = Math.max(0, weaponLevel);
		return Math.max(30f, 50f - level * (20f / 6f));
	}

	public static float wearAmount(int weaponLevel, float attackDelay, float randomFactor) {
		if (Float.isNaN(attackDelay) || Float.isInfinite(attackDelay) || attackDelay <= 0f
				|| Float.isNaN(randomFactor) || Float.isInfinite(randomFactor) || randomFactor <= 0f) return 0f;
		return 100f * attackDelay * randomFactor / wearResistance(weaponLevel);
	}

	public static int magicDamage(int damage, float enchantmentMultiplier) {
		if (damage <= 0 || Float.isNaN(enchantmentMultiplier)
				|| Float.isInfinite(enchantmentMultiplier) || enchantmentMultiplier <= 0f) return 0;
		double result = Math.ceil(damage * 0.33d * enchantmentMultiplier);
		return result >= Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) result;
	}

	@Override
	public int proc(Weapon weapon, Char attacker, Char defender, int damage) {
		if (weapon == null || weapon.isCrystalEffectExhausted(attacker)) return damage;
		if (applyMagicDamage(attacker, defender, damage)) {
			RingOfKing ring = weapon.crystalRingOwner();
			if (ring != null) ring.consumeCrystalProcWear(weapon.crystalRingAttackWeapon(), attacker);
		}
		return damage;
	}

	/** Applies the on-hit damage independently of the enchantment source's wear. */
	boolean applyMagicDamage(Char attacker, Char defender, int damage) {
		if (defender == null || !defender.isAlive()) return false;
		int bonus = magicDamage(damage, genericProcChanceMultiplier(attacker));
		if (bonus <= 0) return false;
		defender.damage(bonus, this, DamageTag.MAGICAL);
		return true;
	}

	/** Transient attack context, never saved as a weapon property or a buff. */
	public static final class AttackWear {
		private final Weapon weapon;
		private final Weapon.Enchantment enchantment;
		private final int level;
		private final float delay;
		private final BodyForm.BodyFormBuff trinitySource;

		private AttackWear(Weapon weapon, Char attacker, BodyForm.BodyFormBuff trinitySource) {
			this.weapon = weapon;
			this.trinitySource = trinitySource;
			enchantment = trinitySource == null ? weapon.enchantment : trinitySource.enchant();
			level = weapon.normalCrystalLevel();
			delay = weapon instanceof SpiritBow ? 1f : weapon.delayFactor(attacker);
		}

		public CrystalState.Change consume(Char attacker) {
			if (trinitySource == null) {
				if (weapon.enchantment != enchantment || weapon.isCrystalExhausted()) return CrystalState.Change.NONE;
			} else if (attacker == null || attacker.buff(BodyForm.BodyFormBuff.class) != trinitySource
					|| trinitySource.enchant() != enchantment || trinitySource.isCrystalExhausted()) {
				return CrystalState.Change.NONE;
			}
			float roll = Random.Float(0.5f, 1.5f);
			float amount = weapon instanceof SpiritBow ? 100f * roll / 50f : wearAmount(level, delay, roll);
			CrystalState.Change change = trinitySource == null
					? weapon.applyCrystalWear(amount) : trinitySource.applyCrystalWear(amount);
			showWearMessage(change, attacker);
			return change;
		}
	}

	public static AttackWear prepareAttack(Weapon weapon, Char attacker) {
		if (weapon == null || attacker == null || weapon instanceof MissileWeapon) return null;
		if (attacker != Dungeon.hero && !(attacker instanceof DriedRose.GhostHero)) return null;
		if (weapon.hasCrystalEnchantment()) {
			if (weapon.isCrystalExhausted() || !weapon.hasEnchant(Crystal.class, attacker)) return null;
			return new AttackWear(weapon, attacker, null);
		}
		if (weapon instanceof MeleeWeapon && attacker == Dungeon.hero) {
			BodyForm.BodyFormBuff form = attacker.buff(BodyForm.BodyFormBuff.class);
			if (form != null && form.enchant() instanceof Crystal && !form.isCrystalExhausted()
					&& weapon.hasEnchant(Crystal.class, attacker)) {
				return new AttackWear(weapon, attacker, form);
			}
		}
		return null;
	}

	/** Charges a non-projectile's persistent weapon state after its attack resolves. */
	public static CrystalState.Change consume(Weapon weapon, Char attacker) {
		AttackWear wear = prepareAttack(weapon, attacker);
		return wear == null ? CrystalState.Change.NONE : wear.consume(attacker);
	}

	public static CrystalState.Change consumeProjectileSource(Weapon source, Char attacker) {
		if (source == null || source instanceof MissileWeapon) return CrystalState.Change.NONE;
		return consume(source, attacker);
	}

	/** Called by the existing per-turn regeneration actor, independently of HP healing. */
	public static void repairInventory(Hero hero) {
		if (hero == null || hero.belongings == null) return;
		Set<Weapon> repaired = Collections.newSetFromMap(new IdentityHashMap<Weapon, Boolean>());
		for (Weapon weapon : hero.belongings.getAllItems(Weapon.class)) {
			if (repaired.add(weapon) && !(weapon instanceof MissileWeapon)
					&& weapon.hasCrystalEnchantment()) {
				showRepairMessage(weapon, weapon.repairCrystal(0.2f), false);
			}
		}
		for (DriedRose rose : hero.belongings.getAllItems(DriedRose.class)) {
			Weapon weapon = rose.ghostWeapon();
			if (weapon != null && repaired.add(weapon) && !(weapon instanceof MissileWeapon)
					&& weapon.hasCrystalEnchantment()) {
				showRepairMessage(weapon, weapon.repairCrystal(0.2f), true);
			}
		}
		RingOfKing ring = hero.belongings.getItem(RingOfKing.class);
		if (ring != null && ring.hasCrystalEnchantment()) {
			ring.repairCrystal(0.2f);
		}
		BodyForm.BodyFormBuff form = hero.buff(BodyForm.BodyFormBuff.class);
		if (form != null && form.enchant() instanceof Crystal) {
			showRepairMessage(form.repairCrystal(0.2f), false);
		}
	}

	/** Thrown crystal weapons regenerate each actor turn, even when floor locks pause healing. */
	public static void repairMissileInventory(Hero hero) {
		if (hero == null || hero.belongings == null) return;
		Set<Weapon> repaired = Collections.newSetFromMap(new IdentityHashMap<Weapon, Boolean>());
		for (Weapon weapon : hero.belongings.getAllItems(Weapon.class)) {
			if (weapon instanceof MissileWeapon && repaired.add(weapon)
					&& weapon.hasCrystalEnchantment()) {
				showRepairMessage(weapon, weapon.repairCrystal(0.1f), false);
			}
		}
		for (DriedRose rose : hero.belongings.getAllItems(DriedRose.class)) {
			Weapon weapon = rose.ghostWeapon();
			if (weapon instanceof MissileWeapon && repaired.add(weapon)
					&& weapon.hasCrystalEnchantment()) {
				showRepairMessage(weapon, weapon.repairCrystal(0.1f), true);
			}
		}
	}

	public static void showWearMessage(CrystalState.Change change, Char attacker) {
		boolean ghost = attacker instanceof DriedRose.GhostHero;
		if (change == CrystalState.Change.FLAWED) {
			GLog.w(Messages.get(Crystal.class, ghost ? "alert_flawed_ghost" : "alert_flawed"));
		} else if (change == CrystalState.Change.CRACKED) {
			GLog.n(Messages.get(Crystal.class, ghost ? "alert_cracked_ghost" : "alert_cracked"));
		} else if (change == CrystalState.Change.EXHAUSTED) {
			GLog.n(Messages.get(Crystal.class, attacker instanceof DriedRose.GhostHero
					? "alert_exhausted_ghost" : "alert_exhausted"));
		}
	}

	public static void showWearMessage(CrystalState.Change change, Char attacker, Weapon weapon) {
		if (!(weapon instanceof MissileWeapon)) {
			showWearMessage(change, attacker);
			return;
		}
		boolean ghost = attacker instanceof DriedRose.GhostHero;
		if (change == CrystalState.Change.FLAWED) {
			GLog.w(Messages.get(Crystal.class, ghost ? "alert_thrown_flawed_ghost" : "alert_thrown_flawed"));
		} else if (change == CrystalState.Change.CRACKED) {
			GLog.n(Messages.get(Crystal.class, ghost ? "alert_thrown_cracked_ghost" : "alert_thrown_cracked"));
		} else if (change == CrystalState.Change.EXHAUSTED) {
			GLog.n(Messages.get(Crystal.class, ghost ? "alert_thrown_broken_ghost" : "alert_thrown_broken"));
		}
	}

	public static void showRepairMessage(CrystalState.Change change, boolean inRose) {
		if (change == CrystalState.Change.RECOVERED) {
			GLog.p(Messages.get(Crystal.class, inRose ? "alert_recovered_ghost" : "alert_recovered"));
		} else if (change == CrystalState.Change.CRACK_REPAIRED) {
			GLog.p(Messages.get(Crystal.class, inRose ? "alert_nocrack_ghost" : "alert_nocrack"));
		} else if (change == CrystalState.Change.FLAW_REPAIRED) {
			GLog.p(Messages.get(Crystal.class, inRose ? "alert_noflaw_ghost" : "alert_noflaw"));
		} else if (change == CrystalState.Change.FULL_REPAIR) {
			GLog.p(Messages.get(Crystal.class, inRose ? "alert_fixed_ghost" : "alert_fixed"));
		}
	}

	public static void showRepairMessage(Weapon weapon, CrystalState.Change change, boolean inRose) {
		if (!(weapon instanceof MissileWeapon)) {
			showRepairMessage(change, inRose);
			return;
		}
		if (change == CrystalState.Change.RECOVERED) {
			GLog.p(Messages.get(Crystal.class, inRose ? "alert_thrown_recovered_ghost" : "alert_thrown_recovered"));
		} else if (change == CrystalState.Change.CRACK_REPAIRED) {
			GLog.p(Messages.get(Crystal.class, inRose ? "alert_thrown_crack_repaired_ghost" : "alert_thrown_crack_repaired"));
		} else if (change == CrystalState.Change.FLAW_REPAIRED) {
			GLog.p(Messages.get(Crystal.class, inRose ? "alert_thrown_flaw_repaired_ghost" : "alert_thrown_flaw_repaired"));
		} else if (change == CrystalState.Change.FULL_REPAIR) {
			GLog.p(Messages.get(Crystal.class, inRose ? "alert_thrown_fixed_ghost" : "alert_thrown_fixed"));
		}
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return LIGHT_BLUE;
	}

	public ItemSprite.Glowing glowing(Weapon weapon) {
		if (weapon == null) return LIGHT_BLUE;
		if (weapon instanceof MissileWeapon) {
			float durability = weapon.crystalVisualDurability();
			float capacity = ((MissileWeapon) weapon).crystalDurabilityCapacity();
			if (weapon.isCrystalExhausted() || durability <= Math.min(3f, capacity / 5f)) return CRACK;
			if (durability <= capacity / 2f) return FLAW;
			return LIGHT_BLUE;
		}
		if (weapon.isCrystalExhausted() || weapon.crystalVisualDurability() < 10f) return CRACK;
		if (weapon.crystalVisualDurability() <= 50f) return FLAW;
		return LIGHT_BLUE;
	}

	@Override
	public String desc() {
		return super.desc();
	}

	@Override
	public String desc(Weapon weapon) {
		String description = desc();
		if (weapon instanceof SpiritBow) description += " " + Messages.get(this, "desc_bow");
		else if (weapon instanceof MissileWeapon) description += " " + Messages.get(this, "desc_thrown");
		if (weapon != null) {
			String stage = conditionKey(weapon);
			description += "\n\n" + Messages.get(this, stage);
		}
		return description;
	}

	/** Returns the shared condition bucket used by crystal weapons and rings. */
	public static String conditionKey(float durability, boolean exhausted) {
		if (exhausted) return "desc_exhausted";
		if (durability >= 100f) return "desc_perfect";
		if (durability > 50f) return "desc_fine";
		if (durability >= 10f) return "desc_flawed";
		return "desc_cracked";
	}

	public static String conditionKey(Weapon weapon) {
		if (!(weapon instanceof MissileWeapon)) {
			return conditionKey(weapon.crystalVisualDurability(), weapon.isCrystalExhausted());
		}
		float durability = weapon.crystalVisualDurability();
		float capacity = ((MissileWeapon) weapon).crystalDurabilityCapacity();
		if (durability >= capacity) return "desc_perfect";
		if (durability > capacity / 2f) return "desc_fine";
		if (durability > Math.min(3f, capacity / 5f)) return "desc_thrown_flawed";
		return "desc_thrown_cracked";
	}

	public static void applyElementalStrike(Weapon weapon, Char target, Char primaryTarget, float multiplier) {
		if (weapon == null || target == null || target == primaryTarget || !target.isAlive()
				|| Float.isNaN(multiplier) || Float.isInfinite(multiplier) || multiplier <= 0f) return;
		if (!weapon.isCrystalEffectExhausted(Dungeon.hero)) {
			target.damage(Math.round(multiplier * Random.NormalIntRange(10, 20)), Crystal.class, DamageTag.MAGICAL);
		}
		showRepairMessage(weapon.repairCrystal(4f * multiplier), false);
	}
}
