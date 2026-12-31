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

package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Necronomicon;
import com.shatteredpixel.shatteredpixeldungeon.items.treasures.BookOfKells;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.TowerLevel;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClericArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClothArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.DM400Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.DuelistArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.FreemanArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.FriarArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.HuntressArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.LeatherArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.MageArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.MailArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.NinjaArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.PlateArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.PrincessArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.RogueArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ScaleArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.SlimeArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.SlimeGirlArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.WarriorArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.AlchemistsToolkit;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CapeOfThorns;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.ChaliceOfBlood;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CloakOfShadows;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.EtherealChains;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HolyTome;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HornOfPlenty;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.InstructionTool;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.LloydsBeacon;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.MasterThievesArmband;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.PrecognitiveEye;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.SandalsOfNature;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Shuriken_Box;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.SkeletonKey;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TalismanOfForesight;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TimekeepersHourglass;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.UnstableSpellbook;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.HolyBomb;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Pasty;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfExperience;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHaste;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfInvisibility;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLevitation;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLiquidFlame;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfMindVision;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfParalyticGas;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfPurity;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.Brew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.Elixir;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.ExoticPotion;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.Pickaxe;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfAccuracy;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfArcana;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfElements;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfEnergy;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfEvasion;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfForce;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfFuror;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfHaste;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfKing;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfMight;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfSharpshooting;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfTenacity;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfWealth;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfIdentify;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfLullaby;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMagicMapping;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMirrorImage;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRage;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRecharging;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRemoveCurse;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRetribution;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTerror;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTransmutation;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ExoticScroll;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.Spell;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.Runestone;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfAggression;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfAugmentation;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfBlast;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfBlink;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfClairvoyance;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfDeepSleep;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfDetectMagic;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfEnchantment;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfFear;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfFlock;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfIntuition;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfShock;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.BronzeWatch;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.CatalyticReagent;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ChaoticCenser;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.CrackedSpyglass;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.DimensionalSundial;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ExoticCrystals;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.EyeOfNewt;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.FerretTuft;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.GoldIngot;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.MagicFeather;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.MimicTooth;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.MossyClump;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ParchmentScrap;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.PetrifiedSeed;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.RatSkull;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.SaltCube;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ShardOfOblivion;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.SpearShield;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ThirteenLeafClover;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TwinDemonEyes;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TrapMechanism;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.Trinket;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TrinketCatalyst;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.VialOfBlood;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.WondrousResin;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfCorrosion;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfCorruption;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfDisintegration;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFireblast;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfLightning;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfLivingEarth;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfMagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfPrismaticLight;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfRegrowth;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfTransfusion;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfWarding;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.AssassinsBlade;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.BattleAxe;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Blowpipe;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Bracer;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Crossbow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Cudgel;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Dagger;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Dirk;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Flail;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Gauntlet;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Glaive;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Gloves;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Greataxe;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Greatshield;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Greatsword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.HandAxe;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Katana;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.LatherWhip;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Longsword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Mace;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Quarterstaff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Rapier;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.RoundShield;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.RunicBlade;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Sai;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Scimitar;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.CavalryLance;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.ShadowCavalryLance;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Shortsword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Sickle;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Spear;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.SpearOfConqueror;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.SteelWhip;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Sword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Wakizashi;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.WalkStick;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.WarHammer;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.WarScythe;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Whip;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.WornShortsword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.tier6.AuxiliaryCore;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.tier6.AlchemyCarbine;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.tier6.ChainMace;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.tier6.DemonTailWhip;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.tier6.DivineWoodStaff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.tier6.GreatGreatGreatsword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.tier6.HeavyBlade;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.tier6.HundredTonHammer;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.tier6.MercuryBlade;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.tier6.OracleTerminal;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.tier6.PalermoSword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.tier6.RadiantGoldHalberd;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.tier6.SakuraBlossomBlade;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.tier6.SoulBlade;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.tier6.LakeSword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.tier6.MountainGuard;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.tier6.TwoHandedGreatsword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.tier6.VenomousSickle;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.Bolas;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.DamageGear;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.EternalPower;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.FishingSpear;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ForceCube;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.Gungnir;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.HeavyBoomerang;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.Javelin;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.Kunai;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.LuckyCoin;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.PortableBlackHole;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.RuneString;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.Shuriken;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.SlimeBall;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ThrowingClub;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ThrowingHammer;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ThrowingKnife;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ThrowingSpear;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ThrowingSpike;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ThrowingStone;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.Tomahawk;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.Trident;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.Dart;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Blindweed;
import com.shatteredpixel.shatteredpixeldungeon.plants.Earthroot;
import com.shatteredpixel.shatteredpixeldungeon.plants.Fadeleaf;
import com.shatteredpixel.shatteredpixeldungeon.plants.Firebloom;
import com.shatteredpixel.shatteredpixeldungeon.plants.Icecap;
import com.shatteredpixel.shatteredpixeldungeon.plants.Mageroyal;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.plants.Rotberry;
import com.shatteredpixel.shatteredpixeldungeon.plants.Sorrowmoss;
import com.shatteredpixel.shatteredpixeldungeon.plants.Starflower;
import com.shatteredpixel.shatteredpixeldungeon.plants.Stormvine;
import com.shatteredpixel.shatteredpixeldungeon.plants.Sungrass;
import com.shatteredpixel.shatteredpixeldungeon.plants.Swiftthistle;
import com.watabou.utils.Bundle;
import com.watabou.utils.GameMath;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.EnumMap;
import java.util.Map;

public class Generator {

	/** Owned deck copy, used for rollback or independent generation without live mutation. */
	public static final class State {
		private boolean firstDeck;
		private final EnumMap<Category, Float> categoryProbs;
		private final EnumMap<Category, Float> defaultCategoryProbs;
		private final EnumMap<Category, float[]> itemProbs;
		private final EnumMap<Category, Boolean> secondDecks;
		private final EnumMap<Category, Long> seeds;
		private final EnumMap<Category, Integer> dropped;
		private final HashSet<Class<? extends Artifact>> claimedArtifacts;
		private final float[] scrollDefaults;
		private final boolean orderedArtifacts;

		private State(boolean firstDeck, EnumMap<Category, Float> categoryProbs,
				EnumMap<Category, Float> defaultCategoryProbs, EnumMap<Category, float[]> itemProbs,
				EnumMap<Category, Boolean> secondDecks, EnumMap<Category, Long> seeds,
				EnumMap<Category, Integer> dropped,
				HashSet<Class<? extends Artifact>> claimedArtifacts, float[] scrollDefaults, boolean orderedArtifacts) {
			this.firstDeck = firstDeck;
			this.categoryProbs = categoryProbs;
			this.defaultCategoryProbs = defaultCategoryProbs;
			this.itemProbs = itemProbs;
			this.secondDecks = secondDecks;
			this.seeds = seeds;
			this.dropped = dropped;
			this.claimedArtifacts = claimedArtifacts;
			this.scrollDefaults = scrollDefaults.clone();
			this.orderedArtifacts = orderedArtifacts;
		}

		public State copy() {
			EnumMap<Category, float[]> items = new EnumMap<>(Category.class);
			for (Map.Entry<Category, float[]> entry : itemProbs.entrySet()) {
				items.put(entry.getKey(), entry.getValue().clone());
			}
			return new State(firstDeck, new EnumMap<>(categoryProbs), new EnumMap<>(defaultCategoryProbs),
					items, new EnumMap<>(secondDecks), new EnumMap<>(seeds), new EnumMap<>(dropped),
					new HashSet<>(claimedArtifacts), scrollDefaults, orderedArtifacts);
		}

		/** A private bonus pool must fall back to rings without claiming run artifacts. */
		void excludeArtifacts() {
			Arrays.fill(itemProbs.get(Category.ARTIFACT), 0);
		}

		/** Draws a base class only; attributes and exotic conversion are separate steps. */
		public Class<?> nextClass(Category cat, boolean randomMode, java.util.Random generator) {
			if (cat == null || cat == Category.WEAPON || cat == Category.MISSILE || cat == Category.ARMOR) {
				throw new IllegalArgumentException("A concrete item category is required");
			}
			if (seeds.get(cat) == null && generator == null) {
				throw new IllegalArgumentException("An unseeded category requires a local random source");
			}
			return drawClass(cat, this, randomMode, generator);
		}

		public Category nextCategory(boolean randomMode, java.util.Random generator) {
			if (generator == null) throw new IllegalArgumentException("A local random source is required");
			return drawCategory(this, randomMode, generator);
		}

		/** Equipment type selection shares the live tier rules, without constructing an item. */
		public Class<?> nextClass(Category cat, int floorSet, int depth, int branch,
				boolean randomMode, boolean useDefaults, java.util.Random generator) {
			if (generator == null) throw new IllegalArgumentException("A local random source is required");
			return drawEquipmentClass(cat, this, floorSet, depth, branch, randomMode, useDefaults, generator);
		}

