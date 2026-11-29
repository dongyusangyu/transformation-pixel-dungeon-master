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

package com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.cleric.AscendedForm;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.cleric.PowerOfMany;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HolyTome;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;

import java.util.ArrayList;

public abstract class ClericSpell {

	public abstract void onCast(HolyTome tome, Hero hero);


	public float chargeUse( Hero hero ){
		return 1;
	}

	public boolean canCast( Hero hero ){
		return true;
	}

	public boolean highlightFreeCast(Hero hero) {
		return false;
	}

	public String name(){
		return Messages.get(this, "name");
	}

	public String shortDesc(){
		return Messages.get(this, "short_desc") + " " + Messages.get(this, "charge_cost", (int)chargeUse(Dungeon.hero));
	}

	public String desc(){
		return Messages.get(this, "desc") + "\n\n" + Messages.get(this, "charge_cost", (int)chargeUse(Dungeon.hero));
	}

	public boolean usesTargeting(){
		return false;
	}

	/**
	 * Returns whether this spell currently owns an active target selection.
	 * Targeted spells override this so repeated action-button input can be ignored
	 * until the existing selection is resolved or cancelled.
	 */
	public boolean isTargeting(){
		return false;
	}

	public int targetingFlags(){
		return -1; //-1 for no targeting
	}

	public int icon(){
		return HeroIcon.NONE;
	}

	protected boolean isAttackSpell() {
		return false;
	}

	protected boolean breaksInvisibility() {
		return true;
	}

	public void onSpellCast(HolyTome tome, Hero hero){
		onSpellCast(tome, hero, chargeUse(hero));
	}

	protected void onSpellCast(HolyTome tome, Hero hero, float chargesSpent){
		if (isAttackSpell()) com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChaosMagicFury.onCompletedCast(
				hero, this instanceof TargetedClericSpell
						? ((TargetedClericSpell) this).chaosTargetCell : hero.pos);
		if (breaksInvisibility()) Invisibility.dispel();
		if (hero.hasTalent(Talent.SATIATED_SPELLS) && hero.buff(Talent.SatiatedSpellsTracker.class) != null){
			int amount = 1 + 2*hero.pointsInTalent(Talent.SATIATED_SPELLS);
			Buff.affect(hero, Barrier.class).setShield(amount);
			Char ally = PowerOfMany.getPoweredAlly();
			if (ally != null && ally.buff(LifeLinkSpell.LifeLinkSpellBuff.class) != null){
				Buff.affect(ally, Barrier.class).setShield(amount);
			}
			hero.buff(Talent.SatiatedSpellsTracker.class).detach();
		}
		tome.spendCharge(chargesSpent);
		if (tome.triggersArtifactTalents()){
			Talent.onArtifactUsed(hero);
		}
		if (hero.subClass.is(HeroSubClass.PALADIN)){
			if (this != HolyWeapon.INSTANCE && hero.buff(HolyWeapon.HolyWepBuff.class) != null){
				Buff.affect(hero, HolyWeapon.HolyWepBuff.class, 10*chargesSpent);
			}
			if (this != HolyWard.INSTANCE && hero.buff(HolyWard.HolyArmBuff.class) != null){
				Buff.affect(hero, HolyWard.HolyArmBuff.class, 10*chargesSpent);
			}
		}

		if (hero.buff(AscendedForm.AscendBuff.class) != null){
			hero.buff(AscendedForm.AscendBuff.class).spellCasts++;
			hero.buff(AscendedForm.AscendBuff.class).incShield((int)(10*chargesSpent));
		}
	}

