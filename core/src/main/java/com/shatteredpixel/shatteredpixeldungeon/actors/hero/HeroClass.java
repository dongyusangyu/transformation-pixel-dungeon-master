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

package com.shatteredpixel.shatteredpixeldungeon.actors.hero;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.QuickSlot;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.GravityChaosTracker;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.HeroDisguise;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Reason;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.RuneMark;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Suffering;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Virtue;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.Ratmogrify;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.cleric.AscendedForm;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.cleric.PowerOfMany;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.cleric.Trinity;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.dm400.Discharge_Gas;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.dm400.HoneyComb;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.dm400.Routine;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.duelist.Challenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.duelist.ElementalStrike;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.duelist.Feint;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.freeman.SalesContract;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.friar.ConcentratedPotion;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.friar.HolyPrayer;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.friar.ReasonDose;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.huntress.NaturesPower;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.huntress.SpectralBlades;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.huntress.SpiritHawk;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.mage.ElementalBlast;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.mage.WarpBeacon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.mage.WildMagic;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ninja.Decoy;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ninja.OneSword;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ninja.SpiderJar;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.princess.KingBlade;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.princess.MarchForward;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.princess.TabooMagic;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.rogue.DeathMark;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.rogue.ShadowClone;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.rogue.SmokeBomb;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.slime.MadSlime;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.slime.RapidWaterfall;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.slime.SpringSpell;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.warrior.Endure;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.warrior.HeroicLeap;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.warrior.Shockwave;
import com.shatteredpixel.shatteredpixeldungeon.custom.ch.ChallengeBag;
import com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.AgentMinBridgeConfig;
import com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.AgentMinRuntimeLog;
import com.shatteredpixel.shatteredpixeldungeon.custom.dict.DictBook;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.BackpackCleaner;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.BlobsEmitter;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.BuffAffecter;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.CustomWand;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.CustomRatSpawner;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.CustomWeapon;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.EnemyAttributeModifier;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.ImmortalShieldAffecter;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.LevelTeleporter;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.MobAttributeViewer;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.MobPlacer;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.ScrollOfDebug;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.StrengthSetting;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.TerrainPlacer;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.TestBag;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.TestBag1;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.TimeReverser;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.TowerMobPlacer;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.TrapPlacer;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.generator.LazyTest;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.generator.TestAlignment;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.generator.TestArmor;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.generator.TestArtifact;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.generator.TestMelee;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.generator.TestMissile;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.generator.TestPotion;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.generator.TestRing;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.generator.TestSublimation;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.generator.TestSpecialization;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.generator.TestTalent;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Amulet;
import com.shatteredpixel.shatteredpixeldungeon.items.BrokenSeal;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.SpecialPackage;
import com.shatteredpixel.shatteredpixeldungeon.items.Stylus;
import com.shatteredpixel.shatteredpixeldungeon.items.Waterskin;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClothArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.SlimeArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CloakOfShadows;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HolyTome;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.InstructionTool;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Shuriken_Box;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.HikingBackpack;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.MagicalHolster;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.PotionBandolier;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.ScrollHolder;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.VelvetPouch;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfExperience;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHaste;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfInvisibility;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLevitation;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLiquidFlame;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfMindVision;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfPurity;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfKing;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfIdentify;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfLullaby;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMagicMapping;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMirrorImage;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRage;
import com.shatteredpixel.shatteredpixeldungeon.items.ScrollOfSublimation;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRecharging;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRemoveCurse;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRetribution;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTerror;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTransmutation;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfEnchantment;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfMetamorphosis;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.RubbingsTome;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.TransformSpell;
import com.shatteredpixel.shatteredpixeldungeon.items.treasures.AlMughiraPyxis;
import com.shatteredpixel.shatteredpixeldungeon.items.treasures.BlacasEwer;
import com.shatteredpixel.shatteredpixeldungeon.items.treasures.BookOfKells;
import com.shatteredpixel.shatteredpixeldungeon.items.treasures.CholaNataraja;
import com.shatteredpixel.shatteredpixeldungeon.items.treasures.Treasures;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfMagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SprayGun;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Bracer;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Cudgel;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Dagger;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Gloves;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.LatherWhip;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Rapier;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.SpearOfConqueror;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Wakizashi;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.WalkStick;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.WornShortsword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.DamageGear;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.LuckyCoin;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.RuneString;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.SlimeBall;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ThrowingKnife;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ThrowingSpike;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ThrowingStone;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.Reflection;