		/** Final type only. A null category draws from the general deck; attributes follow separately. */
		public Class<?> nextClass(Category cat, int floorSet, int depth, int branch,
				boolean randomMode, boolean useDefaults, float exoticChance, java.util.Random generator) {
			if (generator == null) throw new IllegalArgumentException("A local random source is required");
			return drawItemClass(cat, this, floorSet, depth, branch, randomMode, useDefaults, exoticChance, generator);
		}

		/** Full local roll; does not construct an item or access the live dungeon. */
		public GenerationPlan.Drop nextItem(Category cat, GenerationPlan.Context context, java.util.Random generator) {
			return nextItem(cat, context, false, generator);
		}

		public GenerationPlan.Drop nextItem(Category cat, GenerationPlan.Context context,
				boolean useDefaults, java.util.Random generator) {
			return nextItem(cat, context.depth / 5, context, useDefaults, generator);
		}

		/** Room rewards may request a different tier region without changing the actual depth. */
		public GenerationPlan.Drop nextItem(Category cat, int floorSet, GenerationPlan.Context context,
				boolean useDefaults, java.util.Random generator) {
			if (generator == null) throw new IllegalArgumentException("A local random source is required");
			return drawItem(cat, this, floorSet, context, useDefaults, generator);
		}

	}

	public enum Category {
		TRINKET ( 0, 0, Trinket.class),

		WEAPON	( 2, 2, MeleeWeapon.class),
		WEP_T1	( 0, 0, MeleeWeapon.class),
		WEP_T2	( 0, 0, MeleeWeapon.class),
		WEP_T3	( 0, 0, MeleeWeapon.class),
		WEP_T4	( 0, 0, MeleeWeapon.class),
		WEP_T5	( 0, 0, MeleeWeapon.class),
		WEP_T6	( 0, 0, MeleeWeapon.class),
		
		ARMOR	( 2, 1, Armor.class ),
		
		MISSILE ( 1, 2, MissileWeapon.class ),
		MIS_T1  ( 0, 0, MissileWeapon.class ),
		MIS_T2  ( 0, 0, MissileWeapon.class ),
		MIS_T3  ( 0, 0, MissileWeapon.class ),
		MIS_T4  ( 0, 0, MissileWeapon.class ),
		MIS_T5  ( 0, 0, MissileWeapon.class ),
		MIS_T6  ( 0, 0, MissileWeapon.class ),
		
		WAND	( 1, 1, Wand.class ),
		RING	( 1, 0, Ring.class ),
		ARTIFACT( 0, 1, Artifact.class),
		
		FOOD	( 0, 0, Food.class ),
		
		POTION	( 8, 8, Potion.class ),
		SEED	( 1, 1, Plant.Seed.class ),
		
		SCROLL	( 8, 8, Scroll.class ),
		STONE   ( 1, 1, Runestone.class),
		
		GOLD	( 10, 10,   Gold.class );
		
		public Class<?>[] classes;

		//some item types use a deck-based system, where the probs decrement as items are picked
		// until they are all 0, and then they reset. Those generator classes should define
		// defaultProbs. If defaultProbs is null then a deck system isn't used.
		//Artifacts in particular don't reset, no duplicates!
		public float[] probs;
		public float[] defaultProbs = null;

		//some items types have two decks and swap between them
		// this enforces more consistency while still allowing for better precision
		public float[] defaultProbs2 = null;
		public boolean using2ndProbs = false;
		//but in such cases we still need a reference to the full deck in case of non-deck generation
		public float[] defaultProbsTotal = null;
		private float[] initialProbs;

		//These variables are used as a part of the deck system, to ensure that drops are consistent
		// regardless of when they occur (either as part of seeded levelgen, or random item drops)
		public Long seed = null;
		public int dropped = 0;

		//game has two decks of 35 items for overall category probs
		//one deck has a ring and extra armor, the other has an artifact and extra thrown weapon
		//Note that pure random drops only happen as part of levelgen atm, so no seed is needed here
		public float firstProb;
		public float secondProb;
		public Class<? extends Item> superClass;
		
		private Category( float firstProb, float secondProb, Class<? extends Item> superClass ) {
			this.firstProb = firstProb;
			this.secondProb = secondProb;
			this.superClass = superClass;
		}

		//some generator categories can have ordering within that category as well
		// note that sub category ordering doesn't need to always include items that belong
		// to that categories superclass, e.g. bombs are ordered within thrown weapons
		private static HashMap<Class, ArrayList<Class>> subOrderings = new HashMap<>();
		static {
			subOrderings.put(Trinket.class, new ArrayList<>(Arrays.asList(Trinket.class, TrinketCatalyst.class)));
			subOrderings.put(MissileWeapon.class, new ArrayList<>(Arrays.asList(MissileWeapon.class, Bomb.class)));
			subOrderings.put(Potion.class, new ArrayList<>(Arrays.asList(Waterskin.class, Potion.class, ExoticPotion.class, Brew.class, Elixir.class, LiquidMetal.class)));
			subOrderings.put(Scroll.class, new ArrayList<>(Arrays.asList(Scroll.class, ExoticScroll.class, Spell.class, ArcaneResin.class)));
		}

		//in case there are multiple matches, this will return the latest match
		public static int order( Item item ) {
			return order(item == null ? null : item.getClass(), () -> item.image());
		}

		public static int order( Class<?> type, java.util.function.IntSupplier image ) {
			int catResult = -1, subResult = 0;
			for (int i=0; i < values().length; i++) {
				ArrayList<Class> subOrdering = subOrderings.get(values()[i].superClass);
				if (subOrdering != null){
					for (int j=0; j < subOrdering.size(); j++){
						if (type != null && subOrdering.get(j).isAssignableFrom(type)){
							catResult = i;
							subResult = j;
						}
					}
				} else {
					if (type != null && values()[i].superClass.isAssignableFrom(type)) {
						catResult = i;
						subResult = 0;
					}
				}
			}
			if (catResult != -1) return catResult*100 + subResult;

			//items without a category-defined order are sorted based on the spritesheet
			return Short.MAX_VALUE+image.getAsInt();
		}

