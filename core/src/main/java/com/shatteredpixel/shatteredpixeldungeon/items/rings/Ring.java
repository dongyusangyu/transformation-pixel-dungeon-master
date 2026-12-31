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

package com.shatteredpixel.shatteredpixeldungeon.items.rings;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.EnhancedRings;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.SpiritForm;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.GenerationPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.TowerEquipmentRules;
import com.shatteredpixel.shatteredpixeldungeon.items.ItemStatusHandler;
import com.shatteredpixel.shatteredpixeldungeon.items.KindofMisc;
import com.shatteredpixel.shatteredpixeldungeon.items.remains.RoyalJewelry;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ShardOfOblivion;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;

public class Ring extends KindofMisc {

	protected Buff buff;
	protected Class<? extends RingBuff> buffClass;

	private static final LinkedHashMap<String, Integer> gems = new LinkedHashMap<String, Integer>() {
		{
			put("garnet",ItemSpriteSheet.RING_GARNET);
			put("ruby",ItemSpriteSheet.RING_RUBY);
			put("topaz",ItemSpriteSheet.RING_TOPAZ);
			put("emerald",ItemSpriteSheet.RING_EMERALD);
			put("onyx",ItemSpriteSheet.RING_ONYX);
			put("opal",ItemSpriteSheet.RING_OPAL);
			put("tourmaline",ItemSpriteSheet.RING_TOURMALINE);
			put("sapphire",ItemSpriteSheet.RING_SAPPHIRE);
			put("amethyst",ItemSpriteSheet.RING_AMETHYST);
			put("quartz",ItemSpriteSheet.RING_QUARTZ);
			put("agate",ItemSpriteSheet.RING_AGATE);
			put("diamond",ItemSpriteSheet.RING_DIAMOND);
		}
	};

	private static ItemStatusHandler<Ring> handler;

	private String gem;

	//rings cannot be 'used' like other equipment, so they ID purely based on exp
	private float levelsToID = 1;

	public static void initGems() {
		handler = initGems(null);
	}

	@SuppressWarnings("unchecked")
	public static ItemStatusHandler<Ring> initGems(java.util.Random generator) {
		return new ItemStatusHandler<>((Class<? extends Ring>[]) Generator.Category.RING.classes, gems, generator);
	}

	public static void clearGems(){
		handler = null;
	}

	public static void save( Bundle bundle ) {
		if (handler == null) bundle.put("ring_handler_absent", true);
		else {
			bundle.remove("ring_handler_absent");
			handler.save( bundle );
		}
	}

	public static void saveSelectively( Bundle bundle, ArrayList<Item> items ) {
		handler.saveSelectively( bundle, items );
	}

	@SuppressWarnings("unchecked")
	public static void restore( Bundle bundle ) {
		if (bundle.getBoolean("ring_handler_absent")) {
			clearGems();
			return;
		}
		handler = new ItemStatusHandler<>( (Class<? extends Ring>[])Generator.Category.RING.classes, gems, bundle );
	}

	public Ring() {
		super();
		reset();
	}

	//anonymous rings are always IDed, do not affect ID status,
	//and their sprite is replaced by a placeholder if they are not known,
	//useful for items that appear in UIs, or which are only spawned for their effects
	protected boolean anonymous = false;

	@Override
	public boolean canNoteOnGround() {
		return !anonymous;
	}
	public void anonymize(){
		if (!isKnown()) image = ItemSpriteSheet.RING_HOLDER;
		anonymous = true;
	}

	public void reset() {
		super.reset();
		levelsToID = 1;
		if (handler != null && handler.contains(this)){
			image = handler.image(this);
			gem = handler.label(this);
		} else {
			image = ItemSpriteSheet.RING_GARNET;
			gem = "garnet";
		}
	}

	public void activate( Char ch ) {
		if (buff != null){
			buff.detach();
			buff = null;
		}
		buff = buff();
		buff.attachTo( ch );
	}

	@Override
	public void suspendForVault(Hero owner) {
		super.suspendForVault(owner);
		if (buff != null) { buff.detach(); buff = null; }
	}

