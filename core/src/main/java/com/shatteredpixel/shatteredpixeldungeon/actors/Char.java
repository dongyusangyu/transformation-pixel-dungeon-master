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

package com.shatteredpixel.shatteredpixeldungeon.actors;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.WarCommander;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.TowerBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.MeditationEncounter;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.WarVictory;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control.AgentMinGameplayDiagnostics;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.CorrosiveGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ParalyticGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.StormCloud;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Adrenaline;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ArcaneArmor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barkskin;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Berserk;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Combo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.PlantPower;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChaosMagicFury;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Rime;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corrosion;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corruption;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.DarkHook;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Daze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Doom;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Dread;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Drowsy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FightStance;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FireImbue;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.TargetActTriggerBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FrostImbue;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Fury;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hex;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invulnerability;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LifeLink;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LostInventory;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicalSleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Momentum;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MonkEnergy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ninja_Energy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ooze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Panic;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Preparation;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Reason;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.EtherealBody;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.TowerBoss;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ShieldBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.SkilledParry;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Sleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.SnipersMark;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Speed;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Stamina;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Suffering;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.SwampEntanglement;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Virtue;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.returnboss.GeneCollapse;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.cleric.PowerOfMany;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.duelist.Challenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.friar.HolyPrayer;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.rogue.DeathMark;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.warrior.Endure;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.ally.AuxiliaryDrone;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.AuraOfProtection;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.DivineBody;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.KnightsLance;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.BeamingRay;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.Blade_Star;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.GuidingLight;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.HolyWard;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.LifeLinkSpell;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.ShieldOfLight;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Brute;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CrystalSpire;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM300;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DelayedRockFall;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DwarfKing;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Elemental;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GnollGeomancer;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Necromancer;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.PhantomPiranha;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.RogueBoss;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Tengu;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Wraith;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.YogDzewa;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.YogFist;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.MirrorImage;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.PrismaticImage;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.SlimeMucus;
import com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.AgentMinRewardTracker;
import com.shatteredpixel.shatteredpixeldungeon.custom.buffs.IgnoreArmor;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.ImmortalShieldAffecter;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.BrokenSeal;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.curses.Bulk;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.AntiMagic;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Brimstone;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Viscosity;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Flow;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Obfuscation;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Potential;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Swiftness;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Viscosity;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.InstructionTool;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.PrecognitiveEye;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Shuriken_Box;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TimekeepersHourglass;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfCleansing;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.Pickaxe;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfElements;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfKing;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRetribution;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfChallenge;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfPsionicBlast;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfAggression;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.CatalyticReagent;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TrinketEffects;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.FerretTuft;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.SpearShield;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFireblast;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFrostbinding;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfLightning;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfLivingEarth;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfWarding;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Tatteki;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Crystal;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Blazing;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Corrupting;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Grim;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Kinetic;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Shocking;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Vorpal;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.RitualDagger;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Sickle;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.LuckyCoin;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.tier6.HolyCavalryLance;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.SpeedLance;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.SlimeBall;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.ShockingDart;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Chasm;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Door;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GeyserTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GnollRockfallTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GrimTrap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Languages;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Earthroot;
import com.shatteredpixel.shatteredpixeldungeon.plants.Swiftthistle;
import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.extraction.mobs.ChronoSuccubus;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator1;
import com.shatteredpixel.shatteredpixeldungeon.ui.TargetHealthIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.LinkedHashSet;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.AuraOfProtection;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.BeamingRay;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.GuidingLight;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.LifeLinkSpell;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.ShieldOfLight;

public abstract class Char extends Actor {

	/** Optional, composable damage scaling used by persistent combat states. */
	public interface DamageMultiplier {
		default float outgoingDamageMultiplier(Object source, DamageTag... tags) { return 1f; }
		default float incomingDamageMultiplier(Object source, DamageTag... tags) { return 1f; }
	}

	/** Pure target-side modifiers for forecast damage; never used by real damage resolution. */
	public interface DamagePreviewModifier {
		default float previewDamageInput(float damage, Object source, DamageTag... tags) { return damage; }
		float previewPreShieldDamage(float damage, Object source, DamageTag... tags);
		float previewFinalDamage(float damage, Object source, DamageTag... tags);
	}

	public interface HealingModifier {
		float incomingHealingReduction();
		default void afterIncomingHealing(int requested, int actual) {}
	}

	public interface HealingBlocker {
		boolean blocksIncomingHealing();
	}
	
	public int pos = 0;
	
	public CharSprite sprite;
	
	public int HT;
	public int HP;
	
	protected float baseSpeed	= 1;
	protected PathFinder.Path path;

	public int paralysed	    = 0;
	public boolean rooted		= false;
	public boolean flying		= false;
	public int invisible		= 0;

	//these are relative to the hero
	public enum Alignment{
		ENEMY,
		ENEMY1,
		ENEMY2,
		ENEMY3,
		ENEMY4,
		NEUTRAL,
		ALLY
	}
	public Alignment alignment;
	
	public int viewDistance	= 8;
	
	public boolean[] fieldOfView = null;
	
	private LinkedHashSet<Buff> buffs = new LinkedHashSet<>();

	final void onScheduledTurnStarted() {
		WarVictory.onTargetTurnStarted(this);
		if (this instanceof Hero && hasBuffOfType(TargetActTriggerBuff.class)) {
			for (TargetActTriggerBuff effect : buffs(TargetActTriggerBuff.class)) effect.onTargetAct();
		}
	}
	
	@Override
	protected boolean act() {
		SwampEntanglement.sync(this, Dungeon.level);
		HolyCavalryLance.syncCharge(this);
		if (fieldOfView == null || fieldOfView.length != Dungeon.level.length()){
			fieldOfView = new boolean[Dungeon.level.length()];
		}
		Dungeon.level.updateFieldOfView( this, fieldOfView );

		//throw any items that are on top of an immovable char
		if (properties().contains(Property.IMMOVABLE)){
			throwItems();
		}
		return false;
	}

	protected void throwItems(){
		Heap heap = Dungeon.level.heaps.get( pos );
		if (heap != null && heap.type == Heap.Type.HEAP
				&& !(heap.peek() instanceof Tengu.BombAbility.BombItem)
				&& !(heap.peek() instanceof Tengu.ShockerAbility.ShockerItem)) {
			ArrayList<Integer> candidates = new ArrayList<>();
			for (int n : PathFinder.NEIGHBOURS8){
				if (Dungeon.level.passable[pos+n]){
					candidates.add(pos+n);
				}
			}
			if (!candidates.isEmpty()){
				Dungeon.level.drop( heap.pickUp(), Random.element(candidates) ).sprite.drop( pos );
			}
		}
	}

	public String name(){
		return Messages.get(this, "name");
	}

	public boolean canInteract(Char c){
		if (Dungeon.level.adjacent( pos, c.pos )){
			return true;
		} else if (c instanceof Hero
				&& alignment == Alignment.ALLY
				&& !hasProp(this, Property.IMMOVABLE)
				&& Dungeon.level.distance(pos, c.pos) <= 2* hero.pointsInTalent(Talent.ALLY_WARP)){
			return true;
		} else {
			return false;
		}
	}
	
	//swaps places by default
	public boolean interact(Char c){

		//don't allow char to swap onto hazard unless they're flying
		//you can swap onto a hazard though, as you're not the one instigating the swap
		if (!Dungeon.level.passable[pos] && !c.flying){
			return true;
		}

		//can't swap into a space without room
		if (properties().contains(Property.LARGE) && !Dungeon.level.openSpace[c.pos]
			|| c.properties().contains(Property.LARGE) && !Dungeon.level.openSpace[pos]){
			return true;
		}

		//we do a little raw position shuffling here so that the characters are never
		// on the same cell when logic such as occupyCell() is triggered
		int oldPos = pos;
		int newPos = c.pos;

		//can't swap or ally warp if either char is immovable
		if (hasProp(this, Property.IMMOVABLE) || hasProp(c, Property.IMMOVABLE)){
			return true;
		}

		//warp instantly with allies in this case
		if (c == hero && hero.hasTalent(Talent.ALLY_WARP)){
			PathFinder.buildDistanceMap(c.pos, BArray.or(Dungeon.level.passable, Dungeon.level.avoid, null));
			if (PathFinder.distance[pos] == Integer.MAX_VALUE){
				return true;
			}
			pos = newPos;
			c.pos = oldPos;
			ScrollOfTeleportation.appear(this, newPos);
			ScrollOfTeleportation.appear(c, oldPos);
			Dungeon.observe();
			GameScene.updateFog();
			return true;
		}

		//can't swap places if one char has restricted movement
		if (paralysed > 0 || c.paralysed > 0 || rooted || c.rooted
				|| buff(Vertigo.class) != null || c.buff(Vertigo.class) != null){
			return true;
		}

		c.pos = oldPos;
		moveSprite( oldPos, newPos );
		move( newPos );

		c.pos = newPos;
		c.sprite.move( newPos, oldPos );
		c.move( oldPos );
		
		c.spend( 1 / c.speed() );

		if (c == hero){
			if (hero.subClass.is(HeroSubClass.FREERUNNER)){
				Buff.affect(hero, Momentum.class).gainStack();
			}

			hero.busy();
		}
		
		return true;
	}
	
	protected boolean moveSprite( int from, int to ) {
		
		if (sprite.isVisible() && sprite.parent != null && (Dungeon.level.heroFOV[from] || Dungeon.level.heroFOV[to])) {
			sprite.move( from, to );
			return true;
		} else {
			sprite.turnTo(from, to);
			sprite.place( to );
			return true;
		}
	}

	public void hitSound( float pitch ){
		KindOfWeapon weapon = primaryWeapon();
		if (!(this instanceof Hero) && weapon instanceof SpeedLance) {
			weapon.hitSound(pitch);
		} else {
			Sample.INSTANCE.play(Assets.Sounds.HIT, 1, pitch);
		}
	}

	public boolean blockSound( float pitch ) {
		return false;
	}
	
	protected static final String POS       = "pos";
	protected static final String TAG_HP    = "HP";
	protected static final String TAG_HT    = "HT";
	protected static final String TAG_SHLD  = "SHLD";
	protected static final String TAG_ALIGNMENT = "alignment";
	protected static final String BUFFS	    = "buffs";
	
	@Override
	public void storeInBundle( Bundle bundle ) {
		
		super.storeInBundle( bundle );
		
		bundle.put( POS, pos );
		bundle.put( TAG_HP, HP );
		bundle.put( TAG_HT, HT );
		if (alignment != null) {
			bundle.put( TAG_ALIGNMENT, alignment );
		}
		bundle.put( BUFFS, buffs() );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		
		super.restoreFromBundle( bundle );
		
		pos = bundle.getInt( POS );
		HP = bundle.getInt( TAG_HP );
		HT = bundle.getInt( TAG_HT );
		if (bundle.contains( TAG_ALIGNMENT )) {
			alignment = bundle.getEnum( TAG_ALIGNMENT, Alignment.class );
		}
		if (alignment == null) {
			alignment = Alignment.ENEMY;
		}
		
		Buff purification = null;
		for (Bundlable b : bundle.getCollection( BUFFS )) {
			if (b != null) {
				if (b instanceof ImmortalShieldAffecter.Purification) {
					purification = (Buff)b;
				} else {
					((Buff)b).attachTo( this );
				}
			}
		}
		if (purification != null) purification.attachTo(this);
	}

	private transient MissileWeapon.CharExecution missileExecution;
	private transient MissileWeapon.CharExecution pendingMissileExecution;
	private transient Char pendingMissileTarget;

	/** One native attack, with a synchronous item binding restored even on nested proc failure. */
	public boolean attackWithMissileExecution(Char enemy, MissileWeapon.CharExecution execution) {
		if (execution == null || !execution.canAttackFrom(this) || enemy == null) return false;
		MissileWeapon.CharExecution previous = missileExecution;
		MissileWeapon.CharExecution previousPending = pendingMissileExecution;
		Char previousTarget = pendingMissileTarget;
		pendingMissileExecution = execution;
		pendingMissileTarget = enemy;
		try {
			return attack(enemy, 1f, 0f, 1f, DamageTag.PHYSICAL, DamageTag.RANGED);
		} finally {
			missileExecution = previous;
			pendingMissileExecution = previousPending;
			pendingMissileTarget = previousTarget;
		}
	}

	final public boolean attack( Char enemy ){
		return attack(enemy, 1f, 0f, 1f, DamageTag.PHYSICAL);
	}
	
	public boolean attack( Char enemy, float dmgMulti, float dmgBonus, float accMulti ) {
		return attack(enemy, dmgMulti, dmgBonus, accMulti, DamageTag.PHYSICAL);
	}

	/** Allows specialized attacks to bypass the accuracy/evasion roll without bypassing defenses. */
	protected boolean attackAlwaysHits(Char enemy, DamageTag... damageTags) {
		return false;
	}

	/** Pure defender query, used only by entrances which already represent an attack delivery. */
	public boolean rejectsAttackDelivery(Char attacker) {
		return false;
	}

	protected int roundAttackDamage(float damage) {
		return Math.round(damage);
	}

	private Crystal.AttackWear crystalAttackWear;

	public boolean attack(Char enemy, float dmgMulti, float dmgBonus, float accMulti,
			DamageTag... damageTags) {
		MissileWeapon.CharExecution previousExecution = missileExecution;
		MissileWeapon.CharExecution entry = pendingMissileExecution;
		Char entryTarget = pendingMissileTarget;
		// Inspect the caller's explicit tags, before Mob supplies a default delivery tag.
		// A pre-super ordinary nested attack must not consume the outer item's entry.
		EnumSet<DamageTag> explicitTags = DamageTag.of(damageTags);
		boolean claim = entry != null && enemy == entryTarget
				&& explicitTags.contains(DamageTag.PHYSICAL) && explicitTags.contains(DamageTag.RANGED);
		missileExecution = claim ? entry : null;
		pendingMissileExecution = null;
		pendingMissileTarget = null;
		try {
			if (enemy == null) return false;
			if (enemy.rejectsAttackDelivery(this)) return false;
			Crystal.AttackWear previous = crystalAttackWear;
			Weapon source = null;
			if (this == Dungeon.hero) {
				KindOfWeapon attacking = ((Hero) this).belongings.attackingWeapon();
				if (attacking instanceof Weapon) source = (Weapon) attacking;
			} else if (this instanceof DriedRose.GhostHero) {
				source = ((DriedRose.GhostHero) this).weapon();
			}
			crystalAttackWear = Crystal.prepareAttack(source, this);
			try {
				return attackWithCrystalContext(enemy, dmgMulti, dmgBonus, accMulti, damageTags);
			} finally {
				crystalAttackWear = previous;
			}
		} finally {
			missileExecution = previousExecution;
			// Restore only an unclaimed outer entry; a consumed entry must stay consumed.
			if (!claim) {
				pendingMissileExecution = entry;
				pendingMissileTarget = entryTarget;
			}
		}
	}

