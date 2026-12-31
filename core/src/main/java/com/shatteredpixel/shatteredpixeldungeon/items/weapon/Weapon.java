/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2025 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.items.weapon;

import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;


import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Berserk;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hex;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.HungerKnightEquipmentSeal;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.RuneMark;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.cleric.AscendedForm;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.duelist.ElementalStrike;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.rogue.ShadowClone;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.BodyForm;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.Equipment_Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.HolyWeapon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.Smite;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.MirrorImage;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.TowerEquipmentRules;
import com.shatteredpixel.shatteredpixeldungeon.items.GenerationPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfArcana;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfForce;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfFuror;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfKing;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ParchmentScrap;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ShardOfOblivion;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.Annoying;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.Dazzling;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.Displacing;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.Explosive;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.Friendly;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.Heavy;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.Polarized;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.Pressurized;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.Sacrificial;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.Wayward;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.Wondrous;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Blazing;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Blocking;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Blooming;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Chilling;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.CorrosionEnchanted;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Corrupting;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Crystal;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Elastic;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Eldritch;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Grim;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Kinetic;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Lucky;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Projecting;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Shocking;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Sweeping;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Unstable;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Venomous;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Vampiric;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Vorpal;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.RitualDagger;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.RunicBlade;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Scimitar;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;

abstract public class Weapon extends KindOfWeapon {

	public float    ACC = 1f;	// Accuracy modifier
	public float	DLY	= 1f;	// Speed modifier
	public int      RCH = 1;    // Reach modifier (only applies to melee hits)

	public enum Augment {
		SPEED   (0.7f, 2/3f),
		DAMAGE  (1.5f, 5/3f),
		MAGIC   (1.0f, 1f),
		NONE	(1.0f, 1f);

		private float damageFactor;
		private float delayFactor;

		Augment(float dmg, float dly){
			damageFactor = dmg;
			delayFactor = dly;
		}

		public int damageFactor(int dmg){
			return Math.round(dmg * damageFactor);
		}

		public float delayFactor(float dly){
			return dly * delayFactor;
		}
	}
	
	public Augment augment = Augment.NONE;

	// A fresh concrete execution view is never equipment custody or a pickup.
	private transient NativeExecution nativeExecution;

	private static final class NativeExecution {
		final Char owner;
		final int level;

		NativeExecution(Char owner, int level) {
			this.owner = owner;
			this.level = level;
		}
	}

	/** Virtual native proc history, never equipment custody or physical wear. */
	public static final class EffectState implements Bundlable {
		private boolean explosiveFusePresent;
		private int explosiveFuse;

		public EffectState() { }
		public boolean hasExplosiveFuse() { return explosiveFusePresent; }
		public int explosiveFuse() {
			if (!explosiveFusePresent) throw new IllegalStateException("Missing explosive fuse");
			return explosiveFuse;
		}
		public void explosiveFuse(int value) {
			explosiveFuse = value;
			explosiveFusePresent = true;
		}
		@Override public void storeInBundle(Bundle bundle) {
			bundle.put("explosive_fuse_present", explosiveFusePresent);
			if (explosiveFusePresent) bundle.put("explosive_fuse", explosiveFuse);
		}
		@Override public void restoreFromBundle(Bundle bundle) {
			explosiveFusePresent = bundle.getBoolean("explosive_fuse_present");
			// Unlike old original Item saves, interrupted native proc history may be <= 0.
			explosiveFuse = explosiveFusePresent ? bundle.getInt("explosive_fuse") : 0;
		}
	}

	public final EffectState snapshotEffectState() {
		EffectState state = new EffectState();
		if (enchantment != null) enchantment.exportEffectState(state);
		return state;
	}

	public final Weapon nativeExecutionView(Char owner, EffectState state) {
		if (state == null) throw new IllegalArgumentException("Missing equipment effect state");
		Weapon view = nativeExecutionView(owner);
		if (view.enchantment != null) view.enchantment.bindEffectState(state);
		return view;
	}

	public final Weapon nativeExecutionView(Char owner) {
		if (owner == null) throw new IllegalArgumentException("Missing equipment owner");
		Weapon view = (Weapon) duplicate();
		if (view == null) throw new IllegalStateException("Cannot create weapon execution view");
		view.nativeExecution = new NativeExecution(owner, TowerEquipmentRules.levelForOwner(owner, this, level()));
		return view;
	}

	protected final boolean hasNativeExecutionContext() { return nativeExecution != null; }
	protected final Char nativeExecutionOwner() { return nativeExecution == null ? null : nativeExecution.owner; }

	// Keep the magical bonus separate from the weapon's physical hit for immunities.
	public static final class MagicAugmentDamage {
		private MagicAugmentDamage() {}
	}

	public static int magicDamageMinForTier(int tier) {
		return Math.max(1, Math.min(5, tier));
	}

	public static int magicDamageMax() {
		return 10;
	}

	public static int magicReachBonus(int baseReach) {
		return baseReach < 2 ? 1 : 0;
	}

	public static float magicDelayMultiplier(int baseReach) {
		return baseReach > 1 ? 2f / 3f : 1f;
	}

	public int weaponTier() {
		if (this instanceof MeleeWeapon) return ((MeleeWeapon) this).tier;
		if (this instanceof MissileWeapon) return ((MissileWeapon) this).tier;
		return 0;
	}

	protected int usesToID(){
		return 20;
	}
	protected float usesLeftToID = usesToID();
	protected float availableUsesToID = usesToID()/2f;
	
	public Enchantment enchantment;
	private static final String CRYSTAL_STATE = "crystal_state";
	protected CrystalState crystalState;
	private transient RingOfKing crystalRingOwner;
	private transient Weapon crystalRingAttackWeapon;
	public boolean enchantHardened = false;
	public boolean curseInfusionBonus = false;
	public boolean masteryPotionBonus = false;
	public int randomModeSTRReqOffset = 0;
	