		static {
			GOLD.classes = new Class<?>[]{
					Gold.class };
			GOLD.probs = new float[]{ 1 };
			
			POTION.classes = new Class<?>[]{
					PotionOfStrength.class, //2 drop every chapter, see Dungeon.posNeeded()
					PotionOfHealing.class,
					PotionOfMindVision.class,
					PotionOfFrost.class,
					PotionOfLiquidFlame.class,
					PotionOfToxicGas.class,
					PotionOfHaste.class,
					PotionOfInvisibility.class,
					PotionOfLevitation.class,
					PotionOfParalyticGas.class,
					PotionOfPurity.class,
					PotionOfExperience.class};
			POTION.defaultProbs  = new float[]{ 0, 3, 2, 1, 2, 1, 1, 1, 1, 1, 1, 1 };
			POTION.defaultProbs2 = new float[]{ 0, 3, 2, 2, 1, 2, 1, 1, 1, 1, 1, 0 };
			POTION.probs = POTION.defaultProbs.clone();
			
			SEED.classes = new Class<?>[]{
					Rotberry.Seed.class, //quest item
					Sungrass.Seed.class,
					Fadeleaf.Seed.class,
					Icecap.Seed.class,
					Firebloom.Seed.class,
					Sorrowmoss.Seed.class,
					Swiftthistle.Seed.class,
					Blindweed.Seed.class,
					Stormvine.Seed.class,
					Earthroot.Seed.class,
					Mageroyal.Seed.class,
					Starflower.Seed.class};
			SEED.defaultProbs = new float[]{ 0, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 1 };
			SEED.probs = SEED.defaultProbs.clone();
			
			SCROLL.classes = new Class<?>[]{
					ScrollOfUpgrade.class, //3 drop every chapter, see Dungeon.souNeeded()
					ScrollOfIdentify.class,
					ScrollOfRemoveCurse.class,
					ScrollOfMirrorImage.class,
					ScrollOfRecharging.class,
					ScrollOfTeleportation.class,
					ScrollOfLullaby.class,
					ScrollOfMagicMapping.class,
					ScrollOfRage.class,
					ScrollOfRetribution.class,
					ScrollOfTerror.class,
					ScrollOfTransmutation.class
			};
			SCROLL.defaultProbs  = new float[]{ 0, 3, 2, 1, 2, 1, 1, 1, 1, 1, 1, 1 };
			if(Dungeon.isChallenged(Challenges.NO_SCROLLS) && Dungeon.isChallenged(Challenges.HARSH_ENVIRONMENT)){
				SCROLL.defaultProbs  = new float[]{ 0, 3, 2, 2, 2, 2, 2, 2, 2, 2, 2, 1 };
			}
			SCROLL.defaultProbs2 = new float[]{ 0, 3, 2, 2, 1, 2, 1, 1, 1, 1, 1, 0 };

			SCROLL.probs = SCROLL.defaultProbs.clone();
			
			STONE.classes = new Class<?>[]{
					StoneOfEnchantment.class,   //1 is guaranteed to drop on floors 6-19
					StoneOfIntuition.class,     //1 additional stone is also dropped on floors 1-3
					StoneOfDetectMagic.class,
					StoneOfFlock.class,
					StoneOfShock.class,
					StoneOfBlink.class,
					StoneOfDeepSleep.class,
					StoneOfClairvoyance.class,
					StoneOfAggression.class,
					StoneOfBlast.class,
					StoneOfFear.class,
					StoneOfAugmentation.class  //1 is sold in each shop
			};
			STONE.defaultProbs = new float[]{ 0, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 0 };
			STONE.probs = STONE.defaultProbs.clone();

			WAND.classes = new Class<?>[]{
					WandOfMagicMissile.class,
					WandOfLightning.class,
					WandOfDisintegration.class,
					WandOfFireblast.class,
					WandOfCorrosion.class,
					WandOfBlastWave.class,
					WandOfLivingEarth.class,
					WandOfFrost.class,
					WandOfPrismaticLight.class,
					WandOfWarding.class,
					WandOfTransfusion.class,
					WandOfCorruption.class,
					WandOfRegrowth.class };
			WAND.defaultProbs = new float[]{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 };
			WAND.probs = WAND.defaultProbs.clone();
			
			//see generator.randomWeapon
			WEAPON.classes = new Class<?>[]{};
			WEAPON.probs = new float[]{};
			
			WEP_T1.classes = new Class<?>[]{
					WornShortsword.class,
					MagesStaff.class,
					Dagger.class,
					Gloves.class,
					Rapier.class,
					WalkStick.class,
					Cudgel.class,
					SpearOfConqueror.class,
					Wakizashi.class,
					Bracer.class,
                    LatherWhip.class
			};
			WEP_T1.defaultProbs = new float[]{ 2, 0, 2, 2, 2 ,2,2,2,2,2,2};
			WEP_T1.probs = WEP_T1.defaultProbs.clone();
			
			WEP_T2.classes = new Class<?>[]{
					Shortsword.class,
					HandAxe.class,
					Spear.class,
					Quarterstaff.class,
					Dirk.class,
					Sickle.class,

					Blowpipe.class,
                    Pickaxe.class,
			};
			WEP_T2.defaultProbs = new float[]{ 2, 2, 2, 2, 2, 2, 2 ,0};
			WEP_T2.probs = WEP_T2.defaultProbs.clone();
			
			WEP_T3.classes = new Class<?>[]{
					Sword.class,
					Mace.class,
					Scimitar.class,
					RoundShield.class,
					Sai.class,
					Whip.class,
					CavalryLance.class
			};
			WEP_T3.defaultProbs = new float[]{ 2, 2, 2, 2, 2, 2, 2 };
			WEP_T3.probs = WEP_T3.defaultProbs.clone();
			
			WEP_T4.classes = new Class<?>[]{
					Longsword.class,
					BattleAxe.class,
					Flail.class,
					RunicBlade.class,
					AssassinsBlade.class,
					Crossbow.class,
					Katana.class,
					ShadowCavalryLance.class
			};
			WEP_T4.defaultProbs = new float[]{ 2, 2, 2, 2, 2, 2, 2, 2 };
			WEP_T4.probs = WEP_T4.defaultProbs.clone();
			
			WEP_T5.classes = new Class<?>[]{
					Greatsword.class,
					WarHammer.class,
					Glaive.class,
					Greataxe.class,
					Greatshield.class,
					Gauntlet.class,
					WarScythe.class,
                    SteelWhip.class
			};
			WEP_T5.defaultProbs = new float[]{ 2, 2, 2, 2, 2, 2, 2 ,2};
			WEP_T5.probs = WEP_T5.defaultProbs.clone();

			WEP_T6.classes = new Class<?>[]{
					GreatGreatGreatsword.class,
					SakuraBlossomBlade.class,
					ChainMace.class,
					TwoHandedGreatsword.class,
					PalermoSword.class,
					MercuryBlade.class,
					AuxiliaryCore.class,
					HundredTonHammer.class,
					DemonTailWhip.class,
					OracleTerminal.class,
					VenomousSickle.class,
					RadiantGoldHalberd.class,
					SoulBlade.class,
					LakeSword.class,
					MountainGuard.class,
					DivineWoodStaff.class,
					HeavyBlade.class,
					AlchemyCarbine.class
			};
			WEP_T6.defaultProbs = new float[]{1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 1, 1, 1, 1};
			WEP_T6.probs = WEP_T6.defaultProbs.clone();
			
			//see Generator.randomArmor
			ARMOR.classes = new Class<?>[]{
					ClothArmor.class,
					LeatherArmor.class,
					MailArmor.class,
					ScaleArmor.class,
					PlateArmor.class,
					WarriorArmor.class,
					MageArmor.class,
					RogueArmor.class,
					HuntressArmor.class,
					DuelistArmor.class,
					ClericArmor.class,
					FreemanArmor.class,
					SlimeArmor.class,
					SlimeGirlArmor.class,
					NinjaArmor.class,
					DM400Armor.class,
                    PrincessArmor.class,
                    FriarArmor.class
			};
			ARMOR.probs = new float[]{ 1, 1, 1, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0,0,0,0,0};
			
			//see Generator.randomMissile
			MISSILE.classes = new Class<?>[]{};
			MISSILE.probs = new float[]{};
			
			MIS_T1.classes = new Class<?>[]{
					ThrowingStone.class,
					ThrowingKnife.class,
					ThrowingSpike.class,
					
					LuckyCoin.class,
					SlimeBall.class,
					DamageGear.class,
                    RuneString.class,
					Dart.class
			};
			MIS_T1.defaultProbs = new float[]{ 3, 3, 3, 3 ,3,3,0,0};
			MIS_T1.probs = MIS_T1.defaultProbs.clone();
			
			MIS_T2.classes = new Class<?>[]{
					FishingSpear.class,
					ThrowingClub.class,
					Shuriken.class
			};
			MIS_T2.defaultProbs = new float[]{ 3, 3, 3 };
			MIS_T2.probs = MIS_T2.defaultProbs.clone();
			
			MIS_T3.classes = new Class<?>[]{
					ThrowingSpear.class,
					Kunai.class,
					Bolas.class
			};
			MIS_T3.defaultProbs = new float[]{ 3, 3, 3 };
			MIS_T3.probs = MIS_T3.defaultProbs.clone();
			
			MIS_T4.classes = new Class<?>[]{
					Javelin.class,
					Tomahawk.class,
					HeavyBoomerang.class
			};
			MIS_T4.defaultProbs = new float[]{ 3, 3, 3 };
			MIS_T4.probs = MIS_T4.defaultProbs.clone();
			
			MIS_T5.classes = new Class<?>[]{
					Trident.class,
					ThrowingHammer.class,
					ForceCube.class
			};
			MIS_T5.defaultProbs = new float[]{ 3, 3, 3 };
			MIS_T5.probs = MIS_T5.defaultProbs.clone();

			MIS_T6.classes = new Class<?>[]{
					Gungnir.class,
					PortableBlackHole.class,
					EternalPower.class
			};
			MIS_T6.defaultProbs = new float[]{ 1, 1, 1 };
			MIS_T6.probs = MIS_T6.defaultProbs.clone();
			
			FOOD.classes = new Class<?>[]{
					Food.class,
					Pasty.class,
					MysteryMeat.class };
			FOOD.defaultProbs = new float[]{ 4, 1, 0 };
			FOOD.probs = FOOD.defaultProbs.clone();
			
			RING.classes = new Class<?>[]{
					RingOfAccuracy.class,
					RingOfArcana.class,
					RingOfElements.class,
					RingOfEnergy.class,
					RingOfEvasion.class,
					RingOfForce.class,
					RingOfFuror.class,
					RingOfHaste.class,
					RingOfMight.class,
					RingOfSharpshooting.class,
					RingOfTenacity.class,
					RingOfWealth.class};
			RING.defaultProbs = new float[]{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3};
			RING.probs = RING.defaultProbs.clone();

			ARTIFACT.classes = new Class<?>[]{
					AlchemistsToolkit.class,
					ChaliceOfBlood.class,
					CloakOfShadows.class,
					DriedRose.class,
					EtherealChains.class,
					HolyTome.class,
					HornOfPlenty.class,
					MasterThievesArmband.class,
					SandalsOfNature.class,
					SkeletonKey.class,
					TalismanOfForesight.class,
					TimekeepersHourglass.class,
					UnstableSpellbook.class,
					Shuriken_Box.class,
					InstructionTool.class,
					CapeOfThorns.class,
					LloydsBeacon.class,
					PrecognitiveEye.class,
                    Necronomicon.class
			};
			ARTIFACT.defaultProbs = new float[]{ 1, 1, 0, 1, 1, 0, 1, 1, 1, 1, 1, 1, 1, 0, 0, 1, 1, 1, 0 };
			ARTIFACT.probs = ARTIFACT.defaultProbs.clone();

			//Trinkets are unique like artifacts, but unlike them you can only have one at once
			//So we don't need the same enforcement of uniqueness
			TRINKET.classes = new Class<?>[]{
					RatSkull.class,
					ParchmentScrap.class,
					PetrifiedSeed.class,
					ExoticCrystals.class,
					MossyClump.class,
					DimensionalSundial.class,
					ThirteenLeafClover.class,
					TrapMechanism.class,
					MimicTooth.class,
					WondrousResin.class,
					EyeOfNewt.class,
					SaltCube.class,
					VialOfBlood.class,
					ShardOfOblivion.class,
					ChaoticCenser.class,
					GoldIngot.class,
					FerretTuft.class,
					BronzeWatch.class,
					CrackedSpyglass.class,
					MagicFeather.class,
					TwinDemonEyes.class,
					SpearShield.class,
					CatalyticReagent.class
			};
			TRINKET.defaultProbs = new float[]{ 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1 };
			TRINKET.probs = TRINKET.defaultProbs.clone();

			for (Category cat : Category.values()){
				float[] initial = cat.defaultProbs != null ? cat.defaultProbs : cat.probs;
				cat.initialProbs = initial == null ? null : initial.clone();
				if (cat.defaultProbs2 != null){
					cat.defaultProbsTotal = new float[cat.defaultProbs.length];
					for (int i = 0; i < cat.defaultProbs.length; i++){
						cat.defaultProbsTotal[i] = cat.defaultProbs[i] + cat.defaultProbs2[i];
					}
				}
			}
		}
	}