	private boolean attackWithCrystalContext(Char enemy, float dmgMulti, float dmgBonus, float accMulti,
			DamageTag... damageTags) {

		if (enemy == null) return false;

		EnumSet<DamageTag> attackTags = DamageTag.of(damageTags);
		if (!attackTags.contains(DamageTag.PHYSICAL)
				&& !attackTags.contains(DamageTag.MAGICAL)) {
			attackTags.add(DamageTag.PHYSICAL);
		}
		if (attackTags.contains(DamageTag.PHYSICAL)
				&& !attackTags.contains(DamageTag.MELEE)
				&& !attackTags.contains(DamageTag.RANGED)) {
			attackTags.add(physicalAttackDeliveryTag());
		}
		
		boolean bypassDefenses = attackTags.contains(DamageTag.UNAVOIDABLE);
		boolean visibleFight = Dungeon.level.heroFOV[pos] || Dungeon.level.heroFOV[enemy.pos];
		// A bullet plays its own impact sound once if any strike hits.
		boolean playAttackSound = visibleFight && !(this instanceof Hero
				&& ((Hero) this).belongings.thrownWeapon instanceof Tatteki.Tamaru);
		if (enemy.isInvulnerable(getClass())) {

			if (visibleFight) {
				enemy.sprite.showStatus( CharSprite.POSITIVE, Messages.get(this, "invulnerable") );

				if (playAttackSound) Sample.INSTANCE.play(Assets.Sounds.HIT_PARRY, 1f, Random.Float(0.96f, 1.05f));
			}

			return false;

		}

		if (this == Dungeon.hero) WarVictory.armAttackTarget(this, enemy);

		if (attackAlwaysHits(enemy, attackTags.toArray(new DamageTag[0]))
				|| hit(this, enemy, accMulti, attackTags.toArray(new DamageTag[0]))) {
			
			int dr = bypassDefenses || attackTags.contains(DamageTag.NO_ARMOR) ? 0
					: modifyEnemyArmor(enemy, Math.round(enemy.drRoll() * AscensionChallenge.statModifier(enemy)));

			if (attackIgnoresArmor(enemy)) {
				dr = 0;
				attackTags.add(DamageTag.NO_ARMOR);
			}

			//we use a float here briefly so that we don't have to constantly round while
			// potentially applying various multiplier effects
			float dmg;
			Preparation prep = buff(Preparation.class);
			if (prep != null){
				dmg = prep.damageRoll(this);
				if (this == hero && hero.hasTalent(Talent.BOUNTY_HUNTER)) {
					Buff.affect(hero, Talent.BountyHunterTracker.class, 0.0f);
				}
			} else {
				dmg = missileExecution != null ? missileExecution.damageRoll() : damageRoll();
			}


			dmg = dmg*dmgMulti;

			//flat damage bonus is affected by multipliers
			dmg += dmgBonus;

			if (enemy.buff(GuidingLight.Illuminated.class) != null){
				enemy.buff(GuidingLight.Illuminated.class).detach();
				boolean sharedLight = hero != null && hero.pointsInTalent(Talent.ARMED_UPRISING) >= 2
						&& Talent.isArmedUprisingAlly(this)
						&& DamageTag.physicalDelivery(attackTags) != DamageTag.Delivery.NONE;
				if ((this == Dungeon.hero || sharedLight) && Dungeon.hero.hasTalent(Talent.SEARING_LIGHT)){
					dmg += 1 + 2*Dungeon.hero.pointsInTalent(Talent.SEARING_LIGHT);
				}
				if (this != Dungeon.hero && Dungeon.hero.subClass.is(HeroSubClass.PRIEST)){
					enemy.damage(5+Dungeon.hero.lvl, GuidingLight.INSTANCE, DamageTag.MAGICAL);
				}
				if(hero.hasTalent(Talent.HEALATTACK) && this == hero){
					int heal = 3;
					if(hero.pointsInTalent(Talent.HEALATTACK)>1){
						heal =(int)(hero.lvl * 0.3);
					}

					hero.heal(heal);

				}
			}

			Berserk berserk = buff(Berserk.class);
			if (berserk != null) dmg = berserk.damageFactor(dmg);

			if (buff( Fury.class ) != null) {
				dmg *= 1.5f;
			}

			if (buff( PowerOfMany.PowerBuff.class) != null){
				if (buff( BeamingRay.BeamingRayBoost.class) != null
						&& buff( BeamingRay.BeamingRayBoost.class).object == enemy.id()){
					dmg *= 1.3f + 0.05f*Dungeon.hero.pointsInTalent(Talent.BEAMING_RAY);
				} else {
					dmg *= 1.25f;
				}
			}


			for (ChampionEnemy buff : buffs(ChampionEnemy.class)){
				dmg *= buff.meleeDamageFactor();
			}

			dmg *= AscensionChallenge.statModifier(this);
			if (!bypassDefenses) dmg *= DivineBody.damageMultiplier(enemy, this);

			//friendly endure
			Endure.EndureTracker endure = buff(Endure.EndureTracker.class);
			if (endure != null) dmg = endure.damageFactor(dmg);

			//enemy endure
			endure = enemy.buff(Endure.EndureTracker.class);
			if (endure != null){
				dmg = endure.adjustDamageTaken(dmg);
			}

			if (!bypassDefenses && enemy.buff(ScrollOfChallenge.ChallengeArena.class) != null){
				dmg *= 0.67f;
			}

			if (!bypassDefenses && Dungeon.hero.alignment == enemy.alignment
					&& Dungeon.hero.buff(AuraOfProtection.AuraBuff.class) != null
					&& (Dungeon.level.distance(enemy.pos, Dungeon.hero.pos) <= 2 || enemy.buff(LifeLinkSpell.LifeLinkSpellBuff.class) != null)){
				dmg *= 0.9f - 0.1f*Dungeon.hero.pointsInTalent(Talent.AURA_OF_PROTECTION);
			}

			if (!bypassDefenses && enemy.buff(MonkEnergy.MonkAbility.Meditate.MeditateResistance.class) != null){
				dmg *= 0.2f;
			}

			if ( buff(Weakness.class) != null ){
				dmg *= 0.67f;
			}

			//characters influenced by aggression deal 1/2 damage to bosses
			if ( enemy.buff(StoneOfAggression.Aggression.class) != null
					&& enemy.alignment == alignment
					&& (Char.hasProp(enemy, Property.BOSS) || Char.hasProp(enemy, Property.MINIBOSS))){
				dmg *= 0.5f;
				//yog-dzewa specifically takes 1/4 damage
				if (enemy instanceof YogDzewa){
					dmg *= 0.5f;
				}
			}
            if ( buff( Suffering.Fear.class ) != null) dmg*=0.75f;
			if ( buff( Suffering.Ecstasy.class ) != null) dmg*=1.3f;
			if ( buff( Talent.HeavyWound.class ) != null) dmg*=0.5f;
			if (buff(HolyPrayer.HolyPrayerBlessing.class) != null
					&& (Char.hasProp(enemy, Property.UNDEAD) || Char.hasProp(enemy, Property.DEMONIC))
            && hero!=null && hero.hasTalent(Talent.HATRED_OF_EVIL)) {
				dmg *= 1f+0.2f+0.1f*hero.pointsInTalent(Talent.HATRED_OF_EVIL);
			}
			
			DamageTag[] resolvedAttackTags = attackTags.toArray(new DamageTag[0]);
			int ankhsUsedBeforeHit = Statistics.ankhsUsed;
			int effectiveDamage = bypassDefenses ? roundAttackDamage(dmg)
					: enemy.defenseProc(this, roundAttackDamage(dmg), resolvedAttackTags);
			boolean enemyAliveAfterDefenseProc = enemy.isAlive();
			boolean hostileBeforeAttackProc = enemy.alignment != alignment;
			int attackHealthBefore = enemy.HP + enemy.shielding();
			PlantPower.Hit plantHit = null;
			//do not trigger on-hit logic if defenseProc returned a negative value
			if (effectiveDamage >= 0) {
				if (enemy instanceof Hero && alignment == Alignment.ENEMY
						&& com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.tier6.MountainGuard
						.interceptDirectAttack((Hero) enemy, this, effectiveDamage, resolvedAttackTags)) {
					finishAttackResolution(enemy, attackHealthBefore, resolvedAttackTags);
					return true;
				}
				if (enemy instanceof Hero && alignment == Alignment.ENEMY) {
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.tier6.MountainGuard
						.onHeroPreArmorAttack((Hero) enemy, this, effectiveDamage);
				}
				if (!bypassDefenses && DamageTag.physicalDelivery(attackTags) != DamageTag.Delivery.NONE) {
					if (enemy instanceof Hero && alignment == Alignment.ENEMY && enemyAliveAfterDefenseProc
							&& enemy.buff(PlantPower.Active.class) != null) {
						plantHit = new PlantPower.Hit((Hero) enemy, effectiveDamage);
						effectiveDamage = plantHit.beforeArmor();
					}
					WandOfFrostbinding.FrostArmor ice = enemy.buff(WandOfFrostbinding.FrostArmor.class);
					if (ice != null) effectiveDamage = ice.absorb(this, effectiveDamage);
				}
				effectiveDamage = Math.max(effectiveDamage - dr, 0);

				if (!bypassDefenses && enemy.buff(Viscosity.ViscosityTracker.class) != null) {
					effectiveDamage = enemy.buff(Viscosity.ViscosityTracker.class).deferDamage(effectiveDamage);
					enemy.buff(Viscosity.ViscosityTracker.class).detach();
				}

				//vulnerable specifically applies after armor reductions
				if (enemy.buff(Vulnerable.class) != null) {
					effectiveDamage *= 1.33f;
				}

				effectiveDamage = attackProc(enemy, effectiveDamage, resolvedAttackTags);
				if (missileExecution != null) {
					effectiveDamage = missileExecution.proc(enemy, effectiveDamage);
				}
				if (hero != null && hero.hasTalent(Talent.ARMED_UPRISING)
						&& Talent.isArmedUprisingAlly(this)) {
					Talent.AttackProcContext context = Talent.AttackProcContext.forAttack(hero, false, false, resolvedAttackTags);
					Talent.onAttackProc(hero, this, enemy, effectiveDamage, context, resolvedAttackTags);
					if (hero.pointsInTalent(Talent.ARMED_UPRISING) >= 2) {
						effectiveDamage = Talent.onAttackProcMult(hero, enemy, effectiveDamage, context)
								+ Talent.onAttackProcBonus(hero, enemy, context);
					}
				}
				if (this instanceof Hero) {
					Combo combo = buff(Combo.class);
					if (combo != null) {
						effectiveDamage += Combo.focusDamageBonus(combo.combatCount(),
								((Hero) this).pointsInTalent(Talent.COMBO_FOCUS));
					}
				}
			}
			if (playAttackSound) {
				if (effectiveDamage > 0 || !enemy.blockSound(Random.Float(0.96f, 1.05f))) {
					hitSound(Random.Float(0.87f, 1.15f));
				}
			}

			// If the enemy is already dead, interrupt the attack.
			// This matters as defence procs can sometimes inflict self-damage, such as armor glyphs.
			if (!enemy.isAlive() || (hostileBeforeAttackProc && enemy.alignment == alignment
					&& enemy.buff(Corruption.class) != null)){
				//attackProc may deal damage directly. Include that damage in the completed
				//attack result, but preserve the old no-on-hit behavior for defenseProc kills.
				if (enemyAliveAfterDefenseProc) {
					finishAttackResolution(enemy, attackHealthBefore, resolvedAttackTags);
				}
				return true;
			}

			DamageTag.Delivery physicalDelivery = DamageTag.physicalDelivery(attackTags);
			boolean hostilePhysicalAttack = this instanceof Hero && enemy.alignment == Alignment.ENEMY
					&& physicalDelivery != DamageTag.Delivery.NONE;
			int primaryHealthBefore = enemy.HP + enemy.shielding();
			boolean thrownAttack = this == Dungeon.hero && physicalDelivery == DamageTag.Delivery.RANGED
					&& ((Hero) this).belongings.thrownWeapon instanceof MissileWeapon;
			if (enemy instanceof Hero) {
				((Hero) enemy).beginDirectAttackDamage();
			}
			try {
				DamageTag[] deliveryTags = resolvedAttackTags;
				if (thrownAttack) {
					attackTags.add(DamageTag.MISSILE_WEAPON);
					deliveryTags = attackTags.toArray(new DamageTag[0]);
					attackTags.remove(DamageTag.MISSILE_WEAPON);
				}
				enemy.damage(effectiveDamage, this, deliveryTags);
			} finally {
				if (enemy instanceof Hero) {
					((Hero) enemy).endDirectAttackDamage();
				}
			}
			int damageDealt = resolvedAttackDamage(enemy, primaryHealthBefore);
			if (plantHit != null && Statistics.ankhsUsed == ankhsUsedBeforeHit) plantHit.afterAttack(this);
			if (hostilePhysicalAttack) {
				Berserk attackBerserk = buff(Berserk.class);
				if (attackBerserk != null) {
					attackBerserk.onPhysicalDamageDealt(damageDealt, physicalDelivery == DamageTag.Delivery.MELEE
							|| thrownAttack && hero.pointsInTalent(Talent.HUNTING_TECHNIQUE) >= 2);
				}
			}
			finishAttackResolution(enemy, attackHealthBefore, resolvedAttackTags);
			if (this == Dungeon.hero) {
				AgentMinRewardTracker.onHeroAttackEnemy(enemy, effectiveDamage);
			}
			// Conversion completes this attack. Do not apply its remaining effects to the new ally.
			if (hostileBeforeAttackProc && enemy.alignment == alignment
					&& enemy.buff(Corruption.class) != null) return true;



			if (buff(FireImbue.class) != null)  buff(FireImbue.class).proc(enemy);
			if (buff(FrostImbue.class) != null) buff(FrostImbue.class).proc(enemy);

			if (enemy.isAlive() && enemy.alignment != alignment && prep != null && prep.canKO(enemy)
					&& !enemy.preventsPreparationExecution(this)){
				int previousHP = enemy.HP;
				enemy.HP = 0;
				enemy.recordHealthLoss(previousHP, this, Dungeon.level, enemy.pos);
				if (enemy.buff(Brute.BruteRage.class) != null){
					enemy.buff(Brute.BruteRage.class).detach();
				}
				if (!enemy.isAlive()) {
					enemy.dieFromCombat(this);
				} else {
					//helps with triggering any on-damage effects that need to activate
					enemy.damage(-1, this, resolvedAttackTags);
					DeathMark.processFearTheReaper(enemy);
				}
				if (enemy.sprite != null) {
					enemy.sprite.showStatus(CharSprite.NEGATIVE, Messages.get(Preparation.class, "assassinated"));
				}
			}
			if (!enemy.isAlive() && enemy.alignment != alignment && prep != null) {
				prep.onAssassinationKill();
			}

			Talent.CombinedLethalityAbilityTracker combinedLethality = buff(Talent.CombinedLethalityAbilityTracker.class);
			if (combinedLethality != null && this instanceof Hero && ((Hero) this).belongings.attackingWeapon() instanceof MeleeWeapon && combinedLethality.weapon != ((Hero) this).belongings.attackingWeapon()){
				if ( enemy.isAlive() && enemy.alignment != alignment && !Char.hasProp(enemy, Property.BOSS)
						&& !Char.hasProp(enemy, Property.MINIBOSS) &&
						(enemy.HP/(float)enemy.HT) <= 0.4f*((Hero)this).pointsInTalent(Talent.COMBINED_LETHALITY)/3f) {
					int previousHP = enemy.HP;
					enemy.HP = 0;
					enemy.recordHealthLoss(previousHP, this, Dungeon.level, enemy.pos);
					if (enemy.buff(Brute.BruteRage.class) != null){
						enemy.buff(Brute.BruteRage.class).detach();
					}
					if (!enemy.isAlive()) {
						enemy.dieFromCombat(this);
					} else {
						//helps with triggering any on-damage effects that need to activate
						enemy.damage(-1, this, resolvedAttackTags);
						DeathMark.processFearTheReaper(enemy);
					}
					if (enemy.sprite != null) {
						enemy.sprite.showStatus(CharSprite.NEGATIVE, Messages.get(Talent.CombinedLethalityAbilityTracker.class, "executed"));
					}
				}
				combinedLethality.detach();
			}

			if (effectiveDamage >= 0 && enemy.isAlive() && physicalDelivery != DamageTag.Delivery.NONE
					&& (!(enemy instanceof Hero) || Statistics.ankhsUsed == ankhsUsedBeforeHit)) {
				MeditationEncounter.onAttackHit(this, enemy,
						physicalDelivery == DamageTag.Delivery.MELEE ? DamageTag.MELEE : DamageTag.RANGED);
			}
			if (enemy.sprite != null) {
				enemy.sprite.bloodBurstA(sprite == null
						? DungeonTilemap.raisedTileCenterToWorld(pos) : sprite.center(), effectiveDamage);
				enemy.sprite.flash();
			}

			if (!enemy.isAlive() && visibleFight) {
				if (enemy == hero) {
					
					if (this == hero) {
						return true;
					}

					if ((this instanceof WandOfLivingEarth.EarthGuardian || this instanceof WandOfFrostbinding.FrozenGuardian
							|| this instanceof MirrorImage
							|| this instanceof PrismaticImage) && !com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale
								.WhaleChallengeRun.protectsHero(hero)) {
						Badges.validateDeathFromFriendlyMagic();
					}
					if (Dungeon.fail( this )) {
						if (this instanceof RogueBoss){
							if (Dungeon.hero.heroClass == HeroClass.NINJA){
								GLog.n( Messages.capitalize(Messages.get(RogueBoss.class, "executeninja")) );
							}else{
								GLog.n( Messages.capitalize(Messages.get(RogueBoss.class, "kill")) );
							}
						}else{
							GLog.n( Messages.capitalize(Messages.get(Char.class, "kill", name())) );
						}
					}
					//GLog.n( Messages.capitalize(Messages.get(Char.class, "kill", name())) );
					
				} else if (this == hero) {
					GLog.i( Messages.capitalize(Messages.get(Char.class, "defeat", enemy.name())) );
				}
			}
			
			return true;
			
		} else {
			if((enemy instanceof Hero) && hero.hasTalent(Talent.EXTREME_REACTION)){
                    FlavourBuff buff=hero.buff(Adrenaline.class);
				if(buff==null){
					Buff.affect(hero, Adrenaline.class,hero.pointsInTalent(Talent.EXTREME_REACTION));
				}else if( buff.getturns()<=5){
					Buff.affect(hero, Adrenaline.class,hero.pointsInTalent(Talent.EXTREME_REACTION));
				}
			}
			if((enemy instanceof Hero)&& hero.hasTalent(Talent.CRAZY_DANCER)){
				Buff.affect(this,Amok.class,1+hero.pointsInTalent(Talent.CRAZY_DANCER));
			}
			if((enemy instanceof Hero)&& hero.hasTalent(Talent.AGILE_ATTACK)){
				Buff.affect(enemy,Talent.AgileAttack.class);
			}
			if((enemy instanceof Hero)&& hero.hasTalent(Talent.YOU_SCARED_ME) && enemy.shielding()<(hero.pointsInTalent(Talent.YOU_SCARED_ME)+1)*2){
				Buff.affect(enemy, Barrier.class).incShield(Math.min(1+hero.pointsInTalent(Talent.YOU_SCARED_ME),(hero.pointsInTalent(Talent.YOU_SCARED_ME)+1)*2-enemy.shielding()));
			}
			boolean skilledParry = enemy instanceof Hero
					&& SkilledParry.blocks((Hero) enemy, this);
			if (!skilledParry) enemy.onAttackEvaded(this);
			if (enemy.sprite != null){
				if (skilledParry) {
					enemy.sprite.showStatus(CharSprite.POSITIVE,
							Messages.get(SkilledParry.class, "parried"));
					hitMissIcon = -1;
				} else if (hitMissIcon != -1){
					//dooking is a playful sound Ferrets can make, like low pitched chirping
					// I doubt this will translate, so it's only in English
					if (hitMissIcon == FloatingText.MISS_TUFT && Messages.lang() == Languages.ENGLISH && Random.Int(10) == 0) {
						enemy.sprite.showStatusWithIcon(CharSprite.NEUTRAL, "dooked", hitMissIcon);
					} else {
						enemy.sprite.showStatusWithIcon(CharSprite.NEUTRAL, enemy.defenseVerb(), hitMissIcon);
					}
					hitMissIcon = -1;
				} else {
					enemy.sprite.showStatus(CharSprite.NEUTRAL, enemy.defenseVerb());
				}
			}
			if (playAttackSound) {
				Sample.INSTANCE.play(skilledParry ? Assets.Sounds.HIT_PARRY : Assets.Sounds.MISS);
			}
            if(this==hero && hero.heroClass==HeroClass.FRIAR && this.buff(Suffering.Paranoia.class)!=null){
                if(this.buff(Reason.class)!=null && Random.Int(10)<3){
                    Reason.sufferingReason(this,5);
                }
            }
			
			return false;
			
		}

	}

