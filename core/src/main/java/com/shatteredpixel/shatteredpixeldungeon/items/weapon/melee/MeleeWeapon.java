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

package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee;

import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ArtifactRecharge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AlternatingWeapons;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.GreaterHaste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MonkEnergy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ooze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Recharging;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Regeneration;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.SkilledParry;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.SkilledParryCooldown;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.HolyWeapon;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.TowerEquipmentRules;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfForce;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRecharging;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.AttackIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.Visual;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class MeleeWeapon extends Weapon {

	public static String AC_ABILITY = "ABILITY";

	@Override
	public void activate(Char ch) {
		super.activate(ch);
		if (ch instanceof Hero && canUseWeaponAbility((Hero) ch)){
			Buff.affect(ch, Charger.class);
		}
	}



	@Override
	public String defaultAction() {
		// The unequipped ability action only attempts a ready Swift Equip.
		if (canUseWeaponAbilityAction(hero)
				|| (hero != null && !isEquipped(hero) && hero.hasTalent(Talent.SWIFT_EQUIP))) {
			return AC_ABILITY;
		}else {
			return super.defaultAction();
		}
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		if (isEquipped(hero) && canUseWeaponAbilityAction(hero)){
			actions.add(AC_ABILITY);
		}
		return actions;
	}

	@Override
	public String actionName(String action, Hero hero) {
		if (action.equals(AC_ABILITY)){
			return Messages.upperCase(Messages.get(this, "ability_name"));
		} else {
			return super.actionName(action, hero);
		}
	}
	@Override
	public boolean doPickUp(Hero hero, int pos) {
		boolean pick=super.doPickUp(hero,pos);
		if(hero.pointsNegative(Talent.BE_INCONSTANT)>Random.Int(10) && pick && !hero.subClass.is(HeroSubClass.CHAMPION)){
			execute(hero,AC_EQUIP);
		}
		return pick;
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		int aEnc = effectiveEncumbrance(hero);
		if (action.equals(AC_ABILITY)){
			usesTargeting = false;
			if (!isEquipped(hero)) {
				if (hero.hasTalent(Talent.SWIFT_EQUIP)){
					if (hero.buff(Talent.SwiftEquipCooldown.class) == null
						|| hero.buff(Talent.SwiftEquipCooldown.class).hasSecondUse()){
						execute(hero, AC_EQUIP);
					} else if (hero.heroClass == HeroClass.DUELIST) {
						GLog.w(Messages.get(this, "ability_need_equip"));
					}
				} else if (hero.heroClass == HeroClass.DUELIST) {
					GLog.w(Messages.get(this, "ability_need_equip"));
				}
			} else if (!canUseWeaponAbilityAction(hero)){
				//do nothing
			} else if (aEnc>0){
				GLog.w(Messages.get(this, "ability_low_str"));
			} else if (!canPayAbilityCost(hero, Buff.affect(hero, Charger.class), abilityChargeUse(hero, null))) {
				GLog.w(Messages.get(this, "ability_no_charge"));
			} else {

				if (targetingPrompt() == null){
					duelistAbility(hero, hero.pos);
					updateQuickslot();
				} else {
					usesTargeting = useTargeting();
					GameScene.selectCell(new CellSelector.Listener() {
						@Override
						public void onSelect(Integer cell) {
							if (cell != null) {
								duelistAbility(hero, cell);
								updateQuickslot();
							}
						}

						@Override
						public String prompt() {
							return targetingPrompt();
						}
					});
				}
			}
		}

	}
	public void onThrow( int cell) {

		Char enemy = Actor.findChar( cell );
		if(hero.pointsInTalent(Talent.STRONG_THROW)>0 && enemy!=null && enemy!=hero ){
			enemy.damage(this.tier*hero.pointsInTalent(Talent.STRONG_THROW)*2, hero, DamageTag.PHYSICAL, DamageTag.NO_ARMOR);
		}
		if(hero.pointsInTalent(Talent.WEIRD_THROW)>0 && enemy!=null && enemy!=hero){
			Buff.affect(enemy, Terror.class,hero.pointsInTalent(Talent.WEIRD_THROW));
		}
		super.onThrow(cell);
	}

	/** Hooks for melee weapons with state that spans a hero attack. */
	public void beforeHeroAttack(Hero hero, Char target) {}
	public void afterHeroAttack(Hero hero, Char target, boolean hit) {}
	public void afterHeroAttackDelayResolved(Hero hero) {}
	public void onHeroStep(Hero hero, int from, int to) {}

	public boolean forcesSurpriseAttack(Hero hero, Char target) {
		return false;
	}

	/** Scoped ability strikes may skip evasion without also becoming surprise attacks. */
	public boolean guaranteesHit(Hero hero, Char target) {
		return false;
	}

	/** Allows a scoped weapon strike to bypass armor without bypassing other defenses. */
	public boolean ignoresArmor(Hero hero, Char target) {
		return false;
	}

	/** Most attacks round normally; specialized ability strikes may round differently. */
	public int roundAttackDamage(float damage) {
		return Math.round(damage);
	}

	public static boolean isForcedSurpriseAttack(Char attacker, Char defender) {
		if (!(attacker instanceof Hero)) return false;
		KindOfWeapon weapon = ((Hero) attacker).belongings.attackingWeapon();
		return weapon instanceof MeleeWeapon
				&& ((MeleeWeapon) weapon).forcesSurpriseAttack((Hero) attacker, defender);
	}

	/** Notifies the actual main/off-hand melee instances once each after normal walking. */
	public static void notifyHeroStep(Hero hero, int from, int to) {
		if (hero == null || from == to) return;
		KindOfWeapon main = hero.belongings.weapon();
		KindOfWeapon off = hero.belongings.secondWep();
		if (main instanceof MeleeWeapon) ((MeleeWeapon) main).onHeroStep(hero, from, to);
		if (off instanceof MeleeWeapon && off != main) ((MeleeWeapon) off).onHeroStep(hero, from, to);
	}

	//leave null for no targeting
	public String targetingPrompt(){
		return null;
	}

	public boolean useTargeting(){
		return targetingPrompt() != null;
	}

	@Override
	public int targetingPos(Hero user, int dst) {
		return dst; //weapon abilities do not use projectile logic, no autoaim
	}

	protected void duelistAbility( Hero hero, Integer target ){
		//do nothing by default
	}

	public enum WeaponTrait {
		DAGGER,
		BLOCKING,
		ONE_SWORD_BLADE,
		FLAIL
	}

	public Class<?> abilityType() {
		return abilityType(getClass());
	}

	public static Class<?> abilityType(Class<?> weaponClass) {
		if (weaponClass == null) return null;
		if (isWeaponClass(weaponClass, WornShortsword.class, Shortsword.class, Sword.class,
				Longsword.class, Greatsword.class)) return Sword.class;
		if (isWeaponClass(weaponClass, Dagger.class, Dirk.class, AssassinsBlade.class)) return Dagger.class;
		if (isWeaponClass(weaponClass, Gloves.class, Sai.class, Gauntlet.class)) return Sai.class;
		if (isWeaponClass(weaponClass, Rapier.class, Katana.class)) return Rapier.class;
		if (isWeaponClass(weaponClass, Cudgel.class, HandAxe.class, Mace.class,
				BattleAxe.class, WarHammer.class)) return Mace.class;
		if (isWeaponClass(weaponClass, WalkStick.class, Quarterstaff.class)) return Quarterstaff.class;
		if (isWeaponClass(weaponClass, SpearOfConqueror.class, Spear.class, Glaive.class)) return Spear.class;
		if (isWeaponClass(weaponClass, Wakizashi.class, Scimitar.class)) return Scimitar.class;
		if (isWeaponClass(weaponClass, Bracer.class, RoundShield.class, Greatshield.class)) return RoundShield.class;
		if (isWeaponClass(weaponClass, Sickle.class, WarScythe.class)) return Sickle.class;
		if (isWeaponClass(weaponClass, LatherWhip.class, Whip.class, SteelWhip.class)) return Whip.class;
		if (isWeaponClass(weaponClass, Blowpipe.class, Crossbow.class)) return Crossbow.class;
		return weaponClass;
	}

	private static boolean isWeaponClass(Class<?> weaponClass, Class<?>... family) {
		if (weaponClass == null) return false;
		for (Class<?> member : family) {
			if (member.isAssignableFrom(weaponClass)) return true;
		}
		return false;
	}

	public boolean hasTrait(WeaponTrait trait, Char owner) {
		if (trait == null) return false;
		switch (trait) {
			case DAGGER:
			case ONE_SWORD_BLADE:
			case FLAIL:
				return hasTrait(getClass(), trait);
			case BLOCKING:
				return defenseFactor(owner) > 0;
			default:
				return false;
		}
	}

	public static boolean hasTrait(Class<?> weaponClass, WeaponTrait trait) {
		switch (trait) {
			case DAGGER:
				return isWeaponClass(weaponClass,
						Dagger.class, Dirk.class, AssassinsBlade.class, RitualDagger.class);
			case ONE_SWORD_BLADE:
				return isWeaponClass(weaponClass, Katana.class, Wakizashi.class);
			case FLAIL:
				return isWeaponClass(weaponClass, Flail.class);
			default:
				return false;
		}
	}

	public static boolean hasTrait(KindOfWeapon weapon, WeaponTrait trait, Char owner) {
		return weapon instanceof MeleeWeapon && ((MeleeWeapon) weapon).hasTrait(trait, owner);
	}

	protected void beforeAbilityUsed(Hero hero, Char target){
		hero.belongings.abilityWeapon = this;
		Charger charger = Buff.affect(hero, Charger.class);
		float chargeUse = abilityChargeUse(hero, target);
		int missingCharges = MonkEnergy.missingWeaponCharges(
				charger.charges, charger.partialCharge, chargeUse);

		SkilledParry.trigger(hero, this);
		int yinYangPoints = hero.pointsInTalent(Talent.YIN_YANG_BALANCE);
		MonkEnergy energy = hero.buff(MonkEnergy.class);
		boolean useYinYang = missingCharges > 0
				&& yinYangPoints > 0
				&& energy != null
				&& MonkEnergy.canCoverWeaponChargeShortage(
						energy.energy, missingCharges, yinYangPoints);
		if (useYinYang) {
			int wholeChargeUse = Math.max(0, (int)Math.ceil(chargeUse));
			charger.spendWholeCharges(wholeChargeUse - missingCharges);
			energy.spendForYinYang(missingCharges, yinYangPoints);
		} else {
			charger.spendCharge(chargeUse);
		}

		if (canUseWeaponAbilityAction(hero)
				&& hero.hasTalent(Talent.AGGRESSIVE_BARRIER)
				&& (hero.HP / (float)hero.HT) <= 0.5f){
			int shieldAmt = 1 + 2*hero.pointsInTalent(Talent.AGGRESSIVE_BARRIER);
			Buff.affect(hero, Barrier.class).setShield(shieldAmt);
			hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(shieldAmt), FloatingText.SHIELDING);
		}

		updateQuickslot();
	}

	protected void afterAbilityUsed( Hero hero ){
		hero.belongings.abilityWeapon = null;
		if (hero.sprite != null && hero.sprite.visible) {
			hero.sprite.showStatus(CharSprite.NEUTRAL, abilityName());
		}
		if (hero.hasTalent(Talent.PRECISE_ASSAULT)){
			Buff.prolong(hero, Talent.PreciseAssaultTracker.class, hero.cooldown()+4f);
		}
		if (hero.hasTalent(Talent.VARIED_CHARGE)){
			Talent.VariedChargeTracker tracker = hero.buff(Talent.VariedChargeTracker.class);
			Class<?> abilityType = abilityType();
			if (tracker == null || tracker.weapon == null
					|| !SkilledParryCooldown.isDifferentAbility(tracker.weapon, abilityType)){
				Buff.affect(hero, Talent.VariedChargeTracker.class).weapon = abilityType;
			} else {
				tracker.detach();
				Charger charger = Buff.affect(hero, Charger.class);
				charger.gainCharge(hero.pointsInTalent(Talent.VARIED_CHARGE) / 6f);
				ScrollOfRecharging.charge(hero);
			}
		}
		if (hero.hasTalent(Talent.COMBINED_LETHALITY)) {
			Talent.CombinedLethalityAbilityTracker tracker = hero.buff(Talent.CombinedLethalityAbilityTracker.class);
			if (tracker == null || tracker.weapon == this || tracker.weapon == null){
				Buff.affect(hero, Talent.CombinedLethalityAbilityTracker.class, hero.cooldown()).weapon = this;
			} else {
				//we triggered the talent, so remove the tracker
				tracker.detach();
			}
		}
		if (hero.hasTalent(Talent.COMBINED_ENERGY)){
			Talent.CombinedEnergyAbilityTracker tracker = hero.buff(Talent.CombinedEnergyAbilityTracker.class);
			if (tracker == null || !tracker.monkAbilused){
				Buff.prolong(hero, Talent.CombinedEnergyAbilityTracker.class, 5f).wepAbilUsed = true;
			} else {
				tracker.wepAbilUsed = true;
				Buff.affect(hero, MonkEnergy.class).processCombinedEnergy(tracker);
			}
		}
		if (hero.buff(Talent.CounterAbilityTacker.class) != null){
			Charger charger = Buff.affect(hero, Charger.class);
			charger.gainCharge(hero.pointsInTalent(Talent.COUNTER_ABILITY)*0.375f);
			hero.buff(Talent.CounterAbilityTacker.class).detach();
		}
	}

	protected String abilityName() {
		return Messages.titleCase(Messages.get(this, "ability_name"));
	}

	public static void onAbilityKill( Hero hero, Char killed ){
		if (killed.alignment == Char.Alignment.ENEMY && hero.hasTalent(Talent.LETHAL_HASTE)){
			//effectively 3/5 turns of greater haste
			Buff.affect(hero, GreaterHaste.class).set(2 + 2*hero.pointsInTalent(Talent.LETHAL_HASTE));
		}
	}

	protected int baseChargeUse(Hero hero, Char target){
		return 1; //abilities use 1 charge by default
	}

	public final float abilityChargeUse(Hero hero, Char target){
		return baseChargeUse(hero, target);
	}

	protected static boolean canPayAbilityCost(Hero hero, Charger charger, float chargeUse) {
		int missingCharges = MonkEnergy.missingWeaponCharges(
				charger.charges, charger.partialCharge, chargeUse);
		if (missingCharges == 0) return true;

		int points = hero.pointsInTalent(Talent.YIN_YANG_BALANCE);
		MonkEnergy energy = hero.buff(MonkEnergy.class);
		return points > 0
				&& energy != null
				&& MonkEnergy.canCoverWeaponChargeShortage(energy.energy, missingCharges, points);
	}

	public int tier;

	@Override
	public int min(int lvl) {
		return  tier +  //base
				lvl;    //level scaling
	}

	@Override
	public int max(int lvl) {
		return  5*(tier+1) +    //base
				lvl*(tier+1);   //level scaling
	}

	public int STRReq(int lvl){
		int req = STRReq(tier, lvl);
		if (masteryPotionBonus){
			req -= 2;
		}
		return req;
	}

	private static boolean evaluatingTwinUpgrades = false;
	@Override
	public int buffedLvlFor(Item recipient) {
		if (hasNativeExecutionContext()) return super.buffedLvlFor(recipient);
		if (isCrystalEffectExhausted(hero)) return 0;
		int ownLevel = super.buffedLvlFor(recipient);
		if (!evaluatingTwinUpgrades && hero != null && isEquipped(hero) && hero.hasTalent(Talent.TWIN_UPGRADES)){
			KindOfWeapon other = null;
			if (hero.belongings.weapon() != this) other = hero.belongings.weapon();
			if (hero.belongings.secondWep() != this) other = hero.belongings.secondWep();

			if (other instanceof MeleeWeapon) {
				evaluatingTwinUpgrades = true;
				int otherLevel;
				try {
					otherLevel = TowerEquipmentRules.readLinkedLevel(this, other);
				} finally {
					evaluatingTwinUpgrades = false;
				}

				//weaker weapon needs to be 2/1/0 tiers lower, based on talent level
				if ((tier + (3 - hero.pointsInTalent(Talent.TWIN_UPGRADES))) <= ((MeleeWeapon) other).tier
						&& otherLevel > ownLevel) {
					return effectiveWeaponLevel(otherLevel);
				}

			}
		}
		return effectiveWeaponLevel(ownLevel);
	}

	@Override
	public int damageRoll(Char owner) {
		int damage = baseDamageRoll(owner);

		if (owner instanceof Hero) {
			damage += excessStrengthDamage((Hero) owner);
		}
		return damage;
	}

	/** Also used by talent-specific damage rolls that replace the ordinary base roll. */
	public int excessStrengthDamage(Hero owner) {
		int extraStrength = owner.STR() - STRReq();
		return extraStrength > 0 ? Hero.heroDamageIntRange(0, extraStrength) : 0;
	}

	/**
	 * Rolls the weapon's ordinary damage, excluding the standard excess-strength bonus.
	 * Subclasses with a non-standard excess-strength rule can use this as their base roll.
	 */
	protected int baseDamageRoll(Char owner) {
		return augment.damageFactor(super.damageRoll(owner));
	}

	protected String excessStrengthInfo(int excessStrength) {
		return Messages.get(Weapon.class, "excess_str", excessStrength);
	}
	
	@Override
	public String info() {

		String info = super.info();

		if (levelKnown) {
			info += "\n\n" + Messages.get(MeleeWeapon.class, "stats_known", tier, augment.damageFactor(min()), augment.damageFactor(max()), STRReq());
			if (hero != null) {
				if (STRReq() > hero.STR()) {
					info += " " + Messages.get(Weapon.class, "too_heavy");
				} else if (hero.STR() > STRReq()) {
					info += " " + excessStrengthInfo(hero.STR() - STRReq());
				}
			}
		} else {
			info += "\n\n" + Messages.get(MeleeWeapon.class, "stats_unknown", tier, min(0), max(0), STRReq(0));
			if (hero != null && STRReq(0) > hero.STR()) {
				info += " " + Messages.get(MeleeWeapon.class, "probably_too_heavy");
			}
		}

		info += RingOfForce.weaponBonusInfo(this);
		String statsInfo = statsInfo();
		if (!statsInfo.equals("")) info += "\n\n" + statsInfo;

		switch (augment) {
			case SPEED:
				info += " " + Messages.get(Weapon.class, "faster");
				break;
			case DAMAGE:
				info += " " + Messages.get(Weapon.class, "stronger");
				break;
			case MAGIC:
				info += " " + Messages.get(Weapon.class, "magical", weaponTier());
				break;
			case NONE:
		}

		if (isEquipped(Dungeon.hero) && !hasCurseEnchant() && Dungeon.hero.buff(HolyWeapon.HolyWepBuff.class) != null
				&& (Dungeon.hero.subClass != HeroSubClass.PALADIN || enchantment == null)){
			info += "\n\n" + Messages.capitalize(Messages.get(Weapon.class, "enchanted", Messages.get(HolyWeapon.class, "ench_name", Messages.get(Enchantment.class, "enchant"))));
			info += " " + Messages.get(HolyWeapon.class, "ench_desc");
		} else if (enchantment != null && (cursedKnown || !enchantment.curse())){
			info += "\n\n" + Messages.capitalize(Messages.get(Weapon.class, "enchanted", enchantment.name()));
			if (enchantHardened) info += " " + Messages.get(Weapon.class, "enchant_hardened");
			info += " " + enchantment.desc(this);
		} else if (enchantHardened){
			info += "\n\n" + Messages.get(Weapon.class, "hardened_no_enchant");
		}
		/*

		if (enchantment != null && (cursedKnown || !enchantment.curse())){
			info += "\n\n" + Messages.capitalize(Messages.get(Weapon.class, "enchanted", enchantment.name()));
			if (enchantHardened) info += " " + Messages.get(Weapon.class, "enchant_hardened");
			info += " " + enchantment.desc(this);
		} else if (enchantHardened){
			info += "\n\n" + Messages.get(Weapon.class, "hardened_no_enchant");
		}

		 */

		if (cursed && isEquipped( hero )) {
			info += "\n\n" + Messages.get(Weapon.class, "cursed_worn");
		} else if (cursedKnown && cursed) {
			info += "\n\n" + Messages.get(Weapon.class, "cursed");
		} else if (!isIdentified() && cursedKnown){
			if (enchantment != null && enchantment.curse()) {
				info += "\n\n" + Messages.get(Weapon.class, "weak_cursed");
			} else {
				info += "\n\n" + Messages.get(Weapon.class, "not_cursed");
			}
		}

		//the mage's staff has no ability as it can only be gained by the mage, except for champion weapon abilities
        if(canUseWeaponAbility(hero) && !(this instanceof RitualDagger) && !(this instanceof MagesStaff)){
            info += "\n\n" + abilityInfo();
        }
		
		return info;
	}

	public static boolean canUseWeaponAbility(Hero hero) {
		return hero != null
				&& (hero.heroClass == HeroClass.DUELIST
				|| (hero.subClass != null && hero.subClass.is(HeroSubClass.CHAMPION))
				|| hero.hasMartialMastery()
				|| hero.hasTalent(Talent.MARTIAL_TRAIN));
	}

	public boolean canUseWeaponAbilityAction(Hero hero) {
		return canUseWeaponAbility(hero);
	}

	public static void syncCharger(Hero hero) {
		if (hero == null) return;
		if (canUseWeaponAbility(hero)) {
			Charger charger = Buff.affect(hero, Charger.class);
			if (charger.charges > charger.chargeCap()) charger.charges = charger.chargeCap();
		} else if (hero.buff(Charger.class) != null) {
			hero.buff(Charger.class).detach();
		}
	}

	/** Permanent marker granted by the gentleman's briefcase. */
	public static class MartialMastery extends Buff {
		{
			revivePersists = true;
		}
	}
	
	public String statsInfo(){
		return Messages.get(this, "stats_desc");
	}

	public String abilityInfo() {
		return Messages.get(this, "ability_desc");
	}

	public enum UpgradeAbilityStatType {
		LEGACY(null),
		DAMAGE("ability_damage"),
		ATTACK_COUNT("ability_attack_count"),
		AMBUSH_DAMAGE("ability_ambush_damage"),
		ATTACK_RANGE("feature_attack_range"),
		DURATION("ability_duration"),
		MIRROR_HEALTH("ability_mirror_health"),
		KNOCKBACK_DISTANCE("ability_knockback_distance"),
		EFFECT_RANGE("ability_effect_range"),
		BONUS_MAGIC_DAMAGE("ability_bonus_magic_damage"),
		EXTRA_ATTACK_RANGE("ability_extra_range"),
		COUNTER_DAMAGE("ability_counter_damage"),
		THROW_DAMAGE("feature_throw_damage"),
		BLADE_SHADOW_DAMAGE("feature_blade_shadow_damage"),
		PROC_CHANCE("feature_proc_chance"),
		DRAW_DAMAGE("feature_draw_damage"),
		DRAW_RANGE("feature_draw_range"),
		SOUL_TEAR_CHANCE("feature_soul_tear_chance"),
		RELEASE_DURATION("feature_release_duration"),
		DART_DAMAGE("feature_dart_damage"),
		BULLET_DAMAGE("feature_bullet_damage"),
		MAGAZINE_CAPACITY("feature_magazine_capacity"),
		ABILITY_AMMO_CAPACITY("ability_magazine_capacity");

		private final String messageKey;

		UpgradeAbilityStatType(String messageKey) {
			this.messageKey = messageKey;
		}

		public String messageKey() {
			return messageKey;
		}
	}

	public static class UpgradeAbilityStat {
		public final UpgradeAbilityStatType type;
		public final String value;

		public UpgradeAbilityStat(UpgradeAbilityStatType type, String value) {
			this.type = type;
			this.value = value;
		}
	}

	protected UpgradeAbilityStat abilityStat(UpgradeAbilityStatType type, String value) {
		return new UpgradeAbilityStat(type, value);
	}

	public String upgradeAbilityStat(int level){
		return null;
	}

	public ArrayList<UpgradeAbilityStat> upgradeAbilityStats(int level) {
		ArrayList<UpgradeAbilityStat> result = new ArrayList<>();
		String value = upgradeAbilityStat(level);
		if (value != null) {
			result.add(new UpgradeAbilityStat(UpgradeAbilityStatType.LEGACY, value));
		}
		return result;
	}

	public ArrayList<UpgradeAbilityStat> upgradeFeatureStats(int level) {
		return new ArrayList<>();
	}

	public Integer upgradeBlockingStat(int level) {
		return null;
	}

	@Override
	public String status() {
		if (isEquipped(hero)
				&& hero.buff(Charger.class) != null) {
			Charger buff = hero.buff(Charger.class);
			return buff.charges + "/" + buff.chargeCap();
		} else {
			return super.status();
		}
	}

	@Override
    public int value() {
        return value(tier, level(), levelKnown, cursed, cursedKnown, hasCurseEnchant(), hasCrystalEnchantment() ? 9 : hasGoodEnchant() ? 3 : 2);
    }

    public static int value(int tier, int level, boolean levelKnown, boolean cursed, boolean cursedKnown, boolean curseEnchant, int bonusNumerator) {
		long price = 20L * tier;
		if (cursedKnown && (cursed || curseEnchant)) {
			price /= 2;
		}
		if (levelKnown && level > 0) {
			long multiplier = level + 1L;
			price = price > Long.MAX_VALUE / multiplier ? Long.MAX_VALUE : price * multiplier;
		}
		if (price < 1) {
			price = 1;
		}
		return com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon.enchantmentValueBonus(price, bonusNumerator);
	}

	public static class Charger extends Buff implements ActionIndicator.Action {
		{
			//so that duelist keeps weapon charge on ankh revive
			revivePersists = true;
		}

		public int charges = 2;
		public float partialCharge;


		@Override
		public boolean act() {
			if (charges < chargeCap()){
				int cnt=((Hero)target).pointsInTalent(Talent.ENERGY_CONVERSION);
				float speed=hero.speed();
				if (Regeneration.regenOn()){
					//60 to 45 turns per charge
					float chargeToGain = hasBaseMastery(hero)
							? masteryRechargeRate(chargeCap(), charges)
							: 1/90f;

					//40 to 30 turns per charge for champion
					if (hero.subClass .is(HeroSubClass.CHAMPION)){
						chargeToGain *= championRechargeMultiplier(
								hero.pointsInTalent(Talent.WEAPON_ABILITY_MASTER));
					}

					//50% slower charge gain with brawler's stance enabled, even if buff is inactive
					if (hero.buff(RingOfForce.BrawlersStance.class) != null){
						chargeToGain *= 0.50f;
					}

					chargeToGain *= Math.max(1,speed*0.5*cnt);

					partialCharge += chargeToGain;
				}

				int points = ((Hero)target).pointsInTalent(Talent.WEAPON_RECHARGING);


				if (points > 0 && (target.hasBuffOfType(Recharging.class) || target.hasBuffOfType(ArtifactRecharge.class))){
					//1 every 15 turns at +1, 10 turns at +2
					partialCharge += 1/(20f - 5f*points)*Math.max(1,speed*0.5*cnt);
				}

				if (partialCharge >= 1){
					charges++;
					partialCharge--;
					updateQuickslot();
				}
			} else {
				partialCharge = 0;
			}

			if (ActionIndicator.action != this && hero.subClass .is(HeroSubClass.CHAMPION)) {
				ActionIndicator.setAction(this);
			}

			spend(TICK);
			return true;
		}

		@Override
		public void fx(boolean on) {
			if (on && hero.subClass .is(HeroSubClass.CHAMPION)) {
				ActionIndicator.setAction(this);
			}
		}

		@Override
		public void detach() {
			super.detach();
			ActionIndicator.clearAction(this);
		}

		public int chargeCap(){
			Hero owner = target instanceof Hero ? (Hero) target : hero;
			if (owner == null) return 0;
			int training = owner.pointsInTalent(Talent.MARTIAL_TRAIN);
			boolean champion = owner.subClass != null && owner.subClass.is(HeroSubClass.CHAMPION);
			if (hasBaseMastery(owner)) {
				return combinedCap(owner.lvl, training, champion,
						owner.pointsInTalent(Talent.WEAPON_ABILITY_MASTER));
			}
			return trainingOnlyCap(training);

		}

		private static boolean hasBaseMastery(Hero hero) {
			return hero.heroClass == HeroClass.DUELIST
					|| (hero.subClass != null && hero.subClass.is(HeroSubClass.CHAMPION))
					|| hero.hasMartialMastery();
		}

		public static int masteryBaseCap(int heroLevel) {
			return Math.min(8, 2 + (Math.max(1, heroLevel) - 1) / 3);
		}

		public static int combinedCap(int heroLevel, int trainingPoints, boolean champion) {
			return combinedCap(heroLevel, trainingPoints, champion, 0);
		}

		public static int combinedCap(int heroLevel, int trainingPoints, boolean champion,
				int weaponAbilityMasterPoints) {
			return masteryBaseCap(heroLevel) + Math.max(0, trainingPoints)
					+ (champion ? championExtraCap(weaponAbilityMasterPoints) : 0);
		}

		public static int championExtraCap(int points) {
			return 2 + Math.max(0, Math.min(3, points));
		}

		public static float championRechargeMultiplier(int points) {
			return 1.5f + Math.max(0, Math.min(3, points)) / 6f;
		}

		public static int trainingOnlyCap(int trainingPoints) {
			return trainingPoints > 0 ? trainingPoints + 1 : 0;
		}

		public static float masteryRechargeRate(int cap, int currentCharges) {
			return 1f / (60f - 1.5f * Math.max(0, cap - currentCharges));
		}

		public void gainCharge( float charge ){
			if (charges < chargeCap()) {
				partialCharge += charge;
				while (partialCharge >= 1f) {
					charges++;
					partialCharge--;
				}
				if (charges >= chargeCap()){
					partialCharge = 0;
					charges = chargeCap();
				}
				updateQuickslot();
			}
		}

		public void spendCharge(float charge) {
			partialCharge -= charge;
			while (partialCharge < 0 && charges > 0) {
				charges--;
				partialCharge++;
			}
			updateQuickslot();
		}

		public void spendWholeCharges(int amount) {
			charges = Math.max(0, charges - Math.max(0, amount));
			updateQuickslot();
		}

		public static final String CHARGES          = "charges";
		private static final String PARTIALCHARGE   = "partialCharge";

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(CHARGES, charges);
			bundle.put(PARTIALCHARGE, partialCharge);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			charges = bundle.getInt(CHARGES);
			partialCharge = bundle.getFloat(PARTIALCHARGE);
		}

		@Override
		public String actionName() {
			return Messages.get(MeleeWeapon.class, "swap");
		}

		@Override
		public int actionIcon() {
			return HeroIcon.WEAPON_SWAP;
		}

		@Override
		public Visual primaryVisual() {
			Image ico;
			if (hero.belongings.weapon == null){
				ico = new HeroIcon(this);
 			} else {
				ico = new ItemSprite(hero.belongings.weapon);
			}
			ico.width += 4; //shift slightly to the left to separate from smaller icon
			return ico;
		}

		@Override
		public Visual secondaryVisual() {
			Image ico;
			if (hero.belongings.secondWep == null){
				ico = new HeroIcon(this);
			} else {
				ico = new ItemSprite(hero.belongings.secondWep);
			}
			ico.scale.set(PixelScene.align(0.51f));
			ico.brightness(0.6f);
			return ico;
		}

		@Override
		public int indicatorColor() {
			return 0x5500BB;
		}

		@Override
		public void doAction() {
			if (!hero.subClass.is(HeroSubClass.CHAMPION)){
				return;
			}

			if (hero.belongings.secondWep == null
					&& !hero.belongings.backpack.canReserveSecondaryWeaponSlot(hero.belongings.weapon)){
				GLog.w(Messages.get(MeleeWeapon.class, "swap_full"));
				return;
			}

			boolean alternating = hero.belongings.weapon != null
					&& hero.belongings.secondWep != null
					&& AlternatingWeapons.consumePrimaryAttack(hero);

			KindOfWeapon temp = hero.belongings.weapon;
			hero.belongings.weapon = hero.belongings.secondWep;
			hero.belongings.secondWep = temp;
			hero.belongings.onSecondaryWeaponChanged();
			if (alternating) AlternatingWeapons.trigger(hero);

			hero.sprite.operate(hero.pos);
			Sample.INSTANCE.play(Assets.Sounds.UNLOCK);

			ActionIndicator.setAction(this);
			Item.updateQuickslot();
			AttackIndicator.updateState();
		}
	}

}