	private static final float[][] floorSetTierProbs = new float[][] {
			{0, 75, 20,  4,  1},
			{0, 25, 50, 20,  5},
			{0,  0, 40, 50, 10},
			{0,  0, 20, 40, 40},
			{0,  0,  0, 20, 80}
	};

	private static final float[][] weaponFloorSetTierProbs = new float[][] {
			{0, 75, 20,  4,  1, 0},
			{0, 25, 50, 20,  5, 0},
			{0,  0, 40, 50, 10, 0},
			{0,  0, 20, 40, 40, 0},
			{0,  0,  0, 19, 80, 1}
	};

	private static final float[] towerEquipmentTierProbs = new float[]{
			0, 0, 0, 5, 60, 35
	};

	private static boolean usingFirstDeck = false;
	private static HashMap<Category,Float> defaultCatProbs = new LinkedHashMap<>();
	private static HashMap<Category,Float> categoryProbs = new LinkedHashMap<>();
	private static HashSet<Class<? extends Artifact>> claimedArtifacts = new HashSet<>();

	private static boolean randomMode(){
		return Dungeon.hero != null && Dungeon.hero.randomMode;
	}

	private static float[] effectiveProbs(float[] probs){
		return effectiveProbs(probs, randomMode());
	}

	private static float[] effectiveProbs(float[] probs, boolean randomMode){
		if (!randomMode){
			return probs;
		}
		float[] result = new float[probs.length];
		for (int i = 0; i < probs.length; i++){
			if (probs[i] > 0){
				result[i] = 1;
			}
		}
		return result;
	}

	private static float[] randomModeEquipmentProbs(float[] probs, int firstAllowedIndex){
		float[] result = effectiveProbs(probs, true);
		for (int i = 0; i < firstAllowedIndex && i < result.length; i++){
			result[i] = 0;
		}
		return result;
	}

	private static HashMap<Category, Float> effectiveProbs(HashMap<Category, Float> probs) {
		if (!randomMode()) return probs;
		HashMap<Category, Float> result = new LinkedHashMap<>();
		for (Category cat : probs.keySet()) result.put(cat, probs.get(cat) > 0 ? 1f : 0f);
		return result;
	}

	private static boolean hasPositiveProbs(float[] probs){
		for (float prob : probs){
			if (prob > 0){
				return true;
			}
		}
		return false;
	}

	private static float[] weaponTierProbs(int floorSet, int depth, boolean randomMode) {
		return weaponTierProbs(floorSet, depth, 0, randomMode);
	}

	private static float[] weaponTierProbs(int floorSet, int depth, int branch,
			boolean randomMode) {
		if (isTowerEquipmentLocation(depth, branch)) {
			return towerEquipmentTierProbs.clone();
		}

		floorSet = (int)GameMath.gate(0, floorSet, weaponFloorSetTierProbs.length - 1);
		float[] tierProbs = weaponFloorSetTierProbs[floorSet].clone();
		boolean tierSixAllowed = floorSet == weaponFloorSetTierProbs.length - 1
				&& depth >= 21 && depth <= 25;

		if (!tierSixAllowed) {
			// Preserve the original 20/80 final-region split outside depths 21-25.
			tierProbs[3] += tierProbs[5];
			tierProbs[5] = 0;
		}
		if (!randomMode) {
			return tierProbs;
		}

		float tierSixWeight = tierProbs[5];
		Arrays.fill(tierProbs, 0);
		int regularTierCount = 0;
		for (int i = 1; i < wepTiers.length - 1; i++) {
			if (wepTiers[i].defaultProbs != null && hasPositiveProbs(wepTiers[i].defaultProbs)) {
				regularTierCount++;
			}
		}
		if (regularTierCount > 0) {
			float regularTierWeight = (100f - tierSixWeight) / regularTierCount;
			for (int i = 1; i < wepTiers.length - 1; i++) {
				if (wepTiers[i].defaultProbs != null && hasPositiveProbs(wepTiers[i].defaultProbs)) {
					tierProbs[i] = regularTierWeight;
				}
			}
		}
		tierProbs[5] = tierSixWeight;
		return tierProbs;
	}

	private static float[] armorTierProbs(int floorSet, int depth, int branch,
			boolean randomMode, float[] armorProbs) {
		floorSet = (int)GameMath.gate(0, floorSet, floorSetTierProbs.length - 1);
		if (!isTowerEquipmentLocation(depth, branch)) {
			return randomMode
					? randomModeEquipmentProbs(armorProbs, 1)
					: floorSetTierProbs[floorSet];
		}

		float[] tierProbs = Arrays.copyOf(towerEquipmentTierProbs, floorSetTierProbs[0].length);
		for (int i = tierProbs.length; i < towerEquipmentTierProbs.length; i++) {
			tierProbs[tierProbs.length - 1] += towerEquipmentTierProbs[i];
		}
		return tierProbs;
	}

	private static boolean isTowerEquipmentLocation(int depth, int branch) {
		return depth >= 1 && branch == TowerLevel.BRANCH;
	}

	public static void fullReset() {
		if (Dungeon.generationVersion >= GenerationPlan.SHARED_RULES_VERSION) {
			restore(initialState(null, scrollDefaults(Dungeon.challenges)));
			return;
		}
		usingFirstDeck = Random.Int(2) == 0;
		claimedArtifacts.clear();
		generalReset();
		for (Category cat : Category.values()) {
			cat.using2ndProbs = cat.defaultProbs2 != null && Random.Int(2) == 0;
			reset(cat);
			if (cat.defaultProbs != null) {
				cat.seed = Random.Long();
				cat.dropped = 0;
			}
		}
	}

	/** Uses an already-positioned local RNG; does not initialize a dungeon or change live decks. */
	public static State initialState(java.util.Random generator, int challenges) {
		if (generator == null) throw new IllegalArgumentException("A local random source is required");
		return initialState(generator, scrollDefaults(challenges));
	}

	private static State initialState(java.util.Random generator, float[] scrollDefaults) {
		boolean firstDeck = (generator == null ? Random.Int(2) : generator.nextInt(2)) == 0;
		EnumMap<Category, Float> categories = new EnumMap<>(Category.class);
		EnumMap<Category, Float> defaults = new EnumMap<>(Category.class);
		EnumMap<Category, float[]> items = new EnumMap<>(Category.class);
		EnumMap<Category, Boolean> secondDecks = new EnumMap<>(Category.class);
		EnumMap<Category, Long> seeds = new EnumMap<>(Category.class);
		EnumMap<Category, Integer> dropped = new EnumMap<>(Category.class);
		for (Category cat : Category.values()) {
			categories.put(cat, firstDeck ? cat.firstProb : cat.secondProb);
			defaults.put(cat, cat.firstProb + cat.secondProb);
			// Legacy fullReset toggles the initial dual-deck coin once in reset(cat).
			boolean second = cat.defaultProbs2 != null
					&& (generator == null ? Random.Int(2) : generator.nextInt(2)) != 0;
			secondDecks.put(cat, second);
			float[] first = cat == Category.SCROLL ? scrollDefaults : cat.initialProbs;
			float[] probs = second ? cat.defaultProbs2 : first;
			if (probs != null) items.put(cat, probs.clone());
			if (cat.defaultProbs != null) {
				seeds.put(cat, generator == null ? Random.Long() : generator.nextLong());
			}
			dropped.put(cat, 0);
		}
		return new State(firstDeck, categories, defaults, items, secondDecks, seeds, dropped,
				new HashSet<Class<? extends Artifact>>(), scrollDefaults, false);
	}