	@Override
	public int proc( Char attacker, Char defender, int damage ) {

		boolean becameAlly = false;
		boolean wasAlly = defender.alignment == Char.Alignment.ALLY;
		if (attacker.buff(MagicImmune.class) == null
				&& !HungerKnightEquipmentSeal.isActive(attacker)) {
			Enchantment trinityEnchant = null;

            //only when it's the hero or a char that uses the hero's weapon
			if (Dungeon.hero.buff(BodyForm.BodyFormBuff.class) != null && this instanceof MeleeWeapon
					&& (attacker == Dungeon.hero || attacker instanceof MirrorImage || attacker instanceof ShadowClone.ShadowAlly)){
				trinityEnchant = Dungeon.hero.buff(BodyForm.BodyFormBuff.class).enchant();
				if (enchantment != null && trinityEnchant != null && trinityEnchant.getClass() == enchantment.getClass()){
					trinityEnchant = null;
				}
			}
            Enchantment ringEnchant = null;
            RingOfKing ring = hero.belongings.getItem(RingOfKing.class);
            if (ring != null && ring.enchantment != null && !ring.cursed && ring.isEquipped(hero) && (attacker == Dungeon.hero || attacker instanceof MirrorImage || attacker instanceof ShadowClone.ShadowAlly)){
                ringEnchant = ring.enchantment;
            }
			if (attacker instanceof Hero && isEquipped((Hero) attacker)
					&& attacker.buff(HolyWeapon.HolyWepBuff.class) != null){
                if (hero.subClass.is(HeroSubClass.RUNEMAGE) && attacker==hero && defender!=hero){
					RuneMark runeMark = defender.buff(RuneMark.class);
                    if(runeMark==null ){
                        runeMark = Buff.affect(defender, RuneMark.class);
                    }

                    if(enchantment!=null){
                        runeMark.addEnchantment(enchantment);
                    }
                    if(ringEnchant!=null){
                        runeMark.addEnchantment(ringEnchant);
                    }
                    if(trinityEnchant!=null){
                        runeMark.addEnchantment(trinityEnchant);
                    }
                    if(runeMark.enchantments.isEmpty()){
                        runeMark.detach();
                    }else{
                        defender.sprite.showStatusWithIcon(CharSprite.ORANGE, Messages.get(RuneMark.class,"name"),  FloatingText.NO_ICON);
                        if(hero.pointsInTalent(Talent.DARKMARK)>2){
                            Buff.affect(defender, Weakness.class,3);
                        }
                        if(hero.pointsInTalent(Talent.DARKMARK)>1){
                            Buff.affect(defender, Vulnerable.class,3);
                        }
                        if(hero.pointsInTalent(Talent.DARKMARK)>0){
                            Buff.affect(defender, Hex.class,3);
                        }
                    }
				}
                if (enchantment!=null && attacker instanceof Hero &&
                        (((Hero) attacker).subClass.is(HeroSubClass.PALADIN) || hasCurseEnchant())){
                    damage = enchantment.proc(this, attacker, defender, damage);
                }
                if (defender.alignment == Char.Alignment.ALLY && !wasAlly){
                    becameAlly = true;
                }
				if (defender.isAlive() && !becameAlly && trinityEnchant != null){
					damage = trinityEnchant.proc(this, attacker, defender, damage);
				}
                if (defender.isAlive() && !becameAlly && ringEnchant != null){
                    damage = ring.procEnchantment(this, attacker, defender, damage);
                }
				if (defender.isAlive() && !becameAlly) {
					int dmg = ((Hero) attacker).subClass.is(HeroSubClass.PALADIN) ? 6 : 2;
					if (!isCrystalEffectExhausted(attacker)) {
						defender.damage(Math.round(dmg * Enchantment.genericProcChanceMultiplier(attacker)), HolyWeapon.INSTANCE, DamageTag.MAGICAL);
					}
				}

			} else {
                if (hero.subClass.is(HeroSubClass.RUNEMAGE)  && attacker==hero && defender!=hero){
                    RuneMark runeMark = defender.buff(RuneMark.class);
                    if(runeMark==null){
                        runeMark = Buff.affect(defender, RuneMark.class);
                    }
                    if(enchantment!=null){
                        runeMark.addEnchantment(enchantment);
                    }
                    if(ringEnchant!=null){
                        runeMark.addEnchantment(ringEnchant);
                    }
                    if(trinityEnchant!=null){
                        runeMark.addEnchantment(trinityEnchant);
                    }
                    if(runeMark.enchantments.isEmpty()){
                        runeMark.detach();
                    }else{
                        defender.sprite.showStatusWithIcon(CharSprite.ORANGE, Messages.get(RuneMark.class,"name"),  FloatingText.NO_ICON);
                        if(hero.pointsInTalent(Talent.DARKMARK)>2){
                            Buff.affect(defender, Weakness.class,3);
                        }
                        if(hero.pointsInTalent(Talent.DARKMARK)>1){
                            Buff.affect(defender, Vulnerable.class,3);
                        }
                        if(hero.pointsInTalent(Talent.DARKMARK)>0){
                            Buff.affect(defender, Hex.class,3);
                        }
                    }
                }
				if (enchantment != null) {
					damage = enchantment.proc(this, attacker, defender, damage);
					if (defender.alignment == Char.Alignment.ALLY && !wasAlly) {
						becameAlly = true;
					}
				}

				if (defender.isAlive() && !becameAlly && trinityEnchant != null){
					damage = trinityEnchant.proc(this, attacker, defender, damage);
				}
                if (defender.isAlive() && !becameAlly && ringEnchant != null){
                    damage = ring.procEnchantment(this, attacker, defender, damage);
                }
			}

			if (attacker instanceof Hero && isEquipped((Hero) attacker) &&
					attacker.buff(Smite.SmiteTracker.class) != null && !becameAlly){
				defender.damage(Smite.bonusDmg((Hero) attacker, defender), Smite.INSTANCE, DamageTag.MAGICAL);
			}
            ring = null;
		}

		/*
		if (enchantment != null && attacker.buff(MagicImmune.class) == null) {
			damage = enchantment.proc( this, attacker, defender, damage );
		}

		 */
		if (augment == Augment.MAGIC && attacker != defender && defender.isAlive() && !becameAlly
				&& weaponTier() >= 1 && weaponTier() <= 5) {
			int bonus = attacker instanceof Hero ? Hero.heroDamageUniformIntRange(weaponTier(), magicDamageMax())
					: Random.IntRange(weaponTier(), magicDamageMax());
			defender.damage(bonus, MagicAugmentDamage.class, DamageTag.MAGICAL);
		}

		//do not progress toward ID in the specific case of a missile weapon with no parent using
		// up it's last shot, as in this case there's nothing left to ID anyway
		if (this instanceof MissileWeapon
				&& ((MissileWeapon) this).durabilityLeft() <= ((MissileWeapon) this).durabilityPerUse()
				&& ((MissileWeapon) this).parent == null){
			return damage;
		}
		
		if (!levelKnown && attacker == hero) {
			float uses = Math.min( availableUsesToID, Talent.itemIDSpeedFactor(hero, this) );
			availableUsesToID -= uses;
			usesLeftToID -= uses;
			if (usesLeftToID <= 0) {
				if (ShardOfOblivion.passiveIDDisabled()){
					if (usesLeftToID > -1){
						GLog.p(Messages.get(ShardOfOblivion.class, "identify_ready"), name());
					}
					setIDReady();
				} else {
					identify();
					GLog.p(Messages.get(Weapon.class, "identify"));
					Badges.validateItemLevelAquired(this);
				}
			}
		}


		return damage;
	}
	