	@Override
	public boolean doUnequip( Hero hero, boolean collect, boolean single ) {
		if (super.doUnequip( hero, collect, single )) {

			if (buff != null) {
				buff.detach();
				buff = null;
			}

			return true;

		} else {

			return false;

		}
	}

	public boolean isKnown() {
		return anonymous || (handler != null && handler.isKnown( this ));
	}

	public void setKnown() {
		if (!anonymous) {
			if (!isKnown()) {
				handler.know(this);
			}

			if (hero != null && hero.isAlive()) {
				Catalog.setSeen(getClass());
				Statistics.itemTypesDiscovered.add(getClass());
			}
		}
	}

	@Override
	public String name() {
		return isKnown() ? super.name() : Messages.get(Ring.class, gem);
	}

	@Override
	public String desc() {
		return isKnown() ? super.desc() : Messages.get(this, "unknown_desc");
	}

	@Override
	public String info(){

		//skip custom notes if anonymized and un-Ided
		String desc;
		if (anonymous && (handler == null || !handler.isKnown( this ))){
			desc = desc();

		} else {
			desc = super.info();
		}

		if (cursed && isEquipped( hero )) {
			desc += "\n\n" + Messages.get(Ring.class, "cursed_worn");

		} else if (cursed && cursedKnown) {
			desc += "\n\n" + Messages.get(Ring.class, "curse_known");

		} else if (!isIdentified() && cursedKnown){
			desc += "\n\n" + Messages.get(Ring.class, "not_cursed");

		}

		if (isKnown()) {
			desc += "\n\n" + statsInfo();
		}

		return desc;
	}

	protected String statsInfo(){
		return "";
	}

	public String upgradeStat1(int level){
		return null;
	}

	public String upgradeStat2(int level){
		return null;
	}

	public String upgradeStat3(int level){
		return null;
	}

	@Override
	public Item upgrade() {
		super.upgrade();

		if (Random.Int(3) == 0) {
			cursed = false;
		}

		return this;
	}

	@Override
	public boolean isIdentified() {
		return super.isIdentified() && isKnown();
	}

	@Override
	public Item identify( boolean byHero ) {
		setKnown();
		levelsToID = 0;
		return super.identify(byHero);
	}

	public void setIDReady(){
		levelsToID = -1;
	}

	public boolean readyToIdentify(){
		return !isIdentified() && levelsToID <= 0;
	}

	@Override
	public Item random() {
		if (Dungeon.generationVersion < GenerationPlan.SHARED_RULES_VERSION) {
			int n = 0;
			if (Dungeon.hero != null && Dungeon.hero.randomMode) {
				n = Random.chances(new float[]{75, 20, 4, 1});
			} else if (Random.Int(3) == 0) {
				n++;
				if (Random.Int(5) == 0) n++;
			}
			level(n);
			if (Random.Float() < 0.3f) cursed = true;
			return this;
		}
		GenerationPlan.Equipment result = GenerationPlan.equipment(
				Generator.Category.RING,
				Dungeon.hero != null && Dungeon.hero.randomMode,
				Dungeon.seed, null, 1f, 1f, false, null);
		return result.applyTo(this);
	}

	public static HashSet<Class<? extends Ring>> getKnown() {
		return handler.known();
	}

	public static HashSet<Class<? extends Ring>> getUnknown() {
		return handler.unknown();
	}

	public static boolean allKnown() {
		return handler != null && handler.known().size() == Generator.Category.RING.classes.length;
	}

	@Override
    public int value() {
        return value(level(), levelKnown, cursed, cursedKnown);
    }

    public static int value(int level, boolean levelKnown, boolean cursed, boolean cursedKnown) {
		int price = 75;
		if (cursed && cursedKnown) {
			price /= 2;
		}
		if (levelKnown) {
			if (level > 0) {
				price *= (level + 1);
			} else if (level < 0) {
				price /= (1 - level);
			}
		}
		if (price < 1) {
			price = 1;
		}
		return price;
	}

	protected RingBuff buff() {
		return null;
	}