	private static float[] scrollDefaults(int challenges) {
		int harshRunes = Challenges.NO_SCROLLS | Challenges.HARSH_ENVIRONMENT;
		return (challenges & harshRunes) == harshRunes
				? new float[]{0, 3, 2, 2, 2, 2, 2, 2, 2, 2, 2, 1}
				: new float[]{0, 3, 2, 1, 2, 1, 1, 1, 1, 1, 1, 1};
	}

	private static void restoreScrollDefaults(float[] defaults) {
		Category cat = Category.SCROLL;
		cat.defaultProbs = defaults.clone();
		cat.defaultProbsTotal = defaults.clone();
		for (int i = 0; i < defaults.length; i++) cat.defaultProbsTotal[i] += cat.defaultProbs2[i];
	}

	/** Captures all mutable deck state without consuming the active random source. */
	public static State snapshot() {
		EnumMap<Category, Float> categoryCopy = new EnumMap<>(Category.class);
		categoryCopy.putAll(categoryProbs);
		EnumMap<Category, Float> defaultCategoryCopy = new EnumMap<>(Category.class);
		defaultCategoryCopy.putAll(defaultCatProbs);
		EnumMap<Category, float[]> itemCopy = new EnumMap<>(Category.class);
		EnumMap<Category, Boolean> secondCopy = new EnumMap<>(Category.class);
		EnumMap<Category, Long> seedCopy = new EnumMap<>(Category.class);
		EnumMap<Category, Integer> droppedCopy = new EnumMap<>(Category.class);
		for (Category cat : Category.values()) {
			if (cat.probs != null) itemCopy.put(cat, cat.probs.clone());
			secondCopy.put(cat, cat.using2ndProbs);
			if (cat.seed != null) seedCopy.put(cat, cat.seed);
			droppedCopy.put(cat, cat.dropped);
		}
		return new State(usingFirstDeck, categoryCopy, defaultCategoryCopy, itemCopy,
				secondCopy, seedCopy, droppedCopy, new HashSet<>(claimedArtifacts), Category.SCROLL.defaultProbs,
				Dungeon.generationVersion >= ContentPlan.VERSION);
	}

	/** Restores a captured deck state without calling fullReset or consuming RNG. */
	public static void restore(State state) {
		if (state == null) throw new IllegalArgumentException("state");
		restoreScrollDefaults(state.scrollDefaults);
		usingFirstDeck = state.firstDeck;
		categoryProbs.clear();
		categoryProbs.putAll(state.categoryProbs);
		defaultCatProbs.clear();
		defaultCatProbs.putAll(state.defaultCategoryProbs);
		for (Category cat : Category.values()) {
			float[] probs = state.itemProbs.get(cat);
			cat.probs = probs == null ? null : probs.clone();
			cat.using2ndProbs = state.secondDecks.get(cat);
			cat.seed = state.seeds.get(cat);
			Integer count = state.dropped.get(cat);
			cat.dropped = count == null ? 0 : count;
		}
		claimedArtifacts.clear();
		claimedArtifacts.addAll(state.claimedArtifacts);
	}

	public static void generalReset(){
		for (Category cat : Category.values()) {
			categoryProbs.put( cat, usingFirstDeck ? cat.firstProb : cat.secondProb );
			defaultCatProbs.put( cat, cat.firstProb + cat.secondProb );
		}
	}

	public static void reset(Category cat){
		if (cat.defaultProbs != null) {
			if (cat.defaultProbs2 != null){
				cat.using2ndProbs = !cat.using2ndProbs;
				cat.probs = cat.using2ndProbs ? cat.defaultProbs2.clone() : cat.defaultProbs.clone();
			} else {
				cat.probs = cat.defaultProbs.clone();
			}
		}
	}

	//reverts changes to drop chances generates by this item
	//equivalent of shuffling the card back into the deck, does not preserve order!
	public static void undoDrop(Item item){
		undoDrop(item.getClass());
	}

	public static void undoDrop(Class cls){
		undoDrop(cls, null);
	}

	static void undoDrop(Class<?> cls, State state){
		for (Category cat : Category.values()){
			// Keep the historical eligibility rule so existing generation versions stay reproducible.
			if (cls.isAssignableFrom(cat.superClass)){
				if (cat.defaultProbs == null) continue;
				float[] probs = state == null ? cat.probs : state.itemProbs.get(cat);
				for (int i = 0; i < cat.classes.length; i++){
					if (cls == cat.classes[i]){
						probs[i]++;
					}
				}
			}
		}
	}
	
	public static Item random() {
		if (Dungeon.generationVersion < GenerationPlan.SHARED_RULES_VERSION) {
			Category cat = Random.chances(effectiveProbs(categoryProbs));
			if (cat == null) {
				usingFirstDeck = !usingFirstDeck;
				generalReset();
				cat = Random.chances(effectiveProbs(categoryProbs));
			}
			categoryProbs.put(cat, categoryProbs.get(cat) - 1);
			return cat == Category.SEED ? randomUsingDefaults(cat) : random(cat);
		}
		return random((Category) null);
	}

	private static Category drawCategory(State state, boolean randomMode, java.util.Random generator) {
		Map<Category, Float> probs = state == null ? categoryProbs : state.categoryProbs;
		Category[] categories = Category.values();
		int selected = Random.chances(categoryWeights(probs, categories, randomMode), generator);
		if (selected < 0) {
			if (state == null) {
				usingFirstDeck = !usingFirstDeck;
				generalReset();
			} else {
				state.firstDeck = !state.firstDeck;
				for (Category cat : categories) {
					probs.put(cat, state.firstDeck ? cat.firstProb : cat.secondProb);
					state.defaultCategoryProbs.put(cat, cat.firstProb + cat.secondProb);
				}
			}
			selected = Random.chances(categoryWeights(probs, categories, randomMode), generator);
		}
		if (selected < 0) throw new IllegalStateException("No item categories available");
		Category cat = categories[selected];
		probs.put(cat, probs.get(cat) - 1);
		return cat;
	}

	private static float[] categoryWeights(Map<Category, Float> probs, Category[] categories, boolean randomMode) {
		float[] weights = new float[categories.length];
		for (int i = 0; i < categories.length; i++) {
			Float value = probs.get(categories[i]);
			weights[i] = value == null ? 0f : randomMode ? (value > 0 ? 1f : 0f) : value;
		}
		return weights;
	}

	/**
	 * Returns the current deterministic deck order without changing the live deck.
	 * This is used by the seed finder before floor generation starts.
	 */
	public static ArrayList<String> seededGenerationOrder(Category cat, int count) {
		if (cat == null || count <= 0 || cat.defaultProbs == null || cat.seed == null || cat.classes == null) {
			return new ArrayList<>();
		}
		return seededGenerationOrder(cat, count, snapshot(), randomMode());
	}

	public static ArrayList<String> seededGenerationOrder(Category cat, int count, State state, boolean randomMode) {
		ArrayList<String> result = new ArrayList<>();
		for (Class<?> type : seededGenerationTypes(cat, count, state, randomMode)) {
			result.add(Messages.get(type, "name"));
		}
		return result;
	}

	public static ArrayList<Class<?>> seededGenerationTypes(Category cat, int count, State state, boolean randomMode) {
		if (state == null) throw new IllegalArgumentException("state");
		ArrayList<Class<?>> result = new ArrayList<>();
		if (cat == null || count <= 0 || cat.defaultProbs == null || cat.classes == null || state.seeds.get(cat) == null) {
			return result;
		}
		State preview = state.copy();
		for (int i = 0; i < count; i++) {
			Class<?> type = preview.nextClass(cat, randomMode, null);
			if (type == null) break;
			result.add(type);
		}
		return result;
	}

	/**
	 * Selects one entry using the same seeded draw as the live deck. The caller
	 * owns deck counters and applies the resulting mutation, so previews can
	 * use this path without changing the live category state.
	 */
	private static int seededCategoryIndex(Category cat, float[] available, Long seed,
			int dropped, boolean randomMode, java.util.Random rng) {
		if (cat.defaultProbs != null && seed != null) {
			rng = Random.seeded(seed);
			for (int skipped = 0; skipped < dropped; skipped++) rng.nextLong();
		}
		return Random.chances(cat == Category.ARTIFACT
				? available : effectiveProbs(available, randomMode), rng);
	}