	public void onHeroGainExp( float levelPercent, Hero hero ){
		levelPercent *= Talent.itemIDSpeedFactor(hero, this);
		if (!levelKnown && (isEquipped(hero) || this instanceof MissileWeapon)
				&& availableUsesToID <= usesToID()/2f) {
			//gains enough uses to ID over 0.5 levels
			availableUsesToID = Math.min(usesToID()/2f, availableUsesToID + levelPercent * usesToID());
		}
	}
	
	private static final String USES_LEFT_TO_ID = "uses_left_to_id";
	private static final String AVAILABLE_USES  = "available_uses";
	private static final String ENCHANTMENT	    = "enchantment";
	private static final String ENCHANT_HARDENED = "enchant_hardened";
	private static final String CURSE_INFUSION_BONUS = "curse_infusion_bonus";
	private static final String MASTERY_POTION_BONUS = "mastery_potion_bonus";
	private static final String RANDOM_MODE_STR_REQ_OFFSET = "random_mode_str_req_offset";
	private static final String AUGMENT	        = "augment";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		if (crystalState != null) bundle.put(CRYSTAL_STATE, crystalState);
		bundle.put( USES_LEFT_TO_ID, usesLeftToID );
		bundle.put( AVAILABLE_USES, availableUsesToID );
		bundle.put( ENCHANTMENT, enchantment );
		bundle.put( ENCHANT_HARDENED, enchantHardened );
		bundle.put( CURSE_INFUSION_BONUS, curseInfusionBonus );
		bundle.put( MASTERY_POTION_BONUS, masteryPotionBonus );
		bundle.put( RANDOM_MODE_STR_REQ_OFFSET, randomModeSTRReqOffset );
		bundle.put( AUGMENT, augment );
	}
	
	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		usesLeftToID = bundle.getFloat( USES_LEFT_TO_ID );
		availableUsesToID = bundle.getFloat( AVAILABLE_USES );
		enchantment = (Enchantment)bundle.get( ENCHANTMENT );
		crystalState = bundle.contains(CRYSTAL_STATE)
				? (CrystalState) bundle.get(CRYSTAL_STATE) : null;
		if (hasCrystalEnchantment() && crystalState == null) {
			float initial = this instanceof MissileWeapon
					? ((MissileWeapon) this).crystalStartingDurability() : CrystalState.MAX_DURABILITY;
			crystalState = newCrystalState(initial);
		}
		if (crystalState != null) crystalState.normalizeAfterLoad();
		if (this instanceof MissileWeapon && crystalState != null) {
			crystalState.migrateToMaximum(crystalMaxDurability());
			crystalState.normalizeAfterLoad();
			crystalState.clearExhausted();
		}
		enchantHardened = bundle.getBoolean( ENCHANT_HARDENED );
		curseInfusionBonus = bundle.getBoolean( CURSE_INFUSION_BONUS );
		masteryPotionBonus = bundle.getBoolean( MASTERY_POTION_BONUS );
		randomModeSTRReqOffset = bundle.getInt( RANDOM_MODE_STR_REQ_OFFSET );

		augment = bundle.getEnum(AUGMENT, Augment.class);
	}
	
	@Override
	public void reset() {
		super.reset();
		usesLeftToID = usesToID();
		availableUsesToID = usesToID()/2f;
		if (hasCrystalEnchantment()) crystalState = newCrystalState(crystalMaxDurability());
		else crystalState = null;
	}

	@Override
	public boolean collect(Bag container) {
		if (hasNativeExecutionContext()) return false;
		if(super.collect(container)){
			if (Dungeon.hero != null && Dungeon.hero.isAlive() && isIdentified() && enchantment != null){
				Catalog.setSeen(enchantment.getClass());
				Statistics.itemTypesDiscovered.add(enchantment.getClass());
			}
			return true;
		} else {
			return false;
		}
	}

	@Override
	public Item identify(boolean byHero) {
		if (enchantment != null && byHero && hero != null && hero.isAlive()){
			Catalog.setSeen(enchantment.getClass());
			Statistics.itemTypesDiscovered.add(enchantment.getClass());
		}
		return super.identify(byHero);
	}

	public void setIDReady(){
		usesLeftToID = -1;
	}

	public boolean readyToIdentify(){
		return !isIdentified() && usesLeftToID <= 0;
	}
	
	@Override
	public float accuracyFactor(Char owner, Char target) {
		int encumbrance = owner instanceof Hero ? effectiveEncumbrance((Hero) owner) : 0;

		float ACC = this.ACC;

		if (owner.buff(Wayward.WaywardBuff.class) != null && enchantment instanceof Wayward){
			ACC /= 5;
		}


		return encumbrance > 0 ? (float)(ACC / Math.pow( 1.5, encumbrance )) : ACC;
	}
	
	@Override
	public float delayFactor( Char owner ) {
		return baseDelay(owner) * (1f/speedMultiplier(owner));
	}

	protected float baseDelay( Char owner ){
		float delay = augment.delayFactor(this.DLY);
		if (augment == Augment.MAGIC) {
			delay *= magicDelayMultiplier(RCH);
		}
		if (owner instanceof Hero) {
			int encumbrance = effectiveEncumbrance((Hero) owner);
			if (encumbrance > 0){
				delay *= Math.pow( 1.2, encumbrance );
			}
		}

		return delay;
	}

	static int adjustedEncumbrance(int strengthRequirement, int strength, int reduction) {
		return Math.max(0, strengthRequirement - strength - Math.max(0, reduction));
	}

	protected int falsehoodPowerEncumbranceReduction(Hero owner) {
		return owner.hasTalent(Talent.FALSEHOOD_POWER)
				? owner.pointsInTalent(Talent.FALSEHOOD_POWER) + 2 : 0;
	}

	public int effectiveEncumbrance(Hero owner) {
		return adjustedEncumbrance(STRReq(), owner.STR(),
				falsehoodPowerEncumbranceReduction(owner));
	}

	protected float speedMultiplier(Char owner ){
		float multi = RingOfFuror.attackSpeedMultiplier(owner);

		if (owner.buff(Scimitar.SwordDance.class) != null){
			multi += 0.6f;
		}

		return multi;
	}

	@Override
	public int reachFactor(Char owner) {
		int reach = RCH;
		if (augment == Augment.MAGIC) {
			reach += magicReachBonus(RCH);
		}
		if (owner instanceof Hero && ((Hero) owner).hasAccumulatedReach()) {
			reach+=1;
		}
		if (owner instanceof Hero && owner.buff(AscendedForm.AscendBuff.class) != null){
			reach += 2;
		}
        /*
		if (owner instanceof Hero && RingOfForce.fightingUnarmed((Hero) owner)){
			reach = 1; //brawlers stance benefits from enchantments, but not innate reach
			if (!RingOfForce.unarmedGetsWeaponEnchantment((Hero) owner)){
				return reach;
			}
		}

         */
		if (hasEnchant(Projecting.class, owner)){

			return reach + Math.round(Enchantment.genericProcChanceMultiplier(owner));
		} else {
			return reach;
		}
	}

	public int STRReq(){
		int effectiveLevel = effectiveWeaponLevel(level());
		if(hero != null && hasEnchant(Heavy.class,hero)){
			return STRReq(effectiveLevel) + randomModeSTRReqOffset + (int)(2*Enchantment.genericProcChanceMultiplier(hero));
		}else{
		return STRReq(effectiveLevel) + randomModeSTRReqOffset;}
	}

	public abstract int STRReq(int lvl);

	protected static int STRReq(int tier, int lvl){
		lvl = Math.max(0, lvl);
		int str=(8 + tier * 2) - (int)(Math.sqrt(8 * lvl + 1) - 1)/2;

		//strength req decreases at +1,+3,+6,+10,etc.
		return str;
	}


	@Override
	public int level() {
		return levelWithCurseInfusion(super.level());
	}

	protected final int levelWithCurseInfusion(int baseLevel) {
		return curseInfusionBonus ? baseLevel + 1 + baseLevel/6 : baseLevel;
	}

	@Override
	public void resetUpgradeStateForNewCycle() {
		curseInfusionBonus = false;
		super.resetUpgradeStateForNewCycle();
	}

    public int truelevel() {
        int level = super.level();

        return level;
    }
	@Override
	public int buffedLvl() {
		return buffedLvlFor(this);
	}

	protected int buffedLvlFor(Item recipient) {
		if (nativeExecution != null) return effectiveWeaponLevel(nativeExecution.level);
		int level = 0;
		if (hero!=null && hero.buff(Equipment_Bless.Blessbuff.class)!=null){
			level += hero.pointsInTalent(Talent.EQUIPMENT_BLESS);
		}
		// The bonus belongs to the main hand, not to a weapon borrowing its level.
		if (hero != null && cursed && hero.belongings.weapon() == this
				&& recipient != hero.belongings.secondWep()
				&& !(this instanceof Tatteki) && !(this instanceof RitualDagger)) {
			level += hero.pointsInTalent(Talent.PROTECT_CURSE);
		}
		return effectiveWeaponLevel(level + super.buffedLvl(TowerEquipmentRules.levelForHeroItem(this, level())));
	}
	
	@Override
	public Item upgrade() {
		return upgrade(false);
	}
	
	public Item upgrade(boolean enchant ) {

		if (enchant){
			if (enchantment == null){
				enchant(Enchantment.random());
			}
		} else if (enchantment != null) {
			//chance to lose harden buff is 10/20/40/80/100% when upgrading from +6/7/8/9/10
			if (enchantHardened){
				if (level() >= 6 && Random.Float(10) < Math.pow(2, level()-6)){
					enchantHardened = false;
				}

			//chance to remove curse is a static 33%
			} else if (hasCurseEnchant()) {
				if (Random.Int(3) == 0) enchant(null);

			//otherwise chance to lose enchant is 10/20/40/80/100% when upgrading from +4/5/6/7/8
			} else if (level() >= 4 && Random.Float(10) < Math.pow(2, level()-4)){
				enchant(null);
			}
		}
		
		cursed = false;

		Item upgraded = super.upgrade();
		return upgraded;
	}

	@Override
	public String name() {
		if (isEquipped(Dungeon.hero) && !hasCurseEnchant() && Dungeon.hero.buff(HolyWeapon.HolyWepBuff.class) != null
				&& (Dungeon.hero.subClass != HeroSubClass.PALADIN || enchantment == null)){
			return Messages.get(HolyWeapon.class, "ench_name", super.name());
		} else {
			return enchantment != null && (cursedKnown || !enchantment.curse()) ? enchantment.name(super.name()) : super.name();

		}
	}
	
	@Override
	public Item random() {
		if (Dungeon.generationVersion < GenerationPlan.SHARED_RULES_VERSION) {
			int n = 0;
			if (Random.Int(4) == 0) {
				n++;
				if (Random.Int(5) == 0) n++;
			}
			level(n);
			if (Dungeon.hero != null && Dungeon.hero.randomMode) randomModeSTRReqOffset = Random.IntRange(-2, 1);
			Random.pushGenerator(Random.Long());
			float effectRoll = Random.Float();
			if (effectRoll < 0.3f * ParchmentScrap.curseChanceMultiplier()) {
				enchant(Enchantment.randomCurse());
				cursed = true;
			} else if (effectRoll >= 1f - (0.1f * ParchmentScrap.enchantChanceMultiplier())) enchant();
			Random.popGenerator();
			return this;
		}
		boolean randomMode = Dungeon.hero != null && Dungeon.hero.randomMode;
		GenerationPlan.Equipment result = GenerationPlan.equipment(
				com.shatteredpixel.shatteredpixeldungeon.items.Generator.Category.WEAPON,
				randomMode, Dungeon.seed, null,
				ParchmentScrap.curseChanceMultiplier(),
				ParchmentScrap.enchantChanceMultiplier(),
				hero != null && hero.pointsInTalent(Talent.KEBI) > 1,
				enchantment == null ? null : enchantment.getClass());
		return result.applyTo(this);
	}
	
	public Weapon enchant( Enchantment ench ) {
		boolean hadCrystal = hasCrystalEnchantment();
		float crystalBefore = hadCrystal && crystalState != null ? currentCrystalState().durability() : 0f;
		if (ench == null || !ench.curse()) curseInfusionBonus = false;
		enchantment = ench;
		if (ench instanceof Crystal) {
			if (!hadCrystal || crystalState == null) {
				float initial = this instanceof MissileWeapon
						? ((MissileWeapon) this).crystalStartingDurability() : CrystalState.MAX_DURABILITY;
				crystalState = newCrystalState(initial);
			}
		} else if (hadCrystal) {
			if (this instanceof MissileWeapon && crystalState != null) {
				((MissileWeapon) this).restoreOrdinaryDurability(
						crystalBefore * CrystalState.MAX_DURABILITY
							/ ((MissileWeapon) this).crystalDurabilityCapacity());
			}
			crystalState = null;
		}
		updateQuickslot();
		if (ench != null && isIdentified() && hero != null
				&& hero.isAlive() && hero.belongings.contains(this)){
			Catalog.setSeen(ench.getClass());
			Statistics.itemTypesDiscovered.add(ench.getClass());
		}
		return this;
	}

	public Weapon enchant() {

		Class<? extends Enchantment> oldEnchantment = enchantment != null ? enchantment.getClass() : null;
		Enchantment ench = Enchantment.random( oldEnchantment );
		if(hero!=null && hero.pointsInTalent(Talent.KEBI)>1 && Random.Int(5)==1){
			ench = Enchantment.randomRare(ench.getClass());
		}
		return enchant( ench );
	}

    public Enchantment getEnchant(){
        if(enchantment == null){
            return null;
        }
        return enchantment;
    }

	public boolean hasEnchant(Class<?extends Enchantment> type, Char owner) {
		if(owner == null ){
			return false;
		} else if (owner.buff(MagicImmune.class) != null
				|| HungerKnightEquipmentSeal.isActive(owner)) {
			return false;
		} else if (enchantment != null
				&& !enchantment.curse()
				&& owner instanceof Hero
				&& isEquipped((Hero) owner)
				&& owner.buff(HolyWeapon.HolyWepBuff.class) != null
				&& ((Hero) owner).subClass != HeroSubClass.PALADIN) {
			return false;
		} else if (owner.buff(BodyForm.BodyFormBuff.class) != null
				&& owner.buff(BodyForm.BodyFormBuff.class).enchant() != null
				&& owner.buff(BodyForm.BodyFormBuff.class).enchant().getClass().equals(type)){
			return true;
		} else if(owner instanceof Hero && ((Hero) owner).belongings!=null && ((Hero) owner).belongings.getItem(RingOfKing.class) != null &&
                ((Hero) owner).belongings.getItem(RingOfKing.class).enchantment != null && ((Hero) owner).belongings.getItem(RingOfKing.class).enchantment.getClass()==type
                && ((Hero) owner).belongings.getItem(RingOfKing.class).isEquipped(hero)){
            return true;

        }else if (enchantment != null) {
			return enchantment.getClass() == type;
		} else {
			return false;
		}
	}
	
	//these are not used to process specific enchant effects, so magic immune doesn't affect them
	public boolean hasGoodEnchant(){
		return enchantment != null && !enchantment.curse();
	}

	public boolean hasCurseEnchant(){
		return enchantment != null && enchantment.curse();
	}

	public boolean hasCrystalEnchantment() {
		return enchantment instanceof Crystal;
	}

	/** Apply positive enchantments to the plain value, rounding and capping only once. */
