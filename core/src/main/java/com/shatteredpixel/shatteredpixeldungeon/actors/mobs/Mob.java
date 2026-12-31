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

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.WarCommander;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.WarVictory;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.WarOwned;

import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.MeditationEncounter;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;
import static com.shatteredpixel.shatteredpixeldungeon.actors.Char.Property.BOSS;
import static com.shatteredpixel.shatteredpixeldungeon.actors.Char.Property.BOSS_MINION;
import static com.shatteredpixel.shatteredpixeldungeon.actors.Char.Property.DEMONIC;
import static com.shatteredpixel.shatteredpixeldungeon.actors.Char.Property.INORGANIC;
import static com.shatteredpixel.shatteredpixeldungeon.actors.Char.Property.UNDEAD;
import static com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfWealth.genHighValueConsumable;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.NewCycleChallenges;
import com.shatteredpixel.shatteredpixeldungeon.levels.VaultLevel;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Imp;

import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Adrenaline;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Berserk;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corruption;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Dread;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ErodingSoul;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.GreaterHaste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invulnerability;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Levitation;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MonkEnergy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MyriadEcho;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ninja_Energy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Preparation;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ShieldBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Sleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.SoulMark;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.SwarmIntelTracker;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.WellFed;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.cleric.PowerOfMany;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.dm400.Routine;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.duelist.Feint;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.freeman.SalesContract;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.princess.KingBlade;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.rogue.ShadowClone;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.ally.AuxiliaryDrone;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.ClericSpell;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.GuidingLight;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.KnightsLance;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.Resurrection;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.Stasis;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.DirectableAlly;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.AgentMinRewardTracker;
import com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control.AgentMinVisibleObjects;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.SpellSprite;
import com.shatteredpixel.shatteredpixeldungeon.effects.Surprise;
import com.shatteredpixel.shatteredpixeldungeon.effects.Wound;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.GenerationPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.tier6.HolyCavalryLance;
import com.shatteredpixel.shatteredpixeldungeon.items.RedEnvelope;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CloakOfShadows;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.MasterThievesArmband;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Necronomicon;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TalismanOfForesight;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TimekeepersHourglass;
import com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.ExoticPotion;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.DwarfToken;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfWealth;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRage;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRetribution;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ExoticScroll;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfAggression;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ExoticCrystals;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ShardOfOblivion;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Lucky;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.SlimeBall;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.Dart;
import com.shatteredpixel.shatteredpixeldungeon.journal.Bestiary;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Chasm;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Swiftthistle;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.tweeners.AlphaTweener;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;

public abstract class Mob extends Char {

	{
		actPriority = MOB_PRIO;
		
		alignment = Alignment.ENEMY;
	}

	public AiState SLEEPING     = new Sleeping();
	public AiState HUNTING		= new Hunting();
	public AiState INVESTIGATING= new Investigating();
	public AiState WANDERING	= new Wandering();
	public AiState FLEEING		= new Fleeing();
	public AiState PASSIVE		= new Passive();
	public AiState state = SLEEPING;
	
	public Class<? extends CharSprite> spriteClass;
	
	protected int target = -1;
	private boolean deferVertigoAnimation;
	
	public int defenseSkill = 0;
	
	public int EXP = 1;
	public int maxLvl = Hero.MAX_LEVEL-1;

	public boolean isVisibleEnemyForHero() {
		return true;
	}
	
	protected Char enemy;
	protected int enemyID = -1; //used for save/restore
	protected boolean enemySeen;
	protected boolean alerted = false;

	protected static final float TIME_TO_WAKE_UP = 1f;

	protected boolean firstAdded = true;

	public final void initializeWarShadowSlot() {
		if (!firstAdded || !hasWarShadowBaseStats())
			throw new IllegalStateException("Only a new SHADOW slot can be initialized");
		HP = HT = 200;
		state = WANDERING;
		firstAdded = false;
	}

	protected final boolean hasWarShadowBaseStats() {
		WarOwned owned = buff(WarOwned.class);
		return owned != null && owned.role() == WarOwned.Role.SHADOW;
	}

	/** Ownership persists and is inherited by native summons and split mobs. */
	public boolean isWarBattleMinion() {
		WarOwned owned = buff(WarOwned.class);
		return owned != null && (owned.role() == WarOwned.Role.SHADOW
				|| owned.role() == WarOwned.Role.REINFORCEMENT);
	}

	@Override
	public HashSet<Property> properties() {
		HashSet<Property> result = super.properties();
		if (isWarBattleMinion()) result.add(BOSS_MINION);
		return result;
	}

	protected final int templateDamageRoll(int nativeMin, int nativeMax) {
		return templateDamageRoll(hasWarShadowBaseStats(), nativeMin, nativeMax);
	}

	protected static int templateDamageRoll(boolean shadow, int nativeMin, int nativeMax) {
		return shadow ? Random.NormalIntRange(10, 40) : Random.NormalIntRange(nativeMin, nativeMax);
	}

	protected final int templateAccuracy(int nativeValue) {
		return hasWarShadowBaseStats() ? 50 : nativeValue;
	}

	/** Template armor is replaced at this layer; Char's dynamic armor remains below it. */
	protected final int templateArmorRoll(int nativeMin, int nativeMax) {
		return hasWarShadowBaseStats() ? 0 : Random.NormalIntRange(nativeMin, nativeMax);
	}

	protected final int templateArmorBonus(int nativeValue) {
		return hasWarShadowBaseStats() ? 0 : nativeValue;
	}

	@Override
	public int damageRoll() {
		return hasWarShadowBaseStats() ? templateDamageRoll(true, 0, 0) : super.damageRoll();
	}

	@Override
	public int attackSkill(Char target) {
		return hasWarShadowBaseStats() ? 50 : super.attackSkill(target);
	}

	@Override
	public int drRoll() {
		return super.drRoll() + (hasWarShadowBaseStats() ? Random.NormalIntRange(0, 20) : 0);
	}

	/**
	 * Called after an AllyBuff permanently converts this mob to an ally.
	 * Subclasses can clear effects that must not survive the conversion.
	 */
	public void onAllyConversion(AllyBuff source) {
		// Most mobs have no conversion-specific state to clear.
	}

	protected void onAdd(){
		if (firstAdded) {
			//modify health for ascension challenge if applicable, only on first add
			float percent = HP / (float) HT;
			HT = Math.round(HT * AscensionChallenge.statModifier(this));
			HP = Math.round(HT * percent);
			firstAdded = false;
		}
	}

	private static final String STATE	= "state";
	private static final String SEEN	= "seen";
	private static final String TARGET	= "target";
	private static final String MAX_LVL	= "max_lvl";
	private static final String LOOT_CATEGORY = "loot_category";

	private static final String ENEMY_ID	= "enemy_id";
	private static final String USING_STEALTH = "using_stealth";
	private static final String INVEST_TURNS = "invest_turns";
	private static final String WANDER_POSITIONS = "wander_positions";
	private static final String WANDER_POS_IDX = "wander_pos_idx";
	private static final String STEALTH_PREV_POS = "stealth_prev_pos";
	private static final String TOWER_SWARM_ENEMY = "tower_swarm_enemy";
	private static final String TOWER_SWARM_SEEN_AT = "tower_swarm_seen_at";
	private int towerSwarmEnemy = -1;
	private float towerSwarmSeenAt;
	private float towerSwarmSentAt = Float.NEGATIVE_INFINITY;
	
	@Override
	public void storeInBundle( Bundle bundle ) {
		
		super.storeInBundle( bundle );

		if (state == SLEEPING) {
			bundle.put( STATE, Sleeping.TAG );
		} else if (state == WANDERING) {
			bundle.put( STATE, Wandering.TAG );
		} else if (state == INVESTIGATING) {
			bundle.put( STATE, Investigating.TAG );
		} else if (state == HUNTING) {
			bundle.put( STATE, Hunting.TAG );
		} else if (state == FLEEING) {
			bundle.put( STATE, Fleeing.TAG );
		} else if (state == PASSIVE) {
			bundle.put( STATE, Passive.TAG );
		}
		bundle.put( SEEN, enemySeen );
		bundle.put( TARGET, target );
		bundle.put( MAX_LVL, maxLvl );
		if (Dungeon.generationVersion >= GenerationPlan.SEPARATE_ITEM_RANDOM_VERSION
				&& loot instanceof Generator.Category) {
			bundle.put(LOOT_CATEGORY, (Generator.Category) loot);
		}

		if (enemy != null) {
			bundle.put(ENEMY_ID, enemy.id() );
		}
		if (towerSwarmEnemy != -1) {
			bundle.put(TOWER_SWARM_ENEMY, towerSwarmEnemy);
			bundle.put(TOWER_SWARM_SEEN_AT, towerSwarmSeenAt);
		}

		if (usingStealthGamePlay) {
			bundle.put(USING_STEALTH, true);
			bundle.put(INVEST_TURNS, investigatingTurns);
			bundle.put(STEALTH_PREV_POS, stealthPreviousPos);
			if (wanderPositions != null) {
				bundle.put(WANDER_POSITIONS, wanderPositions);
				bundle.put(WANDER_POS_IDX, wanderPosIdx);
			}
		}
	}

    public Char enemy(){
        return enemy;
    }

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		
		super.restoreFromBundle( bundle );

		if (bundle.getBoolean(USING_STEALTH)) {
			activateStealthGameplayBehaviour();
			investigatingTurns = Math.max(0, bundle.getInt(INVEST_TURNS));
			stealthPreviousPos = bundle.contains(STEALTH_PREV_POS) ? bundle.getInt(STEALTH_PREV_POS) : -1;
			if (bundle.contains(WANDER_POSITIONS)) {
				setupStealthGameplayWanderPositions(bundle.getIntArray(WANDER_POSITIONS), bundle.getInt(WANDER_POS_IDX));
			}
		}

		String state = bundle.getString( STATE );
		if (state.equals( Sleeping.TAG )) {
			this.state = SLEEPING;
		} else if (state.equals( Wandering.TAG )) {
			this.state = WANDERING;
		} else if (state.equals( Investigating.TAG )) {
			this.state = INVESTIGATING;
		} else if (state.equals( Hunting.TAG )) {
			this.state = HUNTING;
		} else if (state.equals( Fleeing.TAG )) {
			this.state = FLEEING;
		} else if (state.equals( Passive.TAG )) {
			this.state = PASSIVE;
		}

		enemySeen = bundle.getBoolean( SEEN );

		target = bundle.getInt( TARGET );

		if (bundle.contains(MAX_LVL)) maxLvl = bundle.getInt(MAX_LVL);
		if (bundle.contains(LOOT_CATEGORY)) loot = bundle.getEnum(LOOT_CATEGORY, Generator.Category.class);