	/** A null state commits to the live deck; a supplied state owns every mutation. */
	static Class<?> drawClass(Category cat, State state, boolean randomMode,
			java.util.Random generator) {
		float[] remaining = state == null ? cat.probs : state.itemProbs.get(cat);
		Long seed = state == null ? cat.seed : state.seeds.get(cat);
		int dropped = state == null ? cat.dropped : state.dropped.get(cat);
		boolean second = state == null ? cat.using2ndProbs : state.secondDecks.get(cat);
		HashSet<Class<? extends Artifact>> claims = state == null ? claimedArtifacts : state.claimedArtifacts;
		if (cat == Category.ARTIFACT && seed != null && (state == null
				? Dungeon.generationVersion >= ContentPlan.VERSION : state.orderedArtifacts)) {
			if (state == null) cat.dropped++;
			else state.dropped.put(cat, dropped + 1);
			for (int index : artifactOrder(seed)) {
				Class<? extends Artifact> type = cat.classes[index].asSubclass(Artifact.class);
				if (remaining[index] > 0 && claims.add(type)) {
					remaining[index] = 0;
					return type;
				}
			}
			return null;
		}
		float[] available = remaining;
		if (cat == Category.ARTIFACT) {
			available = remaining.clone();
			for (int i = 0; i < available.length; i++) {
				if (claims.contains(cat.classes[i])) available[i] = 0;
			}
		}
		int selected = seededCategoryIndex(cat, available, seed, dropped, randomMode, generator);
		if (selected < 0 && cat != Category.ARTIFACT && cat.defaultProbs != null) {
			if (cat.defaultProbs2 != null) second = !second;
			float[] first = state != null && cat == Category.SCROLL ? state.scrollDefaults : cat.defaultProbs;
			remaining = cat.defaultProbs2 != null && second
					? cat.defaultProbs2.clone() : first.clone();
			selected = seededCategoryIndex(cat, remaining, seed, dropped, randomMode, generator);
		}
		if (cat.defaultProbs != null && seed != null) dropped++;
		if (selected >= 0) {
			if (cat == Category.ARTIFACT) {
				claims.add((Class<? extends Artifact>) cat.classes[selected]);
				remaining[selected] = 0;
			} else if (cat.defaultProbs != null) {
				remaining[selected]--;
			}
		}
		if (state == null) {
			cat.probs = remaining;
			cat.dropped = dropped;
			cat.using2ndProbs = second;
		} else {
			state.itemProbs.put(cat, remaining);
			state.dropped.put(cat, dropped);
			state.secondDecks.put(cat, second);
		}
		return selected < 0 ? null : cat.classes[selected];
	}

	// Replay the unmodified seeded deck, then skip live claims instead of rerolling the remainder.
	private static ArrayList<Integer> artifactOrder(long seed) {
		Category cat = Category.ARTIFACT;
		float[] remaining = cat.initialProbs.clone();
		ArrayList<Integer> order = new ArrayList<>();
		for (int dropped = 0; dropped < remaining.length; dropped++) {
			int selected = seededCategoryIndex(cat, remaining, seed, dropped, false, null);
			if (selected < 0) break;
			order.add(selected);
			remaining[selected] = 0;
		}
		return order;
	}

	static ArrayList<Class<?>> liveArtifactOrder() {
		ArrayList<Class<?>> result = new ArrayList<>();
		Category cat = Category.ARTIFACT;
		if (cat.seed != null) {
			for (int index : artifactOrder(cat.seed)) result.add(cat.classes[index]);
		}
		return result;
	}

	public static Item randomUsingDefaults(){
		if (Dungeon.generationVersion < GenerationPlan.SHARED_RULES_VERSION) {
			return randomUsingDefaults(Random.chances(effectiveProbs(defaultCatProbs)));
		}
		return randomUsingDefaults((Category) null);
	}

	public static Class<?> randomClassUsingDefaultsExcluding(
			Category cat, Class<?>... excludedClasses) {
		float[] defaults = cat.defaultProbsTotal != null
				? cat.defaultProbsTotal
				: cat.defaultProbs;
		if (defaults == null || defaults.length != cat.classes.length) {
			throw new IllegalArgumentException("Category has no default class probabilities: " + cat);
		}

		float[] available = effectiveProbs(defaults.clone());
		for (int i = 0; i < cat.classes.length; i++) {
			for (Class<?> excluded : excludedClasses) {
				if (excluded.isAssignableFrom(cat.classes[i])) {
					available[i] = 0f;
					break;
				}
			}
		}

		int selected = Random.chances(available);
		if (selected < 0) {
			throw new IllegalStateException("No eligible classes available in category: " + cat);
		}
		return cat.classes[selected];
	}
	
	public static Item random( Category cat ) {
		if (Dungeon.generationVersion >= GenerationPlan.SHARED_RULES_VERSION) {
			return drawItem(cat, null, GenerationPlan.Context.capture(), false, null).create();
		}
		if (cat == null) return random();
		switch (cat) {
			case ARMOR: return randomArmor();
			case WEAPON: return randomWeapon();
			case MISSILE: return randomMissile();
			case ARTIFACT:
				Item item = randomArtifact();
				return item != null ? item : randomUsingDefaults(Category.RING);
			default:
				if (cat.defaultProbs != null && cat.seed != null) {
					Random.pushGenerator(cat.seed);
					for (int i = 0; i < cat.dropped; i++) Random.Long();
				}
				int i = Random.chances(effectiveProbs(cat.probs));
				if (i == -1) {
					reset(cat);
					i = Random.chances(effectiveProbs(cat.probs));
				}
				if (cat.defaultProbs != null) cat.probs[i]--;
				Class<?> itemCls = cat.classes[i];
				if (cat.defaultProbs != null && cat.seed != null) {
					Random.popGenerator();
					cat.dropped++;
				}
				if (ExoticPotion.regToExo.containsKey(itemCls)
						&& Random.Float() < ExoticCrystals.consumableExoticChance()) {
					itemCls = ExoticPotion.regToExo.get(itemCls);
				} else if (ExoticScroll.regToExo.containsKey(itemCls)
						&& Random.Float() < ExoticCrystals.consumableExoticChance()) {
					itemCls = ExoticScroll.regToExo.get(itemCls);
				}
				return ((Item) Reflection.newInstance(itemCls)).random();
		}
	}

	//overrides any deck systems and always uses default probs
	// except for artifacts, which must always use a deck
	public static Item randomUsingDefaults( Category cat ){
		if (Dungeon.generationVersion >= GenerationPlan.SHARED_RULES_VERSION) {
			return drawItem(cat, null, GenerationPlan.Context.capture(), true, null).create();
		}
		if (cat == null) return randomUsingDefaults();
		if (cat == Category.WEAPON) return randomWeapon(true);
		if (cat == Category.MISSILE) return randomMissile(true);
		if (cat.defaultProbs == null || cat == Category.ARTIFACT) return random(cat);
		if (cat.defaultProbsTotal != null) {
			return ((Item) Reflection.newInstance(cat.classes[
					Random.chances(effectiveProbs(cat.defaultProbsTotal))])).random();
		}
		Class<?> itemCls = cat.classes[Random.chances(effectiveProbs(cat.defaultProbs))];
		if (ExoticPotion.regToExo.containsKey(itemCls)
				&& Random.Float() < ExoticCrystals.consumableExoticChance()) {
			itemCls = ExoticPotion.regToExo.get(itemCls);
		} else if (ExoticScroll.regToExo.containsKey(itemCls)
				&& Random.Float() < ExoticCrystals.consumableExoticChance()) {
			itemCls = ExoticScroll.regToExo.get(itemCls);
		}
		return ((Item) Reflection.newInstance(itemCls)).random();
	}

	static GenerationPlan.Drop drawItem(Category cat, State state, GenerationPlan.Context context,
			boolean useDefaults, java.util.Random generator) {
		return drawItem(cat, state, context.depth / 5, context, useDefaults, generator);
	}

	static float[] defaultWeights(Category cat, State state) {
		if (state != null && cat == Category.SCROLL) {
			float[] weights = state.scrollDefaults.clone();
			if (cat.defaultProbs2 != null) {
				for (int i = 0; i < weights.length; i++) weights[i] += cat.defaultProbs2[i];
			}
			return weights;
		}
		return cat.defaultProbsTotal != null ? cat.defaultProbsTotal : cat.defaultProbs;
	}

	static GenerationPlan.Drop drawItem(Category cat, State state, int floorSet,
			GenerationPlan.Context context, boolean useDefaults, java.util.Random generator) {
		Class<?> type = drawItemClass(cat, state, floorSet, context.depth, context.branch,
				context.randomMode, useDefaults, context.exoticChance, generator);
		GenerationPlan.Drop drop = GenerationPlan.randomItem(type.asSubclass(Item.class), context, state, generator);
		Category consumable = Potion.class.isAssignableFrom(type) ? Category.POTION
				: Scroll.class.isAssignableFrom(type) ? Category.SCROLL : null;
		return consumable != null && (!useDefaults || consumable.defaultProbsTotal == null)
				? drop.withExoticConversion() : drop;
	}