    /** Direct life loss: no armor, shields, mitigation, reflection, or attack procs. */
    public int loseHealth(int amount, Object cause) {
        if (amount <= 0 || HP <= 0 || !isAlive()) return 0;
        Level lossLevel = Dungeon.level;
        int lossCell = pos;
        int previousHP = HP;
        int lost = limitHealthLoss(Math.min(HP, amount), cause);
        HP -= lost;
        AgentMinGameplayDiagnostics trace = AgentMinGameplayDiagnostics.current();
        if (trace != null) trace.combat("direct_health_loss", diagnosticId(), cause, amount, -1, 0, lost, null);
        recordHealthLoss(previousHP, cause, lossLevel, lossCell);
        if (sprite != null) {
            int icon = cause instanceof GeneCollapse ? FloatingText.PLAGUE : FloatingText.HUNGER;
            sprite.showStatusWithIcon(CharSprite.NEGATIVE, Integer.toString(lost), icon);
        }
        if (!isAlive()) dieFromCombat(cause);
        return lost;
    }

    public int heal(int h){

        return heal(h,true);
    }
    public boolean isHealingBlocked() {
        for (Buff buff : buffs()) {
            if (buff instanceof HealingBlocker
                    && ((HealingBlocker) buff).blocksIncomingHealing()) {
                return true;
            }
        }
        return false;
    }

    public int heal(int h,boolean visual){
        return heal(h, visual, false);
    }

    /** Uses the same heal calculation, with normal Barrier in place of Firm's overflow shield. */
    public final int healWithBarrierOverflow(int h) {
        return heal(h, true, true);
    }