	public static ArrayList<ClericSpell> getSpellList(Hero cleric, int tier){
		ArrayList<ClericSpell> spells = new ArrayList<>();

		if (tier == 1) {

			spells.add(GuidingLight.INSTANCE);
			spells.add(HolyWeapon.INSTANCE);
			spells.add(HolyWard.INSTANCE);

			if (cleric.hasTalent(Talent.HOLY_INTUITION)) {
				spells.add(HolyIntuition.INSTANCE);
			}

			if (cleric.hasTalent(Talent.SHIELD_OF_LIGHT)) {
				spells.add(ShieldOfLight.INSTANCE);
			}
			if (cleric.hasTalent(Talent.ASCENSION_CURSE)) {
				spells.add(Ascension_Curse.INSTANCE);
			}
			if (cleric.hasTalent(Talent.SHEPHERD_INTENTION)) {
				spells.add(Shepherd_Intention.INSTANCE);
			}

			if (cleric.hasTalent(Talent.SILVER_LANGUAGE)) {
				spells.add(Silver_Language.INSTANCE);
			}
			if(cleric.hasTalent(Talent.TRAITOROUS_SPELL)) {
				spells.add(Traitorous_Spell.INSTANCE);
			}
			if(cleric.hasTalent(Talent.FOCUS_LIGHT)) {
				spells.add(Focus_Light.INSTANCE);
			}
			if (cleric.hasTalent(Talent.CREDULOUS)) {
				spells.add(Credulous.INSTANCE);
			}

		} else if (tier == 2) {

			if (cleric.hasTalent(Talent.RECALL_INSCRIPTION)){
				spells.add(RecallInscription.INSTANCE);
			}

			if (cleric.hasTalent(Talent.SUNRAY)){
				spells.add(Sunray.INSTANCE);
			}

			if (cleric.hasTalent(Talent.DIVINE_SENSE)) {
				spells.add(DivineSense.INSTANCE);
			}

			if (cleric.hasTalent(Talent.BLESS)){
				spells.add(BlessSpell.INSTANCE);
			}
			if(cleric.hasTalent(Talent.DIVINE_PROTECTION)){
				spells.add(Divine_Protection.INSTANCE);
			}
			if(cleric.hasTalent(Talent.CONVERSION_HOLY)){
				spells.add(Conversion_Holy.INSTANCE);
			}
			if(cleric.hasTalent(Talent.GENESIS)){
				spells.add(Genesis.INSTANCE);
			}
			if (cleric.hasTalent(Talent.INDULGENCE)) {
				spells.add(Indulgence.INSTANCE);
			}
			if (cleric.hasTalent(Talent.SPRINT_SPELL)){
				spells.add(Sprint_Spell.INSTANCE);
			}
			if (cleric.hasTalent(Talent.THORN_WHIP)){
				spells.add(Thorn_Whip.INSTANCE);
			}
			if (cleric.hasTalent(Talent.REVELATION)){
				spells.add(Revelation.INSTANCE);
			}
			if(cleric.hasTalent(Talent.EQUIPMENT_BLESS)){
				spells.add(Equipment_Bless.INSTANCE);
			}
			if(cleric.hasTalent(Talent.HOTLIGHT)){
				spells.add(HotLight.INSTANCE);
			}

		} else if (tier == 3){

			if (cleric.subClass.is(HeroSubClass.PRIEST)) {
				spells.add(Radiance.INSTANCE);

			} else if (cleric.subClass.is(HeroSubClass.PALADIN)){
				spells.add(Smite.INSTANCE);
			}

			if (cleric.hasTalent(Talent.CLEANSE)){
				spells.add(Cleanse.INSTANCE);
			}

			if (cleric.hasTalent(Talent.HOLY_LANCE)){
				spells.add(HolyLance.INSTANCE);
			}
			if (cleric.hasTalent(Talent.HALLOWED_GROUND)){
				spells.add(HallowedGround.INSTANCE);
			}
			if (cleric.hasTalent(Talent.MNEMONIC_PRAYER)){
				spells.add(MnemonicPrayer.INSTANCE);
			}

			if (cleric.hasTalent(Talent.LAY_ON_HANDS)){
				spells.add(LayOnHands.INSTANCE);
			}
			if (cleric.hasTalent(Talent.AURA_OF_PROTECTION)){
				spells.add(AuraOfProtection.INSTANCE);
			}
			if (cleric.hasTalent(Talent.WALL_OF_LIGHT)){
				spells.add(WallOfLight.INSTANCE);
			}
			if (cleric.subClass.is(HeroSubClass.PRIEST)){
				if (cleric.hasTalent(Talent.DIVINE_BODY)) spells.add(DivineBody.INSTANCE);
				if (cleric.hasTalent(Talent.MADE_IN_HEAVEN)) spells.add(MadeInHeaven.INSTANCE);
				if (cleric.hasTalent(Talent.EVERLASTING_RADIANCE)) spells.add(HolyCharge.EverlastingRadiance.INSTANCE);
			}
			if (cleric.subClass.is(HeroSubClass.PALADIN)){
				if (cleric.hasTalent(Talent.KNIGHTS_LANCE)) spells.add(KnightsLance.INSTANCE);
				if (cleric.hasTalent(Talent.SACRED_RUNES)) spells.add(SacredRunes.INSTANCE);
				if (cleric.hasTalent(Talent.PURGE_EVIL)) spells.add(HolyCharge.PurgeEvil.INSTANCE);
			}
			if (cleric.hasTalent(Talent.PURIFYING_EVIL)){
				spells.add(Purifying_Evil.INSTANCE);
			}
			if (cleric.hasTalent(Talent.DIVINE_STORM)){
				spells.add(Divine_Storm.INSTANCE);
			}
			if (cleric.hasTalent(Talent.RESURRECTION)){
				spells.add(Resurrection.INSTANCE);
			}
			if (cleric.hasTalent(Talent.ZHUANYU_SPELL)){
				spells.add(Zhuanyu_Spell.INSTANCE);
			}
			if(cleric.hasTalent(Talent.HOLY_GRENADE)){
				spells.add(Holy_Grenade.INSTANCE);
			}
			if(cleric.hasTalent(Talent.BLADE_STAR)){
				spells.add(Blade_Star.INSTANCE);
			}
			if(cleric.hasTalent(Talent.SACRED_BLADE)){
				spells.add(Sacred_Blade.INSTANCE);
			}


		} else if (tier == 4){

			if (cleric.hasTalent(Talent.DIVINE_INTERVENTION)){
				spells.add(DivineIntervention.INSTANCE);
			}
			if (cleric.hasTalent(Talent.JUDGEMENT)){
				spells.add(Judgement.INSTANCE);
			}
			if (cleric.hasTalent(Talent.FLASH)){
				spells.add(Flash.INSTANCE);
			}

			if (cleric.hasTalent(Talent.BODY_FORM)){
				spells.add(BodyForm.INSTANCE);
			}
			if (cleric.hasTalent(Talent.MIND_FORM)){
				spells.add(MindForm.INSTANCE);
			}
			if (cleric.hasTalent(Talent.SPIRIT_FORM)){
				spells.add(SpiritForm.INSTANCE);
			}

			if (cleric.hasTalent(Talent.BEAMING_RAY)){
				spells.add(BeamingRay.INSTANCE);
			}
			if (cleric.hasTalent(Talent.LIFE_LINK)){
				spells.add(LifeLinkSpell.INSTANCE);
			}
			if (cleric.hasTalent(Talent.STASIS)){
				spells.add(Stasis.INSTANCE);
			}


		}

		return spells;
	}