	private static Class<?> drawItemClass(Category cat, State state, int floorSet, int depth,
			int branch, boolean randomMode, boolean useDefaults, float exoticChance, java.util.Random generator) {
		if (cat == null) {
			if (useDefaults) {
				cat = Category.values()[Random.chances(categoryWeights(state == null
						? defaultCatProbs : state.defaultCategoryProbs, Category.values(), randomMode), generator)];
			} else {
				cat = drawCategory(state, randomMode, generator);
				// Natural seeds use defaults; grass draws from their deck instead.
				useDefaults = cat == Category.SEED;
			}
		}
		if (cat == Category.WEAPON || cat == Category.MISSILE || cat == Category.ARMOR) {
			return drawEquipmentClass(cat, state, floorSet, depth, branch, randomMode, useDefaults, generator);
		}
		if (cat == Category.ARTIFACT) {
			Class<?> type = drawClass(cat, state, randomMode, generator);
			return type != null ? type : drawItemClass(Category.RING, state, floorSet, depth, branch,
					randomMode, true, exoticChance, generator);
		}
		Class<?> type;
		if (useDefaults && cat.defaultProbs != null) {
			float[] weights = defaultWeights(cat, state);
			type = cat.classes[Random.chances(effectiveProbs(weights, randomMode), generator)];
			// Combined default decks historically bypass exotic conversion.
			if (cat.defaultProbsTotal != null) return type;
		} else {
			type = drawClass(cat, state, randomMode, generator);
		}
		Class<?> exotic = ExoticPotion.regToExo.get(type);
		if (exotic == null) exotic = ExoticScroll.regToExo.get(type);
		if (exotic != null && (generator == null ? Random.Float() : generator.nextFloat()) < exoticChance) {
			return exotic;
		}
		return type;
	}
	
	public static Item random( Class<? extends Item> cl ) {
		if (Dungeon.generationVersion >= 4) {
			return GenerationPlan.randomItem(cl, GenerationPlan.Context.capture(), null, null).create();
		}
		return Reflection.newInstance(cl).random();
	}

	public static Armor randomArmor(){
		return randomArmor(Dungeon.depth / 5);
	}
	
	public static Armor randomArmor(int floorSet) {
		if (Dungeon.generationVersion >= GenerationPlan.SHARED_RULES_VERSION) {
			return (Armor) drawItem(Category.ARMOR, null, floorSet, GenerationPlan.Context.capture(), false, null).create();
		}
		floorSet = (int) GameMath.gate(0, floorSet, floorSetTierProbs.length - 1);
		Armor a = (Armor) Reflection.newInstance(Category.ARMOR.classes[Random.chances(
				armorTierProbs(floorSet, Dungeon.depth, Dungeon.branch, randomMode(), Category.ARMOR.probs))]);
		a.random();
		return a;
	}

	public static final Category[] wepTiers = new Category[]{
			Category.WEP_T1,
			Category.WEP_T2,
			Category.WEP_T3,
			Category.WEP_T4,
			Category.WEP_T5,
			Category.WEP_T6
	};

	public static MeleeWeapon randomWeapon(){
		return randomWeapon(Dungeon.depth / 5);
	}

	public static MeleeWeapon randomWeapon(int floorSet) {
		return randomWeapon(floorSet, false);
	}

	public static MeleeWeapon randomWeapon(boolean useDefaults) {
		return randomWeapon(Dungeon.depth / 5, useDefaults);
	}
	
	public static MeleeWeapon randomWeapon(int floorSet, boolean useDefaults) {
		if (Dungeon.generationVersion >= GenerationPlan.SHARED_RULES_VERSION) {
			return (MeleeWeapon) drawItem(Category.WEAPON, null, floorSet,
					GenerationPlan.Context.capture(), useDefaults, null).create();
		}
		floorSet = (int) GameMath.gate(0, floorSet, floorSetTierProbs.length - 1);
		int tier = Random.chances(weaponTierProbs(floorSet, Dungeon.depth, Dungeon.branch, randomMode()));
		return useDefaults ? (MeleeWeapon) randomUsingDefaults(wepTiers[tier])
				: (MeleeWeapon) random(wepTiers[tier]);
	}
	
	public static final Category[] misTiers = new Category[]{
			Category.MIS_T1,
			Category.MIS_T2,
			Category.MIS_T3,
			Category.MIS_T4,
			Category.MIS_T5,
			Category.MIS_T6
	};

	public static Category weaponTransmutationCategory(boolean missile, int tier) {
		int transmutationTier = Math.min(tier, 5);
		return (missile ? misTiers : wepTiers)[transmutationTier - 1];
	}

	private static int availableMissileTier(int requestedTier) {
		int tier = Math.min(requestedTier, misTiers.length - 1);
		while (tier > 0 && (misTiers[tier].classes == null
				|| misTiers[tier].classes.length == 0
				|| misTiers[tier].defaultProbs == null
				|| !hasPositiveProbs(misTiers[tier].defaultProbs))) {
			tier--;
		}
		return tier;
	}
	
	public static MissileWeapon randomMissile(){
		return randomMissile(Dungeon.depth / 5);
	}

	public static MissileWeapon randomMissile(int floorSet) {
		return randomMissile(floorSet, false);
	}

	public static MissileWeapon randomMissile(boolean useDefaults) {
		return randomMissile(Dungeon.depth / 5, useDefaults);
	}

	public static MissileWeapon randomMissile(int floorSet, boolean useDefaults) {
		if (Dungeon.generationVersion >= GenerationPlan.SHARED_RULES_VERSION) {
			return (MissileWeapon) drawItem(Category.MISSILE, null, floorSet,
					GenerationPlan.Context.capture(), useDefaults, null).create();
		}
		floorSet = (int) GameMath.gate(0, floorSet, floorSetTierProbs.length - 1);
		int tier = availableMissileTier(Random.chances(
				weaponTierProbs(floorSet, Dungeon.depth, Dungeon.branch, randomMode())));
		return useDefaults ? (MissileWeapon) randomUsingDefaults(misTiers[tier])
				: (MissileWeapon) random(misTiers[tier]);
	}

	static Class<?> drawEquipmentClass(Category cat, State state, int floorSet, int depth,
			int branch, boolean randomMode, boolean useDefaults, java.util.Random generator) {
		if (cat != Category.ARMOR && cat != Category.WEAPON && cat != Category.MISSILE) {
			throw new IllegalArgumentException("An equipment category is required");
		}
		floorSet = (int)GameMath.gate(0, floorSet, floorSetTierProbs.length - 1);
		if (cat == Category.ARMOR) {
			float[] probs = state == null ? cat.probs : state.itemProbs.get(cat);
			return cat.classes[Random.chances(armorTierProbs(floorSet, depth, branch, randomMode, probs), generator)];
		}
		int tier = Random.chances(weaponTierProbs(floorSet, depth, branch, randomMode), generator);
		Category concrete = cat == Category.MISSILE ? misTiers[availableMissileTier(tier)] : wepTiers[tier];
		if (useDefaults) {
			float[] weights = concrete.defaultProbsTotal != null ? concrete.defaultProbsTotal : concrete.defaultProbs;
			return concrete.classes[Random.chances(effectiveProbs(weights, randomMode), generator)];
		}
		return drawClass(concrete, state, randomMode, generator);
	}

	//enforces uniqueness of artifacts throughout a run.
	public static Artifact randomArtifact() {
		if (Dungeon.generationVersion < GenerationPlan.SHARED_RULES_VERSION) {
			Category cat = Category.ARTIFACT;
			if (cat.defaultProbs != null && cat.seed != null) {
				Random.pushGenerator(cat.seed);
				for (int i = 0; i < cat.dropped; i++) Random.Long();
			}
			float[] available = cat.probs.clone();
			for (int i = 0; i < available.length; i++) if (claimedArtifacts.contains(cat.classes[i])) available[i] = 0;
			int i = Random.chances(available);
			if (cat.defaultProbs != null && cat.seed != null) {
				Random.popGenerator();
				cat.dropped++;
			}
			if (i == -1) return null;
			Class<? extends Artifact> artifactClass = (Class<? extends Artifact>) cat.classes[i];
			claimArtifact(artifactClass);
			return (Artifact) Reflection.newInstance(artifactClass).random();
		}
		Class<?> artifactClass = drawClass(Category.ARTIFACT, null, randomMode(), null);
		if (Dungeon.generationVersion >= GenerationPlan.SHARED_RULES_VERSION) {
			return artifactClass == null ? null
					: (Artifact) GenerationPlan.randomItem(artifactClass.asSubclass(Item.class),
					GenerationPlan.Context.capture(), null, null).create();
		}
		return artifactClass == null ? null : (Artifact) ((Item) Reflection.newInstance(artifactClass)).random();
	}