protected int enchantmentValueBonus(long value) {
        return enchantmentValueBonus(value, hasCrystalEnchantment() ? 9 : hasGoodEnchant() ? 3 : 2);
    }

    public static int enchantmentValueBonus(long value, int numerator) {
        if (value <= 0) return 0;
        value = Math.min(Integer.MAX_VALUE, value) * numerator / 2L;
        return (int) Math.min(Integer.MAX_VALUE, value);
    }

	/** Keeps wear when a scroll changes a weapon while retaining its enchantment. */
	public void copyCrystalStateFrom(Weapon source) {
		if (source != null && source.hasCrystalEnchantment() && hasCrystalEnchantment()) {
			source.crystalDurability();
			crystalState = source.crystalState.copy();
			crystalState.migrateToMaximum(crystalMaxDurability());
		} else {
			crystalState = null;
		}
	}

	protected float crystalMaxDurability() {
		return CrystalState.MAX_DURABILITY;
	}

	private CrystalState newCrystalState(float durability) {
		return new CrystalState(durability, crystalMaxDurability());
	}

	private CrystalState currentCrystalState() {
		if (crystalState == null) crystalState = newCrystalState(crystalMaxDurability());
		else crystalState.migrateToMaximum(crystalMaxDurability());
		return crystalState;
	}

	public float crystalDurability() {
		if (!hasCrystalEnchantment()) return CrystalState.MAX_DURABILITY;
		return currentCrystalState().durability();
	}

	public float crystalVisualDurability() {
		if (!hasCrystalEnchantment()) return CrystalState.MAX_DURABILITY;
		return currentCrystalState().visualDurability();
	}

	public boolean isCrystalExhausted() {
		return hasCrystalEnchantment() && currentCrystalState().exhausted();
	}

	public boolean isCrystalEffectExhausted(Char attacker) {
		if (hasNativeExecutionContext()) return isCrystalExhausted();
		if (crystalRingOwner != null) return crystalRingOwner.isCrystalExhausted();
		if (hasCrystalEnchantment()) return isCrystalExhausted();
		if (!(this instanceof MeleeWeapon) || !usesHeroCrystalEffects(attacker) || hero == null) return false;
		BodyForm.BodyFormBuff form = hero.buff(BodyForm.BodyFormBuff.class);
		return form != null && form.enchant() instanceof Crystal && form.isCrystalExhausted();
	}

	private boolean usesHeroCrystalEffects(Char attacker) {
		return attacker == hero || attacker instanceof MirrorImage || attacker instanceof ShadowClone.ShadowAlly;
	}

	private boolean isCrystalLevelExhausted() {
		if (isCrystalExhausted()) return true;
		if (hasNativeExecutionContext()) return false;
		if (!(this instanceof MeleeWeapon) || hasCrystalEnchantment() || hero == null) return false;
		BodyForm.BodyFormBuff form = hero.buff(BodyForm.BodyFormBuff.class);
		return form != null && form.enchant() instanceof Crystal && form.isCrystalExhausted();
	}

	public void setCrystalRingOwner(RingOfKing ring) {
		crystalRingOwner = ring;
	}

	public RingOfKing crystalRingOwner() {
		return crystalRingOwner;
	}

	public void setCrystalRingAttackWeapon(Weapon weapon) {
		crystalRingAttackWeapon = weapon;
	}

	public Weapon crystalRingAttackWeapon() {
		return crystalRingAttackWeapon;
	}

	public CrystalState.Change applyCrystalWear(float amount) {
		if (!hasCrystalEnchantment()) return CrystalState.Change.NONE;
		CrystalState.Change change = currentCrystalState().wear(amount);
		if (change != CrystalState.Change.NONE) Item.updateQuickslot();
		return change;
	}

	public CrystalState.Change repairCrystal(float amount) {
		if (!hasCrystalEnchantment()) return CrystalState.Change.NONE;
		CrystalState.Change change = currentCrystalState().repair(amount);
		if (change != CrystalState.Change.NONE) Item.updateQuickslot();
		return change;
	}

	public void setCrystalDurability(float amount) {
		setCrystalDurability(amount, false);
	}

	protected void setCrystalDurability(float amount, boolean wasExhausted) {
		if (!hasCrystalEnchantment()) return;
		currentCrystalState().resetTo(amount, wasExhausted);
		Item.updateQuickslot();
	}

	public int effectiveWeaponLevel(int level) {
		return isCrystalLevelExhausted() ? 0 : level;
	}

	public int normalCrystalLevel() {
		return level();
	}

	public Weapon crystalSourceWeapon() {
		return this;
	}

	private static ItemSprite.Glowing HOLY = new ItemSprite.Glowing( 0xFFFF00 );

	@Override
	public ItemSprite.Glowing glowing() {
		if (isEquipped(Dungeon.hero) && !hasCurseEnchant() && Dungeon.hero.buff(HolyWeapon.HolyWepBuff.class) != null
				&& (Dungeon.hero.subClass != HeroSubClass.PALADIN || enchantment == null)){
			return HOLY;
		} else if (enchantment instanceof Crystal) {
			return ((Crystal) enchantment).glowing(this);
		} else {
			return enchantment != null && (cursedKnown || !enchantment.curse()) ? enchantment.glowing() : null;
		}
	}

	public static abstract class Enchantment implements Bundlable {

		protected final boolean isNativeExecutionFor(Weapon weapon, Char actor) {
			return actor != null && weapon.nativeExecutionOwner() == actor;
		}

		public void exportEffectState(EffectState state) { }
		public void bindEffectState(EffectState state) { }

		public static final Class<?>[] common = new Class<?>[]{
				Blazing.class, Chilling.class, Kinetic.class, Shocking.class,
				Venomous.class};

		public static final Class<?>[] uncommon = new Class<?>[]{
				Blocking.class, Blooming.class, Eldritch.class, Elastic.class,
				Lucky.class, Projecting.class, Unstable.class,
				Vorpal.class, CorrosionEnchanted.class};

		public static final Class<?>[] rare = new Class<?>[]{
				Corrupting.class, Grim.class, Vampiric.class, Sweeping.class, Crystal.class};

		public static final float[] typeChances = new float[]{
				50, //12.5% each
				40, //6.67% each
				10  //3.33% each
		};

		public static final Class<?>[] curses = new Class<?>[]{
				Annoying.class, Displacing.class, Dazzling.class, Explosive.class,
				Sacrificial.class, Wayward.class, Polarized.class, Friendly.class,
				Heavy.class, Pressurized.class, Wondrous.class
		};

		private static final long RANDOM_MODE_POOL_SEED = 0x5EED5A11A71E1L;

		/** Selects an enchantment type without constructing an item or changing game state. */
		@SuppressWarnings("unchecked")
		public static Class<? extends Enchantment> randomClass(boolean randomMode, long seed,
				java.util.Random generator, Class<? extends Enchantment>... toIgnore) {
			return randomClass(randomMode, seed, generator, -1, toIgnore);
		}

		@SuppressWarnings("unchecked")
		public static Class<? extends Enchantment> randomClass(boolean randomMode, long seed,
				java.util.Random generator, int quality, Class<? extends Enchantment>... toIgnore) {
			ArrayList<Class<?>> enchants = new ArrayList<>();
			if (quality >= 0 && quality <= 3) {
				Class<?>[] source;
				if (quality == 0) source = randomMode ? poolForSeed(common, 0, seed) : common;
				else if (quality == 1) source = randomMode ? poolForSeed(uncommon, 1, seed) : uncommon;
				else if (quality == 2) source = randomMode ? poolForSeed(rare, 2, seed) : rare;
				else source = randomMode ? poolForSeed(curses, 3, seed) : curses;
				enchants.addAll(Arrays.asList(source));
			} else if (randomMode) {
				enchants.addAll(Arrays.asList(poolForSeed(common, 0, seed)));
				enchants.addAll(Arrays.asList(poolForSeed(uncommon, 1, seed)));
				enchants.addAll(Arrays.asList(poolForSeed(rare, 2, seed)));
			} else {
				int tier = Random.chances(typeChances, generator);
				Class<?>[] source = tier == 1 ? uncommon : tier == 2 ? rare : common;
				enchants.addAll(Arrays.asList(source));
			}
			enchants.removeAll(Arrays.asList(toIgnore));
			if (enchants.isEmpty()) {
				return randomClass(randomMode, seed, generator);
			}
			int index = generator == null ? Random.Int(enchants.size()) : generator.nextInt(enchants.size());
		return (Class<? extends Enchantment>) enchants.get(index);
		}

		private static final ThreadLocal<Enchantment> forcedProc = new ThreadLocal<>();
		
			
		public abstract int proc( Weapon weapon, Char attacker, Char defender, int damage );

		protected float procChanceMultiplier( Char attacker ){
			return genericProcChanceMultiplier( attacker );
		}

		/**
		 * Checks an enchantment's own proc probability.  A weapon ability can
		 * temporarily force one exact enchantment instance without affecting any
		 * other proc source or changing the computed effect magnitude.
		 */
		protected boolean procChance(float chance) {
			return isForcedProc() || Random.Float() < chance;
		}

		protected boolean isForcedProc() {
			return this == forcedProc.get();
		}

		public static void forceProc(Enchantment enchantment) {
			forcedProc.set(enchantment);
		}

		public static void clearForcedProc(Enchantment enchantment) {
			if (forcedProc.get() == enchantment) {
				forcedProc.remove();
			}
		}

		public static float genericProcChanceMultiplier( Char attacker ){
			float multi = RingOfArcana.enchantPowerMultiplier(attacker);
			Berserk rage = attacker.buff(Berserk.class);
			if (rage != null) {
				multi = rage.enchantFactor(multi);
			}
            if(attacker.buff(Talent.EnchantMeal.class) != null){
                multi *= 1.33f;
                attacker.buff(Talent.EnchantMeal.class).left--;
                if(attacker.buff(Talent.EnchantMeal.class).left <= 0){
                    attacker.buff(Talent.EnchantMeal.class).detach();
                }
            }
            if(attacker.buff(RuneMark.RuneSurge.class) != null && hero.pointsInTalent(Talent.RUNE_SURGE)>0){
                multi *= 1.0f+ 1.0f/3*hero.pointsInTalent(Talent.RUNE_SURGE);
            }

			if (attacker.buff(RunicBlade.RunicSlashTracker.class) != null){
				multi += attacker.buff(RunicBlade.RunicSlashTracker.class).boost;
				attacker.buff(RunicBlade.RunicSlashTracker.class).detach();
			}

			if (attacker.buff(Smite.SmiteTracker.class) != null){
				multi += 3f;
			}

			if (attacker.buff(ElementalStrike.DirectedPowerTracker.class) != null){
				multi += attacker.buff(ElementalStrike.DirectedPowerTracker.class).enchBoost;
				attacker.buff(ElementalStrike.DirectedPowerTracker.class).detach();
			}

			if (attacker.buff(Talent.SpiritBladesTracker.class) != null
					&& ((Hero)attacker).pointsInTalent(Talent.SPIRIT_BLADES) == 4){
				multi += 0.1f;
			}
			if (attacker.buff(Talent.StrikingWaveTracker.class) != null
					&& ((Hero)attacker).pointsInTalent(Talent.STRIKING_WAVE) == 4){
				multi += 0.2f;
			}

			return multi;
		}

		public String name() {
			if (!curse())
				return name( Messages.get(this, "enchant"));
			else
				return name( Messages.get(Item.class, "curse"));
		}

		public String name( String weaponName ) {
			return Messages.get(this, "name", weaponName);
		}

		public String desc() {
            String desc = Messages.get(this, "desc");
            if(hero!=null && hero.subClass.is(HeroSubClass.RUNEMAGE) && !curse()){
                desc += "\n\n"+Messages.get(this, "runemark");
            }
			return desc;
		}

		public String desc(Weapon weapon) {
			return desc();
		}

		public boolean curse() {
			return false;
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
		}

		@Override
		public void storeInBundle( Bundle bundle ) {
		}
		
		public abstract ItemSprite.Glowing glowing();

		private static Class<?>[] pool(Class<?>[] original, int poolIndex) {
			if (Dungeon.hero == null || !Dungeon.hero.randomMode) {
				return original;
			}
			return poolForSeed(original, poolIndex, Dungeon.seed);
		}

		private static Class<?>[] poolForSeed(Class<?>[] original, int poolIndex, long seed) {
			ArrayList<Class<?>> enchants = new ArrayList<>();
			enchants.addAll(Arrays.asList(common));
			enchants.addAll(Arrays.asList(uncommon));
			enchants.addAll(Arrays.asList(rare));
			enchants.addAll(Arrays.asList(curses));
			Collections.shuffle(enchants, new java.util.Random(seed ^ RANDOM_MODE_POOL_SEED));

			int start = 0;
			if (poolIndex > 0) start += common.length;
			if (poolIndex > 1) start += uncommon.length;
			if (poolIndex > 2) start += rare.length;

			Class<?>[] result = new Class<?>[original.length];
			for (int i = 0; i < result.length; i++) {
				result[i] = enchants.get(start + i);
			}
			return result;
		}
		
		@SuppressWarnings("unchecked")
		public static Enchantment random( Class<? extends Enchantment> ... toIgnore ) {
			if (Dungeon.generationVersion < GenerationPlan.SHARED_RULES_VERSION) {
				if (Dungeon.hero != null && Dungeon.hero.randomMode) {
					ArrayList<Class<?>> enchants = new ArrayList<>();
					enchants.addAll(Arrays.asList(pool(common, 0)));
					enchants.addAll(Arrays.asList(pool(uncommon, 1)));
					enchants.addAll(Arrays.asList(pool(rare, 2)));
					enchants.removeAll(Arrays.asList(toIgnore));
					if (enchants.isEmpty()) return random();
					return (Enchantment) Reflection.newInstance(Random.element(enchants));
				}
				switch (Random.chances(typeChances)) {
					case 0: default: return randomCommon(toIgnore);
					case 1: return randomUncommon(toIgnore);
					case 2: return randomRare(toIgnore);
				}
			}
			return (Enchantment) Reflection.newInstance(randomClass(
					Dungeon.hero != null && Dungeon.hero.randomMode, Dungeon.seed, null, toIgnore));
		}
		
		@SuppressWarnings("unchecked")
		public static Enchantment randomCommon( Class<? extends Enchantment> ... toIgnore ) {
			ArrayList<Class<?>> enchants = new ArrayList<>(Arrays.asList(pool(common, 0)));
			enchants.removeAll(Arrays.asList(toIgnore));
			if (enchants.isEmpty()) {
				return random();
			} else {
				return (Enchantment) Reflection.newInstance(Random.element(enchants));
			}
		}
		
		@SuppressWarnings("unchecked")
		public static Enchantment randomUncommon( Class<? extends Enchantment> ... toIgnore ) {
			ArrayList<Class<?>> enchants = new ArrayList<>(Arrays.asList(pool(uncommon, 1)));
			enchants.removeAll(Arrays.asList(toIgnore));
			if (enchants.isEmpty()) {
				return random();
			} else {
				return (Enchantment) Reflection.newInstance(Random.element(enchants));
			}
		}
		
		@SuppressWarnings("unchecked")
		public static Enchantment randomRare( Class<? extends Enchantment> ... toIgnore ) {
			ArrayList<Class<?>> enchants = new ArrayList<>(Arrays.asList(pool(rare, 2)));
			enchants.removeAll(Arrays.asList(toIgnore));
			if (enchants.isEmpty()) {
				return random();
			} else {
				return (Enchantment) Reflection.newInstance(Random.element(enchants));
			}
		}

		public boolean inCursePool() {
			return Arrays.asList(pool(curses, 3)).contains(getClass());
		}

		@SuppressWarnings("unchecked")
		public static Enchantment randomCurse( Class<? extends Enchantment> ... toIgnore ){
			ArrayList<Class<?>> enchants = new ArrayList<>(Arrays.asList(pool(curses, 3)));
			enchants.removeAll(Arrays.asList(toIgnore));
			if (enchants.isEmpty()) {
				return random();
			} else {
				return (Enchantment) Reflection.newInstance(Random.element(enchants));
			}
		}
		
	}
}