	public static ArrayList<ClericSpell> getAllSpells() {
		ArrayList<ClericSpell> spells = new ArrayList<>();
		spells.add(GuidingLight.INSTANCE);
		spells.add(HolyWeapon.INSTANCE);
		spells.add(HolyWard.INSTANCE);
		spells.add(HolyIntuition.INSTANCE);
		spells.add(ShieldOfLight.INSTANCE);
		spells.add(RecallInscription.INSTANCE);
		spells.add(Sunray.INSTANCE);
		spells.add(DivineSense.INSTANCE);
		spells.add(BlessSpell.INSTANCE);
		spells.add(Cleanse.INSTANCE);
		spells.add(Radiance.INSTANCE);
		spells.add(Smite.INSTANCE);
		spells.add(LayOnHands.INSTANCE);
		spells.add(AuraOfProtection.INSTANCE);
		spells.add(WallOfLight.INSTANCE);
		spells.add(HolyLance.INSTANCE);
		spells.add(HallowedGround.INSTANCE);
		spells.add(MnemonicPrayer.INSTANCE);
		spells.add(DivineBody.INSTANCE);
		spells.add(MadeInHeaven.INSTANCE);
		spells.add(HolyCharge.EverlastingRadiance.INSTANCE);
		spells.add(KnightsLance.INSTANCE);
		spells.add(SacredRunes.INSTANCE);
		spells.add(HolyCharge.PurgeEvil.INSTANCE);
		spells.add(DivineIntervention.INSTANCE);
		spells.add(Judgement.INSTANCE);
		spells.add(Flash.INSTANCE);
		spells.add(BodyForm.INSTANCE);
		spells.add(MindForm.INSTANCE);
		spells.add(SpiritForm.INSTANCE);
		spells.add(BeamingRay.INSTANCE);
		spells.add(LifeLinkSpell.INSTANCE);
		spells.add(Stasis.INSTANCE);
		spells.add(Ascension_Curse.INSTANCE);
		spells.add(Divine_Protection.INSTANCE);
		spells.add(Shepherd_Intention.INSTANCE);
		spells.add(Conversion_Holy.INSTANCE);
		spells.add(Purifying_Evil.INSTANCE);
		spells.add(Divine_Storm.INSTANCE);
		spells.add(Genesis.INSTANCE);
		spells.add(Indulgence.INSTANCE);
		spells.add(Silver_Language.INSTANCE);
		spells.add(Resurrection.INSTANCE);
		spells.add(Traitorous_Spell.INSTANCE);
		spells.add(Sprint_Spell.INSTANCE);
		spells.add(Focus_Light.INSTANCE);
		spells.add(Zhuanyu_Spell.INSTANCE);
		spells.add(Thorn_Whip.INSTANCE);
		spells.add(Revelation.INSTANCE);
		spells.add(Holy_Grenade.INSTANCE);
		spells.add(Blade_Star.INSTANCE);
		spells.add(Sacred_Blade.INSTANCE);
		spells.add(Equipment_Bless.INSTANCE);
		spells.add(HotLight.INSTANCE);
		spells.add(Credulous.INSTANCE);
		return spells;
	}
}
