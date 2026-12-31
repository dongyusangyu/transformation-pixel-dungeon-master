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

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;
import static com.shatteredpixel.shatteredpixeldungeon.actors.Char.Property.BOSS;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.Resurrection;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.GenerationPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Necronomicon;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfAccuracy;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfElements;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfEvasion;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfForce;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfMight;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfTenacity;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.RatSkull;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon.Enchantment;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Corrupting;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Grim;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GuardianTrap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.StatueSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.function.BiConsumer;
import java.util.function.Function;

public class Statue extends Mob {
	
	{
		spriteClass = StatueSprite.class;

		EXP = 0;
		state = PASSIVE;
		
		properties.add(Property.INORGANIC);
	}
	
	protected Weapon weapon;
	private boolean weaponDropped;

	public boolean levelGenStatue = true;
	
	public Statue() {
		super();
		
		HP = HT = 15 + Dungeon.scalingDepth() * 5;
		defenseSkill = 4 + Dungeon.scalingDepth();
		//createWeapon( true );
	}

	public void createWeapon( boolean useDecks ){
		if (Dungeon.generationVersion >= GenerationPlan.SHARED_RULES_VERSION) {
			weapon = (MeleeWeapon) GenerationPlan.roomEquipment(Statue.class,
					GenerationPlan.Context.capture(), useDecks, null, null).create();
			levelGenStatue = useDecks;
			return;
		}
		if (useDecks) {
			weapon = (MeleeWeapon) Generator.random(Generator.Category.WEAPON);
		} else {
			weapon = (MeleeWeapon) Generator.randomUsingDefaults(Generator.Category.WEAPON);
		}
		levelGenStatue = useDecks;
		weapon.cursed = false;
		weapon.enchant( Enchantment.random() );
		if (Dungeon.hero != null && Dungeon.hero.randomMode) {
			weapon.cursedKnown = true;
		}
	}

	public Weapon weapon(){
		return weapon;
	}

	@Override public Weapon primaryWeapon() {
		return weapon();
	}

	/** Materialize an already rolled guardian without selecting equipment or advancing a deck. */
	public static Statue fromContent(int pos, int scalingDepth, Weapon weapon, Armor armor) {
		if (!(weapon instanceof MeleeWeapon) || scalingDepth < 1) {
			throw new IllegalArgumentException("Invalid planned statue equipment or depth");
		}
		Statue statue = armor == null ? new Statue() : new ArmoredStatue();
		statue.pos = pos;
		statue.weapon = weapon;
		statue.levelGenStatue = true;
		statue.HP = statue.HT = armor == null ? 15 + scalingDepth * 5 : 30 + scalingDepth * 10;
		statue.defenseSkill = 4 + scalingDepth;
		if (armor != null) ((ArmoredStatue) statue).armor = armor;
		return statue;
	}

	public void createWeapon(boolean useDecks, GenerationPlan.Context context,
			Generator.State state, java.util.Random source) {
		if (context == null) throw new IllegalArgumentException("Missing statue generation context");
		if (context.generationVersion < GenerationPlan.SEPARATE_ITEM_RANDOM_VERSION) {
			createWeapon(useDecks);
			return;
		}
		if (state == null || source == null) {
			throw new IllegalArgumentException("Missing statue item generation inputs");
		}
		weapon = (MeleeWeapon) GenerationPlan.roomEquipment(Statue.class,
				context, useDecks, state, source).create();
		levelGenStatue = useDecks;
	}