	public static boolean removeArtifact(Class<?extends Artifact> artifact) {
		Category cat = Category.ARTIFACT;
		for (int i = 0; i < cat.classes.length; i++) {
			if (cat.classes[i].equals(artifact)) {
				return cat.probs[i] > 0 && claimArtifact(artifact);
			}
		}
		return false;
	}

	// Records both generated and fixed rewards, so every normal reward path shares one uniqueness rule.
	public static boolean claimArtifact(Class<? extends Artifact> artifact) {
		return claimArtifact(artifact, null);
	}

	public static boolean claimArtifact(Class<? extends Artifact> artifact, State state) {
		HashSet<Class<? extends Artifact>> claims = state == null ? claimedArtifacts : state.claimedArtifacts;
		if (!claims.add(artifact)) {
			return false;
		}

		Category cat = Category.ARTIFACT;
		float[] probs = state == null ? cat.probs : state.itemProbs.get(cat);
		for (int i = 0; i < cat.classes.length; i++){
			if (cat.classes[i].equals(artifact)) {
				probs[i] = 0;
				break;
			}
		}
		return true;
	}

	private static final String FIRST_DECK = "first_deck";
	private static final String GENERAL_PROBS = "general_probs";
	private static final String CATEGORY_PROBS = "_probs";
	private static final String CATEGORY_USING_PROBS2 = "_using_probs2";
	private static final String CATEGORY_SEED = "_seed";
	private static final String CATEGORY_DROPPED = "_dropped";
	private static final String ARTIFACT_CLASSES = "artifact_classes";
	private static final String CLAIMED_ARTIFACTS = "claimed_artifacts";
	private static final String CONTENT_ARTIFACT_CLAIMS = "content_artifact_claims";
	private static final String SCROLL_DEFAULTS = "scroll_default_probs";

	public static void storeInBundle(Bundle bundle) {
		bundle.put(FIRST_DECK, usingFirstDeck);
		bundle.put(SCROLL_DEFAULTS, Category.SCROLL.defaultProbs);

		Float[] genProbs = categoryProbs.values().toArray(new Float[0]);
		float[] storeProbs = new float[genProbs.length];
		for (int i = 0; i < storeProbs.length; i++){
			storeProbs[i] = genProbs[i];
		}
		bundle.put( GENERAL_PROBS, storeProbs);

		for (Category cat : Category.values()){
			if (cat.defaultProbs == null) continue;

			bundle.put(cat.name().toLowerCase() + CATEGORY_PROBS, cat.probs);
			if (cat == Category.ARTIFACT) {
				String[] artifactClasses = new String[cat.classes.length];
				for (int i = 0; i < cat.classes.length; i++) {
					artifactClasses[i] = cat.classes[i].getName();
				}
				bundle.put(ARTIFACT_CLASSES, artifactClasses);
			}

			if (cat.defaultProbs2 != null){
				bundle.put(cat.name().toLowerCase() + CATEGORY_USING_PROBS2, cat.using2ndProbs);
			}

			if (cat.seed != null) {
				bundle.put(cat.name().toLowerCase() + CATEGORY_SEED, cat.seed);
				bundle.put(cat.name().toLowerCase() + CATEGORY_DROPPED, cat.dropped);
			}
		}

		String[] claimedArtifactClasses = new String[claimedArtifacts.size()];
		int claimedIndex = 0;
		for (Class<? extends Artifact> artifactClass : claimedArtifacts) {
			claimedArtifactClasses[claimedIndex++] = artifactClass.getName();
		}
		bundle.put(CLAIMED_ARTIFACTS, claimedArtifactClasses);
		if (Dungeon.generationVersion >= ContentPlan.VERSION) bundle.put(CONTENT_ARTIFACT_CLAIMS, true);
	}

	public static void restoreFromBundle(Bundle bundle) {
		fullReset();
		if (bundle.contains(SCROLL_DEFAULTS)) {
			float[] defaults = bundle.getFloatArray(SCROLL_DEFAULTS);
			if (defaults.length == Category.SCROLL.classes.length) restoreScrollDefaults(defaults);
		}

		usingFirstDeck = bundle.getBoolean(FIRST_DECK);

		if (bundle.contains(GENERAL_PROBS)){
			float[] probs = bundle.getFloatArray(GENERAL_PROBS);
			if (probs.length == Category.values().length) {
				for (int i = 0; i < probs.length; i++) {
					categoryProbs.put(Category.values()[i], probs[i]);
				}
			}
		}

		for (Category cat : Category.values()){
			if (bundle.contains(cat.name().toLowerCase() + CATEGORY_PROBS)){
				float[] probs = bundle.getFloatArray(cat.name().toLowerCase() + CATEGORY_PROBS);
				if (cat == Category.ARTIFACT) {
					restoreArtifactProbs(probs, bundle.contains(ARTIFACT_CLASSES)
							? bundle.getStringArray(ARTIFACT_CLASSES) : null);
				} else if (cat.defaultProbs != null && probs.length == cat.defaultProbs.length){
					cat.probs = probs;
				} else if (cat == Category.WEP_T3 && probs.length == 6 && cat.probs.length == 7){
					// Cavalry Lance was appended; keep the depletion state of the original six.
					System.arraycopy(probs, 0, cat.probs, 0, probs.length);
				} else if (cat == Category.WEP_T4 && probs.length == 7 && cat.probs.length == 8){
					// Shadow Cavalry Lance was appended; keep the depletion state of the original seven.
					System.arraycopy(probs, 0, cat.probs, 0, probs.length);
				} else if (cat == Category.TRINKET && probs.length == 22 && cat.probs.length == 23){
					// Catalytic Reagent was appended; preserve the draw state of the original trinkets.
					System.arraycopy(probs, 0, cat.probs, 0, probs.length);
				}
				if (bundle.contains(cat.name().toLowerCase() + CATEGORY_USING_PROBS2)){
					cat.using2ndProbs = bundle.getBoolean(cat.name().toLowerCase() + CATEGORY_USING_PROBS2);
				} else {
					cat.using2ndProbs = false;
				}
				if (bundle.contains(cat.name().toLowerCase() + CATEGORY_SEED)){
					cat.seed = bundle.getLong(cat.name().toLowerCase() + CATEGORY_SEED);
					cat.dropped = bundle.getInt(cat.name().toLowerCase() + CATEGORY_DROPPED);
				}
				/*
				//pre-v3.0.0 conversion for artifacts specifically
				if (cat == Category.ARTIFACT && probs.length != cat.defaultProbs.length){
					int j = 0;
					for (int i = 0; i < probs.length; i++){
						if (i == tomeIDX){
							cat.probs[j] = 0;
							j++;
						}
						cat.probs[j] = probs[i];
						j++;
					}

				}

				 */

			}
		}

		if (bundle.contains(CLAIMED_ARTIFACTS)) {
			for (String artifactClassName : bundle.getStringArray(CLAIMED_ARTIFACTS)) {
				for (Class<?> artifactClass : Category.ARTIFACT.classes) {
					if (artifactClass.getName().equals(artifactClassName)) {
						claimedArtifacts.add((Class<? extends Artifact>) artifactClass);
						break;
					}
				}
			}
		}

		if (Dungeon.hero != null) {
			for (Item item : Dungeon.hero.belongings) {
				if (item instanceof Artifact) {
					claimArtifact(((Artifact) item).getClass());
				}
			}
		}

		// Older v6 saves recorded runtime draws but not the artifacts placed by floor manifests.
		if (Dungeon.generationVersion >= ContentPlan.VERSION && Dungeon.contentProfile != null
				&& !bundle.getBoolean(CONTENT_ARTIFACT_CLAIMS)) {
			for (int depth = 1; depth <= 25; depth++) {
				if (!Dungeon.levelHasBeenGenerated(depth, 0)) continue;
				for (ContentPlan.Source source : Dungeon.contentProfile.floor(depth).sources) {
					for (GenerationPlan.Drop drop : source.inventory) {
						if (Artifact.class.isAssignableFrom(drop.type)) claimArtifact(drop.type.asSubclass(Artifact.class));
					}
				}
			}
		}
	}

	private static void restoreArtifactProbs(float[] probs, String[] savedClasses) {
		Category cat = Category.ARTIFACT;
		if (savedClasses != null && savedClasses.length == probs.length) {
			for (int i = 0; i < cat.classes.length; i++) {
				for (int j = 0; j < savedClasses.length; j++) {
					if (cat.classes[i].getName().equals(savedClasses[j])) {
						cat.probs[i] = probs[j];
						break;
					}
				}
			}
		} else {
			System.arraycopy(probs, 0, cat.probs, 0, Math.min(probs.length, cat.probs.length));
		}

		for (int i = 0; i < cat.classes.length; i++) {
			if (cat.defaultProbs[i] > 0 && cat.probs[i] <= 0) {
				claimedArtifacts.add((Class<? extends Artifact>) cat.classes[i]);
			}
		}

	}
}