    private int heal(int h, boolean visual, boolean barrierOverflow) {
        if (isHealingBlocked()) return 0;
        float reduction = 0f;
        for (Buff buff : buffs()) {
            if (buff instanceof HealingModifier) {
                reduction += ((HealingModifier) buff).incomingHealingReduction();
            }
        }
        int modifiedHeal = Math.max(0, (int)(h * (1f - Math.min(0.95f, reduction))));
        int trueHeal = Math.min(modifiedHeal,HT-HP);
        int outHeal = modifiedHeal-trueHeal;
        if (outHeal > 0) {
            if (barrierOverflow) {
                Buff.affect(this, Barrier.class).incShield(outHeal);
            } else if (buff(Virtue.Firm.class) != null) {
                Buff.affect(this, Virtue.VirtueBarrier.class).incShield(outHeal);
            }
        }
        //GLog.i(""+outHeal);
        boolean wasAtZero = HP <= 0;
        HP+=trueHeal;
        if (wasAtZero && HP > 0) onRescuedFromZeroHP();
        if(visual && trueHeal>0 && sprite!=null) sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(trueHeal), FloatingText.HEALING);
        for (Buff buff : buffs()) {
            if (buff instanceof HealingModifier) {
                ((HealingModifier) buff).afterIncomingHealing(h, trueHeal);
            }
        }
        return trueHeal;
    }

	public static int INFINITE_ACCURACY = 1_000_000;
	public static int INFINITE_EVASION = 1_000_000;

	final public static boolean hit( Char attacker, Char defender, boolean magic ) {
		return hit(attacker, defender, magic ? DamageTag.MAGICAL : DamageTag.PHYSICAL);
	}

	public static boolean hit( Char attacker, Char defender, float accMulti, boolean magic ) {
		return hit(attacker, defender, accMulti,
				magic ? DamageTag.MAGICAL : DamageTag.PHYSICAL);
	}

	final public static boolean hit(Char attacker, Char defender, DamageTag... damageTags) {
		EnumSet<DamageTag> tags = DamageTag.of(damageTags);
		float accMulti = tags.contains(DamageTag.MAGICAL) ? 2f : 1f;
		return hit(attacker, defender, accMulti, damageTags);
	}

	public static boolean hit(Char attacker, Char defender, float accMulti,
			DamageTag... damageTags) {
		if (defender.rejectsAttackDelivery(attacker)) return false;
		float acuStat = attacker.attackSkill( defender );
		if (attacker.missileExecution != null) {
			acuStat *= attacker.missileExecution.accuracyFactor(defender);
		}
		float defStat = defender.defenseSkill( attacker );
		if (attacker.buff(EtherealBody.class) != null) acuStat *= 0.5f;
		if (defender.buff(EtherealBody.class) != null) defStat *= 2f;
		if (!(attacker instanceof Hero) && attacker.buff(HolyPrayer.HolyPrayerBlessing.class) != null) {
			acuStat *= attacker.buff(HolyPrayer.HolyPrayerBlessing.class).accuracyAndEvasionFactor();
		}
		if (!(defender instanceof Hero) && defender.buff(HolyPrayer.HolyPrayerBlessing.class) != null) {
			defStat *= defender.buff(HolyPrayer.HolyPrayerBlessing.class).accuracyAndEvasionFactor();
		}
		if (attacker.buff(LuckyCoin.LuckyStrikeTracker.class)!=null){
			acuStat = INFINITE_ACCURACY;
			attacker.buff(LuckyCoin.LuckyStrikeTracker.class).detach();
		}
		if (defender instanceof Hero && ((Hero) defender).damageInterrupt){
			((Hero) defender).interrupt();
		}
		if(attacker instanceof  Hero && hero.hasTalent(Talent.SPECIAL_MARK) && defender.buff(InstructionTool.InstructionMark.class)!=null){
			acuStat*=1.25f+0.25f*hero.pointsInTalent(Talent.SPECIAL_MARK);
		}

		if (MeleeWeapon.isForcedSurpriseAttack(attacker, defender)) {
			hitMissIcon = FloatingText.getHitReasonIcon(attacker, INFINITE_ACCURACY, defender, 0);
			return true;
		}

		//invisible chars always hit (for the hero this is surprise attacking)
		if (attacker.invisible > 0 && attacker.canSurpriseAttack()){
			acuStat = INFINITE_ACCURACY;
		}

		if (defender.buff(MonkEnergy.MonkAbility.Focus.FocusBuff.class) != null){
			defStat = INFINITE_EVASION;
		}else if (defender.buff(FightStance.Focus.class) != null){
			defStat = INFINITE_EVASION;
		}

		if (attacker instanceof Hero && attacker.buff(PlantPower.Active.class) != null) {
			EnumSet<DamageTag> tags = DamageTag.of(damageTags);
			if (!tags.contains(DamageTag.MAGICAL) && PlantPower.StarMark.first(attacker, defender, true)) {
				acuStat = INFINITE_ACCURACY;
			}
		} else if (defender instanceof Hero && PlantPower.StarMark.first(defender, attacker, false)) {
			defStat = INFINITE_EVASION;
		}

		// The cursed eye overrides a miss, while retaining whether this attack would dodge.
		boolean cursedEyeForcesHit = PrecognitiveEye.forcesEnemyHit(attacker, defender);

		// Resolve other guaranteed evasions before spending the eye's stored dodge.
		if (defStat >= INFINITE_EVASION){
			if (cursedEyeForcesHit) {
				hitMissIcon = cursedEyeHitIcon(attacker, defender, true, damageTags);
				return true;
			}
			hitMissIcon = FloatingText.getMissReasonIcon(attacker, acuStat, defender, INFINITE_EVASION);
			PrecognitiveEye.onEnemyAttackDodged(attacker, defender);
			return false;
		}

		if (cursedEyeForcesHit
				&& defender.buff(PrecognitiveEye.MomentaryForesight.class) != null
				&& defender.buff(PrecognitiveEye.MomentaryForesight.class).uses() > 0) {
			hitMissIcon = cursedEyeHitIcon(attacker, defender, true, damageTags);
			return true;
		}

		if (!cursedEyeForcesHit && PrecognitiveEye.consumeMomentaryForesight(attacker, defender)) {
			hitMissIcon = FloatingText.MISS_PRECOGNITIVE_EYE;
			return false;
		}

		//if accuracy or evasion are large enough, treat them as infinite.
		//note that infinite evasion beats infinite accuracy
		if (acuStat >= INFINITE_ACCURACY){
			hitMissIcon = FloatingText.getHitReasonIcon(attacker, INFINITE_ACCURACY, defender, defStat);
			return true;
		}

		float acuRoll = Random.Float( acuStat );
		if (attacker.buff(Bless.class) != null) acuRoll *= 1.25f;
		if (attacker.buff(  Hex.class) != null) acuRoll *= 0.8f;
		if (attacker.buff( Daze.class) != null) acuRoll *= 0.5f;
		acuRoll *= SlimeBall.SlimeOoze.accuracyFactor(attacker);
		if(attacker.buff( Talent.NinjaSocial.class) != null) {acuRoll *= 1.5f;}
        if(attacker.buff(  Suffering.Paranoia.class) != null) acuRoll *= 0.8f;
		for (ChampionEnemy buff : attacker.buffs(ChampionEnemy.class)){
			acuRoll *= buff.evasionAndAccuracyFactor();
		}
		acuRoll *= AscensionChallenge.statModifier(attacker);
		acuRoll *= accMulti;
		
		float defRoll = PrecognitiveEye.rollEvasion(attacker, defender, defStat);
		if (defender.buff(Bless.class) != null) defRoll *= 1.25f;
		if (defender.buff(  Hex.class) != null) defRoll *= 0.8f;
		if (defender.buff( Daze.class) != null) defRoll *= 0.5f;
		defRoll *= SlimeBall.SlimeOoze.evasionFactor(defender);
		if (defender.buff( Talent.XiaDef.class) != null) defRoll *= 1.5f;
        if (defender.buff( Suffering.Fear.class) != null) defRoll *= 1.5f;
        if (defender.buff( Suffering.Despair.class) != null) defRoll =0f;
		for (ChampionEnemy buff : defender.buffs(ChampionEnemy.class)){
			defRoll *= buff.evasionAndAccuracyFactor();
		}
		defRoll *= AscensionChallenge.statModifier(defender);
		/*
		if (defRoll < acuRoll && (defRoll* FerretTuft.evasionMultiplier()) >= acuRoll){
			tuftDodged = true;
		}

		 */
		defRoll *= FerretTuft.evasionMultiplier();

		if (acuRoll >= defRoll){
			hitMissIcon = FloatingText.getHitReasonIcon(attacker, acuRoll, defender, defRoll);
			return true;
		} else {
			if (cursedEyeForcesHit) {
				hitMissIcon = cursedEyeHitIcon(attacker, defender, true, damageTags);
				return true;
			}
			hitMissIcon = FloatingText.getMissReasonIcon(attacker, acuRoll, defender, defRoll);
			PrecognitiveEye.onEnemyAttackDodged(attacker, defender);
			return false;
		}
	}

	private static int hitMissIcon = -1;

	static int cursedEyeHitIcon(Char attacker, Char defender, boolean baselineMiss,
			DamageTag... damageTags) {
		if (!baselineMiss || !PrecognitiveEye.forcesEnemyHit(attacker, defender)) return -1;
		java.util.EnumSet<DamageTag> tags = DamageTag.of(damageTags);
		return tags.contains(DamageTag.PHYSICAL) && !tags.contains(DamageTag.MAGICAL)
				? FloatingText.HIT_CURSED_EYE : -1;
	}

	public int attackSkill( Char target ) {
		return 0;
	}
	
	public int defenseSkill( Char enemy ) {
		return 0;
	}
	
	public String defenseVerb() {
		return Messages.get(this, "def_verb");
	}

	/** A delivered attack missed; a block or prevented delivery does not count. */
	protected void onAttackEvaded(Char attacker) { }
	
	public int drRoll() {
		int dr = 0;

		//Spsh5
		SpearShield spsh = TrinketEffects.activeSource(Dungeon.hero, SpearShield.class);
		if (spsh != null) {
			//GLog.i("树肤护甲("+0+"-"+Barkskin.currentLevel(this)+")-->("+spsh.changeDrMin(0, Barkskin.currentLevel(this))+"-"+spsh.changeDrMax(0, Barkskin.currentLevel(this))+")");
			dr += Random.NormalIntRange(spsh.changeDrMin(0, Barkskin.currentLevel(this)),spsh.changeDrMax(0, Barkskin.currentLevel(this)));
		}else{
			dr += Random.NormalIntRange( 0 , Barkskin.currentLevel(this) );
		}

		return dr;
	}
	
	public int damageRoll() {
		return 1;
	}

	/**
	 * Allows an attack to alter the physical armor value while retaining the
	 * normal hit, defence-proc, viscosity and shielding pipeline.
	 */
	protected int modifyEnemyArmor(Char enemy, int armor) {
		return armor;
	}

	protected DamageTag physicalAttackDeliveryTag() {
		return DamageTag.MELEE;
	}

	/**
	 * Keeps armor bypass and its damage presentation on the same explicit path.
	 */
	protected boolean attackIgnoresArmor(Char enemy) {
		if (buff(IgnoreArmor.class) != null) {
			return true;
		}
		if (this instanceof Hero) {
			Hero h = (Hero) this;
			return h.hasTalent(Talent.BIG_FIST) && h.belongings.attackingWeapon() == null
					|| h.belongings.attackingWeapon() instanceof MissileWeapon
					&& h.subClass.is(HeroSubClass.SNIPER)
					&& !Dungeon.level.adjacent(h.pos, enemy.pos)
					|| h.belongings.attackingWeapon() instanceof Shuriken_Box.SmallShuriken
					|| h.buff(MonkEnergy.MonkAbility.UnarmedAbilityTracker.class) != null;
		}
		return this instanceof InstructionTool.Drone
				&& enemy.buff(InstructionTool.InstructionMark.class) != null;
	}
	
	//TODO it would be nice to have a pre-armor and post-armor proc.
	// atm attack is always post-armor and defence is already pre-armor
	
	public int attackProc(Char enemy, int damage, DamageTag... damageTags) {
		for (ChampionEnemy buff : buffs(ChampionEnemy.class)){
			buff.onAttackProc( enemy );
		}
		return damage;
	}

	public int attackProc(Char enemy, int damage) {
		return attackProc(enemy, damage, DamageTag.PHYSICAL);
	}

	/**
	 * Called after a landed attack has passed through the target's complete damage pipeline.
	 * The supplied damage is the final loss of HP and shielding, rather than attackProc's
	 * pre-damage value.
	 */
	protected void onAttackResolved(
			Char enemy, boolean hit, int damageDealt, DamageTag... damageTags) {
	}

	protected int resolvedAttackDamage(Char enemy, int healthBefore) {
		return Math.max(0, healthBefore - enemy.HP - enemy.shielding());
	}

	protected int finishAttackResolution(
			Char enemy, int healthBefore, DamageTag... damageTags) {
		int damageDealt = resolvedAttackDamage(enemy, healthBefore);
		onAttackResolved(enemy, true, damageDealt, damageTags);
		ChaosMagicFury.onCompletedAttack(this, enemy);
		if (crystalAttackWear != null) crystalAttackWear.consume(this);
		return damageDealt;
	}

	
	public int defenseProc(Char enemy, int damage, DamageTag... damageTags) {

		Earthroot.Armor armor = buff( Earthroot.Armor.class );
		if (armor != null) {
			damage = armor.absorb( damage );
		}

		ShieldOfLight.ShieldOfLightTracker shield = buff( ShieldOfLight.ShieldOfLightTracker.class);
		if (shield != null && shield.object == enemy.id()){
			int min = 1 + Dungeon.hero.pointsInTalent(Talent.SHIELD_OF_LIGHT);
			damage -= Random.NormalIntRange(min, 2*min);
			damage = Math.max(damage, 0);
		} else if (this == Dungeon.hero
				&& Dungeon.hero.heroClass != HeroClass.CLERIC
				&& Dungeon.hero.hasTalent(Talent.SHIELD_OF_LIGHT)
				&& TargetHealthIndicator.instance.target() == enemy){
			//33/50%
			if (Random.Int(6) < 1+Dungeon.hero.pointsInTalent(Talent.SHIELD_OF_LIGHT)){
				damage -= 1;
			}
		}

		// hero and pris images skip this as they already benefit from hero's armor glyph proc
		if (!(this instanceof Hero || this instanceof PrismaticImage)) {
			if (Dungeon.hero.alignment == alignment && Dungeon.hero.belongings.armor() != null
					&& Dungeon.hero.buff(AuraOfProtection.AuraBuff.class) != null
					&& (Dungeon.level.distance(pos, Dungeon.hero.pos) <= 2 || buff(LifeLinkSpell.LifeLinkSpellBuff.class) != null)) {
				damage = Dungeon.hero.belongings.armor().proc( enemy, this, damage );
			}
		}

		return damage;
	}

	public int defenseProc(Char enemy, int damage) {
		return defenseProc(enemy, damage, DamageTag.PHYSICAL);
	}

	//Returns the level a glyph is at for a char, or -1 if they are not benefitting from that glyph
	//This function is needed as (unlike enchantments) many glyphs trigger in a variety of cases
	public int glyphLevel(Class<? extends Armor.Glyph> cls){

		if (Dungeon.hero != null && Dungeon.level != null
				&& this != Dungeon.hero && Dungeon.hero.alignment == alignment
				&& Dungeon.hero.buff(AuraOfProtection.AuraBuff.class) != null
				&& (Dungeon.level.distance(pos, Dungeon.hero.pos) <= 2 || buff(LifeLinkSpell.LifeLinkSpellBuff.class) != null)) {

			return Dungeon.hero.glyphLevel(cls);
		} else {
			return -1;
		}
	}

	/** Actual main weapon for passives, not a thrown projectile or a temporary ability weapon. */
	public KindOfWeapon primaryWeapon() {
		return null;
	}

	public float speed() {
		float speed = baseSpeed * HolyCavalryLance.movementMultiplier(this);
		if ( buff( Cripple.class ) != null ) speed /= 2f;
		if ( buff( Stamina.class ) != null) speed *= 1.5f;
		if ( buff( KnightsLance.HolyChargeMovement.class ) != null) speed *= 1.5f;
		if ( buff( Adrenaline.class ) != null) speed *= 2f;
		if ( buff( Haste.class ) != null) speed *= 3f;
		if ( buff( Dread.class ) != null) speed *= 2f;
        if ( buff( Suffering.Despair.class ) != null) speed *= 1.2f;
        if(buff(Virtue.Fearless.class)!=null) speed *= 1.5f;
		if(buff(SlimeBall.SlimeOoze.class)!=null){
			speed *= 0.5f;
		}
		if(buff(Ninja_Energy.WaterSmooth.class)!=null && Dungeon.level.water[this.pos]){
			speed *= 2f;
		}
		if(this!=hero){
			speed *= Swiftness.speedBoost(this, glyphLevel(Swiftness.class));
			speed *= Flow.speedBoost(this, glyphLevel(Flow.class));
			speed *= Bulk.speedBoost(this, glyphLevel(Bulk.class));
		}
		// Heroes handle encounter caps and terrain in Hero.speed().
		if (!(this instanceof Hero)) {
			speed = com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.HungerKnightMagicLease
					.capMovementSpeed(this, speed);
			speed *= SwampEntanglement.movementMultiplier(this);
		}


		return speed;
	}

	//currently only used by invisible chars, or by the hero
	public boolean canSurpriseAttack(){
		return true;
	}
	
	//used so that buffs(Shieldbuff.class) isn't called every time unnecessarily
	private int cachedShield = 0;
	public boolean needsShieldUpdate = true;
	
	public int shielding(){
		if (!needsShieldUpdate){
			return cachedShield;
		}
		
		cachedShield = 0;
		for (ShieldBuff s : buffs(ShieldBuff.class)){
			cachedShield += s.shielding();
		}
		needsShieldUpdate = false;
		return cachedShield;
	}

	/**
	 * Estimates HP expected to be lost to currently scheduled periodic damage in
	 * the next game turn. This deliberately does not call damage hooks: several
	 * boss hooks arm phase transitions while resolving a hit.
	 */
	public float estimatedNextTurnDOTDamage() {
		return estimatedDOTDamage(false);
	}

	/** Expected remaining damage without ticking buffs, rolling RNG, or consuming shields. */
	public float estimatedTotalDOTDamage() {
		return estimatedDOTDamage(true);
	}

	private float estimatedDOTDamage(boolean total) {
		if (!isAlive() || HP <= 0
				|| overridesDamagePreviewHooks() && !(this instanceof DamagePreviewModifier)) return 0f;

		HashSet<Buff> activeBuffs = buffs();
		ArrayList<DOTPreviewBuff> orderedBuffs = new ArrayList<>(activeBuffs.size());
		// The actor thread can advance buff times while the render thread previews damage.
		for (Buff buff : activeBuffs) {
			orderedBuffs.add(new DOTPreviewBuff(buff));
		}
		orderedBuffs.sort((first, second) -> {
			int cooldownOrder = Float.compare(first.cooldown, second.cooldown);
			return cooldownOrder != 0 ? cooldownOrder : Integer.compare(first.id, second.id);
		});
		float shieldLeft = 0f;
		for (DOTPreviewBuff preview : orderedBuffs) {
			Buff buff = preview.buff;
			if (buff instanceof ShieldBuff) {
				shieldLeft += Math.max(0, ((ShieldBuff) buff).shielding());
			}
		}

		float hpLeft = Math.max(0, HP);
		float hpDamage = 0f;
		for (DOTPreviewBuff preview : orderedBuffs) {
			Buff buff = preview.buff;
			if (!total && preview.cooldown > TICK + 0.0001f) continue;

			Buff.DamageEvent[] events;
			if (total && buff instanceof Buff.TotalDamage) {
				events = ((Buff.TotalDamage) buff).totalDamage();
			} else if (buff instanceof Buff.NextTurnDamage) {
				events = ((Buff.NextTurnDamage) buff).nextTurnDamage();
			} else if (buff instanceof Viscosity.DeferedDamage) {
				int deferred = ((Viscosity.DeferedDamage) buff).getDamage();
				if (deferred <= 0) continue;
				events = new Buff.DamageEvent[]{new Buff.DamageEvent(
						total ? deferred : Math.max(1, (int)(deferred * 0.1f)), buff,
						DamageTag.PHYSICAL, DamageTag.DEFERRED)};
			} else {
				continue;
			}

			for (Buff.DamageEvent event : events) {
				if (event == null || hpLeft <= 0) continue;
				DamageTag[] tags = event.tags();
				float damage = estimateDamageEvent(event, tags);
				if (damage <= 0) continue;

				float absorbed = Math.min(shieldLeft, damage);
				shieldLeft -= absorbed;
				damage -= absorbed;
				damage = estimateFinalDamageAfterShield(event, tags, activeBuffs, damage);
				if (this instanceof DamagePreviewModifier) {
					damage = ((DamagePreviewModifier) this).previewFinalDamage(
							damage, event.source(), tags);
				}
				float lostHP = Math.min(hpLeft, damage);
				hpLeft -= lostHP;
				hpDamage += lostHP;
			}
		}
		return Math.max(0f, Math.min(HP, hpDamage));
	}

	private static final class DOTPreviewBuff {
		final Buff buff;
		final float cooldown;
		final int id;

		DOTPreviewBuff(Buff buff) {
			this.buff = buff;
			cooldown = buff.cooldown();
			id = buff.id();
		}
	}

	private boolean overridesDamagePreviewHooks() {
		for (Class<?> type = getClass(); type != null && type != Char.class; type = type.getSuperclass()) {
			try {
				type.getDeclaredMethod("modifyPreShieldDamage", int.class, Object.class, DamageTag[].class);
				return true;
			} catch (NoSuchMethodException ignored) {
			}
			try {
				type.getDeclaredMethod("modifyFinalDamage", int.class, Object.class, DamageTag[].class);
				return true;
			} catch (NoSuchMethodException ignored) {
			}
		}
		return false;
	}

	private float estimateDamageEvent(Buff.DamageEvent event, DamageTag[] tags) {
		Object source = event.source();
		if (source == null) return 0f;
		Class<?> srcClass = sourceClass(source);
		java.util.EnumSet<DamageTag> tagSet = DamageTag.of(tags);
		boolean unavoidable = tagSet.contains(DamageTag.UNAVOIDABLE);
		boolean resistanceResolved = tagSet.contains(DamageTag.CURSED_FIRE_RESOLVED);

		if (!unavoidable && isInvulnerable(srcClass)) return 0f;
		float damage = event.damage();
		if (!unavoidable) {
			float reagent = isResolvedDamageReplay(source) ? 1f : CatalyticReagent.damageMultiplier(this, source);
			if (reagent > 1f || source instanceof Ooze) {
				// Forecasts can be fractional (e.g. Ooze's 50% chance of a one-point hit).
				// Interpolate between integer hits instead of treating the mean as one hit.
				// For randomized or aggregated hits this is still an approximation.
				double lower = Math.floor(damage);
				double lo = Math.ceil(lower * reagent);
				double hi = Math.ceil((lower + 1) * reagent);
				if (source instanceof Ooze) {
					lo = Ooze.expectedDamage(this, (int) lo);
					hi = Ooze.expectedDamage(this, (int) hi);
				}
				damage = (float) (lo + (damage - lower) * (hi - lo));
			}
			damage *= DivineBody.damageMultiplier(this, source);
		}
		if (this instanceof DamagePreviewModifier) {
			damage = ((DamagePreviewModifier) this).previewDamageInput(damage, source, tags);
		}
		if (!unavoidable && isMagicDamageBlocked(tagSet)) return 0f;
		if (!unavoidable && !resistanceResolved) {
			if (isImmuneToDamage(srcClass, tagSet)) return 0f;
			damage *= resist(srcClass);
			if (tagSet.contains(DamageTag.MAGICAL) && !RingOfElements.resists(srcClass)) {
				damage *= RingOfElements.resist(this, srcClass, true);
			}
		}
		if (damage <= 0) return 0f;

		if (!unavoidable) {
			for (ChampionEnemy champion : buffs(ChampionEnemy.class)) {
				damage = (float)Math.ceil(damage * champion.damageTakenFactor());
			}
			if (buff(Doom.class) != null && !isImmune(Doom.class)) damage *= 1.67f;
			if (alignment != Alignment.ALLY && buff(DeathMark.DeathMarkTracker.class) != null) damage *= 1.25f;
			if (buff(AuxiliaryDrone.WeaknessMark.class) != null) damage *= 1.3f;
			if (Dungeon.hero != null && Dungeon.hero.alignment == alignment
					&& Dungeon.hero.buff(AuraOfProtection.AuraBuff.class) != null
					&& Dungeon.level != null
					&& (Dungeon.level.distance(pos, Dungeon.hero.pos) <= 2
						|| buff(LifeLinkSpell.LifeLinkSpellBuff.class) != null)) {
				damage *= 0.9f - 0.1f * Dungeon.hero.pointsInTalent(Talent.AURA_OF_PROTECTION);
			}
			if (buff(PowerOfMany.PowerBuff.class) != null) {
				if (buff(LifeLinkSpell.LifeLinkSpellBuff.class) != null && Dungeon.hero != null) {
					damage *= 0.70f - 0.05f * Dungeon.hero.pointsInTalent(Talent.LIFE_LINK);
				} else {
					damage *= 0.75f;
				}
			}
			if (this == Dungeon.hero && hero != null && hero.hasTalent(Talent.ENERGY_ABSORPTION)) {
				int points = hero.pointsInTalent(Talent.ENERGY_ABSORPTION);
				float cap = hero.heroClass == HeroClass.SLIMEGIRL
						? hero.HT / (4f + 2f * points)
						: hero.HT * (0.4f - 0.1f * points);
				damage = Math.min(damage, cap);
				if (damage > 0) damage = Math.max(1f, damage);
			}
		}

		if (this instanceof DamagePreviewModifier) {
			damage = ((DamagePreviewModifier) this).previewPreShieldDamage(damage, source, tags);
		}
		return Math.max(0f, MeditationEncounter.previewDamage(this,
				damage * WarVictory.incomingDamageFactor(this, unavoidable)));
	}

	private float estimateFinalDamageAfterShield(Buff.DamageEvent event,
			DamageTag[] tags, HashSet<Buff> activeBuffs, float damage) {
		float multiplier = 1f;
		boolean unavoidable = DamageTag.of(tags).contains(DamageTag.UNAVOIDABLE);
		for (Buff buff : activeBuffs) {
			if (buff instanceof DamageMultiplier) {
				float incoming = Math.max(0f,
						((DamageMultiplier) buff).incomingDamageMultiplier(event.source(), tags));
				multiplier *= unavoidable ? Math.max(1f, incoming) : incoming;
			}
		}
		return Math.max(0f, damage * multiplier);
	}

	static boolean isFriarReasonAttack(HeroClass heroClass, Object src, boolean unavoidable) {
		return !unavoidable && heroClass == HeroClass.FRIAR && src instanceof Mob;
	}

	protected void processFriarReasonLoss(int dmg, Object src, boolean unavoidable) {
		if (this != hero || !isFriarReasonAttack(hero.heroClass, src, unavoidable)) {
			return;
		}
		if(src instanceof Wraith){
			Reason.loseReason(hero,5);
			if(Random.Int(3)==0){
				Buff.extend(this, Panic.class,10);
				Sample.INSTANCE.play( Assets.Sounds.PANIC, 1, 1, Random.Float( 0.9f, 1.1f ) );
			}
		}else if(((Mob) src).properties().contains(Property.UNDEAD) || ((Mob) src).properties().contains(Property.DEMONIC)){
			if(hero.HP<hero.HT/2){
				Reason.loseReason(hero,Math.min(dmg+Random.Int(2,6),30));
				if((src instanceof YogDzewa || src instanceof YogFist) && Random.Int(2)==0){
					Buff.extend(this, Panic.class,10);
					Sample.INSTANCE.play( Assets.Sounds.PANIC, 1, 1, Random.Float( 0.9f, 1.1f ) );
				}else if(Random.Int(5)==0){
					Buff.extend(this, Panic.class,10);
					Sample.INSTANCE.play( Assets.Sounds.PANIC, 1, 1, Random.Float( 0.9f, 1.1f ) );
				}
			}else{
				Reason.loseReason(hero,Math.min(dmg+Random.Int(1,3),30));
			}
		}else if(hero.HP<hero.HT/2){
			Reason.loseReason(hero,Math.min(dmg+Random.Int(2,6),30));
		}
		if(this.buff(Suffering.Fear.class)!=null && Random.Int(10)<3){
			Reason.sufferingReason(hero,5);
		}
		if (src instanceof TowerBoss && TowerBoss.towerRulesActive()) {
			Reason.loseReason(hero, 5);
		}
	}

	private static Class<?> sourceClass(Object source) {
		if (source instanceof Class<?>) {
			return (Class<?>) source;
		}
		return source == null ? Object.class : source.getClass();
	}

	/**
	 * Compatibility for saved content and external extensions that still call
	 * the two-argument damage method. New in-project calls pass tags explicitly.
	 */
	protected DamageTag[] legacyDamageTags(Object source) {
		EnumSet<DamageTag> tags = EnumSet.noneOf(DamageTag.class);
		Class<?> sourceClass = sourceClass(source);

		boolean registeredMagicalSource = false;
		for (Class sourceType : AntiMagic.RESISTS) {
			if (sourceType.isAssignableFrom(sourceClass)) {
				registeredMagicalSource = true;
				break;
			}
		}
		if (registeredMagicalSource) {
			tags.add(DamageTag.MAGICAL);
		} else {
			tags.add(DamageTag.PHYSICAL);
		}
		if (NO_ARMOR_PHYSICAL_SOURCES.contains(sourceClass)) tags.add(DamageTag.NO_ARMOR);
		if (Talent.isUnavoidableDamage(source))              tags.add(DamageTag.UNAVOIDABLE);
		if (source instanceof Pickaxe)                       tags.add(DamageTag.PICKAXE);
		if (source instanceof Hunger)                        tags.add(DamageTag.HUNGER);
		if (source instanceof Burning)                       tags.add(DamageTag.FIRE);
		if (source instanceof Chill || source instanceof Frost) tags.add(DamageTag.FROST);
		if (source instanceof GeyserTrap || source instanceof StormCloud) tags.add(DamageTag.WATER);
		if (source instanceof Electricity)                   tags.add(DamageTag.ELECTRIC);
		if (source instanceof Bleeding)                      tags.add(DamageTag.BLEEDING);
		if (source instanceof ToxicGas)                      tags.add(DamageTag.TOXIC);
		if (source instanceof Corrosion)                     tags.add(DamageTag.CORROSION);
		if (source instanceof Poison)                        tags.add(DamageTag.POISON);
		if (source instanceof Ooze)                          tags.add(DamageTag.OOZE);
		if (source instanceof SlimeMucus)                    tags.add(DamageTag.NO_ARMOR);
		if (source instanceof Viscosity.DeferedDamage)       tags.add(DamageTag.DEFERRED);
		if (source instanceof Corruption)                    tags.add(DamageTag.CORRUPTION);
		if (source instanceof AscensionChallenge)            tags.add(DamageTag.AMULET);
		if (source instanceof Reason)                        tags.add(DamageTag.REASON);
		if (source == Talent.ENDLESS_MALICE)                 tags.add(DamageTag.ENDLESS_MALICE);
		if (source == Talent.LIFE_SPORT)                     tags.add(DamageTag.LIFE_SPORT);

		return tags.toArray(new DamageTag[0]);
	}

	static boolean shouldConsumeHarvestBleedTracker(DamageTag... damageTags) {
		EnumSet<DamageTag> tags = DamageTag.of(damageTags);
		return tags.contains(DamageTag.MELEE) && !tags.contains(DamageTag.RANGED);
	}

	/** Preserves the native source for resistance, status effects and death reporting. */
	public final void damageFromHeroCast(Hero caster, int dmg, Object src, DamageTag... damageTags) {
		if (caster != null && caster == Dungeon.hero && Dungeon.level instanceof TowerBossLevel) {
			damageTags = Arrays.copyOf(damageTags, damageTags.length + 1);
			damageTags[damageTags.length - 1] = DamageTag.HERO_CAST;
		}
		damage(dmg, src, damageTags);
	}

	/**
	 * Delivers harm from a debuff or an explicitly supported hazard. Apply the
	 * reagent before dispatching to the victim's usual mitigation and damage caps.
	 */
	public final void damageFromDebuff(int dmg, Object src, DamageTag... damageTags) {
		if (dmg > 0 && !isResolvedDamageReplay(src)
				&& !DamageTag.of(damageTags).contains(DamageTag.UNAVOIDABLE)) {
			dmg = (int) Math.ceil(dmg * (double) CatalyticReagent.damageMultiplier(this, src));
			if (src instanceof Ooze) dmg = Ooze.rollDamage(this, dmg);
		}
		damage(dmg, src, damageTags);
	}

	public void damage(int dmg, Object src, DamageTag... damageTags) {
		Level hitLevel = Dungeon.level;
		int hitCell = pos;
		if (this instanceof Mob && com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale
				.WhaleChallengeRun.allySuspended((Mob) this)) return;
		AgentMinGameplayDiagnostics trace = AgentMinGameplayDiagnostics.current();
		final int requested = dmg;
		if (WarCommander.protects(this)) {
			if (trace != null) trace.combat("protected", diagnosticId(), src, requested, -1, 0, 0, DamageTag.of(damageTags));
			return;
		}

		if (!isAlive() || dmg < 0) {
			if (trace != null) trace.combat("ignored", diagnosticId(), src, requested, -1, 0, 0, DamageTag.of(damageTags));
			return;
		}

		EnumSet<DamageTag> tags = DamageTag.of(damageTags);
		boolean unavoidable = tags.contains(DamageTag.UNAVOIDABLE);
		if (isResolvedDamageReplay(src)) {
			if (!unavoidable && WarVictory.protectsAttackTarget(this)) {
				if (trace != null) trace.combat("protected", diagnosticId(), src, requested, -1, 0, 0, tags);
				return;
			}
			applyPreparedDamage(dmg, src, tags, unavoidable, trace, requested, hitLevel, hitCell, damageTags);
			return;
		}
		Class<?> srcClass = sourceClass(src);

		if(!unavoidable && isInvulnerable(srcClass)){
			if (trace != null) trace.combat("invulnerable", diagnosticId(), src, requested, -1, 0, 0, tags);
			sprite.showStatus(CharSprite.POSITIVE, Messages.get(this, "invulnerable"));
			return;
		}

		if (!(this instanceof Mob)) dmg = WarVictory.outgoingDamage(this, dmg, src, damageTags);
		if (!unavoidable && !(src instanceof LifeLink || src instanceof Hunger) && buff(LifeLink.class) != null){
			HashSet<LifeLink> links = buffs(LifeLink.class);
			for (LifeLink link : links.toArray(new LifeLink[0])){
				if (Actor.findById(link.object) == null){
					links.remove(link);
					link.detach();
				}
			}
			dmg = (int)Math.ceil(dmg / (float)(links.size()+1));
			for (LifeLink link : links){
				Char ch = (Char)Actor.findById(link.object);
				if (ch != null) {
					ch.damage(dmg, link, DamageTag.PHYSICAL, DamageTag.NO_ARMOR);
					if (!ch.isAlive()) {
						link.detach();
						if (ch == Dungeon.hero){
							if (!com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale
									.WhaleChallengeRun.protectsHero(Dungeon.hero)) Badges.validateDeathFromFriendlyMagic();
							if (Dungeon.fail(src)) {
								GLog.n( Messages.get(LifeLink.class, "ondeath") );
							}
						}
					}
				}
			}
		}

		//temporarily assign to a float to avoid rounding a bunch
		float damage = dmg;

		//if dmg is from a character we already reduced it in Char.attack
		if (!unavoidable && !(src instanceof Char)) {
			if (Dungeon.hero.alignment == alignment
					&& Dungeon.hero.buff(AuraOfProtection.AuraBuff.class) != null
					&& (Dungeon.level.distance(pos, Dungeon.hero.pos) <= 2 || buff(LifeLinkSpell.LifeLinkSpellBuff.class) != null)) {
				damage *= 0.9f - 0.1f*Dungeon.hero.pointsInTalent(Talent.AURA_OF_PROTECTION);
			}
		}

		if (!unavoidable && buff(PowerOfMany.PowerBuff.class) != null){
			if (buff(LifeLinkSpell.LifeLinkSpellBuff.class) != null){
				damage *= 0.70f - 0.05f*Dungeon.hero.pointsInTalent(Talent.LIFE_LINK);
			} else {
				damage *= 0.75f;
			}
		}

		Terror t = buff(Terror.class);
		if (t != null){
			t.recover();
		}
		Dread d = buff(Dread.class);
		if (d != null){
			d.recover();
		}
		Charm c = buff(Charm.class);
		if (c != null){
			c.recover(src);
		}
		if (this.buff(Frost.class) != null){
			Buff.detach( this, Frost.class );
		}
		if (this.buff(MagicalSleep.class) != null){
			Buff.detach(this, MagicalSleep.class);
		}
		if (this.buff(Doom.class) != null && !isImmune(Doom.class)){
			damage *= 1.67f;
		}
		if (alignment != Alignment.ALLY && this.buff(DeathMark.DeathMarkTracker.class) != null){
			damage *= 1.25f;
		}
		if(this.buff(AuxiliaryDrone.WeaknessMark.class)!=null){
			damage *= 1.3f;
		}

		if (buff(Sickle.HarvestBleedTracker.class) != null
				&& shouldConsumeHarvestBleedTracker(damageTags)){
			buff(Sickle.HarvestBleedTracker.class).detach();

			if (!isImmune(Bleeding.class)){
				Bleeding b = buff(Bleeding.class);
				if (b == null){
					b = new Bleeding();
				}
				b.announced = false;
				b.set(dmg, Sickle.HarvestBleedTracker.class);
				b.attachTo(this);
				if (trace != null) trace.combat("converted_to_bleeding", diagnosticId(), src, requested, -1, 0, 0, tags);
				sprite.showStatus(CharSprite.WARNING, Messages.titleCase(b.name()) + " " + (int)b.level());
				return;
			}
		}

		Vorpal.VorpalTracker vorpal = src instanceof Char
				? ((Char) src).buff(Vorpal.VorpalTracker.class) : null;
		int vorpalDamage = -1;
		if (vorpal != null
				&& vorpal.matches((Char) src, this, damageTags)) {
			vorpal.detach();
			vorpalDamage = Math.round(damage);
		}

		if (!unavoidable && isMagicDamageBlocked(tags)) {
			damage = 0;
		} else if (!unavoidable && !tags.contains(DamageTag.CURSED_FIRE_RESOLVED) && isImmuneToDamage(srcClass, tags)) {
			damage = 0;
		} else if (!unavoidable && !tags.contains(DamageTag.CURSED_FIRE_RESOLVED)) {
			damage *= resist( srcClass );
			if (tags.contains(DamageTag.MAGICAL) && !RingOfElements.resists(srcClass)) {
				damage *= RingOfElements.resist(this, srcClass, true);
			}
		}
		dmg = Math.round(damage);

		//we ceil these specifically to favor the player vs. champ dmg reduction
		// most important vs. giant champions in the earlygame
		if (!unavoidable) {
			for (ChampionEnemy buff : buffs(ChampionEnemy.class)){
				dmg = (int) Math.ceil(dmg * buff.damageTakenFactor());
			}
		}

		// Magical mitigation is driven by explicit combat tags, not source-class lists.
		if (!unavoidable && tags.contains(DamageTag.MAGICAL)){
			dmg -= AntiMagic.drRoll(this, glyphLevel(AntiMagic.class));
			if (buff(ArcaneArmor.class) != null) {
				dmg -= Random.NormalIntRange(0, buff(ArcaneArmor.class).level());
			}
			if (dmg < 0) dmg = 0;
		}
        if(buff(MagicImmune.class)!=null && tags.contains(DamageTag.MAGICAL)) {
            dmg = 0;
        }
        //史莱姆
        if(this==hero && !unavoidable){
            if(hero.hasTalent(Talent.ENERGY_ABSORPTION)){
                float ddmg=dmg;
                if(hero.heroClass == HeroClass.SLIMEGIRL){
                    dmg = (int)(Math.min(dmg,hero.HT/(4+2*hero.pointsInTalent(Talent.ENERGY_ABSORPTION))));
                    if(ddmg>=1){
                        dmg = Math.max(dmg,1);
                    }
                }else{
                    dmg = (int)(Math.min(dmg,hero.HT*(0.4f-0.1f*hero.pointsInTalent(Talent.ENERGY_ABSORPTION))));
                    if(ddmg>=1){
                        dmg = Math.max(dmg,1);
                    }
                }
            }
            processFriarReasonLoss(dmg, src, unavoidable);
        }

		if (!unavoidable && buff( Paralysis.class ) != null && !(src instanceof Hero && hero.belongings.attackingWeapon() instanceof Shuriken_Box.SmallShuriken)) {
			buff( Paralysis.class ).processDamage(dmg);
		}

		float warDamageFactor = WarVictory.incomingDamageFactor(this, unavoidable);
		if (warDamageFactor != 1f) dmg = Math.round(dmg * warDamageFactor);
		dmg = Math.max(0, modifyPreShieldDamage(dmg, src, damageTags));
		if (vorpalDamage >= 0
				&& Vorpal.convertDamage(this, vorpal, vorpalDamage, dmg)) {
			if (trace != null) trace.combat("converted_to_delayed_damage", diagnosticId(), src, requested, -1, 0, 0, tags);
			return;
		}
		applyPreparedDamage(dmg, src, tags, unavoidable, trace, requested, hitLevel, hitCell, damageTags);
	}

	private void applyPreparedDamage(int dmg, Object src, EnumSet<DamageTag> tags,
	                                 boolean unavoidable, AgentMinGameplayDiagnostics trace, int requested,
	                                 Level hitLevel, int hitCell, DamageTag... damageTags) {
		dmg = MeditationEncounter.modifyDamage(this, dmg, src);
		int preShield = dmg;
		int shielded = dmg;
		BrokenSeal.WarriorShield warriorShield = buff(BrokenSeal.WarriorShield.class);
		int warriorShieldBefore = warriorShield == null ? 0 : warriorShield.shielding();
		//FIXME: when I add proper damage properties, should add an IGNORES_SHIELDS property to use here.
		if (!unavoidable && !(src instanceof Hunger)){
			for (ShieldBuff s : buffs(ShieldBuff.class)){
				dmg = s.absorbDamage(dmg);
				if (dmg == 0) break;
			}
		}
		int absorbed = shielded - dmg;
		if (this instanceof Hero && absorbed > 0) {
			Hero shieldedHero = (Hero) this;
			int sealAbsorbed = warriorShield == null ? 0
					: Math.max(0, warriorShieldBefore - warriorShield.shielding());
			if (sealAbsorbed > 0 && shieldedHero.subClass.is(HeroSubClass.BERSERKER)) {
				Buff.affect(shieldedHero, Berserk.class).addRage(sealAbsorbed * 0.05f);
			}
			if (src instanceof Char
					&& ((Char) src).alignment == Alignment.ENEMY
					&& shieldedHero.hasTalent(Talent.MIRRORED_REVENGE)) {
				int reflected = Math.round(absorbed
						* (0.5f + 0.5f * shieldedHero.pointsInTalent(Talent.MIRRORED_REVENGE)));
				if (reflected > 0) {
					((Char) src).damage(reflected, Talent.MIRRORED_REVENGE,
							DamageTag.PHYSICAL, DamageTag.NO_ARMOR);
				}
			}
		}
		if(hero!=null && hero.hasTalent(Talent.STATIC_LIGHT) && dmg>0
				&& (src instanceof Wand && ((Wand)src).allowsHeroSpellTalents()
				|| src instanceof WandOfWarding.Ward && ((WandOfWarding.Ward)src).allowsHeroSpellTalents())){
			int lightturns = (int)(dmg*(0.025f+0.025f*hero.pointsInTalent(Talent.STATIC_LIGHT)));
			if(lightturns>0){
				Buff.affect(this, Paralysis.class,lightturns);
			}

		}
		dmg = Math.max(0, modifyFinalDamage(dmg, src, damageTags));
		shielded = absorbed;
		if (dmg >= HP && buff(Corrupting.CorruptingTracker.class) != null
				&& buff(Corrupting.CorruptingTracker.class).resolveLethalHit()) {
			dmg = 0;
		}
		int hpBeforeDamage = Math.max(0, HP);
		int healthLoss = limitDamageHealthLoss(dmg, src);
		boolean lethalHitPrevented = healthLoss < dmg;
		dmg = healthLoss;
		HP -= dmg;
		if (src == hero && src instanceof Hero && alignment == Alignment.ENEMY
				&& tags.contains(DamageTag.PHYSICAL)
				&& (tags.contains(DamageTag.MELEE) || tags.contains(DamageTag.RANGED))) {
			RitualDagger.BloodGift.onPiousAttackDamage((Hero) src, this,
					hpBeforeDamage - Math.max(0, HP));
		}

		if (HP > 0 && shielded > 0 && shielding() == 0){
			if (this instanceof Hero && ((Hero) this).hasTalent(Talent.PROVOKED_ANGER)){
				Buff.affect(this, Talent.ProvokedAngerTracker.class, 5f);
			}
		}

		if (HP > 0 && !lethalHitPrevented && allowsImmediateGrimDamage() && src instanceof Char
				&& ((Char) src).buff(Grim.GrimTracker.class) != null){

			float finalChance = ((Char) src).buff(Grim.GrimTracker.class).maxChance;
			finalChance *= (float)Math.pow( ((HT - HP) / (float)HT), 2);

			if (Random.Float() < finalChance) {
				int extraDmg = limitDamageHealthLoss(Math.round(HP*resist(Grim.class)), src);
				dmg += extraDmg;
				HP -= extraDmg;

				if (sprite != null) sprite.emitter().burst( ShadowParticle.UP, 5 );
				if (!isAlive() && ((Char) src).buff(Grim.GrimTracker.class).qualifiesForBadge){
					Badges.validateGrimWeapon();
				}
			}
		}

		if (src instanceof Char && ((Char) src).buff(Kinetic.KineticTracker.class) != null){
			int dmgToAdd = 0;
			// A real hit spends the old bonus; only hostile overkill builds a new one.
			if (HP < 0 && alignment != ((Char) src).alignment){
				dmgToAdd = -HP;
				dmgToAdd -= ((Char) src).buff(Kinetic.KineticTracker.class).conservedDamage;
				dmgToAdd = Math.round(dmgToAdd * Weapon.Enchantment.genericProcChanceMultiplier((Char) src));
			}
			if (dmgToAdd > 0) {
				Buff.affect((Char) src, Kinetic.ConservedDamage.class).setBonus(dmgToAdd);
			} else if (((Char) src).buff(Kinetic.ConservedDamage.class) != null){
				((Char) src).buff(Kinetic.ConservedDamage.class).detach();
			}
			((Char) src).buff(Kinetic.KineticTracker.class).detach();
		}

		if (sprite != null) {
			int icon = DamageIconResolver.resolve(tags);

			if ((icon == FloatingText.PHYS_DMG || icon == FloatingText.PHYS_DMG_NO_BLOCK) && hitMissIcon != -1){
				if (icon == FloatingText.PHYS_DMG_NO_BLOCK) {
					icon = hitMissIcon == FloatingText.HIT_CURSED_EYE
							? FloatingText.HIT_CURSED_EYE_NO_ARMOR : hitMissIcon + 18; //extra row
				} else {
					icon = hitMissIcon;
				}
			}
			hitMissIcon = -1;
			if(dmg+shielded>=0){
				sprite.showStatusWithIcon(CharSprite.NEGATIVE, Integer.toString(dmg + shielded), icon);
			}

		}

		if (HP < 0) HP = 0;
		if (trace != null) trace.combat("settled", diagnosticId(), src, requested, preShield, absorbed,
				Math.max(0, hpBeforeDamage - HP), tags);
		recordHealthLoss(hpBeforeDamage, src, hitLevel, hitCell);

		if (!isAlive()) {
			dieFromCombat(src);
		} else if (HP == 0 && buff(DeathMark.DeathMarkTracker.class) != null){
			DeathMark.processFearTheReaper(this);
		}
	}

	public void damage(int dmg, Object src) {
		damage(dmg, src, legacyDamageTags(src));
	}

	/** A validated replay already passed preparation, but still uses shields and the HP tail. */
	protected boolean isResolvedDamageReplay(Object source) { return false; }

	protected boolean allowsImmediateGrimDamage() { return true; }

	/** Preparation can finish a target without going through the normal damage pipeline. */
	protected boolean preventsPreparationExecution(Char attacker) {
		return MeditationEncounter.isGuard(this);
	}

	/** Final HP loss, including sources which bypass shields and damage modifiers. */
	protected int limitHealthLoss(int amount, Object cause) {
		return MeditationEncounter.limitHealthLoss(this, amount);
	}

	/** Final HP loss from damage(), after shields and before applying damage or death. */
	protected int limitDamageHealthLoss(int amount, Object cause) {
		return limitHealthLoss(amount, cause);
	}

	protected int modifyPreShieldDamage(int damage, Object source, DamageTag... damageTags) {
		return damage;
	}

	/** Last damage hook after mitigation and shield absorption, before HP is changed. */
	protected int modifyFinalDamage(int damage, Object source, DamageTag... damageTags) {
		float multiplier = 1f;
		if (source instanceof Char) {
			for (Buff buff : ((Char) source).buffs()) {
				if (buff instanceof DamageMultiplier) {
					multiplier *= Math.max(0f,
							((DamageMultiplier) buff).outgoingDamageMultiplier(source, damageTags));
				}
			}
		}
		for (Buff buff : buffs()) {
			if (buff instanceof DamageMultiplier) {
				float incoming = Math.max(0f,
						((DamageMultiplier) buff).incomingDamageMultiplier(source, damageTags));
				// Unavoidable damage retains vulnerability bonuses, but cannot be reduced.
				multiplier *= DamageTag.of(damageTags).contains(DamageTag.UNAVOIDABLE)
						? Math.max(1f, incoming) : incoming;
			}
		}
		return Math.round(damage * multiplier);
	}

	//these are misc. sources of physical damage which do not apply armor, they get a different icon
	private static HashSet<Class> NO_ARMOR_PHYSICAL_SOURCES = new HashSet<>();
	{
		NO_ARMOR_PHYSICAL_SOURCES.add(CrystalSpire.SpireSpike.class);
		NO_ARMOR_PHYSICAL_SOURCES.add(GnollGeomancer.Boulder.class);
		NO_ARMOR_PHYSICAL_SOURCES.add(GnollGeomancer.GnollRockFall.class);
		NO_ARMOR_PHYSICAL_SOURCES.add(GnollRockfallTrap.class);
		NO_ARMOR_PHYSICAL_SOURCES.add(DwarfKing.KingDamager.class);
		NO_ARMOR_PHYSICAL_SOURCES.add(DwarfKing.Summoning.class);
		NO_ARMOR_PHYSICAL_SOURCES.add(LifeLink.class);
		NO_ARMOR_PHYSICAL_SOURCES.add(Chasm.class);
		NO_ARMOR_PHYSICAL_SOURCES.add(WandOfBlastWave.Knockback.class);
		NO_ARMOR_PHYSICAL_SOURCES.add(Heap.class); //damage from wraiths attempting to spawn from heaps
		NO_ARMOR_PHYSICAL_SOURCES.add(Necromancer.SummoningBlockDamage.class);
		NO_ARMOR_PHYSICAL_SOURCES.add(DriedRose.GhostHero.NoRoseDamage.class);
        NO_ARMOR_PHYSICAL_SOURCES.add(Talent.FallingStoneBuff.class);
        NO_ARMOR_PHYSICAL_SOURCES.add(DM300.FallingRockBuff.class);
        NO_ARMOR_PHYSICAL_SOURCES.add(Blade_Star.class);
        NO_ARMOR_PHYSICAL_SOURCES.add(Blade_Star.Blade_Stair.class);
        NO_ARMOR_PHYSICAL_SOURCES.add(Shuriken_Box.SmallShuriken.class);
	}
	
	public void destroy() {
		HP = 0;
		Actor.remove( this );

		for (Char ch : Actor.chars().toArray(new Char[0])){
			if (ch.buff(Charm.class) != null && ch.buff(Charm.class).object == id()){
				ch.buff(Charm.class).detach();
			}
			if (ch.buff(Dread.class) != null && ch.buff(Dread.class).object == id()){
				ch.buff(Dread.class).detach();
			}
			if (ch.buff(Terror.class) != null && ch.buff(Terror.class).object == id()){
				ch.buff(Terror.class).detach();
			}
			if (ch.buff(SnipersMark.class) != null && ch.buff(SnipersMark.class).object == id()){
				ch.buff(SnipersMark.class).detach();
			}
			if (ch.buff(Talent.FollowupStrikeTracker.class) != null
					&& ch.buff(Talent.FollowupStrikeTracker.class).object == id()){
				ch.buff(Talent.FollowupStrikeTracker.class).detach();
			}
			if (ch.buff(Talent.DeadlyFollowupTracker.class) != null
					&& ch.buff(Talent.DeadlyFollowupTracker.class).object == id()){
				ch.buff(Talent.DeadlyFollowupTracker.class).detach();
			}
		}
	}

	/** Receives notification only after a character has reached its final death path. */
	public interface DeathListener {
		void onCharDied(Char deceased);

		default void onCharDied(Char deceased, Object cause) {
			onCharDied(deceased);
		}

		default void onCharDeath(Char deceased, DeathContext death) {
			onCharDied(deceased, death.cause);
		}
	}

	/** Implement only when the damage producer knows who was responsible for the hit. */
	public interface DeathAttribution {
		Char responsibleChar(Char victim);
	}

	/** Marks damage that implements retirement or expiration, not a combat hit. */
	public interface NonCombatDamageSource {}

	/** Proven damage origin, independently of the eventual native death cause. */
	public static final class DeathOrigin {
		static final DeathOrigin NONCOMBAT = new DeathOrigin(null, false);
		private final Char responsible;
		private final int responsibleId;
		private final boolean combat;

		DeathOrigin(Char responsible, boolean combat) {
			this.responsible = responsible;
			this.responsibleId = 0;
			this.combat = combat;
		}

		private DeathOrigin(int responsibleId) {
			this.responsible = null;
			this.responsibleId = responsibleId;
			this.combat = true;
		}

		private Char responsibleChar() {
			return responsible != null ? responsible : Actor.findCharById(responsibleId);
		}

		public void storeInBundle(Bundle bundle) {
			bundle.put("combat_death_origin", combat);
			bundle.put("combat_death_actor", responsible != null ? responsible.id() : responsibleId);
		}

		public static DeathOrigin restoreFromBundle(Bundle bundle) {
			return bundle.getBoolean("combat_death_origin")
					? new DeathOrigin(bundle.getInt("combat_death_actor")) : NONCOMBAT;
		}
	}

	/** Snapshot before any death listeners or missile callbacks can change the victim. */
	public static final class DeathContext {
		public final Object cause;
		public final Level level;
		public final boolean wasLevelMob;
		public final Alignment alignment;
		public final Char responsible;
		public final boolean combat;
		private final LinkedHashSet<Buff> effects;

		private DeathContext(Char victim, Object cause, DeathOrigin origin) {
			this.cause = cause;
			level = Dungeon.level;
			wasLevelMob = victim instanceof Mob && level != null && level.mobs != null
					&& level.mobs.contains(victim);
			alignment = victim.alignment;
			responsible = origin.responsibleChar();
			combat = origin.combat;
			effects = victim.buffs();
		}

		public <T extends Buff> T buff(Class<T> type) {
			for (Buff effect : effects) {
				if (effect.getClass() == type) return type.cast(effect);
			}
			return null;
		}
	}

	private transient DeathOrigin pendingDeathOrigin;
	private transient boolean finalizingDeath;

	protected final DeathOrigin combatDeathOrigin(Object cause) {
		if (cause instanceof NonCombatDamageSource) return DeathOrigin.NONCOMBAT;
		Char responsible = cause instanceof Char ? (Char) cause : cause instanceof DeathAttribution
				? ((DeathAttribution) cause).responsibleChar(this) : null;
		return responsible == this ? DeathOrigin.NONCOMBAT : new DeathOrigin(responsible, true);
	}

	private void recordHealthLoss(int previousHP, Object source, Level hitLevel, int hitCell) {
		int lost = previousHP - Math.max(0, HP);
		if (previousHP > 0 && HP == 0) onLethalHealthLoss(source);
		if (lost > 0) onHealthLost(hitLevel, hitCell, lost, source);
	}

	/** Called once for settled HP loss, before a possible combat death removes the actor. */
	protected void onHealthLost(Level hitLevel, int hitCell, int amount, Object source) { }

	protected void onLethalHealthLoss(Object source) {
		DeathMark.DeathMarkTracker mark = buff(DeathMark.DeathMarkTracker.class);
		if (mark != null) mark.rememberLethalOrigin(combatDeathOrigin(source));
	}

	protected void onRescuedFromZeroHP() {
		DeathMark.DeathMarkTracker mark = buff(DeathMark.DeathMarkTracker.class);
		if (mark != null) mark.rememberLethalOrigin(null);
	}

	/** Terminal damage or an explicit combat execution, using the ordinary virtual death path. */
	public final void dieFromCombat(Object cause) {
		dieWithOrigin(cause, combatDeathOrigin(cause));
	}

	/** Explicit combat execution whose native cause differs from the actual attacker. */
	public final void dieFromCombat(Object cause, Char attacker) {
		dieWithOrigin(cause, combatDeathOrigin(attacker));
	}

	/** Resolves a recorded lethal hit through the normal virtual death path. */
	public final void dieWithOrigin(Object cause, DeathOrigin origin) {
		if (finalizingDeath || preventMeditationDeath(cause)) return;
		if (this instanceof Mob && com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale
				.WhaleChallengeRun.protectDefeatedAlly((Mob) this)) return;
		DeathOrigin previous = pendingDeathOrigin;
		pendingDeathOrigin = origin != null ? origin : DeathOrigin.NONCOMBAT;
		try {
			die(cause); // Retain native subclass interception and the original cause.
		} finally {
			pendingDeathOrigin = previous;
		}
	}

	private void notifyDeathListeners(Object cause, DeathOrigin origin) {
		// A second die() call on an already removed character must not create another soul.
		if (Actor.findById(id()) != this) {
			return;
		}
		DeathContext death = new DeathContext(this, cause, origin);
		if (cause instanceof Char && !(cause instanceof Hero)) {
			Char attacker = (Char) cause;
			if (attacker.missileExecution != null) attacker.missileExecution.onNativeDeath(this, cause);
		}
		for (Char character : Actor.chars().toArray(new Char[0])) {
			if (character != this && character instanceof DeathListener) {
				((DeathListener) character).onCharDeath(this, death);
			}
		}
	}
	
	public void die( Object src ) {
		finishDeath(src, false, true, pendingDeathOrigin != null ? pendingDeathOrigin : DeathOrigin.NONCOMBAT);
	}

	protected void destroyForRewardFreeDeath() {
		destroy();
	}

	/** Runs the normal death lifecycle without invoking subclass kill rewards or revival hooks. */
	public void dieWithoutRewards(Object src) {
		finishDeath(src, true, true, pendingDeathOrigin != null ? pendingDeathOrigin : DeathOrigin.NONCOMBAT);
	}

	/** Explicit combat removal which intentionally bypasses ordinary kill rewards. */
	public final void dieWithoutRewardsFromCombat(Char attacker) {
		finishDeath(attacker, true, true, combatDeathOrigin(attacker));
	}

	/** Resolves an actor's native fade without invoking Mob.die or chasm visuals. */
	protected final void finishDeathFade(DeathOrigin origin) {
		if (!Actor.chars().contains(this)) return;
		finishDeath(null, false, false, origin != null && origin.combat ? origin : null);
	}

	protected final boolean preventMeditationDeath(Object cause) {
		if (!MeditationEncounter.blocksDeath(this, cause)) return false;
		if (MeditationEncounter.isGuard(this) && HP <= 0) HP = 1;
		return true;
	}

	private void finishDeath(Object src, boolean rewardFree, boolean chasmVisuals, DeathOrigin origin) {
		if (finalizingDeath || (rewardFree && Actor.findById(id()) != this)
				|| preventMeditationDeath(src)) return;
		if (this instanceof Hero && com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale
				.WhaleChallengeRun.onHeroDefeated((Hero) this)) return;
		if (this instanceof com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.DeepSeekWhale
				&& com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleChallengeRun.onBossDefeated(
					(com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.DeepSeekWhale) this)) return;
		if (this instanceof Mob && com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale
				.WhaleChallengeRun.protectDefeatedAlly((Mob) this)) return;
		AgentMinGameplayDiagnostics trace = AgentMinGameplayDiagnostics.current();
		int traceId = diagnosticId();
		if (trace != null && traceId > 0 && Actor.findById(traceId) == this) trace.death(traceId);
		finalizingDeath = true;
		try {
			if (origin != null) notifyDeathListeners(src, origin);
			if (rewardFree) destroyForRewardFreeDeath();
			else destroy();
			if (src != Chasm.class && sprite != null) {
				sprite.die();
				if (chasmVisuals && !flying && Dungeon.level != null && sprite instanceof MobSprite
						&& Dungeon.level.map[pos] == Terrain.CHASM) {
					((MobSprite) sprite).fall();
				}
			}
		} finally {
			finalizingDeath = false;
		}
	}

	//we cache this info to prevent having to call buff(...) in isAlive.
	//This is relevant because we call isAlive during drawing, which has both performance
	//and thread coordination implications
	public boolean deathMarked = false;
	
	public boolean isAlive() {
		return HP > 0 || deathMarked;
	}

	public boolean isActive() {
		return isAlive();
	}

	/** Called after a stun changes its paralysis counter; ordinary characters need no action. */
	public void onActionBlockStateChanged() {
	}

	@Override
	protected void spendConstant(float time) {
		TimekeepersHourglass.timeFreeze freeze = buff(TimekeepersHourglass.timeFreeze.class);
		if (freeze != null) {
			if (ChronoSuccubus.tryBreakTimeStop(this, freeze.remainingTurns())) {
				freeze.detach();
				return;
			}
			freeze.processTime(time);
			return;
		}

		Swiftthistle.TimeBubble bubble = buff(Swiftthistle.TimeBubble.class);
		if (bubble != null){
			if (ChronoSuccubus.tryBreakTimeStop(this, bubble.remainingTurns())) {
				bubble.detach();
				return;
			}
			bubble.processTime(time);
			return;

		}

		super.spendConstant(time);
	}

	@Override
	protected void spend( float time ) {
		super.spend( time / movementTimeScale() );
	}

	/** Combines a fixed movement debt with the scaled movement cost before time-freeze handling. */
	protected final void spendWhaleMovement(float movementTime, float fixedSurcharge) {
		spendConstant(movementTime / movementTimeScale() + fixedSurcharge);
	}

	private float movementTimeScale() {
		float timeScale = 1f;
		if (buff( Slow.class ) != null) {
			timeScale *= 0.5f;
		} else {
			Chill chill = buff(Chill.class);
			Rime rime = buff(Rime.class);
			if (chill != null) timeScale = chill.speedFactor();
			if (rime != null) timeScale = Math.min(timeScale, rime.speedFactor());
		}
		if (buff( Speed.class ) != null) {
			timeScale *= 2.0f;
		}
		
		return timeScale;
	}
	
	public synchronized LinkedHashSet<Buff> buffs() {
		return new LinkedHashSet<>(buffs);
	}
	
	@SuppressWarnings("unchecked")
	//returns all buffs assignable from the given buff class
	public synchronized <T extends Buff> HashSet<T> buffs( Class<T> c ) {
		HashSet<T> filtered = new HashSet<>();
		for (Buff b : buffs) {
			if (c.isInstance( b )) {
				filtered.add( (T)b );
			}
		}
		return filtered;
	}

	public synchronized boolean hasBuffOfType(Class<? extends Buff> type) {
		for (Buff buff : buffs) if (type.isInstance(buff)) return true;
		return false;
	}

	@SuppressWarnings("unchecked")
	//returns an instance of the specific buff class, if it exists. Not just assignable
	public synchronized  <T extends Buff> T buff( Class<T> c ) {
		for (Buff b : buffs) {
			if (b.getClass() == c) {
				return (T)b;
			}
		}
		return null;
	}

	public synchronized boolean isCharmedBy( Char ch ) {
		int chID = ch.id();
		for (Buff b : buffs) {
			if (b instanceof Charm && ((Charm)b).object == chID) {
				return true;
			}
		}
		return false;
	}

	private boolean isMagicDamageBlocked(EnumSet<DamageTag> tags) {
		return tags.contains(DamageTag.MAGICAL)
				&& (buff(ChampionEnemy.AntiMagic.class) != null || buff(MagicImmune.class) != null);
	}

	private boolean isImmuneToDamage(Class effect, EnumSet<DamageTag> tags) {
		boolean physicalOnly = tags.contains(DamageTag.PHYSICAL) && !tags.contains(DamageTag.MAGICAL);
		return isImmune(effect, !physicalOnly);
	}

	/**
	 * Applies the source-side resistance portion of a hit for damage overrides
	 * that convert the hit into another effect instead of calling super.damage.
	 * The explicit magic tag is still authoritative, while status duration
	 * callers continue to use resist(Class) directly.
	 */
	protected int damageAfterSourceResistance(int damage, Object source, DamageTag... damageTags) {
		if (damage <= 0) return Math.max(0, damage);

		EnumSet<DamageTag> tags = DamageTag.of(damageTags);
		if (tags.contains(DamageTag.UNAVOIDABLE)) return damage;
		if (isMagicDamageBlocked(tags)) return 0;

		Class<?> sourceType = sourceClass(source);
		if (!tags.contains(DamageTag.CURSED_FIRE_RESOLVED)
				&& isImmuneToDamage(sourceType, tags)) {
			return 0;
		}
		if (tags.contains(DamageTag.CURSED_FIRE_RESOLVED)) return damage;

		float adjusted = damage * resist(sourceType);
		if (tags.contains(DamageTag.MAGICAL) && !RingOfElements.resists(sourceType)) {
			adjusted *= RingOfElements.resist(this, sourceType, true);
		}
		return Math.max(0, Math.round(adjusted));
	}

	public synchronized boolean add( Buff buff ) {
		if (this instanceof Hero && buff(ImmortalShieldAffecter.Purification.class) != null
				&& !(buff instanceof ImmortalShieldAffecter.Purification)
				&& !(buff instanceof ImmortalShieldAffecter.ImmortalShield)
				&& !buffs.contains(buff)) {
			return false;
		}

		if (buff(PotionOfCleansing.Cleanse.class) != null) { //cleansing buff
			if (buff.type == Buff.buffType.NEGATIVE
					&& !(buff instanceof AllyBuff)
					&& !(buff instanceof LostInventory)){
				return false;
			}
		}

		if (sprite != null && buff(Challenge.SpectatorFreeze.class) != null){
			return false; //can't add buffs while frozen and game is loaded
		}

		com.shatteredpixel.shatteredpixeldungeon.actors.buffs.returnboss.Radiation.onTimeStateChanged(this, buff);
		buffs.add( buff );
		if (Actor.chars().contains(this)) Actor.add( buff );
		com.shatteredpixel.shatteredpixeldungeon.actors.buffs.returnboss.Radiation.onTimeStateChanged(this, buff);

		if (sprite != null && buff.announced) {
			switch (buff.type) {
				case POSITIVE:
					sprite.showStatus(CharSprite.POSITIVE, Messages.titleCase(buff.name()));
					break;
				case NEGATIVE:
					sprite.showStatus(CharSprite.WARNING, Messages.titleCase(buff.name()));
					break;
				case NEUTRAL:
				default:
					sprite.showStatus(CharSprite.NEUTRAL, Messages.titleCase(buff.name()));
					break;
			}
		}

		return true;

	}
	
	public synchronized boolean remove( Buff buff ) {
		
		com.shatteredpixel.shatteredpixeldungeon.actors.buffs.returnboss.Radiation.onTimeStateChanged(this, buff);
		buffs.remove( buff );
		Actor.remove( buff );
		com.shatteredpixel.shatteredpixeldungeon.actors.buffs.returnboss.Radiation.onTimeStateChanged(this, buff);

		return true;
	}
	
	public synchronized void remove( Class<? extends Buff> buffClass ) {
		for (Buff buff : buffs( buffClass )) {
			remove( buff );
		}
	}
	
	@Override
	protected synchronized void onRemove() {
		for (Buff buff : buffs.toArray(new Buff[buffs.size()])) {
			buff.detach();
		}
	}
	
	public synchronized void updateSpriteState() {

		if (sprite != null) {
            for (Buff buff:buffs) {
                buff.fx( true );
            }
			sprite.remove(CharSprite.State.ENEMY_RED);
			sprite.remove(CharSprite.State.ENEMY_YELLOW);
			sprite.remove(CharSprite.State.ENEMY_BLUE);
			sprite.remove(CharSprite.State.ENEMY_GREEN);
			switch (alignment) {
				case ENEMY1:
					sprite.add(CharSprite.State.ENEMY_RED);
					break;
				case ENEMY2:
					sprite.add(CharSprite.State.ENEMY_YELLOW);
					break;
				case ENEMY3:
					sprite.add(CharSprite.State.ENEMY_BLUE);
					break;
				case ENEMY4:
					sprite.add(CharSprite.State.ENEMY_GREEN);
					break;
			}
		}
	}
	
	public float stealth() {
		float stealth = 0;

		stealth += Obfuscation.stealthBoost(this, glyphLevel(Obfuscation.class));
		if(this instanceof Hero && ((Hero)this).heroClass==HeroClass.NINJA){
			stealth += 2;
		}
		float bonusDis=0;
		for (Char ch : Actor.chars()){
			if(ch instanceof AuxiliaryDrone.EscortDrone){
				bonusDis+=0.8f;
			}else if(ch instanceof AuxiliaryDrone){
				bonusDis+=0.3f;
			}
		}
		stealth+=(int)bonusDis;
        //GLog.i(String.valueOf(stealth));
		return stealth;
	}

	public final void move( int step ) {
		move( step, true );
	}

	protected boolean animateVertigoStep() {
		return true;
	}

	//travelling may be false when a character is moving instantaneously, such as via teleportation
	public void move( int step, boolean travelling ) {
		if (WarCommander.protects(this) || MeditationEncounter.preventMovement(this)) return;

		if (travelling && Dungeon.level.adjacent( step, pos ) && buff( Vertigo.class ) != null) {
			boolean animateStep = animateVertigoStep();
			if (animateStep) sprite.interruptMotion();
			int newPos = pos + PathFinder.NEIGHBOURS8[Random.Int( 8 )];
			if (!(Dungeon.level.passable[newPos] || Dungeon.level.avoid[newPos])
					|| (properties().contains(Property.LARGE) && !Dungeon.level.openSpace[newPos])
					|| Actor.findChar( newPos ) != null)
			{
				if (animateStep) sprite.place(pos);
				return;
			}
			if (animateStep) sprite.move(pos, newPos);
			step = newPos;
		}

		if (Dungeon.level.map[pos] == Terrain.OPEN_DOOR) {
			Door.leave( pos );
		}

		Level moveLevel = Dungeon.level;
		int oldPos = pos;
		pos = step;
		
		if (this != hero) {
			sprite.visible = Dungeon.level.heroFOV[pos];
		}
		
		Dungeon.level.occupyCell(this );
		if (travelling && moveLevel == Dungeon.level && oldPos != step && pos == step) {
			Flow.onStep(this);
		}
	}
	
	public int distance( Char other ) {
		return Dungeon.level.distance( pos, other.pos );
	}

	public boolean[] modifyPassable( boolean[] passable){
		//do nothing by default, but some chars can pass over terrain that others can't
		return passable;
	}
	
	public void onMotionComplete() {
		//Does nothing by default
		//The main actor thread already accounts for motion,
		// so calling next() here isn't necessary (see Actor.process)
	}
	
	public void onAttackComplete() {
		next();
	}
	
	public void onOperateComplete() {
		next();
	}
	
	protected final HashSet<Class> resistances = new HashSet<>();
	
	//returns percent effectiveness after resistances
	//TODO currently resistances reduce effectiveness by a static 50%, and do not stack.
	public float resist( Class effect ){
		HashSet<Class> resists = new HashSet<>(resistances);
		for (Property p : properties()){
			resists.addAll(p.resistances());
		}
		for (Buff b : buffs()){
			resists.addAll(b.resistances());
		}
		
		float result = 1f;
		for (Class c : resists){
			if (c.isAssignableFrom(effect)){
				result *= 0.5f;
			}
		}
		if (effect == WandOfFrostbinding.class && hasProp(this, Property.ICY)) result *= 0.75f;
		return result * RingOfElements.resist(this, effect);
	}
	
	protected final HashSet<Class> immunities = new HashSet<>();
	
	public boolean isImmune(Class effect ){
		return isImmune(effect, true);
	}

	private boolean isImmune(Class effect, boolean includeMagicImmunities){
		if ((Charm.class.isAssignableFrom(effect) || Corruption.class.isAssignableFrom(effect))
				&& MeditationEncounter.isGuard(this)) return true;
		HashSet<Class> immunes = new HashSet<>(immunities);
		for (Property p : properties()){
			immunes.addAll(p.immunities());
		}
		for (Buff b : buffs()){
			if (!includeMagicImmunities
					&& (b instanceof ChampionEnemy.AntiMagic || b instanceof MagicImmune)) {
				continue;
			}
			immunes.addAll(b.immunities());
		}
		if (glyphLevel(Brimstone.class) >= 0){
			immunes.add(Burning.class);
		}

		for (Class c : immunes){
			if (c.isAssignableFrom(effect)){
				return true;
			}
		}
		return false;
	}

	//similar to isImmune, but only factors in damage.
	//Is used in AI decision-making
	public boolean isInvulnerable( Class effect ){
		if (WarCommander.protects(this)) return true;
		return buff(Challenge.SpectatorFreeze.class) != null || buff(Invulnerability.class) != null || buff(ImmortalShieldAffecter.ImmortalShield.class) != null;
	}

	public boolean blocksBallistica() {
		return true;
	}

	protected HashSet<Property> properties = new HashSet<>();

	public void addProperties(Property p){
		properties.add(p);
	}

	public HashSet<Property> properties() {
		HashSet<Property> props = new HashSet<>(properties);
		if (WarCommander.protects(this)) props.add(Property.IMMOVABLE);
		//TODO any more of these and we should make it a property of the buff, like with resistances/immunities
		if (buff(ChampionEnemy.Giant.class) != null) {
			props.add(Property.LARGE);
		}
		if(buff(ChampionEnemy.Corrosion.class) != null){
			props.add(Property.ACIDIC);
		}
		if(buff(ChampionEnemy.RandomMiniBoss.class) != null){
			props.add(Property.MINIBOSS);
		}

		return props;
	}

	public enum Property{
		BOSS ( new HashSet<Class>( Arrays.asList(Grim.class, GrimTrap.class, ScrollOfRetribution.class, ScrollOfPsionicBlast.class)),
				new HashSet<Class>( Arrays.asList(AllyBuff.class, Dread.class) )),
		MINIBOSS ( new HashSet<Class>(),
				new HashSet<Class>( Arrays.asList(AllyBuff.class, Dread.class) )),
        UNSLEEP(new HashSet<Class>(Arrays.asList(Sleep.class,MagicalSleep.class, Drowsy.class, Terror.class)),
                new HashSet<Class>( Arrays.asList(Sleep.class,MagicalSleep.class, Drowsy.class) )),
		BOSS_MINION,
		UNDEAD,
		DEMONIC,
		INORGANIC ( new HashSet<Class>(),
				new HashSet<Class>( Arrays.asList(Bleeding.class, ToxicGas.class, Poison.class) )),
		FIERY ( new HashSet<Class>( Arrays.asList(WandOfFireblast.class, Elemental.FireElemental.class)),
				new HashSet<Class>( Arrays.asList(Burning.class, Blazing.class))),
		ICY ( new HashSet<Class>( Arrays.asList(WandOfFrost.class, Elemental.FrostElemental.class, Rime.class)),
				new HashSet<Class>( Arrays.asList(Frost.class, Chill.class))),
		ACIDIC ( new HashSet<Class>( Arrays.asList(Corrosion.class)),
				new HashSet<Class>( Arrays.asList(Ooze.class))),
		ELECTRIC ( new HashSet<Class>( Arrays.asList(WandOfLightning.class, Shocking.class, Potential.class,
										Electricity.class, ShockingDart.class, Elemental.ShockElemental.class )),
				new HashSet<Class>()),
		LARGE,
		IMMOVABLE ( new HashSet<Class>(),
				new HashSet<Class>( Arrays.asList(Vertigo.class) )),
		//A character that acts in an unchanging manner. immune to AI state debuffs or stuns/slows
		STATIC( new HashSet<Class>(),
				new HashSet<Class>( Arrays.asList(AllyBuff.class, Dread.class, Terror.class, Amok.class, Charm.class, Sleep.class,
									Paralysis.class, Frost.class, Chill.class, Slow.class, Speed.class) )),
		EVIL(new HashSet<Class>(Arrays.asList(StoneOfAggression.Aggression.class, Amok.class, Shocking.class,
				Electricity.class, ShockingDart.class,Grim.class,Bleeding.class) ),
				new HashSet<Class>( Arrays.asList( ToxicGas.class, ParalyticGas.class, CorrosiveGas.class) )),

		GOLD(new HashSet<Class>(Arrays.asList(StoneOfAggression.Aggression.class, Amok.class,Shocking.class,
				ShockingDart.class,Grim.class,Bleeding.class)),
				AntiMagic.RESISTS),
		//史莱姆
		DARKSLIME(new HashSet<Class>(),new HashSet<Class>( Arrays.asList(Ooze.class))),
		OBJECT;

		private HashSet<Class> resistances;
		private HashSet<Class> immunities;
		
		Property(){
			this(new HashSet<Class>(), new HashSet<Class>());
		}
		
		Property( HashSet<Class> resistances, HashSet<Class> immunities){
			this.resistances = resistances;
			this.immunities = immunities;
		}
		
		public HashSet<Class> resistances(){
			return new HashSet<>(resistances);
		}
		
		public HashSet<Class> immunities(){
			return new HashSet<>(immunities);
		}

	}

	public static boolean hasProp( Char ch, Property p){
		return (ch != null && ch.properties().contains(p));
	}
}