	private static final String WEAPON	= "weapon";
	private static final String WEAPON_DROPPED = "weapon_dropped";
	
	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( WEAPON, weapon );
		bundle.put( WEAPON_DROPPED, weaponDropped );
	}
	
	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		weapon = (Weapon)bundle.get( WEAPON );
		weaponDropped = bundle.getBoolean( WEAPON_DROPPED );
	}
	
	@Override
	public int damageRoll() {
		return weapon.damageRoll(this);
	}
	
	@Override
	public int attackSkill( Char target ) {
		return (int)((9 + Dungeon.scalingDepth()) * weapon.accuracyFactor( this, target ));
	}
	
	@Override
	public float attackDelay() {
		return super.attackDelay()*weaponAttackDelay(weapon);
	}

	@Override
	protected boolean canAttack(Char enemy) {
		return super.canAttack(enemy) || weapon.canReach(this, enemy.pos, phaseClawReachBonus());
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, Dungeon.scalingDepth() + weapon.defenseFactor(this));
	}
	
	@Override
	public boolean add(Buff buff) {
		if (super.add(buff)) {
			if (state == PASSIVE && buff.type == Buff.buffType.NEGATIVE) {
				state = HUNTING;
			}
			return true;
		}
		return false;
	}

	@Override
	public void damage(int dmg, Object src, DamageTag... damageTags) {

		if (state == PASSIVE) {
			state = HUNTING;
		}
		
		super.damage(dmg, src, damageTags);
	}
	
	@Override
	public int attackProc( Char enemy, int damage , DamageTag... damageTags) {
		damage = super.attackProc(enemy, damage, damageTags);
		damage = weapon.proc( this, enemy, damage );
		if (!enemy.isAlive() && enemy == Dungeon.hero){
			Dungeon.fail(this);
			GLog.n( Messages.capitalize(Messages.get(Char.class, "kill", name())) );
		}
		return damage;
	}
	
	@Override
	public void beckon( int cell ) {
		if (state != PASSIVE){
			super.beckon(cell);
		}
	}
	
	@Override
	public void die( Object cause ) {
		if (weaponDropped) return;

		if (!this.buffs(Resurrection.REsurrection.class).isEmpty() && !this.properties().contains(BOSS)) {
			Buff b = this.buff(Resurrection.REsurrection.class);
			b.detach();
			this.HP = this.HT;
			if (hero.pointsInTalent(Talent.RESURRECTION) == 3) {
				Buff.affect(this, Bless.class, 20);
			}
			return;
		}

		if (Necronomicon.resolveSoulBoundDeath(this, cause)
				== Necronomicon.SoulBoundDeathResult.INTERCEPTED_DEATH) {
			return;
		}

		// Corruption resolves the lethal hit before die() in the normal damage path.
		// If a pending tracker reaches this method, the conversion still owns the
		// death and the original statue weapon must not be dropped here.
		if (buff(Corrupting.CorruptingTracker.class) == null) {
			weaponDropped = true;

			if(hero.hasTalent(Talent.WEALTH_STATUE) ){
				int max_item=25;
				if(hero.heroClass== HeroClass.FREEMAN){
					max_item+=13;
				}
				if(Dungeon.talent_item<max_item){
					Ring reward;
					if(Random.Int(3)==0){
						reward = (Ring)Generator.random( Generator.Category.RING );
					}else{
						switch(Random.Int(7)){
							case 0: default:
								reward = new RingOfAccuracy();
								break;
							case 1:
								reward = new RingOfElements();
								break;
							case 2:
								reward = new RingOfEvasion();
								break;
							case 3:
								reward = new RingOfForce();
								break;
							case 4:
								reward = new RingOfMight();
								break;
							case 5:
								reward = new RingOfTenacity();
						}
					}

					if(this instanceof GuardianTrap.Guardian){
						reward.level(hero.pointsInTalent(Talent.WEALTH_STATUE));
					}else{
						reward.level(hero.pointsInTalent(Talent.WEALTH_STATUE)+1);
					}
					Dungeon.level.drop( reward , pos ).sprite.drop();
					Dungeon.talent_item+=1;
				}

			}
			if (weapon != null) {
				weapon.identify(false);
				Dungeon.level.drop( weapon, pos ).sprite.drop();
			}
		}
		super.die( cause );
	}

	@Override
	public Notes.Landmark landmark() {
		return levelGenStatue ? Notes.Landmark.STATUE : null;
	}

	@Override
	public void destroy() {
		if (landmark() != null) {
			Notes.remove( landmark() );
		}
		super.destroy();
	}

	@Override
	public float spawningWeight() {
		return 0f;
	}

	@Override
	public boolean reset() {
		return true;
	}

	@Override
	public String description() {
		String desc = Messages.get(this, "desc");
		if (weapon != null){
			desc += "\n\n" + Messages.get(this, "desc_weapon", weapon.name());
		}
		return desc;
	}
	
	{
		resistances.add(Grim.class);
	}

	public static Statue random(){
		return random( true );
	}

	public static Statue random( boolean useDecks ){
		return random(false, Dungeon.hero != null && Dungeon.hero.randomMode,
				RatSkull.exoticChanceMultiplier(), null, Statue::createType,
				(statue, child) -> statue.createWeapon(useDecks));
	}

	public static Statue random(boolean useDecks, GenerationPlan.Context context,
			Generator.State state, java.util.Random source) {
		if (context == null) throw new IllegalArgumentException("Missing statue generation context");
		if (context.generationVersion < GenerationPlan.SEPARATE_ITEM_RANDOM_VERSION) return random(useDecks);
		if (state == null || source == null) {
			throw new IllegalArgumentException("Missing statue item generation inputs");
		}
		return random(true, Dungeon.hero != null && Dungeon.hero.randomMode,
				RatSkull.exoticChanceMultiplier(), null, Statue::createType,
				(statue, child) -> statue.createWeapon(useDecks, context, state, source));
	}

	/** A null common retains the caller stack; split equipment callbacks capture their item source. */
	public static <T> T random(boolean separateItems, boolean randomMode, float exoticMultiplier,
			java.util.Random common, Function<Class<? extends Statue>, T> create,
			BiConsumer<T, java.util.Random> equipment) {
		float altChance;
		if (randomMode) {
			altChance = 0.4f * Math.max(1f, exoticMultiplier/2f);
		} else {
			altChance = 1/10f * exoticMultiplier;
			if (altChance > 0.1f) altChance = (altChance+0.1f)/2f; //rat skull is 1/2 as effective here
		}
		T statue = create.apply(Random.Float(common) < altChance ? ArmoredStatue.class : Statue.class);
		if (separateItems) {
			equipment.accept(statue, null);
		} else if (common != null) {
			equipment.accept(statue, Random.seeded(common.nextLong()));
		} else {
			// Keep legacy equipment in its child scope, including virtual live callbacks.
			Random.pushGenerator(Random.Long());
			try {
				equipment.accept(statue, null);
			} finally {
				Random.popGenerator();
			}
		}
		return statue;
	}

	private static Statue createType(Class<? extends Statue> type) {
		return type == ArmoredStatue.class ? new ArmoredStatue() : new Statue();
	}
	
}