	private static final String LEVELS_TO_ID    = "levels_to_ID";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( LEVELS_TO_ID, levelsToID );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		levelsToID = bundle.getFloat( LEVELS_TO_ID );
	}

	public void onHeroGainExp( float levelPercent, Hero hero ){
		if (isIdentified() || !isEquipped(hero)) return;
		levelPercent *= Talent.itemIDSpeedFactor(hero, this);
		//becomes IDed after 1 level
		levelsToID -= levelPercent;
		if (levelsToID <= 0){
			if (ShardOfOblivion.passiveIDDisabled()){
				if (levelsToID > -1){
					GLog.p(Messages.get(ShardOfOblivion.class, "identify_ready"), name());
				}
				setIDReady();
			} else {
				identify();
				GLog.p(Messages.get(Ring.class, "identify"));
				Badges.validateItemLevelAquired(this);
			}
		}
	}

	@Override
	public int buffedLvl() {
		return levelWithBonuses(TowerEquipmentRules.levelForHeroItem(this, level()));
	}

	protected int levelWithBonuses(int persistentLevel) {
		int lvl = super.buffedLvl(persistentLevel);
		Hero currentHero = hero;
		if (currentHero == null) {
			return lvl;
		}
		if (currentHero.buff(EnhancedRings.class) != null){
			lvl++;
		}
        if (currentHero.buff(RoyalJewelry.JewelryEnhanced.class) != null){
            lvl++;
        }
        if (currentHero.buff(Talent.RoyalMeal2.class) != null && !(this instanceof RingOfKing)){
            lvl++;
        }
        if(currentHero.hasTalent(Talent.RING_BOND) && currentHero.heroClass == HeroClass.PRINCESS){
            RingOfKing ring = currentHero.belongings.getItem(RingOfKing.class);
            if(ring!=null && ring.isEquipped(currentHero)){
                int bonus = ring.level()-this.level();
                if(bonus>0){
                    lvl+=Math.min(bonus, currentHero.pointsInTalent(Talent.RING_BOND));
                }
            }
        }
		return lvl;
	}

	public static int getBonus(Char target, Class<?extends RingBuff> type){
		if (target==null || target.buff(MagicImmune.class) != null) return 0;
		int bonus = 0;
        int soloBonus = 0;
		for (RingBuff buff : target.buffs(type)) {
			bonus += buff.buffedLvl();
            if(buff.buffedLvl()>soloBonus){
                soloBonus = buff.buffedLvl();
            }
		}
		SpiritForm.SpiritFormBuff spiritForm = target.buff(SpiritForm.SpiritFormBuff.class);
		if (bonus == 0
				&& spiritForm != null
				&& spiritForm.ring() != null
				&& spiritForm.ring().buffClass == type){
			Ring ring = spiritForm.ring();
			bonus += ring.soloBonus(TowerEquipmentRules.levelForOwner(target, ring, ring.level()));
		}
		Hero currentHero = hero;
        if(currentHero != null && currentHero.hasTalent(Talent.RING_BOND) && currentHero.heroClass != HeroClass.PRINCESS && bonus>soloBonus){
            bonus += currentHero.pointsInTalent(Talent.RING_BOND);
        }
		return RingBonusProvider.addCopiedBonus(target, type, false, bonus);
	}

	public static int getBuffedBonus(Char target, Class<?extends RingBuff> type){
		if (target.buff(MagicImmune.class) != null) return 0;
		int bonus = 0;
        int soloBonus = 0;
		for (RingBuff buff : target.buffs(type)) {
			bonus += buff.buffedLvl();
            if(buff.buffedLvl()>soloBonus){
                soloBonus = buff.buffedLvl();
            }
		}
		if (bonus == 0
				&& target.buff(SpiritForm.SpiritFormBuff.class) != null
				&& target.buff(SpiritForm.SpiritFormBuff.class).ring() != null
				&& target.buff(SpiritForm.SpiritFormBuff.class).ring().buffClass == type){
			Ring ring = target.buff(SpiritForm.SpiritFormBuff.class).ring();
			bonus += ring.bonusForLevel(ring.levelWithBonuses(TowerEquipmentRules.levelForOwner(target, ring, ring.level())));
		}
        if(hero!=null && hero.hasTalent(Talent.RING_BOND) && hero.heroClass != HeroClass.PRINCESS && bonus>soloBonus){
            bonus += hero.pointsInTalent(Talent.RING_BOND);
        }
		return RingBonusProvider.addCopiedBonus(target, type, true, bonus);
	}

	//just used for ring descriptions
	public int soloBonus(){
		return soloBonus(TowerEquipmentRules.levelForHeroItem(this, level()));
	}

	private int soloBonus(int level) {
		if (cursed){
			if(hero!=null && hero.pointsNegative(Talent.MAL_CURSE)>0){
				return Math.min( 0, level-2-hero.pointsNegative(Talent.MAL_CURSE) );
			}
		}
		return bonusForLevel(level);
	}

	//just used for ring descriptions
	public int soloBuffedBonus(){
		return bonusForLevel(buffedLvl());
	}

	private int bonusForLevel(int level) {
		return cursed ? Math.min(0, level - 2) : level + 1;
	}

	//just used for ring descriptions
	public int combinedBonus(Hero hero){
		int bonus = 0;
		if (hero.belongings.ring() != null && hero.belongings.ring().getClass() == getClass()){
			bonus += hero.belongings.ring().soloBonus();
		}
		if (hero.belongings.misc() != null && hero.belongings.misc().getClass() == getClass()){
			bonus += ((Ring)hero.belongings.misc()).soloBonus();
		}
        if (hero.belongings.artifact() != null && hero.belongings.artifact().getClass() == getClass()){
            bonus += ((Ring)hero.belongings.artifact()).soloBonus();
        }
        if(hero != null && hero.hasTalent(Talent.RING_BOND) && hero.heroClass != HeroClass.PRINCESS && bonus>this.soloBonus()){
            bonus += hero.pointsInTalent(Talent.RING_BOND);
        }
		return bonus;
	}

	//just used for ring descriptions
	public int combinedBuffedBonus(Hero hero){
		int bonus = 0;
		if (hero.belongings.ring() != null && hero.belongings.ring().getClass() == getClass()){
			bonus += hero.belongings.ring().soloBuffedBonus();
		}
		if (hero.belongings.misc() != null && hero.belongings.misc().getClass() == getClass()){
			bonus += ((Ring)hero.belongings.misc()).soloBuffedBonus();
		}
        if (hero.belongings.artifact() != null && hero.belongings.artifact().getClass() == getClass()){
            bonus += ((Ring)hero.belongings.artifact()).soloBuffedBonus();
        }
        if(hero != null && hero.hasTalent(Talent.RING_BOND) && hero.heroClass != HeroClass.PRINCESS && bonus>this.soloBuffedBonus()){
            bonus += hero.pointsInTalent(Talent.RING_BOND);
        }
		return bonus;
	}

	public class RingBuff extends Buff {

		/** The ring item's contribution without hero talents or proxy buffs. */
		public int copiedEquipmentBonus(boolean buffed) {
			int itemLevel = Ring.this.level();
			return bonusForLevel(buffed ? levelWithBonuses(itemLevel) : itemLevel);
		}

		@Override
		public boolean attachTo( Char target ) {
			if (super.attachTo( target )) {
				//if we're loading in and the hero has partially spent a turn, delay for 1 turn
				if (target instanceof Hero && hero == null && cooldown() == 0 && target.cooldown() > 0) {
					spend(TICK);
				}
				return true;
			}
			return false;
		}

		@Override
		public boolean act() {
			spend( TICK );
			return true;
		}

		public int level(){
			return soloBonus(TowerEquipmentRules.levelForOwner(target, Ring.this, Ring.this.level()));
		}

		public int buffedLvl(){
			return bonusForLevel(levelWithBonuses(TowerEquipmentRules.levelForOwner(target, Ring.this, Ring.this.level())));
		}

	}
}