		if (bundle.contains(ENEMY_ID)) {
			enemyID = bundle.getInt(ENEMY_ID);
		}
		resetTowerSwarmTracking();
		towerSwarmSentAt = Float.NEGATIVE_INFINITY;
		if (bundle.contains(TOWER_SWARM_ENEMY)) {
			towerSwarmEnemy = bundle.getInt(TOWER_SWARM_ENEMY);
			towerSwarmSeenAt = bundle.getFloat(TOWER_SWARM_SEEN_AT);
		}

		//no need to actually save this, must be false
		firstAdded = false;
	}

	//mobs need to remember their targets after every actor is added
	public void restoreEnemy(){
		if (enemyID != -1 && enemy == null) {
			Actor restoredEnemy = Actor.findById(enemyID);
			if (restoredEnemy instanceof Char) {
				enemy = (Char)restoredEnemy;
			} else {
				enemyID = -1;
			}
		}
	}

	public CharSprite sprite() {
		return Reflection.newInstance(spriteClass);
	}
	
	@Override
	protected boolean act() {
		
		super.act();
		updateMobPerception();
		
		boolean justAlerted = alerted;
		alerted = false;
		
		if (justAlerted){
			sprite.showAlert();
		} else {
			sprite.hideAlert();
			sprite.hideLost();
			if (usingStealthGamePlay) sprite.hideInvestigate();
		}
		
		if (paralysed > 0) {
			enemySeen = false;
			resetTowerSwarmTracking();
			spend( TICK );
			return true;
		}

		if (buff(Terror.class) != null || buff(Dread.class) != null ){
			state = FLEEING;
		}
		if(hero!=null && alignment != Char.Alignment.ALLY && fieldOfView[hero.pos]
				&& hero.buff(Routine.OverLoad.class)!=null && buff(Routine.TerrorCd.class)==null
				&& hero.hasTalent(Talent.TERROR_MACH) && state != SLEEPING){
			Buff.affect(this,Terror.class,2*hero.pointsInTalent(Talent.TERROR_MACH)).object=hero.id();
			Buff.affect(this,Routine.TerrorCd.class);
		}
		
		enemy = admittedEnemy();
		
		Char observed = enemy;
		boolean personallySeen = enemy != null && enemy.isAlive() && canSeeTarget(enemy);
		boolean enemyInFOV = personallySeen || (enemy != null && enemy.isAlive()
				&& WarCommander.protects(enemy) && fleeingFrom(enemy) && visibleForTargeting(enemy));

		//prevents action, but still updates enemy seen status
		if (buff(Feint.AfterImage.FeintConfusion.class) != null){
			enemySeen = enemyInFOV;
			resetTowerSwarmTracking();
			spend( TICK );
			return true;
		}
		boolean result = state.act( enemyInFOV, justAlerted );
		if (Dungeon.isTowerChallenged(NewCycleChallenges.Option.SWARM_INTELLIGENCE)) {
			updateTowerSwarm(personallySeen && observed == enemy ? observed : null);
		}

		//for updating hero FOV
		if (buff(PowerOfMany.PowerBuff.class) != null){
			Dungeon.level.updateFieldOfView( this, fieldOfView );
			GameScene.updateFog(pos, viewDistance+(int)Math.ceil(speed()));
		}

		return result;
	}

	public void resetTowerSwarmTracking() {
		towerSwarmEnemy = -1;
	}

	int trackTowerSwarm(int targetId, float now) {
		if (towerSwarmEnemy != targetId) {
			towerSwarmEnemy = targetId;
			towerSwarmSeenAt = now;
		}
		return towerSwarmRange(now);
	}

	public int towerSwarmRange(float now) {
		if (towerSwarmEnemy == -1) return 0;
		int fullTurns = (int) Math.max(0, now - towerSwarmSeenAt);
		return 2 + 2 * Math.min(5, fullTurns);
	}

	private void updateTowerSwarm(Char observed) {
		if (!isAlive() || paralysed > 0 || alignment != Alignment.ENEMY || state != HUNTING
				|| observed == null || !observed.isAlive() || observed.alignment != Alignment.ALLY) {
			resetTowerSwarmTracking();
			return;
		}
		float now = Actor.absoluteTime();
		int range = trackTowerSwarm(observed.id(), now);
		if (towerSwarmSentAt == now) return;
		towerSwarmSentAt = now;
		if (hero != null && hero.isAlive()) Buff.affect(hero, SwarmIntelTracker.class);
		for (Mob recipient : Dungeon.level.mobs.toArray(new Mob[0])) {
			if (recipient != this && recipient.alignment == Alignment.ENEMY && recipient.isAlive()
					&& recipient.paralysed == 0 && recipient.state != recipient.HUNTING
					&& Dungeon.level.distance(pos, recipient.pos) <= range) {
				recipient.beckon(observed.pos);
			}
		}
	}
	
	//FIXME this is sort of a band-aid correction for allies needing more intelligent behaviour
	protected boolean intelligentAlly = false;

	@Override
	public int attackProc( Char enemy, int damage , DamageTag... damageTags) {
		damage = super.attackProc(enemy, damage, damageTags);
		if(hero.pointsNegative(Talent.BAT_SERUM)>0 && !(this instanceof NPC)){
            heal((int)(damage*0.2f*hero.pointsNegative(Talent.BAT_SERUM)));

		}
		if(hero.pointsNegative(Talent.DUMP_TRUCK)>0 && properties().contains(Property.LARGE)){
			damage*=1+0.5f*hero.pointsNegative(Talent.DUMP_TRUCK);
		}
		if(hero.pointsNegative(Talent.PHASECLAW)==2 && Random.Int(10)==1){
			Buff.affect(enemy, Vulnerable.class,3);
		}
		if(enemy == hero && hero.pointsNegative(Talent.DISASTER_CURSE)> Random.Int(4)){
			Buff.affect(enemy, Slow.class,1);
			Buff.affect(enemy, Weakness.class,1);
		}
		if(canGrantSaleGold() && buff(SalesContract.SaleSelf.class)!=null && hero!=null && hero.hasTalent(Talent.PRIM_ACCU)){
			int quantity = hero.pointsInTalent(Talent.PRIM_ACCU)*10;
			Dungeon.gold+= quantity;
			Statistics.goldCollected += quantity;
			Badges.validateGoldCollected();
			hero.sprite.showStatusWithIcon( CharSprite.NEUTRAL, Integer.toString(quantity), FloatingText.GOLD );
		}
        if(buff(KingBlade.Disarm.class)!=null && alignment!= Alignment.ALLY && enemy.alignment==Alignment.ALLY){
            if(properties.contains(BOSS)){
                damage*=0.5f;
            }else{
                damage=0;
            }
        }
		return damage;
	}

	/** Surface-floor test targets must not be usable as an infinite gold source. */
	static boolean canGrantSaleGold() {
		return Dungeon.depth != 0;
	}




	
	/** Allows specialized sensors without changing other characters' visibility. */
	protected void updateMobPerception() {
	}

	protected boolean canSeeTarget(Char target) {
		return !WarCommander.protects(target) && visibleForTargeting(target);
	}

	private boolean visibleForTargeting(Char target) {
		return target != null && fieldOfView != null && target.pos >= 0
				&& target.pos < fieldOfView.length && fieldOfView[target.pos]
				&& target.invisible <= 0;
	}

	private boolean fleeingFrom(Char candidate) {
		if (candidate == null || state != FLEEING) return false;
		Dread dread = buff(Dread.class); Terror terror = buff(Terror.class);
		return dread != null && dread.object == candidate.id() || terror != null && terror.object == candidate.id();
	}

	private Char admittedEnemy() {
		Char choice = chooseEnemy();
		return WarCommander.protects(choice) && !fleeingFrom(choice) ? null : choice;
	}

	protected Char chooseEnemy() {

		Dread dread = buff( Dread.class );
		if (dread != null) {
			Char source = Actor.findCharById( dread.object );
			if (source != null) {
				return source;
			}
		}

		Terror terror = buff( Terror.class );
		if (terror != null) {
			Char source = Actor.findCharById( terror.object );
			if (source != null) {
				return source;
			}
		}
		
		//if we are an alert enemy, auto-hunt a target that is affected by aggression, even another enemy
		if ((alignment == Alignment.ENEMY || buff(Amok.class) != null ) && state != PASSIVE && state != SLEEPING) {
			if (enemy != null && !WarCommander.protects(enemy) && enemy.buff(StoneOfAggression.Aggression.class) != null){
				state = HUNTING;
				return enemy;
			}
			for (Char ch : Actor.chars()) {
				if (ch != this && !WarCommander.protects(ch) && fieldOfView[ch.pos] &&
						ch.buff(StoneOfAggression.Aggression.class) != null) {
					state = HUNTING;
					return ch;
				}
			}
		}

		//find a new enemy if..
		boolean newEnemy = false;
		//we have no enemy, or the current one is dead/missing
		if ( enemy == null || WarCommander.protects(enemy) || !enemy.isAlive() || !Actor.chars().contains(enemy) || state == WANDERING) {
			newEnemy = true;
		//We are amoked and current enemy is the hero
		} else if (buff( Amok.class ) != null && enemy == hero) {
			newEnemy = true;
		//We are charmed and current enemy is what charmed us
		} else if (buff(Charm.class) != null && buff(Charm.class).object == enemy.id()) {
			newEnemy = true;
		//Current enemy is no longer hostile to us
		} else if (buff(Amok.class) == null && !Actor.isHostile(this, enemy)) {
			newEnemy = true;
		}

		//additionally, if we are an ally, find a new enemy if...
		if (!newEnemy && alignment == Alignment.ALLY){
			//current enemy is also an ally
			if (enemy.alignment == Alignment.ALLY){
				newEnemy = true;
			//current enemy is invulnerable
			} else if (enemy.isInvulnerable(getClass())){
				newEnemy = true;
			}
		}

		if ( newEnemy ) {

			HashSet<Char> enemies = new HashSet<>();

			//if we are amoked...
			if ( buff(Amok.class) != null) {
				//try to find an enemy mob to attack first.
				for (Mob mob : Dungeon.level.mobs)
					if (mob.alignment == Alignment.ENEMY && mob != this
							&& canSeeTarget(mob)) {
						enemies.add(mob);
					}
				
				if (enemies.isEmpty()) {
					//try to find ally mobs to attack second.
					for (Mob mob : Dungeon.level.mobs)
						if (mob.alignment == Alignment.ALLY && mob != this
								&& canSeeTarget(mob)) {
							enemies.add(mob);
						}
					
					if (enemies.isEmpty()) {
						//try to find the hero third
						if (canSeeTarget(hero)) {
							enemies.add(hero);
						}
					}
				}
				
			//if we are one of the special enemy alignments...
			} else if (Actor.isSpecialEnemyAlignment(alignment)) {
				//look for the other special enemy alignments to attack
				for (Mob mob : Dungeon.level.mobs)
					if (Actor.isHostile(this, mob) && canSeeTarget(mob)
							&& !mob.isInvulnerable(getClass()))
						enemies.add(mob);

			//if we are an ally...
			} else if ( alignment == Alignment.ALLY ) {
				//look for hostile mobs to attack
				for (Mob mob : Dungeon.level.mobs)
					if (mob.alignment == Alignment.ENEMY
							&& !(mob instanceof DeceptiveHeroTarget) && canSeeTarget(mob)
							&& !mob.isInvulnerable(getClass()))
						//do not target passive mobs
						//intelligent allies also don't target mobs which are wandering or asleep
						if (mob.state != mob.PASSIVE &&
								(!intelligentAlly || (mob.state != mob.SLEEPING && mob.state != mob.WANDERING))) {
							enemies.add(mob);
						}
				
			//if we are an enemy...
			} else if (alignment == Alignment.ENEMY) {
				//look for ally mobs to attack
				for (Mob mob : Dungeon.level.mobs)
					if (mob.alignment == Alignment.ALLY && canSeeTarget(mob))
						enemies.add(mob);

				//and look for the hero
				if (canSeeTarget(hero)) {
					enemies.add(hero);
				}
				
			}

			//do not target anything that's charming us
			Charm charm = buff( Charm.class );
			if (charm != null){
				Char source = Actor.findCharById( charm.object );
				if (source != null && enemies.contains(source) && enemies.size() > 1){
					enemies.remove(source);
				}
			}

			//neutral characters in particular do not choose enemies.
			if (enemies.isEmpty()){
				return null;
			} else {
				//go after the closest potential enemy, preferring enemies that can be reached/attacked, and the hero if two are equidistant
				PathFinder.buildDistanceMap(pos, Dungeon.findPassable(this, Dungeon.level.passable, fieldOfView, true));
				Char closest = null;
				int closestDist = Integer.MAX_VALUE;

				for (Char curr : enemies){
					int currDist = Integer.MAX_VALUE;
					//we aren't trying to move into the target, just toward them
					for (int i : PathFinder.NEIGHBOURS8){
						if (PathFinder.distance[curr.pos+i] < currDist){
							currDist = PathFinder.distance[curr.pos+i];
						}
					}
					if (closest == null){
						closest = curr;
						closestDist = currDist;
					} else if (canAttack(closest) && !canAttack(curr)){
						continue;
					} else if ((canAttack(curr) && !canAttack(closest))
							|| (currDist < closestDist)){
						closest = curr;
					} else if ( curr == hero &&
							(currDist == closestDist) || (canAttack(curr) && canAttack(closest))){
						closest = curr;
					}
				}
				//if we were going to target the hero, but an afterimage exists, target that instead
				if (closest == hero){
					for (Char ch : enemies){
						if (ch instanceof Feint.AfterImage){
							closest = ch;
							break;
						}
					}
				}

				return closest;
			}

		} else
			return enemy;
	}
	
	@Override
	public boolean add( Buff buff ) {
		if (super.add( buff )) {
			if (buff instanceof Amok || buff instanceof AllyBuff) {
				state = HUNTING;
			} else if (buff instanceof Terror || buff instanceof Dread) {
				state = FLEEING;
			} else if (buff instanceof Sleep) {
				state = SLEEPING;
				postpone(Sleep.SWS);
			}
			return true;
		}
		return false;
	}
	
	@Override
	public boolean remove( Buff buff ) {
		if (super.remove( buff )) {
			if (state == FLEEING && ((buff instanceof Terror && buff(Dread.class) == null)
					|| (buff instanceof Dread && buff(Terror.class) == null))) {
				stopFleeing(getClass());
			}
			return true;
		}
		return false;
	}

	private void stopFleeing(Class<? extends Mob> messageSource) {
		state = enemySeen ? HUNTING : WANDERING;
		// Sealed-floor resets can remove the source of fear after scene teardown.
		CharSprite currentSprite = sprite;
		if (enemySeen && currentSprite != null) {
			currentSprite.showStatus(CharSprite.WARNING, Messages.get(messageSource, "rage"));
		}
	}
	
	protected boolean canAttack( Char enemy ) {
		if (this instanceof RangedAttack) {
			RangedAttack rangedAttack = (RangedAttack) this;
			if (!soulMarkBlocksRangedAttack(enemy) && rangedAttack.canRangedAttack(enemy)) {
				return true;
			}
			if (!rangedAttack.canMeleeAttack(enemy)) {
				return false;
			}
		}
		if (Dungeon.level.adjacent( pos, enemy.pos )){
			return true;
		}
		int extraReach = phaseClawReachBonus() + KnightsLance.reachBonus(this);
		for (ChampionEnemy buff : buffs(ChampionEnemy.class)){
			if (buff.canAttackWithExtraReach( enemy, extraReach )){
				return true;
			}
		}
		if (Dungeon.level.distance(enemy.pos, pos) <= 1 + extraReach){
			boolean[] passable = BArray.not(Dungeon.level.solid, null);
			for (Char ch : Actor.chars()) {
				passable[ch.pos] = ch == this;
			}
			PathFinder.buildDistanceMap(enemy.pos, passable, 1 + extraReach);
			return PathFinder.distance[pos] <= 1 + extraReach;
		}
		return false;
	}

	protected boolean soulMarkBlocksRangedAttack(Char target) {
		return hero != null && SoulMark.blocksRangedAttack(
				buff(SoulMark.class) != null,
				Char.hasProp(this, Property.BOSS),
				target == hero,
				hero.pointsInTalent(Talent.MIND_IMPRISONMENT));
	}

	protected int phaseClawReachBonus() {
		return alignment == Alignment.ENEMY && hero != null
				&& hero.pointsNegative(Talent.PHASECLAW) > 0 ? 1 : 0;
	}

	private boolean cellIsPathable( int cell ){
		if (Dungeon.level.trapAvoidedBy(this, cell)){
			return false;
		}
		if (!Dungeon.level.passable[cell]){
			if (flying || buff(Amok.class) != null){
				if (!Dungeon.level.avoid[cell]){
					return false;
				}
			} else {
				return false;
			}
		}
		if (Char.hasProp(this, Char.Property.LARGE) && !Dungeon.level.openSpace[cell]){
			return false;
		}
		if (Actor.findChar(cell) != null){
			return false;
		}

		return true;
	}

	// These AI states call moveSprite after spending time on the resolved step.
	private boolean moveWithSeparateAnimation(boolean fleeing) {
		boolean previouslyDeferred = deferVertigoAnimation;
		deferVertigoAnimation = true;
		try {
			return fleeing ? getFurther(target) : getCloser(target);
		} finally {
			deferVertigoAnimation = previouslyDeferred;
		}
	}

	@Override
	protected boolean animateVertigoStep() {
		return !deferVertigoAnimation;
	}

	protected boolean getCloser( int target ) {
		if (!isValidPathTarget(target, Dungeon.level.length())) {
			path = null;
			return false;
		}

		if (rooted || target == pos) {
			return false;
		}

		int step = -1;

		if (Dungeon.level.adjacent( pos, target )) {

			path = null;

			if (cellIsPathable(target)) {
				step = target;
			}

		} else {

			boolean newPath = false;
			float longFactor = state == WANDERING ? 2f : 1.33f;
			//scrap the current path if it's empty, no longer connects to the current location
			//or if it's quite inefficient and checking again may result in a much better path
			//mobs are much more tolerant of inefficient paths if wandering
			if (path == null || path.isEmpty()
					|| !Dungeon.level.adjacent(pos, path.getFirst())
					|| path.size() > longFactor*Dungeon.level.distance(pos, target))
				newPath = true;
			else if (path.getLast() != target) {
				//if the new target is adjacent to the end of the path, adjust for that
				//rather than scrapping the whole path.
				if (Dungeon.level.adjacent(target, path.getLast())) {
					int last = path.removeLast();

					if (path.isEmpty()) {

						//shorten for a closer one
						if (Dungeon.level.adjacent(target, pos)) {
							path.add(target);
						//extend the path for a further target
						} else {
							path.add(last);
							path.add(target);
						}

					} else {
						//if the new target is simply 1 earlier in the path shorten the path
						if (path.getLast() == target) {

						//if the new target is closer/same, need to modify end of path
						} else if (Dungeon.level.adjacent(target, path.getLast())) {
							path.add(target);

						//if the new target is further away, need to extend the path
						} else {
							path.add(last);
							path.add(target);
						}
					}

				} else {
					newPath = true;
				}

			}

			//checks if the next cell along the current path can be stepped into
			if (!newPath) {
				int nextCell = path.removeFirst();
				if (!cellIsPathable(nextCell)) {

					newPath = true;
					//If the next cell on the path can't be moved into, see if there is another cell that could replace it
					if (!path.isEmpty()) {
						for (int i : PathFinder.NEIGHBOURS8) {
							if (Dungeon.level.adjacent(pos, nextCell + i) && Dungeon.level.adjacent(nextCell + i, path.getFirst())) {
								if (cellIsPathable(nextCell+i)){
									path.addFirst(nextCell+i);
									newPath = false;
									break;
								}
							}
						}
					}
				} else {
					path.addFirst(nextCell);
				}
			}

			//generate a new path
			if (newPath) {
				//If we aren't hunting, always take a full path
                PathFinder.Path full=null;
                full = Dungeon.findPath(this, target, Dungeon.level.passable, fieldOfView, true);
				if (state != HUNTING){
					path = full;
				} else {
					//otherwise, check if other characters are forcing us to take a very slow route
					// and don't try to go around them yet in response, basically assume their blockage is temporary
					PathFinder.Path ignoreChars = Dungeon.findPath(this, target, Dungeon.level.passable, fieldOfView, false);
					if (ignoreChars != null && (full == null || full.size() > 2*ignoreChars.size())){
						//check if first cell of shorter path is valid. If it is, use new shorter path. Otherwise do nothing and wait.
						path = ignoreChars;
						if (!cellIsPathable(ignoreChars.getFirst())) {
							return false;
						}
					} else {
						path = full;
					}
				}
			}

			if (path != null) {
				step = path.removeFirst();
			} else {
				return false;
			}
		}
		if (step != -1) {
			move( step );
			return true;
		} else {
			return false;
		}
	}

	static boolean isValidPathTarget(int target, int levelLength) {
		return target >= 0 && target < levelLength;
	}
	
	protected boolean getFurther( int target ) {
		if (rooted || target == pos) {
			return false;
		}
		
		int step = Dungeon.flee( this, target, Dungeon.level.passable, fieldOfView, true );
		if (step != -1) {
			move( step );
			return true;
		} else {
			return false;
		}
	}

	@Override
	public void updateSpriteState() {
		super.updateSpriteState();
		if (hero!=null && (hero.buff(TimekeepersHourglass.timeFreeze.class) != null
				|| hero.buff(Swiftthistle.TimeBubble.class) != null) && sprite!=null)
			sprite.add( CharSprite.State.PARALYSED );
	}
	
	public float attackDelay() {
		float delay = 1f;
		if ( buff(Adrenaline.class) != null) delay /= 1.5f;
		for (ChampionEnemy buff : buffs(ChampionEnemy.class)){
			delay /= buff.attackSpeedFactor();
		}
		return stagnationDelay(delay);
	}

	protected final float stagnationDelay(float delay) {
		return SlimeBall.SlimeOoze.stagnation(this) > 0 ? delay / 0.75f : delay;
	}
	
	private RangedAttack.Type pendingAttackType = RangedAttack.Type.MELEE;
	private int attackTimingDistance = -1;

	protected final float weaponAttackDelay(KindOfWeapon weapon) {
		return weapon.delayFactor(this, attackTimingDistance);
	}

	private int normalAttackDistance(Char target) {
		return pendingAttackType == RangedAttack.Type.MELEE && Dungeon.level != null && target != null
				? Dungeon.level.distance(pos, target.pos) : -1;
	}

	private void spendPhysicalAttackDelay(int distance) {
		int previous = attackTimingDistance;
		attackTimingDistance = distance;
		try {
			spend(attackDelay());
			HolyCavalryLance.afterAttack(this);
		} finally {
			attackTimingDistance = previous;
		}
	}

	@Override
	protected DamageTag physicalAttackDeliveryTag() {
		return pendingAttackType == RangedAttack.Type.RANGED_PHYSICAL
				? DamageTag.RANGED
				: DamageTag.MELEE;
	}

	protected void spendOrdinaryMovement(int from, boolean wasFlying) {
		if (from == pos || !MeditationEncounter.consumeFreeMove(this)) spend(1 / speed());
		if (from != pos) HolyCavalryLance.onOrdinaryStep(this);
		float foam = com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleFoamTrap
				.onLiveOrdinaryStep(this, from, wasFlying);
		if (foam > 0f) spendConstant(foam);
		if (from != pos) com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleLiveEncounter.observe();
	}

	protected boolean doAttack( Char enemy ) {
		if (this instanceof RangedAttack) {
			RangedAttack rangedAttack = (RangedAttack) this;
			if (!soulMarkBlocksRangedAttack(enemy) && rangedAttack.canRangedAttack(enemy)) {
				return rangedAttack.doRangedAttack(enemy);
			}
		}
		return doPhysicalAttack(enemy, RangedAttack.Type.MELEE);
	}

	protected boolean doPhysicalRangedAttack(Char enemy) {
		return doPhysicalRangedAttack(enemy, false);
	}

	protected boolean doPhysicalRangedAttack(Char enemy, boolean zapAnimation) {
		return doPhysicalAttack(enemy, RangedAttack.Type.RANGED_PHYSICAL, zapAnimation);
	}

	private boolean doPhysicalAttack(Char enemy, RangedAttack.Type attackType) {
		return doPhysicalAttack(enemy, attackType, false);
	}

	private boolean doPhysicalAttack(Char enemy, RangedAttack.Type attackType,
									 boolean zapAnimation) {
		pendingAttackType = attackType;
		if (sprite != null && (sprite.visible || enemy.sprite != null && enemy.sprite.visible)) {
			if (zapAnimation) {
				sprite.zap(enemy.pos);
			} else {
				Callback completion = physicalAttackCompletionCallback(enemy);
				if (completion == null) sprite.attack(enemy.pos);
				else sprite.attack(enemy.pos, completion);
			}
			return false;
			
		} else {
			int distance = normalAttackDistance(enemy);
			boolean hit = attack( enemy );
			completePhysicalAttack(enemy, hit);
			dispelAfterPhysicalAttack();
			spendPhysicalAttackDelay(distance);
			return true;
		}
	}

	protected void beginPhysicalRangedAttack() {
		pendingAttackType = RangedAttack.Type.RANGED_PHYSICAL;
	}

	protected void completePhysicalAttack(Char target, boolean hit) {
		RangedAttack.Type completedType = pendingAttackType;
		pendingAttackType = RangedAttack.Type.MELEE;
		if (hit && completedType == RangedAttack.Type.RANGED_PHYSICAL
				&& this instanceof RangedAttack) {
			((RangedAttack) this).onRangedAttackHit(target);
		}
	}

	/** Opt-in only: ordinary mobs retain their existing animation/completion entrance. */
	protected Callback physicalAttackCompletionCallback(Char committedTarget) {
		return null;
	}

	protected void dispelAfterPhysicalAttack() {
		Invisibility.dispel(this);
	}
	
	@Override
	public void onAttackComplete() {
		onPhysicalAttackComplete(enemy);
	}

	/** Existing physical completion block, with the opt-in caller's captured target. */
	protected void onPhysicalAttackComplete(Char committedTarget) {
		int distance = normalAttackDistance(committedTarget);
		boolean hit = attack( committedTarget );
		completePhysicalAttack(committedTarget, hit);
		dispelAfterPhysicalAttack();
		spendPhysicalAttackDelay(distance);
		super.onAttackComplete();
	}
	
	@Override
	public int defenseSkill( Char enemy ) {
		if (buff(GuidingLight.Illuminated.class) != null ){
			//if the attacker is the cleric, they must be using a weapon they have the str for
			if (enemy instanceof Hero){
				Hero h = (Hero) enemy;
				if (!(h.belongings.attackingWeapon() instanceof Weapon)
						|| ((Weapon) h.belongings.attackingWeapon()).STRReq() <= h.STR()){
					return 0;
				}
			} else {
				return 0;
			}
		}

		if ( !surprisedBy(enemy)
				&& paralysed == 0
				&& !(alignment == Alignment.ALLY && enemy == hero)) {
			return hasWarShadowBaseStats() ? 25 : this.defenseSkill;
		} else {
			return 0;
		}
	}
	
	@Override
	public int defenseProc( Char enemy, int damage , DamageTag... damageTags) {
		
		if (enemy instanceof Hero
				&& ((Hero) enemy).belongings.attackingWeapon() instanceof MissileWeapon){
			Statistics.thrownAttacks++;
			Badges.validateHuntressUnlock();
		}
		
		if (surprisedBy(enemy)) {
			Statistics.sneakAttacks++;
			Badges.validateRogueUnlock();
			//TODO this is somewhat messy, it would be nicer to not have to manually handle delays here
			// playing the strong hit sound might work best as another property of weapon?
			if (hero.belongings.attackingWeapon() instanceof SpiritBow.SpiritArrow
				|| hero.belongings.attackingWeapon() instanceof Dart){
				Sample.INSTANCE.playDelayed(Assets.Sounds.HIT_STRONG, 0.125f);
			} else {
				Sample.INSTANCE.play(Assets.Sounds.HIT_STRONG);
			}
			if (enemy.buff(Preparation.class) != null) {
				Wound.hit(this);
			} else {
				Surprise.hit(this);
			}
			AgentMinVisibleObjects.recordSurpriseHit(enemy, this);
		}

		//if attacked by something else than current target, and that thing is closer, switch targets
		//or if attacked by target, simply update target position
		if (state != FLEEING && !WarCommander.protects(enemy)) {
			if (state != HUNTING) {
				if (hasProp(this, Property.LARGE)) alerted = true;
				aggro(enemy);
				target = enemy.pos;
			} else {
				recentlyAttackedBy.add(enemy);
			}
		}

		if (buff(SoulMark.class) != null) {
			int restoration = Math.min(damage, HP+shielding());
			
			//physical damage that doesn't come from the hero is less effective
			if (hero != null && enemy != hero){
				restoration = Math.round(restoration * 0.4f* hero.pointsInTalent(Talent.SOUL_SIPHON)/3f);
			}
			if (hero != null && restoration > 0) {
				Buff.affect(hero, Hunger.class).affectHunger(restoration* hero.pointsInTalent(Talent.SOUL_EATER)/3f);

				if (hero.HP < hero.HT) {
					int h = SoulMark.healingAmount(restoration, enemy == hero,
							hero.pointsInTalent(Talent.FINE_TASTING));
                    hero.heal(h);

				}
			}
		}

		return super.defenseProc(enemy, damage, damageTags);
	}

	@Override
	public float speed() {
		float speed=super.speed();
		if(hero!=null && hero.pointsNegative(Talent.DUMP_TRUCK)>0 && properties().contains(Property.LARGE)){
			speed*=1+0.5f*hero.pointsNegative(Talent.DUMP_TRUCK);
		}
		for (ChampionEnemy buff : buffs(ChampionEnemy.class)){
			speed*= buff.speedFactor();
		}
		if(hero!=null && alignment==Char.Alignment.ALLY && hero.hasTalent(Talent.EFFICIENT_ORDER)){
			speed*= 1.15f+0.15f*hero.pointsInTalent(Talent.EFFICIENT_ORDER);
		}
		return speed * AscensionChallenge.enemySpeedModifier(this);
	}

	public final boolean surprisedBy( Char enemy ){
		return surprisedBy( enemy, true);
	}

	public boolean surprisedBy( Char enemy, boolean attacking ){
		if (MeleeWeapon.isForcedSurpriseAttack(enemy, this)) return true;
		return enemy == hero
				&& (enemy.invisible > 0 || !enemySeen || (fieldOfView != null && fieldOfView.length == Dungeon.level.length() && !fieldOfView[enemy.pos]))
				&& (!attacking || enemy.canSurpriseAttack());
	}

	//whether the hero should interact with the mob (true) or attack it (false)
	public boolean heroShouldInteract(){
		return alignment != Alignment.ENEMY && buff(Amok.class) == null;
	}

	public void aggro( Char ch ) {
		if (WarCommander.protects(ch)) return;
		enemy = ch;
		if (state != PASSIVE){
			state = HUNTING;
		}
	}

	public void clearEnemy(){
		enemy = null;
		enemySeen = false;
		if (state == HUNTING) state = WANDERING;
	}
	
	public boolean isTargeting( Char ch){
		return enemy == ch;
	}

	@Override
	public void damage(int dmg, Object src, DamageTag... damageTags) {
		if (isResolvedDamageReplay(src)) {
			super.damage(dmg, src, damageTags);
			return;
		}
		Hero currentHero = hero;

		if (!isInvulnerable(src.getClass())) {
			if (state == SLEEPING) {
				state = WANDERING;
			}
			if (!(src instanceof Corruption) && state != FLEEING) {
				if (state != HUNTING) {
					alerted = true;
					//assume the hero is hitting us in these common cases
					if ((src instanceof Wand || src instanceof ClericSpell || src instanceof ArmorAbility) && currentHero != null && !WarCommander.protects(currentHero)) {
						aggro(currentHero);
						target = currentHero.pos;
					}
				} else {
					if ((src instanceof Wand || src instanceof ClericSpell || src instanceof ArmorAbility) && currentHero != null && !WarCommander.protects(currentHero)) {
						recentlyAttackedBy.add(currentHero);
					}
				}
			}
		}
		if (currentHero != null && currentHero.hasTalent(Talent.WELLFED_MEAL) && !currentHero.buffs(WellFed.class).isEmpty()){
			dmg*=1+currentHero.pointsInTalent(Talent.WELLFED_MEAL)*0.15f;
		}
		if (currentHero != null && currentHero.hasTalent(Talent.QUICK_TOOL) && currentHero.heroClass!=HeroClass.DM400 && alignment==Alignment.ALLY){
			dmg*=1-currentHero.pointsInTalent(Talent.QUICK_TOOL)*0.1f;
		}
		super.damage(modifyDamageBeforeChar(WarVictory.outgoingDamage(this, dmg, src, damageTags)), src, damageTags);
	}

	/** Adjusts external input after Mob multipliers but before Char can split LifeLink damage. */
	protected int modifyDamageBeforeChar(int damage) { return damage; }
	
	
	@Override
	public void destroy() {
		
		super.destroy();
		
		Dungeon.level.mobs.remove( this );

		Hero currentHero = hero;
		refreshVisionAfterRemoval(currentHero);

		if (currentHero != null && currentHero.isAlive()) {
			
			if (alignment == Alignment.ENEMY) {
				Statistics.enemiesSlain++;
				Badges.validateMonstersSlain();
				Statistics.invalidateNoKillingForBranch(Dungeon.branch);
				Bestiary.setSeen(getClass());
				Bestiary.countEncounter(getClass());

				AscensionChallenge.processEnemyKill(this);
				int mlvl=maxLvl;
				if(hero!=null && hero.hasTalent(Talent.FAST_BREAK)){
					mlvl+=hero.pointsInTalent(Talent.FAST_BREAK)+1;
				}
				
				int exp = currentHero.lvl <= mlvl ? EXP : 0;

				//during ascent, under-levelled enemies grant 10 xp each until level 30
				// after this enemy kills which reduce the amulet curse still grant 10 effective xp
				// for the purposes of on-exp effects, see AscensionChallenge.processEnemyKill
				if (currentHero.buff(AscensionChallenge.class) != null &&
						exp == 0 && mlvl > 0 && EXP > 0 && currentHero.lvl < Hero.MAX_LEVEL){
					exp = Math.round(10 * spawningWeight());
				}

				if (exp > 0) {
					currentHero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(exp), FloatingText.EXPERIENCE);
				}
				hero.earnExp(exp, getClass());
				if (exp == 0 && VaultLevel.isActive()) {
					//Round upward by one float step so five kills reach exactly one level of ID.
					float progress = Math.nextUp(0.2f);
					Item ring = hero.belongings.ring();
					if (ring != null) ring.onHeroGainExp(progress, hero);
					Item misc = hero.belongings.misc();
					if (misc instanceof Ring) misc.onHeroGainExp(progress, hero);
				}

				if (hero.subClass.is(HeroSubClass.MONK)){
					Buff.affect(hero, MonkEnergy.class).gainEnergy(this);
				}
				if (hero.subClass.is(HeroSubClass.NINJA_MASTER)){
					Buff.affect(hero, Ninja_Energy.class).gainEnergy(this);
				}
			}
		}
	}
	
	@Override
	public void die( Object cause ) {
		if (preventMeditationDeath(cause)) return;
		if (MeditationEncounter.karmaExecution(this)) {
			// Still use the normal combat death lifecycle, without mob-specific revival or loot.
			super.die(cause);
			return;
		}
		int mlvl=maxLvl;
		if(hero!=null && hero.hasTalent(Talent.FAST_BREAK)){
			mlvl+=hero.pointsInTalent(Talent.FAST_BREAK)+1;
		}

		if(hero.pointsNegative(Talent.UNABLE_REST)>0 && buff(Talent.UableRest.class)==null  && (this.properties().contains(UNDEAD) || this.properties().contains(DEMONIC) )
				&& !this.properties().contains(BOSS) && !(this instanceof Ghoul) && cause != Chasm.class){
			this.HP=1;
			if (cause == Chasm.class){
				Buff.affect(this, Levitation.class,3f);
			}
			Buff.affect(this,Talent.UableRest.class);
			if(hero.pointsNegative(Talent.UNABLE_REST)==2){
				Buff.affect(this, Barrier.class).setShield(HT/2);
			}
			return;
		}


		if(!this.buffs(Resurrection.REsurrection.class).isEmpty() && !this.properties().contains(BOSS) && !this.properties().contains(BOSS_MINION) && cause != Chasm.class){
			Buff b=this.buff(Resurrection.REsurrection.class);
			b.detach();
			this.HP=this.HT;
			if(hero != null && hero.pointsInTalent(Talent.RESURRECTION)==3){
				Buff.affect(this, Bless.class,20);
			}
			return;
		}
		if(!this.buffs(ChampionEnemy.Holy.class).isEmpty() && cause != Chasm.class){
			this.HP=Math.max(this.HT/4,1);
			Buff.affect(this, Invulnerability.class,5);
			Buff b = this.buff(ChampionEnemy.Holy.class);
			b.detach();
			return;
		}

		if (Necronomicon.resolveSoulBoundDeath(this, cause)
				== Necronomicon.SoulBoundDeathResult.INTERCEPTED_DEATH) {
			return;
		}

		if (cause == Chasm.class){
			//50% chance to round up, 50% to round down
			if (EXP % 2 == 1) EXP += Random.Int(2);
			EXP /= 2;
		}
		if(hero != null && hero.hasTalent(Talent.RETURNING_HONOR)){
			EXP+=(int)(EXP*0.25*hero.pointsInTalent(Talent.RETURNING_HONOR));
		}

		if (alignment == Alignment.ENEMY){
			if (buff(Trap.HazardAssistTracker.class) != null){
				Statistics.hazardAssistedKills++;
				Badges.validateHazardAssists();
			}
			AgentMinRewardTracker.onEnemyKilled(this, cause);
			Talent.onEmenyDie(this,cause);
			resolveLootDrops();
		}
		if(hero != null && hero.pointsInTalent(Talent.ZHUOJUN_BUTCHER)>Random.Int(10) && this.properties().isEmpty() && (!(this instanceof NPC) && hero.lvl <= mlvl + 2)){
			Dungeon.level.drop(new MysteryMeat(),pos).sprite.drop(pos);
		}
		if(hero != null && hero.hasTalent(Talent.INSTANT_REFINING) && hero.pointsInTalent(Talent.INSTANT_REFINING)+1>Random.Int(5) &&
				buff(AllyBuff.class)==null && this.alignment== Alignment.ENEMY  && hero.lvl <= mlvl + 2){
			Dungeon.energy+=1;
			hero.sprite.showStatusWithIcon( 0x44CCFF, Integer.toString(1), FloatingText.ENERGY );
		}
		if (hero != null && hero.isAlive() && !Dungeon.level.heroFOV[pos] ) {
			GLog.i( Messages.get(this, "died") );
			if(hero.hasTalent(Talent.POWERFUL_CALCULATIONS)){
                hero.heal(hero.pointsInTalent(Talent.POWERFUL_CALCULATIONS));
			}
		}
		Talent.onMobDie(this,cause);
		boolean soulMarked = buff(SoulMark.class) != null;
		boolean saleself = buff(SalesContract.SaleSelf.class) != null;
		boolean erodingSoul = ErodingSoul.shouldRaise(this);


		super.die( cause );
		if (erodingSoul){
			ErodingSoul.raiseWraith(this);
		}
		if (!(this instanceof Wraith)
				&& soulMarked
				&& hero != null
				&& Random.Float() < (0.4f* hero.pointsInTalent(Talent.NECROMANCERS_MINIONS)/3f)){
			Wraith w = Wraith.spawnAt(pos, Wraith.class);
			if (w != null) {
				Buff.affect(w, Corruption.class);
				if (Dungeon.level.heroFOV[pos]) {
					CellEmitter.get(pos).burst(ShadowParticle.CURSE, 6);
					Sample.INSTANCE.play(Assets.Sounds.CURSED);
				}
			}
		}
		if (hero!=null && hero.hasTalent(Talent.SOUL_CONTRACT) && !(this instanceof SalesContract.WorkerWraith)
		&& saleself){

			Wraith w = SalesContract.WorkerWraith.spawnAt(pos, SalesContract.WorkerWraith.class);
			if (w != null) {
				Dungeon.gold+= 100;
				Statistics.goldCollected += 100;
				Badges.validateGoldCollected();
				hero.sprite.showStatusWithIcon( CharSprite.NEUTRAL, Integer.toString(100), FloatingText.GOLD );
				if (hero.pointsInTalent(Talent.SOUL_CONTRACT)>1){
					Buff.affect(w, SalesContract.SaleSelf.class);
				}else{
					Buff.affect(w, Corruption.class);
				}
				if (hero.pointsInTalent(Talent.SOUL_CONTRACT)>2){
					ChampionEnemy.rollGiveChampion(w);
				}
				if (hero.pointsInTalent(Talent.SOUL_CONTRACT)>3){
					w.HT=this.HT;
					w.HP=w.HT;
				}


				if (Dungeon.level.heroFOV[pos]) {
					CellEmitter.get(pos).burst(ShadowParticle.CURSE, 6);
					Sample.INSTANCE.play(Assets.Sounds.CURSED);
				}
			}
		}


		if (!(this instanceof Wraith) && Dungeon.level.water[this.pos]
				&& hero != null
				&& hero.hasTalent(Talent.WATER_GHOST) && Random.Int(5)==1){
			Wraith w = Wraith.spawnAt(pos, Wraith.class);
			if(w!=null){
				if(hero.pointsInTalent(Talent.WATER_GHOST)>1){
					Buff.affect(w, Corruption.class);
				}else{
					Buff.affect(w, Amok.class,5);
				}
				if (Dungeon.level.heroFOV[pos]) {
					CellEmitter.get(pos).burst(ShadowParticle.CURSE, 6);
					Sample.INSTANCE.play(Assets.Sounds.CURSED);
				}
			}
		}


	}

	/** Removes a mob through base lifecycle cleanup, bypassing subclass reward hooks. */
	@Override
	protected void destroyForRewardFreeDeath() {
		super.destroy();
		if (Dungeon.level != null) Dungeon.level.mobs.remove(this);

		Hero currentHero = hero;
		refreshVisionAfterRemoval(currentHero);
	}

	public float lootChance(){
		return adjustedLootChance(lootChance);
	}

	/** Removes a mob without applying normal death rewards or kill-side effects. */
	public void destroyWithoutRewards() {
		if (preventMeditationDeath(null)) return;
		super.destroy();
		if (Dungeon.level != null) {
			Dungeon.level.mobs.remove(this);
		}
		refreshVisionAfterRemoval(hero);
		if (sprite != null) {
			sprite.killAndErase();
		}
	}

	private void refreshVisionAfterRemoval(Hero currentHero) {
		if (currentHero == null || Dungeon.level == null) return;
		boolean droneVision = this instanceof AuxiliaryDrone.ScoutDrone
				|| (this instanceof AuxiliaryDrone && Dungeon.droneVison
				&& currentHero.subClass.is(HeroSubClass.AU400)
				&& currentHero.hasTalent(Talent.HELLO_WORLD));
		if (currentHero.hasBuffOfType(MindVision.class) || droneVision) {
			Dungeon.observe();
			if (droneVision) {
				GameScene.updateFog();
			} else {
				GameScene.updateFog(pos, 2);
			}
		}
	}

	protected float adjustedLootChance(float baseChance){
		float lootChance = baseChance;

		float dropBonus = RingOfWealth.dropChanceMultiplier( hero );

		if (hero == null) {
			dropBonus += ShardOfOblivion.lootChanceMultiplier()-1f;
			return lootChance * dropBonus;
		}

		Talent.BountyHunterTracker bhTracker = hero.buff(Talent.BountyHunterTracker.class);
		if (bhTracker != null){
			Preparation prep = hero.buff(Preparation.class);
			if (prep != null){
				// 2/4/8/16% per prep level, multiplied by talent points
				float bhBonus = 0.02f * (float)Math.pow(2, prep.attackLevel()-1);
				bhBonus *= hero.pointsInTalent(Talent.BOUNTY_HUNTER);
				dropBonus += bhBonus;
			}
		}

		dropBonus += ShardOfOblivion.lootChanceMultiplier()-1f;

		return lootChance * dropBonus;
	}

	/** Gate loot before dispatching to template overrides, which can have guaranteed drops. */
	public final void resolveLootDrops() {
		if (isWarBattleMinion()) dropCarriedItem();
		else rollToDropLoot();
	}

	/** Returns an actual stolen item rather than generating loot. */
	protected void dropCarriedItem() { }

	public void rollToDropLoot(){
		if (isWarBattleMinion() || MyriadEcho.isMarked(this)) return;
		if (com.shatteredpixel.shatteredpixeldungeon.actors.buffs.returnboss.BlacksmithOwned.encounterId(this) != 0) return;
		int mlvl=maxLvl;
		if(hero!=null && hero.hasTalent(Talent.FAST_BREAK)){
			mlvl+=hero.pointsInTalent(Talent.FAST_BREAK)+1;
		}
		if (hero.lvl > mlvl+2 && !Dungeon.isChallenged(Challenges.RED_ENVELOPE)) {
			if (RingOfWealth.usesSideAreaLootRules()) rollWealthBonus();
			return;
		}

		MasterThievesArmband.StolenTracker stolen = buff(MasterThievesArmband.StolenTracker.class);
		if (stolen == null || !stolen.itemWasStolen()) {

			if(Dungeon.isChallenged(Challenges.RED_ENVELOPE) && loot != DwarfToken.class){
				Item loot = new RedEnvelope();
				Dungeon.level.drop(loot, pos).sprite.drop();

			}else if (Random.Float() < lootChance() ) {
				for (Item loot : createLootDrops()) {
					if (loot != null) {
						Dungeon.level.drop(loot, pos).sprite.drop();
					}
				}
			}
		}

		if (buff(ChampionEnemy.RandomMiniBoss.class) != null && canDropRandomMiniBossLoot()) {
			Item loot;
			switch (Random.Int(3)) {
				case 0:
				default:
					loot = Generator.random(Generator.Category.WEAPON);
					break;
				case 1:
					loot = Generator.random(Generator.Category.MISSILE);
					break;
				case 2:
					loot = Generator.random(Generator.Category.ARMOR);
					break;
			}
			if (loot != null) {
				loot.level(Random.Int(4));
				loot.cursed = false;
				loot.cursedKnown = true;
				Dungeon.level.drop(loot, pos).sprite.drop();
			}
		}

		rollWealthBonus();


		//lucky enchant logic
		if (buff(Lucky.LuckProc.class) != null){
			Dungeon.level.drop(buff(Lucky.LuckProc.class).genLoot(), pos).sprite.drop();
			Lucky.showFlare(sprite);
		}

		//soul eater talent
		if (buff(SoulMark.class) != null &&
				hero != null &&
				Random.Int(10) < hero.pointsInTalent(Talent.SOUL_EATER)){
			Talent.onFoodEaten(hero, 0, null);
		}

	}

	private void rollWealthBonus() {
		int rolls = 1;
		if (properties.contains(Property.BOSS)) rolls = 15;
		else if (properties.contains(Property.MINIBOSS)) rolls = 5;
		ArrayList<Item> bonus = RingOfWealth.tryForBonusDrop(hero, rolls);
		if (bonus != null && !bonus.isEmpty()) {
			for (Item item : bonus) Dungeon.level.drop(item, pos).sprite.drop();
			RingOfWealth.showFlareForBonusDrop(sprite);
		}
	}

	protected boolean canDropRandomMiniBossLoot() {
		return true;
	}

	protected Object loot = null;
	protected float lootChance = 0;

	@SuppressWarnings("unchecked")
	public Item createLoot() {
		Item item;
		if (loot instanceof Generator.Category) {

			item = Generator.randomUsingDefaults( (Generator.Category)loot );

		} else if (loot instanceof Class<?>) {

			if (ExoticPotion.regToExo.containsKey(loot)){
				if (Random.Float() < ExoticCrystals.consumableExoticChance()){
					return Generator.random(ExoticPotion.regToExo.get(loot));
				}
			} else if (ExoticScroll.regToExo.containsKey(loot)){
				if (Random.Float() < ExoticCrystals.consumableExoticChance()){
					return Generator.random(ExoticScroll.regToExo.get(loot));
				}
			}

			item = Generator.random( (Class<? extends Item>)loot );

		} else {

			item = (Item)loot;

		}
		/*
		if(Dungeon.isChallenged(Challenges.RED_ENVELOPE)){
			item=new RedEnvelope();
		}

		 */
		return item;
	}

	protected ArrayList<Item> createLootDrops() {
		ArrayList<Item> drops = new ArrayList<>(1);
		Item item = createLoot();
		if (item != null) {
			drops.add(item);
		}
		return drops;
	}

	//how many mobs this one should count as when determining spawning totals
	public float spawningWeight(){
		return 1;
	}

	public boolean reset() {
		return false;
	}

	public void beckon( int cell ) {

		notice();

		if (state != HUNTING && state != FLEEING) {
			state = WANDERING;
		}
		target = cell;
	}

	public String description() {
		return Messages.get(this, "desc");
	}

	public String info(){
		String desc = description();

		for (Buff b : buffs(ChampionEnemy.class)){
			desc += "\n\n_" + Messages.titleCase(b.name()) + "_\n" + b.desc();
		}

		return desc;
	}

	public void notice() {
		sprite.showAlert();
	}

	public void yell( String str ) {
		GLog.newLine();
		GLog.i( yellLogPrefix() + "%s: \"%s\" ", Messages.titleCase(name()), str );
	}

	protected String yellLogPrefix() {
		return GLog.NEGATIVE;
	}

	//some mobs have an associated landmark entry, which is added when the hero sees them
	//mobs may also remove this landmark in some cases, such as when a quest is complete or they die
	public Notes.Landmark landmark(){
		return null;
	}

	public interface AiState {
		boolean act( boolean enemyInFOV, boolean justAlerted );
	}

	protected class Sleeping implements AiState {

		public static final String TAG	= "SLEEPING";

		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {

			//debuffs cause mobs to wake as well
			for (Buff b : buffs()){
				if (b.type == Buff.buffType.NEGATIVE){
					awaken(enemyInFOV);
					if (state == SLEEPING){
						spend(TICK); //wait if we can't wake up for some reason
					}
					return true;
				}
			}

			//Neutral NPCs only wake from explicit interaction or other forced state changes.
			if (alignment != Alignment.NEUTRAL) {
				//can be awoken by the least stealthy hostile present, not necessarily just our target
				float highestChance = 0f;
				Char closestHostile = null;

				for (Char ch : Actor.chars()){
					if (canSeeTarget(ch) && ch.alignment != alignment && ch.alignment != Alignment.NEUTRAL){
						int distance = distance(ch);
						boolean silentSteps = false;
						//silent steps rogue talent, which also applies to rogue's shadow clone
						if ((ch instanceof Hero || ch instanceof ShadowClone.ShadowAlly)
								&& Dungeon.hero != null && Dungeon.hero.hasTalent(Talent.SILENT_STEPS)){
							silentSteps = distance >= 4 - Dungeon.hero.pointsInTalent(Talent.SILENT_STEPS);
						}
						//flying characters are naturally stealthy
						boolean flying = ch.flying && distance >= 2;
						float bestChance = sleepingDetectionChanceAtDistance(
								distance, detectionChance(ch), silentSteps, flying);
						if (shouldReplaceSleepingThreat(bestChance, highestChance)){
							highestChance = bestChance;
							closestHostile = ch;
						}
					}
				}

				if (closestHostile != null && Random.Float() < highestChance) {
					enemy = closestHostile;
					awaken(true);
					if (state == SLEEPING){
						spend(TICK); //wait if we can't wake up for some reason
					}
					return true;
				}
			}
			enemySeen = false;
			spend( TICK );

			return true;
		}

		//chance is 1 in (distance + stealth)
		protected float detectionChance( Char enemy ){
			return 1 / (distance( enemy ) + enemy.stealth());
		}

		protected void awaken( boolean enemyInFOV ){
			if (enemyInFOV) {
				enemySeen = true;
				notice();
				state = HUNTING;
				target = enemy.pos;
			} else {
				notice();
				state = WANDERING;
				target = Dungeon.level.randomDestination( Mob.this );
			}
			if(hero!=null && hero.pointsNegative(Talent.JUMP_FACE_SILICONE)>0){
				Buff.affect(Mob.this, Swiftthistle.TimeBubble.class).reset1(hero.pointsNegative(Talent.JUMP_FACE_SILICONE));
			}

			if (alignment == Alignment.ENEMY && Dungeon.isChallenged(Challenges.SWARM_INTELLIGENCE)) {
				int distance = 8;
				if(Dungeon.isChallenged(Challenges.HARSH_ENVIRONMENT)){
					distance *= 2;
				}
				for (Mob mob : Dungeon.level.mobs) {
					if (mob.paralysed <= 0
							&& Dungeon.level.distance(pos, mob.pos) <= distance && mob.alignment != Char.Alignment.ALLY
							&& mob.state != mob.HUNTING && !(hero != null && hero.hasTalent(Talent.NO_MORE_MOB) && Random.Int(2)==1)) {
						if(hero != null && hero.pointsInTalent(Talent.NO_MORE_MOB)>1){
							state = WANDERING;
						}else{
							mob.beckon(target);
						}

						if(Dungeon.isChallenged(Challenges.EXTREME_ENVIRONMENT)){
							Buff.affect(mob,Adrenaline.class,5);
						}

					}
				}
			}
			spend(TIME_TO_WAKE_UP);
		}
	}

	static float sleepingDetectionChanceAtDistance(int distance, float calculatedChance,
			boolean silentSteps, boolean flying) {
		if (silentSteps || flying) {
			return 0f;
		}
		return Math.max(0f, Math.min(1f, calculatedChance));
	}

	static boolean shouldReplaceSleepingThreat(float candidateChance, float currentChance) {
		return candidateChance > currentChance;
	}

	protected class Wandering implements AiState {

		public static final String TAG	= "WANDERING";

		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			if (enemyInFOV && (justAlerted || Random.Float() < detectionChance(enemy))) {

				return noticeEnemy();

			} else {

				return continueWandering();

			}
		}

		//chance is 1 in (distance/2 + stealth)
		protected float detectionChance( Char enemy ){
			return 1 / (distance( enemy ) / 2f + enemy.stealth());
		}

		protected boolean noticeEnemy(){
			enemySeen = true;

			notice();
			alerted = true;
			state = HUNTING;
			target = enemy.pos;

			if (alignment == Alignment.ENEMY && Dungeon.isChallenged( Challenges.SWARM_INTELLIGENCE )) {
				for (Mob mob : Dungeon.level.mobs) {
					if (mob.paralysed <= 0
							&& Dungeon.level.distance(pos, mob.pos) <= 8
							&& mob.state != mob.HUNTING) {
						mob.beckon( target );
					}
				}
			}

			return true;
		}

		protected boolean continueWandering(){
			enemySeen = false;

			int oldPos = pos;
			boolean wasFlying = flying;
			if (target != -1 && moveWithSeparateAnimation(false)) {
				spendOrdinaryMovement(oldPos, wasFlying);
				return moveSprite( oldPos, pos );
			} else {
				target = randomDestination();
				spend( TICK );
			}

			return true;
		}

		protected int randomDestination(){
			return Dungeon.level.randomDestination( Mob.this );
		}

	}

	//we keep a list of characters we were recently hit by, so we can switch targets if needed
	protected ArrayList<Char> recentlyAttackedBy = new ArrayList<>();

	protected class Hunting implements AiState {

		public static final String TAG	= "HUNTING";

		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			enemySeen = enemyInFOV;
			if (enemyInFOV && !isCharmedBy( enemy ) && canAttack( enemy )) {

				recentlyAttackedBy.clear();
				target = enemy.pos;
				return doAttack( enemy );

			} else {

				//if we cannot attack our target, but were hit by something else that
				// is visible and attackable or closer, swap targets
				if (handleRecentAttackers()){
					return act( true, justAlerted );
				}

				if (enemyInFOV) {
					target = enemy.pos;
				} else if (enemy == null) {
					sprite.showLost();
					state = WANDERING;
					target = ((Mob.Wandering)WANDERING).randomDestination();
					spend( TICK );
					return true;
				}
                //GLog.i(enemy.name());

				int oldPos = pos;
				boolean wasFlying = flying;
				if (target != -1 && moveWithSeparateAnimation(false)) {

					spendOrdinaryMovement(oldPos, wasFlying);
					return moveSprite( oldPos,  pos );

				} else {

					return handleUnreachableTarget(enemyInFOV, justAlerted);
				}
			}
		}

		protected boolean handleRecentAttackers(){
			boolean swapped = false;
			if (!recentlyAttackedBy.isEmpty()){
				for (Char ch : recentlyAttackedBy){
					if (ch != null && ch.isActive() && Actor.chars().contains(ch) && Actor.isHostile(Mob.this, ch) && canSeeTarget(ch) && !isCharmedBy(ch)) {
						if (canAttack(ch) || enemy == null || Dungeon.level.distance(pos, ch.pos) < Dungeon.level.distance(pos, enemy.pos)) {
							enemy = ch;
							target = ch.pos;
							swapped = true;
						}
					}
				}
				recentlyAttackedBy.clear();
			}
			return swapped;
		}

		//prevents rare infinite loop cases
		protected boolean recursing = false;

		//Try to switch targets to another enemy that is closer or reachable
		//unless we have already done that and still can't move toward them, then move on.
		protected boolean handleUnreachableTarget(boolean enemyInFOV, boolean justAlerted){
			if (enemy != null && justAlerted && !enemyInFOV && hasProp(Mob.this, Property.LARGE)
					&& buff(Vertigo.class) == null && Dungeon.level.insideMap(enemy.pos)) {
				Level level = Dungeon.level;
				PathFinder.buildDistanceMap(enemy.pos, level.passable, 8);
				int oldPos = pos;
				boolean wasFlying = flying;
				for (int offset : PathFinder.NEIGHBOURS8) {
					int step = oldPos + offset;
					if (level.insideMap(step) && level.openSpace[step] && PathFinder.distance[step] != Integer.MAX_VALUE
							&& PathFinder.distance[step] <= PathFinder.distance[oldPos] && getCloser(step)) {
						spendOrdinaryMovement(oldPos, wasFlying);
						return moveSprite(oldPos, pos);
					}
				}
			}

			if (!recursing) {
				Char oldEnemy = enemy;
				enemy = null;
				enemy = admittedEnemy();
				if (enemy != null && enemy != oldEnemy) {
					recursing = true;
					boolean result = act(enemyInFOV, justAlerted);
					recursing = false;
					return result;
				}
			}

			spend( TICK );
			if (!enemyInFOV) {
				sprite.showLost();
				state = WANDERING;
				target = ((Mob.Wandering)WANDERING).randomDestination();
			}
			return true;
		}
	}

	//essentially a more aggressive version of wandering, where target pos is updated like hunting
	//not currently used directly by mobs outside of the vault, which also add more behaviour here
	protected class Investigating extends Wandering {

		public static final String TAG	= "INVESTIGATING";

		@Override
		public boolean act(boolean enemyInFOV, boolean justAlerted) {
			if (enemyInFOV){
				target = enemy.pos;
			} else {
				//we lose our target BEFORE reaching their last known position
				if (Dungeon.level.distance(pos, target) <= 1){
					sprite.showLost();
					state = WANDERING;
					target = ((Mob.Wandering)WANDERING).randomDestination();
					spend( TICK );
					return true;
				}
			}
			return super.act(enemyInFOV, justAlerted);
		}

		//same detection chance as wandering

	}

	protected class Fleeing implements AiState {

		public static final String TAG	= "FLEEING";

		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			enemySeen = enemyInFOV;
			//triggers escape logic when 0-dist rolls a 6 or greater.
			if (enemy == null || !enemyInFOV && 1 + Random.Int(Dungeon.level.distance(pos, target)) >= 6){
				escaped();
				if (state != FLEEING){
					spend( TICK );
					return true;
				}

			//if enemy isn't in FOV, keep running from their previous position.
			} else if (enemyInFOV) {
				target = enemy.pos;
			}

			int oldPos = pos;
			boolean wasFlying = flying;
			if (target != -1 && moveWithSeparateAnimation(true)) {

				spendOrdinaryMovement(oldPos, wasFlying);
				return moveSprite( oldPos, pos );

			} else {

				spend( TICK );
				nowhereToRun();

				return true;
			}
		}

		protected void escaped(){
			//does nothing by default, some enemies have special logic for this
		}

		//enemies will turn and fight if they have nowhere to run and aren't affect by terror
		protected void nowhereToRun() {
			if (buff( Terror.class ) == null && buff( Dread.class ) == null) {
				stopFleeing(Mob.class);
			}
		}
	}

	protected class Passive implements AiState {

		public static final String TAG	= "PASSIVE";

		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			enemySeen = enemyInFOV;
			spend( TICK );
			return true;
		}
	}


	// *** Alternative investigating, wandering, and sleeping behaviour for stealth gameplay ***
	// Currently exclusively used in the dwarven vault

	//swaps AI logic for stealth gameplay.
	// This is persisted over save/load, mobs with custom AI logic may need to override this
	public void activateStealthGameplayBehaviour(){
		if (!usingStealthGamePlay) {
			usingStealthGamePlay = true;
			AiState oldInvestigate = INVESTIGATING;
			INVESTIGATING = new StealthGameplayInvestigating();
			if (state == oldInvestigate) {
				state = INVESTIGATING;
			}

			AiState oldWander = WANDERING;
			WANDERING = new StealthGameplayWandering();
			if (state == oldWander) {
				state = WANDERING;
			}

			AiState oldSleep = SLEEPING;
			SLEEPING = new StealthGameplaySleeping();
			if (state == oldSleep){
				state = SLEEPING;
			}
		}
	}

	private boolean usingStealthGamePlay;
	private int stealthPreviousPos = -1;
	private CharSprite movementShadow;
	private AlphaTweener shadowFade;

	/** Retained for upstream content that uses the original spelling. */
	public void activateSteathGameplayBehaviour() {
		activateStealthGameplayBehaviour();
	}

	@Override
	public void move(int step, boolean travelling) {
		int oldPos = pos;
		super.move(step, travelling);
		if (usingStealthGamePlay) {
			stealthPreviousPos = travelling && oldPos != pos && Dungeon.level.adjacent(oldPos, pos) ? oldPos : -1;
			if (travelling && oldPos != pos && sprite != null && !sprite.visible
					&& Dungeon.hero != null && Dungeon.level.distance(pos, Dungeon.hero.pos) <= 6) {
				if (!Dungeon.level.visited[pos] && !Dungeon.level.mapped[pos]) {
					PathFinder.buildDistanceMap(Dungeon.hero.pos, Dungeon.level.passable, 6);
					if (PathFinder.distance[pos] != Integer.MAX_VALUE) {
						Dungeon.level.visited[pos] = true;
						GameScene.updateFog(pos, 1);
					}
				}
				if (movementShadow == null || movementShadow.parent == null) {
					movementShadow = sprite();
					sprite.parent.add(movementShadow);
				}
				movementShadow.point(DungeonTilemap.raisedTileCenterToWorld(oldPos));
				movementShadow.x -= movementShadow.width()/2f;
				movementShadow.y -= movementShadow.height()/2f;
				movementShadow.move(oldPos, pos);
				movementShadow.alpha(sprite.alpha());
				if (shadowFade == null) {
					shadowFade = new AlphaTweener(movementShadow, 0, 1) {
						@Override
						protected void updateValues(float progress) {
							if (sprite.visible) elapsed = progress = 1;
							progress = (float)Math.pow(progress, 2);
							super.updateValues(progress);
						}

						@Override
						protected void onComplete() {
							shadowFade = null;
						}
					};
					sprite.parent.add(shadowFade);
				} else {
					shadowFade.elapsed = 0;
				}
			}
		}
	}

	static float stealthAngleDifference(float first, float second) {
		float difference = Math.abs((first - second) % 360f);
		return Math.min(difference, 360f - difference);
	}

	//detection chance is lower on the first turn of investigating
	private int investigatingTurns;

	protected class StealthGameplayInvestigating extends Investigating {

		@Override
		public boolean act(boolean enemyInFOV, boolean justAlerted) {
			if (enemyInFOV){
				investigatingTurns++;
			} else {
				investigatingTurns = 0;
			}
			return super.act(enemyInFOV, justAlerted);
		}

		@Override
		//chance is 1 in (distance/2 + stealth) at base (classic wandering), but reduced if enemy was only just seen
		protected float detectionChance( Char enemy ){
			float chance = 1 / (distance( enemy ) / 2f + enemy.stealth());
			if (investigatingTurns == 1 && chance <= 1){
				chance = Math.max(0, chance - 0.33f);
			}
			return chance;
		}
	}

	public void setupStealthGameplayWanderPositions(int[] wanderPositions, int startingIdx){
		this.wanderPositions = wanderPositions == null || wanderPositions.length == 0
				? new int[]{pos} : wanderPositions.clone();
		wanderPosIdx = Math.floorMod(startingIdx, this.wanderPositions.length);
	}

	//in stealth gameplay mobs wander to more consistent pre-determined locations
	private int wanderPosIdx = 0;
	private int[] wanderPositions;

	protected class StealthGameplayWandering extends Wandering {

		@Override
		public boolean act(boolean enemyInFOV, boolean justAlerted) {
			return super.act(enemyInFOV, justAlerted);
		}

		@Override
		protected float detectionChance( Char enemy ){
			//defaults to 1 in (distance + stealth) (classic sleeping detection)
			if (!Dungeon.level.adjacent(pos, stealthPreviousPos)){
				return 1 / (distance( enemy ) + enemy.stealth());
			}

			float movementDir = PointF.angle(Dungeon.level.cellToPoint(stealthPreviousPos), Dungeon.level.cellToPoint(pos))/PointF.G2R;;
			float enemyDir = PointF.angle(Dungeon.level.cellToPoint(pos), Dungeon.level.cellToPoint(enemy.pos))/PointF.G2R;
			//classic wandering detection if enemy is touching a 75 degree cone of vision and within 6 tiles
			if (stealthAngleDifference(enemyDir, movementDir) <= 37.5f && Dungeon.level.distance(pos, enemy.pos) <= 6){
				return 1 / (distance( enemy ) / 2f + enemy.stealth());
			//classic sleeping (i.e. default) detection if enemy is touching a 150 degree vision cone
			} else if (stealthAngleDifference(enemyDir, movementDir) <= 75f){
				return 1 / (distance( enemy ) + enemy.stealth());
			//otherwise uses very low chance detection (1/8 at 2 tiles, 0% at 3+)
			} else {
				float chance = 1 / (float)Math.pow((distance( enemy ) + enemy.stealth()), 3);
				if (chance < 0.1f){
					return 0;
				} else {
					return chance;
				}
			}
		}

		@Override
		protected boolean noticeEnemy() {
			enemySeen = true;
			target = enemy.pos;
			alerted = false;
			state = INVESTIGATING;
			investigatingTurns = 0;
			if (sprite != null) sprite.showInvestigate();
			spend(TICK);
			//hero must know if they are detected
			if (Dungeon.hero != null && !Dungeon.level.heroFOV[pos]){
				Buff.affect(Dungeon.hero, TalismanOfForesight.CharAwareness.class, 1f).charID = id();
			}
			return true;
		}

		@Override
		protected int randomDestination() {
			//stay still by default if given no other wandering behaviour
			if (wanderPositions == null){
				wanderPositions = new int[1];
				wanderPositions[0] = pos;
			}

			int wanderPos = wanderPositions[wanderPosIdx];
			if (wanderPos == pos) {
				if (wanderPositions.length > 1) {
					wanderPosIdx++;
					if (wanderPosIdx == wanderPositions.length) {
						wanderPosIdx = 0;
					}
					wanderPos = wanderPositions[wanderPosIdx];
				} else {
					//reset this, representing the mob looking around in place
					stealthPreviousPos = pos;
					if (sprite != null) sprite.idle();
				}
			}
			return wanderPos;
		}
	}

	protected class StealthGameplaySleeping extends Sleeping {

		@Override
		public boolean act(boolean enemyInFOV, boolean justAlerted) {
			//stay still by default if given no other wandering behaviour
			if (wanderPositions == null){
				wanderPositions = new int[1];
				wanderPositions[0] = pos;
			}
			return super.act(enemyInFOV, justAlerted);
		}

		protected void awaken(boolean enemyInFOV) {
			if (!enemyInFOV) {
				enemySeen = false;
				state = WANDERING;
				target = ((Wandering)WANDERING).randomDestination();
				spend(TIME_TO_WAKE_UP);
				return;
			}
			enemySeen = true;
			target = enemy.pos;
			spend(TIME_TO_WAKE_UP);
			{
				alerted = false;
				state = INVESTIGATING;
				investigatingTurns = 0;
				if (sprite != null) sprite.showInvestigate();
				//hero must know if they are detected
				if (Dungeon.hero != null && !Dungeon.level.heroFOV[pos]){
					Buff.affect(Dungeon.hero, TalismanOfForesight.CharAwareness.class, 1f).charID = id();
				}
			}
		}

		//chance is 1 in (distance + stealth)^2
		//set to 0 if below 10% (usually happens at 4+ distance)
		@Override
		protected float detectionChance( Char enemy ){
			float chance = 1 / (float)Math.pow((distance( enemy ) + enemy.stealth()), 2);
			if (chance < 0.1f){
				return 0;
			} else {
				return chance;
			}
		}
	}

	private static ArrayList<Mob> heldAllies = new ArrayList<>();
	private static final String HELD_ALLIES = "held_allies";

	public static void storeHeldAllies(Bundle bundle) {
		bundle.put(HELD_ALLIES, heldAllies);
	}

	public static void restoreHeldAllies(Bundle bundle) {
		heldAllies.clear();
		if (!bundle.contains(HELD_ALLIES)) return;
		for (Bundlable stored : bundle.getCollection(HELD_ALLIES)) {
			if (stored instanceof Mob) heldAllies.add((Mob) stored);
		}
	}

	public static void holdAllies( Level level ){
		holdAllies(level, Dungeon.hero.pos);
	}

	public static void holdAlliesForTransition(Level level, int destinationBranch) {
		level.onBeforeLevelLeave();
		if (destinationBranch != Dungeon.branch && destinationBranch == VaultLevel.BRANCH) {
			clearHeldAllies();
			Stasis.releaseHeldAllyForVault(Dungeon.hero);
			return;
		}
		if (level instanceof VaultLevel && destinationBranch != Dungeon.branch) {
			clearHeldAllies();
			Stasis.releaseHeldAllyForVault(Dungeon.hero);
			for (Mob mob : level.mobs.toArray(new Mob[0])) {
				if (mob.alignment != Alignment.ALLY || mob.buff(WarOwned.class) != null
						|| !(mob instanceof DriedRose.GhostHero)) continue;
				boolean preservedRose = false;
				for (Item item : Dungeon.hero.belongings) {
					if (item instanceof DriedRose && ((DriedRose) item).ownsGhost(mob)) {
						preservedRose = true;
						break;
					}
				}
				if (Imp.Quest.pendingReward instanceof DriedRose
						&& ((DriedRose) Imp.Quest.pendingReward).ownsGhost(mob)) preservedRose = true;
				if (preservedRose) {
					((DirectableAlly) mob).clearDefensingPos();
					level.mobs.remove(mob);
					heldAllies.add(mob);
				}
			}
			return;
		}
		holdAlliesAfterDeparture(level, Dungeon.hero.pos);
	}

	public static void holdAllies( Level level, int holdFromPos ){
		level.onBeforeLevelLeave();
		holdAlliesAfterDeparture(level, holdFromPos);
	}

	private static void holdAlliesAfterDeparture(Level level, int holdFromPos) {
		heldAllies.clear();
		for (Mob mob : level.mobs.toArray( new Mob[0] )) {
			if (mob.buff(WarOwned.class) != null || MeditationEncounter.isGuard(mob)) continue;
			//preserve directable allies or empowered intelligent allies no matter where they are
			if (mob instanceof DirectableAlly
				|| (mob.intelligentAlly && PowerOfMany.getPoweredAlly() == mob)) {
				if (mob instanceof DirectableAlly) {
					((DirectableAlly) mob).clearDefensingPos();
				}
				level.mobs.remove( mob );
				heldAllies.add(mob);

			//preserve other intelligent allies if they are near the hero
			} else if (mob.alignment == Alignment.ALLY
					&& mob.intelligentAlly
					&& Dungeon.level.distance(holdFromPos, mob.pos) <= 5){
				level.mobs.remove( mob );
				heldAllies.add(mob);
			}
		}
	}

	public static void restoreAllies( Level level, int pos ){
		restoreAllies(level, pos, -1);
	}

	public static void restoreAllies( Level level, int pos, int gravitatePos ){
		if (!heldAllies.isEmpty()){

			ArrayList<Integer> candidatePositions = new ArrayList<>();
			for (int i : PathFinder.NEIGHBOURS8) {
				if (!Dungeon.level.solid[i+pos] && !Dungeon.level.avoid[i+pos] && level.findMob(i+pos) == null){
					candidatePositions.add(i+pos);
				}
			}

			//gravitate pos sets a preferred location for allies to be closer to
			if (gravitatePos == -1) {
				Collections.shuffle(candidatePositions);
			} else {
				Collections.sort(candidatePositions, new Comparator<Integer>() {
					@Override
					public int compare(Integer t1, Integer t2) {
						return Dungeon.level.distance(gravitatePos, t1) -
								Dungeon.level.distance(gravitatePos, t2);
					}
				});
			}

			//can only have one empowered ally at once, prioritize incoming ally
			if (Stasis.getStasisAlly() != null){
				for (Mob mob : level.mobs.toArray( new Mob[0] )) {
					if (mob.buff(PowerOfMany.PowerBuff.class) != null){
						mob.buff(PowerOfMany.PowerBuff.class).detach();
					}
				}
			}

			for (Mob ally : heldAllies) {

				//can only have one empowered ally at once, prioritize incoming ally
				if (ally.buff(PowerOfMany.PowerBuff.class) != null){
					for (Mob mob : level.mobs.toArray( new Mob[0] )) {
						if (mob.buff(PowerOfMany.PowerBuff.class) != null){
							mob.buff(PowerOfMany.PowerBuff.class).detach();
						}
					}
				}

				level.mobs.add(ally);
				ally.state = ally.WANDERING;

				if (!candidatePositions.isEmpty()){
					ally.pos = candidatePositions.remove(0);
				} else {
					ally.pos = pos;
				}
				if (ally.sprite != null) ally.sprite.place(ally.pos);

				if (ally.fieldOfView == null || ally.fieldOfView.length != level.length()){
					ally.fieldOfView = new boolean[level.length()];
				}
				Dungeon.level.updateFieldOfView( ally, ally.fieldOfView );

			}
		}
		heldAllies.clear();
	}

	public static void clearHeldAllies(){
		heldAllies.clear();
	}
}