import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public enum HeroClass {

	WARRIOR( HeroSubClass.BERSERKER, HeroSubClass.GLADIATOR ),
	MAGE( HeroSubClass.BATTLEMAGE, HeroSubClass.WARLOCK ),
	ROGUE( CloakOfShadows.class, HeroSubClass.ASSASSIN, HeroSubClass.FREERUNNER ),
	HUNTRESS( HeroSubClass.SNIPER, HeroSubClass.WARDEN ),
	DUELIST( HeroSubClass.CHAMPION, HeroSubClass.MONK ),
	CLERIC( HolyTome.class, HeroSubClass.PRIEST, HeroSubClass.PALADIN ),
	FREEMAN(HeroSubClass.FREEMAN),
	SLIMEGIRL( HeroSubClass.WATERSLIME, HeroSubClass.DARKSLIME),
	NINJA(Shuriken_Box.class,HeroSubClass.TATTEKI_NINJA,HeroSubClass.NINJA_MASTER),
	DM400(InstructionTool.class,HeroSubClass.AT400,HeroSubClass.AU400),
    PRINCESS(HeroSubClass.RUNEMAGE,HeroSubClass.COMBATMASTER),
    FRIAR(HeroSubClass.ALCHEMIST,HeroSubClass.PIOUS),
	RATKING(CloakOfShadows.class,HeroSubClass.KING);
	//COMMON( HeroSubClass.BERSERKER, HeroSubClass.GLADIATOR ),
    //ADVANCED(HeroSubClass.BERSERKER, HeroSubClass.GLADIATOR );

	private HeroSubClass[] subClasses;
	public final Class<? extends Artifact> initialArtifact;

	HeroClass( HeroSubClass...subClasses ) {
		this(null, subClasses);
	}

	HeroClass(Class<? extends Artifact> initialArtifact,
			HeroSubClass...subClasses) {
		this.subClasses = subClasses;
		this.initialArtifact = initialArtifact;
	}

	public void initHero( Hero hero ) {

		hero.heroClass = this;
		Talent.initClassTalents(hero);



		Item i = new ClothArmor().identify();
		if (!Challenges.isItemBlocked(i)) hero.belongings.armor = (ClothArmor)i;

		Waterskin[] water = new Waterskin[1];
		collectStartingItems(Dungeon.challenges, (type, quantity) -> {
			Item item = collectStartingItem(type, quantity, Dungeon.challenges);
			if (item instanceof Waterskin) water[0] = (Waterskin) item;
		}, Dungeon.LimitedDrops::drop);
        /*
		if (AgentMinBridgeConfig.ENABLED) {
			Item stylus = new Stylus();
			if (stylus.collect()) {
				AgentMinRuntimeLog.log("startup stylus granted for item head verification");
			}
		}

         */
		Waterskin waterskin = water[0];
		startingKnownItems(type -> Reflection.newInstance(type).identify());
		hero.updateHT(true);

		//new ScrollOfEnchantment().quantity(10000).collect();
		switch (this) {
			case WARRIOR: default:
				initWarrior( hero );
				break;

			case MAGE:
				initMage( hero );
				break;

			case ROGUE:
				initRogue( hero );
				break;

			case HUNTRESS:
				initHuntress( hero );
				break;

			case DUELIST:
				initDuelist( hero );
				break;
			case CLERIC:
				initCleric( hero );
				break;

			case FREEMAN:
				initFreeman(hero);
				break;
			case SLIMEGIRL:
				initSlimeGirl( hero );
				break;
			case NINJA:
				initNinja( hero );
				break;
			case DM400:
				initDM400(hero);
				break;
            case PRINCESS:
                initPrincess(hero);
                break;
            case FRIAR:
                initFriar(hero);
                break;
			case RATKING:
				initRatking(hero);
				break;
		}

		if (SPDSettings.quickslotWaterskin()) {
			for (int s = 0; s < QuickSlot.SIZE; s++) {
				if (Dungeon.quickslot.getItem(s) == null) {
					Dungeon.quickslot.setSlot(s, waterskin);
					break;
				}
			}
		}

	}

	public Badges.Badge masteryBadge() {
		switch (this) {
			case WARRIOR:
				return Badges.Badge.MASTERY_WARRIOR;
			case MAGE:
				return Badges.Badge.MASTERY_MAGE;
			case ROGUE:
				return Badges.Badge.MASTERY_ROGUE;
			case HUNTRESS:
				return Badges.Badge.MASTERY_HUNTRESS;
			case DUELIST:
				return Badges.Badge.MASTERY_DUELIST;
		}
		return null;
	}

	private static void initWarrior( Hero hero ) {
		hero.STR = 11;
		(hero.belongings.weapon = new WornShortsword()).identify();
		Item stones = collectClassItems(hero);

		Dungeon.quickslot.setSlot(0, stones);

		if (hero.belongings.armor != null){
			hero.belongings.armor.affixSeal(new BrokenSeal());
			Catalog.setSeen(BrokenSeal.class); //as it's not added to the inventory
		}

	}

	private static void initMage( Hero hero ) {
		MagesStaff staff;

		staff = new MagesStaff(new WandOfMagicMissile());

		(hero.belongings.weapon = staff).identify();
		hero.belongings.weapon.activate(hero);

		Dungeon.quickslot.setSlot(0, staff);

	}

	private static void initRogue( Hero hero ) {
		(hero.belongings.weapon = new Dagger()).identify();

		CloakOfShadows cloak = new CloakOfShadows();
		Generator.claimArtifact(hero.heroClass.initialArtifact);
		(hero.belongings.artifact = cloak).identify();
		hero.belongings.artifact.activate( hero );

		Item knives = collectClassItems(hero);

		Dungeon.quickslot.setSlot(0, cloak);
		Dungeon.quickslot.setSlot(1, knives);

	}

	private static void initHuntress( Hero hero ) {

		(hero.belongings.weapon = new Gloves()).identify();
		Item bow = collectClassItems(hero);

		Dungeon.quickslot.setSlot(0, bow);

	}

	private static void initDuelist( Hero hero ) {

		(hero.belongings.weapon = new Rapier()).identify();
		hero.belongings.weapon.activate(hero);

		Item spikes = collectClassItems(hero);

		Dungeon.quickslot.setSlot(0, hero.belongings.weapon);
		Dungeon.quickslot.setSlot(1, spikes);

	}

	private static void initCleric( Hero hero ) {

		(hero.belongings.weapon = new Cudgel()).identify();
		hero.belongings.weapon.activate(hero);

		HolyTome tome = new HolyTome();
		Generator.claimArtifact(hero.heroClass.initialArtifact);
		(hero.belongings.artifact = tome).identify();
		hero.belongings.artifact.activate( hero );

		Dungeon.quickslot.setSlot(0, tome);

	}
	private static void initFreeman( Hero hero ) {
		(hero.belongings.weapon = new WalkStick()).identify();
        Item coin = collectClassItems(hero);
		Dungeon.quickslot.setSlot(0,coin);
	}
	private static void initSlimeGirl( Hero hero ) {
		hero.STR = 9;
		//hero.HTBoost = 5;
		;
		Item ball = collectClassItems(hero);
		Dungeon.quickslot.setSlot(0, ball);
		(hero.belongings.weapon = new SpearOfConqueror()).identify();
		hero.belongings.weapon.activate(hero);
		(hero.belongings.armor = new SlimeArmor()).identify();

	}
	private static void initNinja( Hero hero ) {
		(hero.belongings.weapon = new Wakizashi()).identify();
		hero.belongings.weapon.activate(hero);
		hero.updateHT(true);
		Shuriken_Box box = new Shuriken_Box();
		Generator.claimArtifact(hero.heroClass.initialArtifact);
		(hero.belongings.artifact = box).identify();
		hero.belongings.artifact.activate( hero );
		Dungeon.quickslot.setSlot(0, box);
	}
	private static void initDM400( Hero hero ) {

		hero.updateHT(true);
		InstructionTool tool = new InstructionTool();
		Generator.claimArtifact(hero.heroClass.initialArtifact);
		(hero.belongings.artifact =tool).identify();
		hero.belongings.artifact.activate( hero );
		hero.addProperties(Char.Property.INORGANIC);
		Item g = collectClassItems(hero);
		Dungeon.quickslot.setSlot(0, tool);
		Dungeon.quickslot.setSlot(1, g);
	}
    private static void initPrincess( Hero hero ) {


        hero.updateHT(true);
        (hero.belongings.weapon = new Bracer()).identify();
        RingOfKing ring = new RingOfKing();
        (hero.belongings.ring = ring).identify();
        hero.belongings.ring.activate(hero);
        Item r = collectClassItems(hero);
        Dungeon.quickslot.setSlot(0, r);
    }
    private static void initFriar( Hero hero ) {
        (hero.belongings.weapon = new LatherWhip()).identify();
        Item sprayGun = collectClassItems(hero);
        Dungeon.quickslot.setSlot(0, sprayGun);
        hero.updateHT(true);
        Buff.affect(hero, Reason.class);
        ActionIndicator.refresh();
    }
	private static void initRatking( Hero hero ) {
		// warrior
		if (hero.belongings.armor != null){
			hero.belongings.armor.affixSeal(new BrokenSeal());
		}
		// mage
		MagesStaff staff = new MagesStaff(new WandOfMagicMissile());
		(hero.belongings.weapon = staff).identify();
		hero.belongings.weapon.activate(hero);
		// rogue
		CloakOfShadows cloak = new CloakOfShadows();
		Generator.claimArtifact(hero.heroClass.initialArtifact);
		(hero.belongings.artifact = cloak).identify();
		hero.belongings.artifact.activate( hero );
		// huntress
		Item bow = collectClassItems(hero);
		// allocating slots
		Dungeon.quickslot.setSlot(0, bow);
		Dungeon.quickslot.setSlot(1, cloak);
		Dungeon.quickslot.setSlot(2, staff);
	}

	public String title() {
		return Messages.get(HeroClass.class, name());
	}

	public String desc(){
		return Messages.get(HeroClass.class, name()+"_desc");
	}

	public String shortDesc(){
		return Messages.get(HeroClass.class, name()+"_desc_short");
	}

	public HeroSubClass[] subClasses() {
		return subClasses;
	}

	public ArmorAbility[] armorAbilities(){
		switch (this) {
			case WARRIOR: default:
				return new ArmorAbility[]{new HeroicLeap(), new Shockwave(), new Endure()};
			case MAGE:
				return new ArmorAbility[]{new ElementalBlast(), new WildMagic(), new WarpBeacon()};
			case ROGUE:
				return new ArmorAbility[]{new SmokeBomb(), new DeathMark(), new ShadowClone()};
			case HUNTRESS:
				return new ArmorAbility[]{new SpectralBlades(), new NaturesPower(), new SpiritHawk()};
			case DUELIST:
				return new ArmorAbility[]{new Challenge(), new ElementalStrike(), new Feint()};
			case CLERIC:
				return new ArmorAbility[]{new AscendedForm(), new Trinity(), new PowerOfMany()};
			case FREEMAN:
				return new ArmorAbility[]{new SalesContract(),new Ratmogrify()};
			case SLIMEGIRL:
				return new ArmorAbility[]{new SpringSpell(), new RapidWaterfall(), new MadSlime()};
			case NINJA:
				return new ArmorAbility[]{new Decoy(), new SpiderJar(), new OneSword()};
			case DM400:
				return new ArmorAbility[]{new Routine(),new Discharge_Gas(),new HoneyComb()};
            case PRINCESS:
                return new ArmorAbility[]{new MarchForward(),new TabooMagic(),new KingBlade()};
            case FRIAR:
                return new ArmorAbility[]{new ReasonDose(),new ConcentratedPotion(),new HolyPrayer()};
			case RATKING:
				//return new ArmorAbility[]{new Ratmogrify(), new Wrath(), new OmniAbility()};
				return new ArmorAbility[]{new Ratmogrify()};
		}
	}
	/*
	public String spritesheet() {
		switch (this) {
			case WARRIOR: default:
				return Assets.Sprites.WARRIOR;
			case MAGE:
				return Assets.Sprites.MAGE;
			case ROGUE:
				return Assets.Sprites.ROGUE;
			case HUNTRESS:
				return Assets.Sprites.HUNTRESS;
			case DUELIST:
				return Assets.Sprites.DUELIST;
			case CLERIC:
				return Assets.Sprites.CLERIC;
			case FREEMAN:
				return Assets.Sprites.FREEMAN;
			case SLIMEGIRL:
				return Assets.Sprites.SLIMEGIRL;
			case NINJA:
				return Assets.Sprites.NINJA;
			case DM400:
				return Assets.Sprites.DM400;
			case PRINCESS:
				return Assets.Sprites.PRINCESS;
		}
	}

	 */
	public String spritesheet() {
		int skin = 0;
		if(Dungeon.hero!=null){
			skin=Dungeon.skin;
		}
		switch (this) {
			case WARRIOR: default:
				if(skin==0 || skin>=getSkinNums()){
					return Assets.Sprites.WARRIOR;
				}else{
					return "sprites/warrior"+skin+".png";
				}

			case MAGE:
				if(skin==0 || skin>=getSkinNums()){
					return Assets.Sprites.MAGE;
				}else{
					return "sprites/mage"+skin+".png";
				}
			case ROGUE:
				if(skin==0 || skin>=getSkinNums()){
					return Assets.Sprites.ROGUE;
				}else{
					return "sprites/rogue"+skin+".png";
				}
			case HUNTRESS:
				if(skin==0 || skin>=getSkinNums()){
					return Assets.Sprites.HUNTRESS;
				}else{
					return "sprites/huntress"+skin+".png";
				}
			case DUELIST:
				if(skin==0 || skin>=getSkinNums()){
					return Assets.Sprites.DUELIST;
				}else{
					return "sprites/duelist"+skin+".png";
				}
			case CLERIC:
				if(skin==0 || skin>=getSkinNums()){
					return Assets.Sprites.CLERIC;
				}else{
					return "sprites/cleric"+skin+".png";
				}
			case FREEMAN:
				if(skin==0 || skin>=getSkinNums()){
					return Assets.Sprites.FREEMAN;
				}else{
					return "sprites/freeman"+skin+".png";
				}
			case SLIMEGIRL:
				if(skin==0 || skin>=getSkinNums()){
					return Assets.Sprites.SLIMEGIRL;
				}else{
					return "sprites/slimegirl"+skin+".png";
				}
			case NINJA:
				if(skin==0 || skin>=getSkinNums()){
					return Assets.Sprites.NINJA;
				}else{
					return "sprites/ninja"+skin+".png";
				}
			case DM400:
				if(skin==0 || skin>=getSkinNums()){
					return Assets.Sprites.DM400;
				}else{
					return "sprites/dm400"+skin+".png";
				}
			case PRINCESS:
				if(skin==0 || skin>=getSkinNums()){
					return Assets.Sprites.PRINCESS;
				}else{
					return "sprites/princess"+skin+".png";
				}
            case FRIAR:
                if(skin==0 || skin>=getSkinNums()){
                    return Assets.Sprites.FRIAR;
                }else{
                    return "sprites/friar"+skin+".png";
                }
			case RATKING:
				if(skin==0 || skin>=getSkinNums()){
					return Assets.Sprites.RATKING_HERO;
				}else{
					return "sprites/ratking_hero"+skin+".png";
				}
		}
	}

	public String spritesheet(int skin) {
		switch (this) {
			case WARRIOR: default:
				if(skin==0 || skin>=getSkinNums()){
					return Assets.Sprites.WARRIOR;
				}else{
					return "sprites/warrior"+skin+".png";
				}

			case MAGE:
				if(skin==0 || skin>=getSkinNums()){
					return Assets.Sprites.MAGE;
				}else{
					return "sprites/mage"+skin+".png";
				}
			case ROGUE:
				if(skin==0 || skin>=getSkinNums()){
					return Assets.Sprites.ROGUE;
				}else{
					return "sprites/rogue"+skin+".png";
				}
			case HUNTRESS:
				if(skin==0 || skin>=getSkinNums()){
					return Assets.Sprites.HUNTRESS;
				}else{
					return "sprites/huntress"+skin+".png";
				}
			case DUELIST:
				if(skin==0 || skin>=getSkinNums()){
					return Assets.Sprites.DUELIST;
				}else{
					return "sprites/duelist"+skin+".png";
				}
			case CLERIC:
				if(skin==0 || skin>=getSkinNums()){
					return Assets.Sprites.CLERIC;
				}else{
					return "sprites/cleric"+skin+".png";
				}
			case FREEMAN:
				if(skin==0 || skin>=getSkinNums()){
					return Assets.Sprites.FREEMAN;
				}else{
					return "sprites/freeman"+skin+".png";
				}
			case SLIMEGIRL:
				if(skin==0 || skin>=getSkinNums()){
					return Assets.Sprites.SLIMEGIRL;
				}else{
					return "sprites/slimegirl"+skin+".png";
				}
			case NINJA:
				if(skin==0 || skin>=getSkinNums()){
					return Assets.Sprites.NINJA;
				}else{
					return "sprites/ninja"+skin+".png";
				}
			case DM400:
				if(skin==0 || skin>=getSkinNums()){
					return Assets.Sprites.DM400;
				}else{
					return "sprites/dm400"+skin+".png";
				}
			case PRINCESS:
				if(skin==0 || skin>=getSkinNums()){
					return Assets.Sprites.PRINCESS;
				}else{
					return "sprites/princess"+skin+".png";
				}
            case FRIAR:
                if(skin==0 || skin>=getSkinNums()){
                    return Assets.Sprites.FRIAR;
                }else{
                    return "sprites/friar"+skin+".png";
                }
			case RATKING:
				if(skin==0 || skin>=getSkinNums()){
					return Assets.Sprites.RATKING_HERO;
				}else{
					return "sprites/ratking_hero"+skin+".png";
				}
		}
	}

	public String splashArt(){
		switch (this) {
			case WARRIOR: default:
				return Assets.Splashes.WARRIOR;
			case MAGE:
				return Assets.Splashes.MAGE;
			case ROGUE:
				return Assets.Splashes.ROGUE;
			case HUNTRESS:
				return Assets.Splashes.HUNTRESS;
			case DUELIST:
				return Assets.Splashes.DUELIST;
			case CLERIC:
				return Assets.Splashes.CLERIC;
			case FREEMAN:
				return Assets.Splashes.FREEMAN;
			case SLIMEGIRL:
				return Assets.Splashes.SLIMEGIRL;
			case NINJA:
				return Assets.Splashes.NINJA;
			case DM400:
				return Assets.Splashes.DM400;
			case PRINCESS:
				return Assets.Splashes.PRINCESS;
            case FRIAR:
                return Assets.Splashes.FRIAR;
			case RATKING:
				return Assets.Splashes.RATKING_HERO;

		}
	}
	
	public boolean isUnlocked(){
		//always unlock on debug builds
		if (DeviceCompat.isDebug()) return true;

		switch (this){
			case WARRIOR: default:
				return true;
			case MAGE:
				return Badges.isUnlocked(Badges.Badge.UNLOCK_MAGE);
			case ROGUE:
				return Badges.isUnlocked(Badges.Badge.UNLOCK_ROGUE);
			case HUNTRESS:
				return Badges.isUnlocked(Badges.Badge.UNLOCK_HUNTRESS);
			case DUELIST:
				return Badges.isUnlocked(Badges.Badge.UNLOCK_DUELIST);
			case CLERIC:
				return Badges.isUnlocked(Badges.Badge.UNLOCK_CLERIC);
			case FREEMAN:
				return Badges.isUnlocked(Badges.Badge.UNLOCK_FREEMAN);
			case SLIMEGIRL:
				return Badges.isUnlocked(Badges.Badge.UNLOCK_SLIME);
			case NINJA:
				return Badges.isUnlocked(Badges.Badge.UNLOCK_NINJA);
			case DM400:
				return Badges.isUnlocked(Badges.Badge.UNLOCK_DM400);
			case PRINCESS:
				return Badges.isUnlocked(Badges.Badge.UNLOCK_PRINCESS);
            case FRIAR:
                return Badges.isUnlocked(Badges.Badge.UNLOCK_FRIAR);
		}
	}
	/** Common inventory, before class equipment and class-specific carried items. */
	public static void collectStartingItems(int challenges, BiConsumer<Class<? extends Item>, Integer> grant,
			Consumer<Dungeon.LimitedDrops> record) {
		Objects.requireNonNull(grant);
		Objects.requireNonNull(record);
		if (!Challenges.isItemBlocked(Food.class, challenges)) grant.accept(Food.class, 1);
		grant.accept(VelvetPouch.class, 1);
		record.accept(Dungeon.LimitedDrops.VELVET_POUCH);
		if ((challenges & Challenges.TEST_MODE) != 0) {
			doChallengeSpawn(challenges, true, type -> grant.accept(type, 1), record);
		}
		grant.accept(Waterskin.class, 1);
	}

	/** Startup knowledge declarations, without constructing items or publishing identification state. */
	public void startingKnownItems(Consumer<Class<? extends Item>> identify) {
		Objects.requireNonNull(identify);
		identify.accept(ScrollOfIdentify.class);
		identify.accept(ScrollOfMetamorphosis.class);
		switch (this) {
			case WARRIOR:
				identify.accept(PotionOfHealing.class);
				identify.accept(ScrollOfRage.class); break;
			case MAGE:
				identify.accept(ScrollOfUpgrade.class);
				identify.accept(PotionOfLiquidFlame.class); break;
			case ROGUE:
				identify.accept(ScrollOfMagicMapping.class);
				identify.accept(PotionOfInvisibility.class); break;
			case HUNTRESS:
				identify.accept(PotionOfMindVision.class);
				identify.accept(ScrollOfLullaby.class); break;
			case DUELIST:
				identify.accept(PotionOfStrength.class);
				identify.accept(ScrollOfMirrorImage.class); break;
			case CLERIC:
				identify.accept(PotionOfPurity.class);
				identify.accept(ScrollOfRemoveCurse.class); break;
			case FREEMAN:
				identify.accept(PotionOfExperience.class);
				identify.accept(ScrollOfTransmutation.class); break;
			case NINJA:
				identify.accept(PotionOfToxicGas.class);
				identify.accept(ScrollOfTeleportation.class); break;
			case DM400:
				identify.accept(PotionOfFrost.class);
				identify.accept(ScrollOfRecharging.class); break;
			case PRINCESS:
				identify.accept(PotionOfLevitation.class);
				identify.accept(ScrollOfRetribution.class); break;
			case FRIAR:
				identify.accept(PotionOfHaste.class);
				identify.accept(ScrollOfTerror.class); break;
		}
	}

	/** Class inventory only; equipped items are handled by the original class setup. */
	public void startingItems(BiConsumer<Class<? extends Item>, Integer> grant) {
		Objects.requireNonNull(grant);
		switch (this) {
			case WARRIOR:
				grant.accept(ThrowingStone.class, MissileWeapon.defaultQuantity(ThrowingStone.class)); break;
			case ROGUE:
				grant.accept(ThrowingKnife.class, MissileWeapon.defaultQuantity(ThrowingKnife.class)); break;
			case HUNTRESS: case RATKING:
				grant.accept(SpiritBow.class, 1); break;
			case DUELIST:
				grant.accept(ThrowingSpike.class, 2); break;
			case FREEMAN:
				grant.accept(LuckyCoin.class, 1);
				grant.accept(SpecialPackage.class, 1); break;
			case SLIMEGIRL:
				grant.accept(SlimeBall.class, 2); break;
			case DM400:
				grant.accept(DamageGear.class, 2); break;
			case PRINCESS:
				grant.accept(RuneString.class, 1); break;
			case FRIAR:
				grant.accept(SprayGun.class, 1); break;
		}
	}

	private static Item collectClassItems(Hero hero) {
		Item[] first = new Item[1];
		hero.heroClass.startingItems((type, quantity) -> {
			Item item = startingItem(type, quantity);
			if (!(item instanceof SpecialPackage)) item.identify();
			item.collect();
			if (first[0] == null) first[0] = item;
		});
		return first[0];
	}

	private static Item startingItem(Class<? extends Item> type, int quantity) {
		Item item = Reflection.newInstance(type);
		if (item == null) throw new IllegalStateException("Cannot create starting item: " + type.getName());
		return item.quantity(quantity);
	}

	private static Item collectStartingItem(Class<? extends Item> type, int quantity, int challenges) {
		Item item = startingItem(type, quantity);
		if (item instanceof CustomWeapon) {
			((CustomWeapon) item).adjustStatus();
			item.identify();
		} else if (item instanceof CustomWand) {
			item.identify();
		} else if (item instanceof ScrollOfSublimation) {
			((ScrollOfSublimation) item).type("TENGU");
		} else if (item instanceof Waterskin && (challenges & Challenges.TEST_MODE) != 0) {
			((Waterskin) item).fill();
		}
		item.collect();
		return item;
	}

	public static void doChallengeSpawn(Hero hero) {
		doChallengeSpawn(Dungeon.challenges, Dungeon.LimitedDrops.VELVET_POUCH.dropped(),
				type -> collectStartingItem(type, 1, Dungeon.challenges), Dungeon.LimitedDrops::drop);
	}

	public static void doChallengeSpawn(int challenges, boolean velvetGenerated,
			Consumer<Class<? extends Item>> grant, Consumer<Dungeon.LimitedDrops> record) {
		Objects.requireNonNull(grant);
		Objects.requireNonNull(record);
		grant.accept(TestBag.class);
		grant.accept(TestBag1.class);
		grant.accept(HikingBackpack.class);
		grant.accept(ScrollOfDebug.class);
		grant.accept(MobPlacer.class);
		grant.accept(CustomRatSpawner.class);
		if ((challenges & Challenges.TEST_MODE) != 0) grant.accept(TowerMobPlacer.class);
		grant.accept(CustomWeapon.class);
		grant.accept(CustomWand.class);
		grant.accept(TrapPlacer.class);
		grant.accept(TimeReverser.class);
		grant.accept(ImmortalShieldAffecter.class);
		grant.accept(BackpackCleaner.class);
		grant.accept(LevelTeleporter.class);
		grant.accept(LazyTest.class);
		grant.accept(TestArmor.class);
		grant.accept(TestArtifact.class);
		grant.accept(TestMelee.class);
		grant.accept(TestMissile.class);
		grant.accept(TestRing.class);
		grant.accept(TestPotion.class);
		grant.accept(TestAlignment.class);
		grant.accept(ScrollHolder.class);
		record.accept(Dungeon.LimitedDrops.SCROLL_HOLDER);
		grant.accept(PotionBandolier.class);
		record.accept(Dungeon.LimitedDrops.POTION_BANDOLIER);
		if (!velvetGenerated) {
			grant.accept(VelvetPouch.class);
			record.accept(Dungeon.LimitedDrops.VELVET_POUCH);
		}
		grant.accept(MagicalHolster.class);
		record.accept(Dungeon.LimitedDrops.MAGICAL_HOLSTER);
		grant.accept(ScrollOfSublimation.class);
		grant.accept(MobAttributeViewer.class);
		grant.accept(BuffAffecter.class);
		grant.accept(TerrainPlacer.class);
		grant.accept(BlobsEmitter.class);
		grant.accept(StrengthSetting.class);
		grant.accept(TestTalent.class);
		grant.accept(TestSpecialization.class);
		grant.accept(TestSublimation.class);
	}

	public int getSkinNums(){
		switch (this) {
			case WARRIOR:
				return 5;
			case MAGE:
				return 4;
			case ROGUE:
				return 6;
			case HUNTRESS:
				return 4;
			case DUELIST:
				return 5;
			case CLERIC:
				return 4;
			case FREEMAN:
				return 3;
			case SLIMEGIRL:
				return 5;
			case NINJA:
				return 5;
			case DM400:
				return 3;
			case PRINCESS:
				return 3;
            case FRIAR:
                return 3;
			default:
				return 1;

		}
	}
	
	public String unlockMsg() {
		return shortDesc() + "\n\n" + Messages.get(HeroClass.class, name()+"_unlock");
	}


}
