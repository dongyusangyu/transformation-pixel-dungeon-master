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

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.WarCommander;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.WarVictory;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.war.PrimordialHero;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.WarBattleController;

import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.badlogic.gdx.graphics.g3d.particles.influencers.ColorInfluencer;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Bones;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.VaultLevel;

import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.SacrificialFire;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.SmokeScreen;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Adrenaline;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AdrenalineSurge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AlternatingWeapons;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.DarkHook;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.WaterSolidification;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FightStance;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.HeroDisguise;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hex;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invulnerability;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ArtifactRecharge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Awareness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barkskin;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Berserk;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.PlantPower;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChaosNegativeTalent;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Combo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Drowsy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Foresight;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.GreaterHaste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.HeroDisguise;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.HoldFast;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.TowerArmorWear;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invulnerability;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Levitation;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LostInventory;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Momentum;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MonkEnergy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ninja_Energy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Panic;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.PhysicalEmpower;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.PinCushion;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Preparation;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Reason;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Recharging;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Regeneration;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.RuneMark;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.SnipersMark;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.SoulMark;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.SkilledParry;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Suffering;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.TimeStasis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Virtue;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.PostPlagueFatigue;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.PlagueFrailty;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.HungerKnightMagicLease;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.DeathKnightExecutionMark;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.Exhilaration;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.cleric.AscendedForm;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.dm400.Routine;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.duelist.Challenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.duelist.ElementalStrike;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.friar.HolyPrayer;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.huntress.NaturesPower;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ninja.OneSword;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.princess.MarchForward;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.warrior.Endure;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.ally.AuxiliaryDrone;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.BodyForm;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.DivineBody;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.KnightsLance;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.HallowedGround;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.HolyWard;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.HolyWeapon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.Resurrection;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.Revelation;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.SacredRunes;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.Smite;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GreatShoper;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM300;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Monk;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Snake;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.YogDzewa;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.RatKing;
import com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.AgentMinBridgeConfig;
import com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.AgentMinDatasetRecorder;
import com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.AgentMinRewardTracker;
import com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.AgentMinRealtimeController;
import com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.AgentMinTrainingBootstrap;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.CheckedCell;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.SpellSprite;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.items.Amulet;
import com.shatteredpixel.shatteredpixeldungeon.items.BrokenSeal;
import com.shatteredpixel.shatteredpixeldungeon.items.Ankh;
import com.shatteredpixel.shatteredpixeldungeon.items.Dewdrop;
import com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap.Type;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.EscapeCrystal;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ImpSprite;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Imp;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.VaultTokenDoor;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.scenes.WelcomeScene;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.tier6.HolyCavalryLance;
import com.shatteredpixel.shatteredpixeldungeon.items.ScrollOfSublimation;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClothArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.SlimeArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.SlimeGirlArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Brimstone;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Flow;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Stone;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Swiftness;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Viscosity;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.AlchemistsToolkit;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CapeOfThorns;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CloakOfShadows;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.EtherealChains;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HolyTome;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HornOfPlenty;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.InstructionTool;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.LloydsBeacon;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.MasterThievesArmband;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Necronomicon;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.PrecognitiveEye;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Shuriken_Box;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.SkeletonKey;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TalismanOfForesight;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TimekeepersHourglass;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.MagicalHolster;
import com.shatteredpixel.shatteredpixeldungeon.items.journal.Guidebook;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.CrystalKey;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.GoldenKey;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.IronKey;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.Key;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.WornKey;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfExperience;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.TowerPotionRules;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfMight;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfDivineInspiration;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.DarkGold;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.Pickaxe;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfAccuracy;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfEvasion;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfForce;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfFuror;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfHaste;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfKing;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfMight;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfTenacity;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMagicMapping;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfChallenge;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.GoldIngot;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TrinketEffects;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.SpearShield;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ThirteenLeafClover;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TwinDemonEyes;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfLivingEarth;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Tatteki;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Projecting;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Blowpipe;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Crossbow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Flail;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Quarterstaff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.RitualDagger;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.RoundShield;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Sai;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Scimitar;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.WornShortsword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.tier6.MountainGuard;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.HungerKnight;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.TowerBoss;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.journal.Document;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.levels.CityLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretChestChasmRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.TowerLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.MiningLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Chasm;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.BossDeathAttribution;
import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.extraction.mobs.DeferredScorpio;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.WeakFloorRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.TowerRoomAbyssExplosiveTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleArenaLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleAiRuntime;
import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleFoamTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleLiveEncounter;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.ShadowCaster;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.AlchemyScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator1;
import com.shatteredpixel.shatteredpixeldungeon.ui.AttackIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.StatusPane;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndHero;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndResurrect;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTradeItem;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.tweeners.Delayer;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.GameMath;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Objects;

public class Hero extends Char {
	@Override
	public int loseHealth(int amount, Object cause) {
		if (amount > 0 && HP > 0 && damageInterrupt) interrupt();
		return super.loseHealth(amount, cause);
	}

	@Override
	protected int limitHealthLoss(int amount, Object cause) {
		if (HP > 0 && amount >= HP && Talent.triggerDyingWill(this, cause)) return HP - 1;
		return amount;
	}

	private boolean directAttackDamageInProgress;
	private boolean directAttackReductionPending;

	public void beginDirectAttackDamage() {
		directAttackDamageInProgress = true;
		directAttackReductionPending = true;
	}

	public void endDirectAttackDamage() {
		directAttackDamageInProgress = false;
		directAttackReductionPending = false;
	}

	public boolean directAttackDamageInProgress() {
		return directAttackDamageInProgress;
	}

	{
		actPriority = HERO_PRIO;
		
		alignment = Alignment.ALLY;
	}
	
	public static final int MAX_LEVEL = 30;

	public static final int STARTING_STR = 10;
	
	private static final float TIME_TO_REST		    = 1f;
	private static final float TIME_TO_SEARCH	    = 2f;
	private static final float HUNGER_FOR_SEARCH	= 6f;
	
	public HeroClass heroClass = HeroClass.ROGUE;
	public HeroSubClass subClass = HeroSubClass.NONE;
	public ArmorAbility armorAbility = null;
	public boolean randomMode = false;
	public HeroClass randomTalentClass = null;
	public String[] randomClassTalents = null;
	public HeroSubClass[] randomSubClasses = null;
	public String[] randomArmorAbilities = null;
	private boolean martialMastery = false;
	public ArrayList<LinkedHashMap<Talent, Integer>> talents = new ArrayList<>();
	public LinkedHashMap<Talent, Talent> metamorphedTalents = new LinkedHashMap<>();
	public LinkedHashMap<Talent, String> sublimationTalents = new LinkedHashMap<>();
	public LinkedHashMap<Talent, Integer> negativeTalents = new LinkedHashMap<>();
	public Talent testModeNegativeTalent = null;
	private int attackSkill = 10;
	private int defenseSkill = 5;

	public boolean ready = false;
	private volatile long inputGeneration;

	public long inputGeneration() { return inputGeneration; }
	public boolean damageInterrupt = true;
	public HeroAction curAction = null;
	public HeroAction lastAction = null;

	private Char enemy;
	private boolean resolvingAttackAction;
	private transient boolean checkingAbilityRange;
	
	public volatile boolean resting = false;
	
	public Belongings belongings;
	
	public int STR;
	
	public float awareness;
	
	public int lvl = 1;
	public int exp = 0;
	
	public int HTBoost = 0;
	
	private ArrayList<Mob> visibleEnemies;

	//This list is maintained so that some logic checks can be skipped
	// for enemies we know we aren't seeing normally, resulting in better performance
	public ArrayList<Mob> mindVisionEnemies = new ArrayList<>();

	public Hero() {
		super();

		HP = HT = 20;
		STR = STARTING_STR;
		
		belongings = new Belongings( this );
		
		visibleEnemies = new ArrayList<>();
	}
	
	public void updateHT( boolean boostHP ){
		int curHT = HT;


		//史莱姆
		if (heroClass == HeroClass.SLIMEGIRL){
			HT = 25 + 6*(lvl-1) + HTBoost;
		}else if(heroClass == HeroClass.DM400){
			HT = 15 + 5*(lvl-1) + HTBoost;


		}else{
			HT = 20 + 5*(lvl-1) + HTBoost;
		}
		//史莱姆
		if (this.subClass.is(HeroSubClass.WATERSLIME)){
			HT += (int) Math.round(0.5 * lvl * (1 + this.pointsInTalent(Talent.WATER_BODY)));
		}


		float multiplier = RingOfMight.HTMultiplier(this);
		HT = Math.round(multiplier * HT);
		if(hasTalent(Talent.SAVAGE_PHYSIQUE)){
			HT+=5+5*pointsInTalent(Talent.SAVAGE_PHYSIQUE);
		}

		if(pointsNegative(Talent.JIULONGLA_COFFIN)>0){
			HT-=(int)(HT*0.2*pointsNegative(Talent.JIULONGLA_COFFIN));
		}
		
		if (buff(ElixirOfMight.HTBoost.class) != null){
			HT += buff(ElixirOfMight.HTBoost.class).boost();
		}
		if(pointsNegative(Talent.DEEP_FEAR)>0){
			HT-=Statistics.deepestFloor*(pointsNegative(Talent.DEEP_FEAR)+1);
		}
		//史莱姆
		if (this.subClass.is(HeroSubClass.DARKSLIME)){
			HT *= 0.8f;
		}
		if(HT<1){
			HT=1;
		}


		if (boostHP){
			HP += Math.max(HT - curHT, 0);
		}
		HP = Math.min(HP, HT);
		WaterSolidification.sync(this, true);
	}

	@Override
	protected void onHealthLost(Level hitLevel, int hitCell, int amount, Object source) {
		super.onHealthLost(hitLevel, hitCell, amount, source);
		if (buff(WaterSolidification.class) != null) WaterSolidification.sync(this, true);
	}

	public int STR() {
		int strBonus = 0;

		strBonus += RingOfMight.strengthBonus( this );
		
		AdrenalineSurge buff = buff(AdrenalineSurge.class);
		if (buff != null){
			strBonus += buff.boost();
		}

		if (hasTalent(Talent.STRONGMAN)){
			strBonus += (int)Math.floor(STR * (0.03f + 0.05f*pointsInTalent(Talent.STRONGMAN)));
		}
		if(hasTalent(Talent.SHARP_HEAD)){
			strBonus +=pointsInTalent(Talent.SHARP_HEAD)*3;
		}
		if(pointsInTalent(Talent.STRENGTH_TRAIN)==2){
			strBonus +=1;
		}
		if (buff(PlagueFrailty.class) != null && TowerBoss.towerRulesActive()) {
			strBonus -= PlagueFrailty.strengthPenalty(this);
		}
		if(hasTalent(Talent.FALSEHOOD_POWER)){
			strBonus -=1;
		}

		return STR + strBonus;
	}

	private static final String CLASS       = "class";
	private static final String SUBCLASS    = "subClass";
	private static final String ABILITY     = "armorAbility";

	private static final String ATTACK		= "attackSkill";
	private static final String DEFENSE		= "defenseSkill";
	private static final String STRENGTH	= "STR";
	private static final String STRENGTH_BONUS = "STR_BONUS";
	private static final String LEVEL		= "lvl";
	private static final String SKIN		= "skin";
	private static final String EXPERIENCE	= "exp";
	private static final String HTBOOST     = "htboost";
	private static final String MARTIAL_MASTERY = "martial_mastery";

	
	@Override
	public void storeInBundle( Bundle bundle ) {

		super.storeInBundle( bundle );

		bundle.put( CLASS, heroClass );
		bundle.put( SUBCLASS, subClass );
		bundle.put( ABILITY, armorAbility );
		bundle.put( MARTIAL_MASTERY, hasMartialMastery() );
		HeroRandomizer.storeInBundle( bundle, this );
		Talent.storeTalentsInBundle( bundle, this );

		bundle.put( ATTACK, attackSkill );
		bundle.put( DEFENSE, defenseSkill );
		
		bundle.put( STRENGTH, STR );
		bundle.put( STRENGTH_BONUS, STR() - STR );
		
		bundle.put( LEVEL, lvl );
		bundle.put(SKIN,Dungeon.skin);
		bundle.put( EXPERIENCE, exp );
		
		bundle.put( HTBOOST, HTBoost );

		belongings.storeInBundle( bundle );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {


		lvl = bundle.getInt( LEVEL );
		exp = bundle.getInt( EXPERIENCE );

		HTBoost = bundle.getInt(HTBOOST);

		super.restoreFromBundle( bundle );
		if (Dungeon.newCycle) {
			MissileWeapon.UpgradedSetTracker.resetLegacyForNewCycle(this);
		}

		heroClass = bundle.getEnum( CLASS, HeroClass.class );
		subClass = bundle.getEnum( SUBCLASS, HeroSubClass.class );
		armorAbility = (ArmorAbility)bundle.get( ABILITY );
		martialMastery = bundle.getBoolean(MARTIAL_MASTERY)
				|| buff(MeleeWeapon.MartialMastery.class) != null;
		HeroRandomizer.restoreFromBundle( bundle, this );
		Talent.restoreTalentsFromBundle( bundle, this );
		if(heroClass==HeroClass.DM400){
			addProperties(Char.Property.INORGANIC);
		}
		
		attackSkill = bundle.getInt( ATTACK );
		defenseSkill = bundle.getInt( DEFENSE );
		
		STR = bundle.getInt( STRENGTH );

		belongings.restoreFromBundle( bundle );
		ensureWeaponAbilityBuffs();
		if(pointsNegative(Talent.FAST_DIE)>0){
			HP=Math.max(HP-(int)(HT*0.2*pointsNegative(Talent.FAST_DIE)),1);

		}
		WaterSolidification.sync(this, false);

	}
	
	public static void preview( GamesInProgress.Info info, Bundle bundle ) {
		info.level = bundle.getInt( LEVEL );
		info.str = bundle.getInt( STRENGTH );
		info.strBonus = bundle.getInt( STRENGTH_BONUS );
		info.exp = bundle.getInt( EXPERIENCE );
		info.hp = bundle.getInt( Char.TAG_HP );
		info.ht = bundle.getInt( Char.TAG_HT );
		info.shld = bundle.getInt( Char.TAG_SHLD );
		info.heroClass = bundle.getEnum( CLASS, HeroClass.class );
		info.skin = bundle.getInt(SKIN);
		info.subClass = bundle.getEnum( SUBCLASS, HeroSubClass.class );
		Belongings.preview( info, bundle );
	}

	public boolean hasTalent( Talent talent ){

		return pointsInTalent(talent) > 0;
	}

	public boolean hasTalent( Talent... talents ) {
		for( Talent talent : talents ) {
			if(hasTalent(talent)) return true;
		}
		return false;
	}
	public  boolean canUpgradeTalent(Talent talent){
		if (Talent.isBossTalentPlaceholder(talent)){
			return false;
		}
		for (LinkedHashMap<Talent, Integer> tier : talents){
			for (Talent f : tier.keySet()){
				if (f == talent) return tier.get(f)<f.maxPoints();
			}
		}
		return false;

	}

	private static final ArrayList<Talent> RT_T1_1 = new ArrayList<>(Arrays.asList(Talent.HEARTY_MEAL, Talent.EMPOWERING_MEAL, Talent.CACHED_RATIONS, Talent.NATURES_BOUNTY, Talent.STRENGTHENING_MEAL));
	private static final ArrayList<Talent> RT_T1_2 = new ArrayList<>(Arrays.asList(Talent.VETERANS_INTUITION, Talent.SCHOLARS_INTUITION, Talent.THIEFS_INTUITION, Talent.SURVIVALISTS_INTUITION, Talent.ADVENTURERS_INTUITION));
	private static final ArrayList<Talent> RT_T1_3 = new ArrayList<>(Arrays.asList(Talent.PROVOKED_ANGER, Talent.LINGERING_MAGIC, Talent.SUCKER_PUNCH, Talent.FOLLOWUP_STRIKE, Talent.PATIENT_STRIKE));
	private static final ArrayList<Talent> RT_T1_4 = new ArrayList<>(Arrays.asList(Talent.IRON_WILL, Talent.BACKUP_BARRIER, Talent.PROTECTIVE_SHADOWS, Talent.NATURES_AID, Talent.AGGRESSIVE_BARRIER));

	private static final ArrayList<Talent> RT_T2_1 = new ArrayList<>(Arrays.asList(Talent.IRON_STOMACH, Talent.ENERGIZING_MEAL, Talent.MYSTICAL_MEAL, Talent.INVIGORATING_MEAL, Talent.FOCUSED_MEAL));
	private static final ArrayList<Talent> RT_T2_2 = new ArrayList<>(Arrays.asList(Talent.IMPROVISED_PROJECTILES, Talent.ARCANE_VISION, Talent.WIDE_SEARCH, Talent.HEIGHTENED_SENSES));
	private static final ArrayList<Talent> RT_T2_3 = new ArrayList<>(Arrays.asList(Talent.LIQUID_WILLPOWER, Talent.INSCRIBED_POWER, Talent.INSCRIBED_STEALTH, Talent.LIQUID_NATURE, Talent.LIQUID_AGILITY));
	private static final ArrayList<Talent> RT_T2_4 = new ArrayList<>(Arrays.asList(Talent.RUNIC_TRANSFERENCE, Talent.WAND_PRESERVATION, Talent.ROGUES_FORESIGHT, Talent.REJUVENATING_STEPS));
	private static final ArrayList<Talent> RT_T2_5 = new ArrayList<>(Arrays.asList(Talent.LETHAL_MOMENTUM, Talent.SILENT_STEPS, Talent.DURABLE_PROJECTILES));
	private static final ArrayList<Talent> RT_T3_1 = new ArrayList<>(Arrays.asList(Talent.ENDLESS_RAGE, Talent.DEATHLESS_FURY, Talent.ENRAGED_CATALYST));
	private static final ArrayList<Talent> RT_T3_2 = new ArrayList<>(Arrays.asList(Talent.CLEAVE, Talent.LETHAL_DEFENSE, Talent.ENHANCED_COMBO));
	private static final ArrayList<Talent> RT_T3_3 = new ArrayList<>(Arrays.asList(Talent.EMPOWERED_STRIKE, Talent.MYSTICAL_CHARGE, Talent.EXCESS_CHARGE));
	private static final ArrayList<Talent> RT_T3_4 = new ArrayList<>(Arrays.asList(Talent.SOUL_EATER, Talent.SOUL_SIPHON, Talent.NECROMANCERS_MINIONS));
	private static final ArrayList<Talent> RT_T3_5 = new ArrayList<>(Arrays.asList(Talent.ENHANCED_LETHALITY, Talent.ASSASSINS_REACH, Talent.BOUNTY_HUNTER));
	private static final ArrayList<Talent> RT_T3_6 = new ArrayList<>(Arrays.asList(Talent.EVASIVE_ARMOR, Talent.PROJECTILE_MOMENTUM, Talent.SPEEDY_STEALTH));
	private static final ArrayList<Talent> RT_T3_7 = new ArrayList<>(Arrays.asList(Talent.FARSIGHT, Talent.SHARED_ENCHANTMENT, Talent.SHARED_UPGRADES));
	private static final ArrayList<Talent> RT_T3_8 = new ArrayList<>(Arrays.asList(Talent.DURABLE_TIPS, Talent.BARKSKIN, Talent.SHIELDING_DEW));
	public int pointsInTalent( Talent talent ){
		int points = unsealedPointsInTalent(talent);
		return com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.HungerKnightTalentSeal
				.isSealed(this, talent) ? 0 : points;
	}

	private int unsealedPointsInTalent( Talent talent ){
		// 如果查询的天赋在替换列表中，则返回 ROYAL_PRIVILEGE 的点数
		if (heroClass == HeroClass.RATKING){
			if(RT_T1_1.contains(talent)) return pointsInTalent(Talent.ROYAL_PRIVILEGE);
			if(RT_T1_2.contains(talent)) return pointsInTalent(Talent.ROYAL_INTUITION);
			if(RT_T1_3.contains(talent)) return pointsInTalent(Talent.KINGS_WISDOM);
			if(RT_T1_4.contains(talent)) return pointsInTalent(Talent.NOBLE_CAUSE);

			if(RT_T2_1.contains(talent)) return pointsInTalent(Talent.RK_ROYAL_MEAL);
			if(RT_T2_2.contains(talent)) return pointsInTalent(Talent.KINGS_VISION);
			if(RT_T2_3.contains(talent)) return pointsInTalent(Talent.RESTORATION);
			if(RT_T2_4.contains(talent)) return pointsInTalent(Talent.POWER_WITHIN);
			if(RT_T2_5.contains(talent)) return pointsInTalent(Talent.PURSUIT);

			if(RT_T3_1.contains(talent)) return pointsInTalent(Talent.RK_BERSERKER);
			if(RT_T3_2.contains(talent)) return pointsInTalent(Talent.RK_GLADIATOR);
			if(RT_T3_3.contains(talent)) return pointsInTalent(Talent.RK_BATTLEMAGE);
			if(RT_T3_4.contains(talent)) return pointsInTalent(Talent.RK_WARLOCK);
			if(RT_T3_5.contains(talent)) return pointsInTalent(Talent.RK_ASSASSIN);
			if(RT_T3_6.contains(talent)) return pointsInTalent(Talent.RK_FREERUNNER);
			if(RT_T3_7.contains(talent)) return pointsInTalent(Talent.RK_SNIPER);
			if(RT_T3_8.contains(talent)) return pointsInTalent(Talent.RK_WARDEN);
		}

		for (LinkedHashMap<Talent, Integer> tier : talents){
			for (Talent f : tier.keySet()){
				int talentlvl = tier.get(f);
				if(f == talent && Dungeon.isChallenged(Challenges.WEAKENED_TALENT)){
					talentlvl/=2;
				}
				if(!buffs(Revelation.RevelationBuff.class).isEmpty() && f == talent){
					talentlvl+=1;
				}
				if (f == talent) return Math.min(talentlvl,f.maxPoints);
			}
		}
		return 0;
	}

	/** Raw invested points, without challenge, revelation, rat-king mapping, or boss seals. */
	public int rawTalentPoints( Talent talent ){
		if (talent == null) return 0;
		for (LinkedHashMap<Talent, Integer> tier : talents){
			Integer points = tier.get(talent);
			if (points != null) return Math.max(0, points);
		}
		return 0;
	}

	public int pointsNegative( Talent talent ){
		ChaosNegativeTalent temporary = buff(ChaosNegativeTalent.class);
		int temporaryStrength = temporary != null && temporary.matches(talent) ? 2 : 0;
		for (LinkedHashMap<Talent, Integer> tier : talents){
			for (Talent f : tier.keySet()){
                int talentlvl = tier.get(f);
                if(f == talent && Dungeon.isChallenged(Challenges.HARSH_ENVIRONMENT)){
                    talentlvl/=2;
                }
				if (f == talent) return Math.max(temporaryStrength, 2-talentlvl);
			}
		}
		return temporaryStrength;
	}

	public void upgradeTalent( Talent talent ){
		int previousResourceRank = rawTalentPoints(talent);
		if (Dungeon.isChallenged(Challenges.WEAKENED_TALENT)) previousResourceRank /= 2;
		for (LinkedHashMap<Talent, Integer> tier : talents){
			for (Talent f : tier.keySet()){
				if (f == talent) tier.put(talent, tier.get(talent)+1);
			}
		}
		// These resource rewards are for acquisition, not for upgrading an active first rank.
		boolean repeatResourceUpgrade = (talent == Talent.ROCK_SOLID || talent == Talent.RECONSTRUCT_CRYSTAL)
				&& previousResourceRank > 0;
		Talent.onTalentUpgraded(this, repeatResourceUpgrade ? null : talent);
	}

	public int talentPointsSpent(int tier){
		int total = 0;
		for (int i : talents.get(tier-1).values()){
			total += i;
		}
		return total;
	}

	public int talentPointsAvailable(int tier){
		int avalvl=lvl;
		if(Dungeon.isChallenged(Challenges.WEAKENED_TALENT)){
			if(Dungeon.isChallenged(Challenges.EXTREME_ENVIRONMENT))avalvl=3*((lvl-1)/3)+1;
			else if(Dungeon.isChallenged(Challenges.HARSH_ENVIRONMENT))avalvl=2*((lvl-1)/2)+1;
		}
		if (avalvl < (Talent.tierLevelThresholds[tier] - 1)
			|| (tier == 3 && subClass.is(HeroSubClass.NONE) && Dungeon.hero.heroClass!= HeroClass.FREEMAN)
			|| (tier == 4 && armorAbility == null)) {
			return 0;
		} else if (avalvl >= Talent.tierLevelThresholds[tier+1]){
			return Talent.tierLevelThresholds[tier+1] - Talent.tierLevelThresholds[tier] - talentPointsSpent(tier) + bonusTalentPoints(tier);
		} else {
			return 1 + avalvl - Talent.tierLevelThresholds[tier] - talentPointsSpent(tier) + bonusTalentPoints(tier);
		}
	}

	public int bonusTalentPoints(int tier){
		int bonus=0;
		if (lvl < (Talent.tierLevelThresholds[tier]-1)
				|| (tier == 3 && subClass.is(HeroSubClass.NONE))
				|| (tier == 4 && armorAbility == null)) {
			bonus+=0;
		}
		if (buff(PotionOfDivineInspiration.DivineInspirationTracker.class) != null
					&& buff(PotionOfDivineInspiration.DivineInspirationTracker.class).isBoosted(tier)) {
			bonus+=2;
		}
		if (buff(ScrollOfSublimation.Sublimation.class) != null
				&& buff(ScrollOfSublimation.Sublimation.class).isBoosted(tier)) {
			bonus+=1;
		}
		if (buff(ScrollOfSublimation.Sublimation1.class) != null
				&& buff(ScrollOfSublimation.Sublimation1.class).isBoosted(tier)) {
			bonus+=1;
		}
		return bonus;
	}
	
	public String className() {
		return subClass == null || subClass.is(HeroSubClass.NONE) ? heroClass.title() : subClass.title();
	}

	@Override
	public String name(){
		if (buff(HeroDisguise.class) != null) {
			return buff(HeroDisguise.class).getDisguise().title();
		} else {
			return className();
		}
	}

	@Override
	public void hitSound(float pitch) {
		if (!RingOfForce.fightingUnarmed(this)) {
			belongings.attackingWeapon().hitSound(pitch);
		} else if (RingOfForce.getBuffedBonus(this, RingOfForce.Force.class) > 0) {
			//pitch deepens by 2.5% (additive) per point of strength, down to 75%
			super.hitSound( pitch * GameMath.gate( 0.75f, 1.25f - 0.025f*STR(), 1f) );
		} else {
			super.hitSound(pitch * 1.1f);
		}
	}

	@Override
	public boolean blockSound(float pitch) {
		if ( belongings.weapon() != null && belongings.weapon().defenseFactor(this) >= 4 ){
			Sample.INSTANCE.play( Assets.Sounds.HIT_PARRY, 1, pitch);
			return true;
		}
		return super.blockSound(pitch);
	}

	public void live() {
		for (Buff b : buffs()){
			if (!b.revivePersists) b.detach();
		}
		DeathKnightExecutionMark.clearAll(this);
		Buff.affect( this, Regeneration.class );
		Buff.affect( this, Hunger.class );
		ensureSubclassBuffs();
		if(hasTalent(Talent.SMOKE_MASK) && buff(Talent.SmokeMask.class)!=null && buff(Talent.SmokeCooldown.class)==null){
			ActionIndicator.setAction(buff(Talent.SmokeMask.class));
		}else if(hasTalent(Talent.SMOKE_MASK)){
			Buff.affect(this,Talent.SmokeMask.class);
		}
		if (hasTalent(Talent.NATURAL_CHILD) && buff(Talent.NaturalChildAction.class) != null
				&& buff(Talent.NaturalChildCooldown.class) == null) {
			ActionIndicator.setAction(buff(Talent.NaturalChildAction.class));
		} else if (hasTalent(Talent.NATURAL_CHILD)) {
			Buff.affect(this, Talent.NaturalChildAction.class);
		}
	}

	/**
	 * Restores the permanent or action-providing Buffs that belong to the current
	 * subclass. This is also used when a run is rebuilt without going through the
	 * normal subclass-selection screen, such as a new-cycle restart.
	 */
	public void ensureSubclassBuffs() {
		WaterSolidification.sync(this, true);
		if (subClass == null) {
			ensureWeaponAbilityBuffs();
			return;
		}

		if (subClass.is(HeroSubClass.ASSASSIN) && invisible > 0) {
			Buff.affect(this, Preparation.class);
		}

		if (subClass.is(HeroSubClass.DARKSLIME)) {
			DarkHook darkHook = Buff.affect(this, DarkHook.class);
			if (buff(Talent.DarkHookCooldown.class) == null) {
				ActionIndicator.setAction(darkHook);
			} else {
				ActionIndicator.clearAction(darkHook);
			}
		}

		if (subClass.is(HeroSubClass.NINJA_MASTER)) {
			Ninja_Energy ninjaEnergy = Buff.affect(this, Ninja_Energy.class);
			ActionIndicator.setAction(ninjaEnergy);
		}

		if (subClass.is(HeroSubClass.MONK)) {
			MonkEnergy monkEnergy = Buff.affect(this, MonkEnergy.class);
			ActionIndicator.setAction(monkEnergy);
		}

		if (subClass.is(HeroSubClass.COMBATMASTER)) {
			FightStance fightStance = Buff.affect(this, FightStance.class);
			ActionIndicator.setAction(fightStance);
		}

		if (subClass.is(HeroSubClass.PIOUS)) {
			Reason reason = Buff.affect(this, Reason.class);
			ActionIndicator.setAction(reason);
		}

		ensureWeaponAbilityBuffs();
	}

	public void grantMartialMastery() {
		martialMastery = true;
		ensureWeaponAbilityBuffs();
	}

	public boolean hasMartialMastery() {
		return martialMastery || buff(MeleeWeapon.MartialMastery.class) != null;
	}

	/** Restores weapon-ability Buffs derived from permanent choices and talents. */
	public void ensureWeaponAbilityBuffs() {
		if (martialMastery) {
			Buff.affect(this, MeleeWeapon.MartialMastery.class);
		}
		MeleeWeapon.syncCharger(this);
	}
	
	public int tier() {
		Armor armor = belongings.armor();
		if (armor instanceof ClassArmor){
			return 6;
		} else if (armor != null){
			return armor.tier;
		} else {
			return 0;
		}
	}

	public void chooseEnemy(Char c){
		this.enemy = c;
	}
	
	public boolean shoot( Char enemy, MissileWeapon wep ) {
		if (WarCommander.protects(this)) return false;

		this.enemy = enemy;
		boolean wasEnemy = enemy.alignment == Alignment.ENEMY
				|| (enemy instanceof Mimic && enemy.alignment == Alignment.NEUTRAL);

		boolean meleeEffects = pointsInTalent(Talent.HUNTING_TECHNIQUE) >= 2;
		if (meleeEffects && enemy.isAlive()) tryAggressiveBarrier();
		int bossHpBefore = enemy instanceof HungerKnight ? enemy.HP : 0;
		int bossShieldBefore = enemy instanceof HungerKnight ? enemy.shielding() : 0;
		KindOfWeapon previous = belongings.thrownWeapon;
		belongings.thrownWeapon = wep;
		boolean hit;
		try {
			hit = attack(enemy);
			// Resolve the extra strike with the same projectile, not a second throw.
			if (meleeEffects) hit |= tryInvasionStrike(enemy, wasEnemy);
			if (enemy instanceof HungerKnight) {
				((HungerKnight) enemy).onThrownWeaponResolved(hit, bossHpBefore, bossShieldBefore);
			}
			Invisibility.dispel();
		} finally {
			belongings.thrownWeapon = previous;
		}

		if (hit && subClass.is(HeroSubClass.GLADIATOR) && wasEnemy){
			Buff.affect(this, Combo.class).hit(enemy, sealComboBonus());
		}

		if (hit && MeleeWeapon.canUseWeaponAbility(this) && wasEnemy){
			Buff.affect( this, Sai.ComboStrikeTracker.class).addHit(enemy);
		}

		this.enemy = null;
		return hit;
	}
	
	@Override
	public boolean attack(Char enemy, float dmgMulti, float dmgBonus, float accMulti,
			DamageTag... damageTags) {
		if (WarCommander.protects(this)) return false;
		KindOfWeapon attackWeapon = belongings.attackingWeapon();
		MeleeWeapon meleeWeapon = attackWeapon instanceof MeleeWeapon
				? (MeleeWeapon) attackWeapon : null;
		boolean primaryMeleeAttack = attackWeapon instanceof MeleeWeapon
				&& attackWeapon == belongings.weapon()
				&& buff(MonkEnergy.MonkAbility.UnarmedAbilityTracker.class) == null
				&& !RingOfForce.fightingUnarmed(this);
		boolean result = false;
		if (meleeWeapon != null) meleeWeapon.beforeHeroAttack(this, enemy);
		try {
			result = super.attack(enemy, dmgMulti, dmgBonus, accMulti, damageTags);
		} finally {
			if (meleeWeapon != null) meleeWeapon.afterHeroAttack(this, enemy, result);
			// Normal attacks clear Charge after resolving their movement-earned free swing.
			if (!resolvingAttackAction && enemy != null) HolyCavalryLance.afterAttack(this);
		}
		if (primaryMeleeAttack) {
			AlternatingWeapons.recordPrimaryAttack(this, attackWeapon);
		}
		if (!(attackWeapon instanceof MissileWeapon) || pointsInTalent(Talent.HUNTING_TECHNIQUE) >= 2) {
			if (buff(Talent.PreciseAssaultTracker.class) != null){
				buff(Talent.PreciseAssaultTracker.class).detach();
			} else if (buff(Talent.LiquidAgilACCTracker.class) != null
						&& buff(Talent.LiquidAgilACCTracker.class).uses <= 0){
				buff(Talent.LiquidAgilACCTracker.class).detach();
			}
		}
		return result;
	}

	@Override
	protected boolean attackAlwaysHits(Char enemy, DamageTag... damageTags) {
		KindOfWeapon weapon = belongings.attackingWeapon();
		return weapon instanceof MeleeWeapon && ((MeleeWeapon) weapon).guaranteesHit(this, enemy)
				|| super.attackAlwaysHits(enemy, damageTags);
	}

	@Override
	protected boolean attackIgnoresArmor(Char enemy) {
		KindOfWeapon weapon = belongings.attackingWeapon();
		return weapon instanceof MeleeWeapon && ((MeleeWeapon) weapon).ignoresArmor(this, enemy)
				|| super.attackIgnoresArmor(enemy);
	}

	@Override
	protected int roundAttackDamage(float damage) {
		KindOfWeapon weapon = belongings.attackingWeapon();
		return weapon instanceof MeleeWeapon
				? ((MeleeWeapon) weapon).roundAttackDamage(damage)
				: super.roundAttackDamage(damage);
	}

	@Override
	public int attackSkill( Char target ) {
		KindOfWeapon wep = belongings.attackingWeapon();
		boolean inheritedMelee = wep instanceof MissileWeapon && pointsInTalent(Talent.HUNTING_TECHNIQUE) >= 2;
		
		float accuracy = 1;
		if (pointsInTalent(Talent.WOLFISH_GAZE)==2){
			return INFINITE_ACCURACY;
		}else if(pointsInTalent(Talent.WOLFISH_GAZE)==1){
			accuracy *= 4;
		}
		if(pointsNegative(Talent.PHOTOPHOBY)>0 && !buffs(Light.class).isEmpty()){
			accuracy*=1-0.2*hero.pointsNegative(Talent.PHOTOPHOBY);
		}
		if(pointsInTalent(Talent.PRECISE_SHOT)>0 && wep instanceof MissileWeapon && Dungeon.level.distance(pos,target.pos)>=3){
			accuracy*=1+0.1f*hero.pointsInTalent(Talent.PRECISE_SHOT);
		}

		if(!target.buffs(PinCushion.class).isEmpty() && pointsInTalent(Talent.INSERT_BID)>=1 ){
			accuracy *= 1+pointsInTalent(Talent.INSERT_BID)*0.2;
		}
		if (pointsInTalent(Talent.OVERWHELMING) >= 1) {
			int distance = resolvingAttackAction ? Dungeon.level.distance(pos, target.pos) : -1;
			float delay = WarVictory.attackDelay(this, attackDelay(false, false, distance));
			if (delay > 1) accuracy *= 1 + (delay - 1) * 0.5 * pointsInTalent(Talent.OVERWHELMING);
		}
		accuracy *= RingOfAccuracy.accuracyMultiplier( this );
		Combo combo = buff(Combo.class);
		if (combo != null) {
			accuracy *= Combo.focusAccuracyMultiplier(combo.combatCount(),
					pointsInTalent(Talent.COMBO_FOCUS));
		}
		if (pointsInTalent(Talent.AMAZING_EYESIGHT) > 0 && (wep instanceof MeleeWeapon || inheritedMelee)
				&& Dungeon.level.distance(pos, target.pos) >= 4 - pointsInTalent(Talent.AMAZING_EYESIGHT)) {
			accuracy *=1.35;
		}
		if(hasTalent(Talent.SHARP_HEAD)){
			accuracy*=1-pointsInTalent(Talent.SHARP_HEAD)/6;
		}
		if(pointsNegative(Talent.MYOPIA)>0){
			accuracy*=1-pointsNegative(Talent.MYOPIA)*0.2;
		}
		if (wep instanceof MissileWeapon){
			if (Dungeon.level.adjacent( pos, target.pos )) {
				accuracy *= (0.5f + 0.2f*pointsInTalent(Talent.POINT_BLANK));
			} else {
				accuracy *= 1.5f;
			}
		}
        FightStance fightStance = buff(FightStance.class);
        if(fightStance!=null){
            if(fightStance.stance==fightStance.balance){
                accuracy*=1.1f+Math.min(1,pointsInTalent(Talent.STANCE_MASTERY))*0.05f;
            }
            if(fightStance.stance==fightStance.parry){
                accuracy*=0.7f+pointsInTalent(Talent.STANCE_MASTERY)/3*0.15f;
            }
        }
        if(glyphLevel(Stone.class)>=0 && subClass.is(HeroSubClass.COMBATMASTER)){
            accuracy+=defenseSkill(target, false);
        }

		//precise assault and liquid agility
		if (!(wep instanceof MissileWeapon) || inheritedMelee) {
			if ((hasTalent(Talent.PRECISE_ASSAULT) || hasTalent(Talent.LIQUID_AGILITY))
					//does not trigger on ability attacks
					&& belongings.abilityWeapon != wep && buff(MonkEnergy.MonkAbility.UnarmedAbilityTracker.class) == null){

				//non-duelist benefit for precise assault, can stack with liquid agility
				if (!MeleeWeapon.canUseWeaponAbility(this)) {
					//persistent +10%/20%/30% ACC for other heroes
					accuracy *= 1f + 0.1f * pointsInTalent(Talent.PRECISE_ASSAULT);
				}

				if (wep instanceof Flail && buff(Flail.SpinAbilityTracker.class) != null){
					//do nothing, this is not a regular attack so don't consume talent fx
				} else if (wep instanceof Crossbow && buff(Crossbow.ChargedShot.class) != null){
					//do nothing, this is not a regular attack so don't consume talent fx
				} else if (wep instanceof Blowpipe && buff(Blowpipe.WeakChargedShot.class) != null){
					//Blowpipe
					//do nothing, this is not a regular attack so don't consume talent fx
				} else if (buff(Talent.PreciseAssaultTracker.class) != null) {
					// 2x/5x/inf. ACC for duelist if she just used a weapon ability
					switch (pointsInTalent(Talent.PRECISE_ASSAULT)){
						default: case 1:
							accuracy *= 2; break;
						case 2:
							accuracy *= 5; break;
						case 3:
							accuracy *= Float.POSITIVE_INFINITY; break;
					}
					buff(Talent.PreciseAssaultTracker.class).detach();
				} else if (buff(Talent.LiquidAgilACCTracker.class) != null){
					// 3x/inf. ACC, depending on talent level
					accuracy *= pointsInTalent(Talent.LIQUID_AGILITY) == 2 ? Float.POSITIVE_INFINITY : 3f;
					Talent.LiquidAgilACCTracker buff = buff(Talent.LiquidAgilACCTracker.class);
					buff.uses--;
				}
			}
		}
		if (wep instanceof MissileWeapon && buff(Momentum.class) != null && buff(Momentum.class).freerunning()) {
			accuracy *= 1f + pointsInTalent(Talent.PROJECTILE_MOMENTUM)/2f;
		}
        if(glyphLevel(Stone.class)>=0 && subClass.is(HeroSubClass.COMBATMASTER)){
            accuracy+=defenseSkill2(target, false);
        }
        if(fightStance!=null){
            if(fightStance.stance==fightStance.parry){
                accuracy*=0.7f+pointsInTalent(Talent.STANCE_MASTERY)/3*0.15f;
            }
        }


		if (buff(Scimitar.SwordDance.class) != null){
			accuracy *= 1.50f;
		}
		if (buff(HolyPrayer.HolyPrayerBlessing.class) != null){
			accuracy *= buff(HolyPrayer.HolyPrayerBlessing.class).accuracyAndEvasionFactor();
		}
		if (hero.buff(Reason.class)!=null && hasTalent(Talent.HUMAN_GLORY)){
			accuracy *= 1f + 0.1f * pointsInTalent(Talent.HUMAN_GLORY);
		}
		if (buff(Talent.HeavyWound.class) != null){
			accuracy *= 0.7f;
		}
		
		float finalAccuracy = attackSkill * accuracy;
		if (!RingOfForce.fightingUnarmed(this)) {
			finalAccuracy *= wep.accuracyFactor(this, target);
		}
		if (finalAccuracy < INFINITE_ACCURACY) finalAccuracy *= Hunger.towerStatMultiplier(this);
		return Math.max(1, Math.round(finalAccuracy));
	}

	
	private int baseEvasion() {
		Armor armor = belongings.armor();
		return defenseSkill + (armor == null ? 0 : (6 - armor.tier) * pointsInTalent(Talent.LIGHT_APPLICATION));
	}

	@Override
	public int defenseSkill( Char enemy ) {
		return defenseSkill(enemy, true);
	}

	private int defenseSkill(Char enemy, boolean applyHunger) {
		if (SkilledParry.blocks(this, enemy)) {
			return INFINITE_EVASION;
		}

		if (buff(Combo.ParryTracker.class) != null){
			if (canAttack(enemy) && !isCharmedBy(enemy)){
				Buff.affect(this, Combo.RiposteTracker.class).enemy = enemy;
			}
			return INFINITE_EVASION;
		}

		if (buff(RoundShield.GuardTracker.class) != null || buff(Talent.PhantomStep.class)!=null){
			return INFINITE_EVASION;
		}
		
		float evasion = baseEvasion();
		
		evasion *= RingOfEvasion.evasionMultiplier( this );
		MonkEnergy monkEnergy = buff(MonkEnergy.class);
		if (monkEnergy != null) {
			evasion *= MonkEnergy.innerPeaceEvasionMultiplier(monkEnergy.energy,
					pointsInTalent(Talent.INNER_PEACE));
		}

		if (buff(Talent.LiquidAgilEVATracker.class) != null){
			if (pointsInTalent(Talent.LIQUID_AGILITY) == 1){
				evasion *= 3f;
			} else if (pointsInTalent(Talent.LIQUID_AGILITY) == 2){
				return INFINITE_EVASION;
			}
		}
        if(glyphLevel(Flow.class)>=0 && subClass.is(HeroSubClass.COMBATMASTER) && Dungeon.level.water[pos]){
            evasion+=lvl;
        }


		if (buff(Quarterstaff.DefensiveStance.class) != null){
			evasion *= 3;
		}
		
		if (paralysed > 0) {
			evasion /= 2;
		}
        FightStance fightStance = buff(FightStance.class);
        if(fightStance!=null){
            if(fightStance.stance==fightStance.balance){
                evasion*=1.1f+Math.min(1,pointsInTalent(Talent.STANCE_MASTERY))*0.05f;
            }else if(fightStance.stance==fightStance.invasion){
                evasion*=0.7f+pointsInTalent(Talent.STANCE_MASTERY)/3*0.15f;
            }
        }

		if (belongings.armor() != null) {
			evasion = belongings.armor().evasionFactor(this, evasion);
		}else{
			RingOfKing ring = hero.belongings.getItem(RingOfKing.class);
			if (ring != null && ring.isEquipped(hero) && ring.glyph != null && !ring.cursed && ring.glyph.getClass() == Stone.class){
				evasion = 0;
			}
		}

		if (buff(Suffering.Ecstasy.class) != null){
			evasion *= 0.5f;
		}
		if (buff(HolyPrayer.HolyPrayerBlessing.class) != null){
			evasion *= buff(HolyPrayer.HolyPrayerBlessing.class).accuracyAndEvasionFactor();
		}
		if (hero.buff(Reason.class)!=null && hasTalent(Talent.HUMAN_GLORY)){
			evasion *= 1f + 0.1f * pointsInTalent(Talent.HUMAN_GLORY);
		}
		if (buff(Talent.HeavyWound.class) != null){
			evasion *= 0.7f;
		}

		if (applyHunger) evasion *= Hunger.towerStatMultiplier(this);
		return Math.max(0, Math.round(evasion));
	}


	public int defenseSkill2( Char enemy ) {
		return defenseSkill2(enemy, true);
	}

	private int defenseSkill2(Char enemy, boolean applyHunger) {
		if (buff(Combo.ParryTracker.class) != null){
			if (canAttack(enemy) && !isCharmedBy(enemy)){
				Buff.affect(this, Combo.RiposteTracker.class).enemy = enemy;
			}
			return INFINITE_EVASION;
		}

		if (buff(RoundShield.GuardTracker.class) != null || buff(Talent.PhantomStep.class)!=null){
			return INFINITE_EVASION;
		}

		float evasion = baseEvasion();

		evasion *= RingOfEvasion.evasionMultiplier( this );

		if (buff(Talent.LiquidAgilEVATracker.class) != null){
			if (pointsInTalent(Talent.LIQUID_AGILITY) == 1){
				evasion *= 3f;
			} else if (pointsInTalent(Talent.LIQUID_AGILITY) == 2){
				return INFINITE_EVASION;
			}
		}
		if(glyphLevel(Flow.class)>=0 && subClass.is(HeroSubClass.COMBATMASTER) && Dungeon.level.water[pos]){
			evasion+=lvl;
		}


		if (buff(Quarterstaff.DefensiveStance.class) != null){
			evasion *= 3;
		}

		if (paralysed > 0) {
			evasion /= 2;
		}
		FightStance fightStance = buff(FightStance.class);
		if(fightStance!=null){
			if(fightStance.stance==fightStance.balance){
				evasion*=1.1f+Math.min(1,pointsInTalent(Talent.STANCE_MASTERY))*0.05f;
			}else if(fightStance.stance==fightStance.invasion){
				evasion*=0.7f+pointsInTalent(Talent.STANCE_MASTERY)/3*0.15f;
			}
		}



		if (buff(Suffering.Ecstasy.class) != null){
			evasion *= 0.5f;
		}
		if (buff(HolyPrayer.HolyPrayerBlessing.class) != null){
			evasion *= buff(HolyPrayer.HolyPrayerBlessing.class).accuracyAndEvasionFactor();
		}
		if (hero.buff(Reason.class)!=null && hasTalent(Talent.HUMAN_GLORY)){
			evasion *= 1f + 0.1f * pointsInTalent(Talent.HUMAN_GLORY);
		}
		if (buff(Talent.HeavyWound.class) != null){
			evasion *= 0.7f;
		}

		if (applyHunger) evasion *= Hunger.towerStatMultiplier(this);
		return Math.max(1, Math.round(evasion));
	}

	@Override
	public String defenseVerb() {
		Combo.ParryTracker parry = buff(Combo.ParryTracker.class);
		if (parry != null){
			parry.parried = true;
			if (!buff(Combo.class).parryEmpowered()){
				parry.detach();
			}
			return Messages.get(Monk.class, "parried");
		}

		if (buff(RoundShield.GuardTracker.class) != null){
			buff(RoundShield.GuardTracker.class).hasBlocked = true;
			BuffIndicator.refreshHero();
			Sample.INSTANCE.play(Assets.Sounds.HIT_PARRY, 1, Random.Float(0.96f, 1.05f));
			return Messages.get(RoundShield.GuardTracker.class, "guarded");
		}
        if (buff(FightStance.Focus.class) != null){
            buff(FightStance.Focus.class).detach();
            if (sprite != null && sprite.visible) {
                Sample.INSTANCE.play(Assets.Sounds.HIT_PARRY, 1, Random.Float(0.96f, 1.05f));
            }
            return Messages.get(Monk.class, "parried");
        }
		if (buff(MonkEnergy.MonkAbility.Focus.FocusBuff.class) != null){
			buff(MonkEnergy.MonkAbility.Focus.FocusBuff.class).detach();
			if (sprite != null && sprite.visible) {
				Sample.INSTANCE.play(Assets.Sounds.HIT_PARRY, 1, Random.Float(0.96f, 1.05f));
			}
			return Messages.get(Monk.class, "parried");
		}


		return super.defenseVerb();
	}

	@Override
	public int drRoll() {
		if (WarVictory.heavenPunishment(this)) return 0;
		int dr = super.drRoll();

		if (belongings.armor() != null) {
			int armDr = belongings.armor().rollWornDefense(this);

            int aEnc = belongings.armor().STRReq() - STR();
            if(hero.hasTalent(Talent.FALSEHOOD_POWER)){
                aEnc = Math.max(0, aEnc - hero.pointsInTalent(Talent.FALSEHOOD_POWER)-2);
            }
			if (aEnc>0){
				armDr -= 2*aEnc;
			}
			if (armDr > 0) dr += armDr;
			if(hero.hasTalent(Talent.STRONGEST_SHIELD) && Random.Int(2)==1 && armDr>0){
				dr += armDr;
			}
		}
		if (belongings.weapon() != null && !RingOfForce.fightingUnarmed(this))  {
            int aEnc = ((Weapon)belongings.weapon()).effectiveEncumbrance(this);

			int wepDr=0;

			//Spsh6
			SpearShield spsh = TrinketEffects.activeSource(Dungeon.hero, SpearShield.class);
			if (spsh != null) {
				//GLog.i("武器护甲("+0+"-"+belongings.weapon().defenseFactor( this )+")-->("+spsh.changeDrMin(0, belongings.weapon().defenseFactor( this ))+"-"+spsh.changeDrMax(0, belongings.weapon().defenseFactor( this ))+")");
				wepDr += Random.NormalIntRange(spsh.changeDrMin(0, belongings.weapon().defenseFactor( this )),spsh.changeDrMax(0, belongings.weapon().defenseFactor( this )));
			}else{
                wepDr += Random.NormalIntRange( 0 , belongings.weapon().defenseFactor( this ) );
            }

			if (aEnc>0){
				wepDr -= 2*aEnc;
			}
			if (wepDr > 0) dr += wepDr;
		}

		if (buff(HoldFast.class) != null){
			dr += buff(HoldFast.class).armorBonus();
		}
		if(buff(Talent.ResilientArmor.class) != null){
			dr += Random.Int(4);
		}
		if(hasTalent(Talent.BREAK_ENEMY_RANKS)){
			int n = 0;
			for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )) {
				if (Dungeon.level.heroFOV[mob.pos] && mob.alignment== Alignment.ENEMY) {
					n++;
				}
			}
			dr += n * (Random.Int(4) + pointsInTalent(Talent.BREAK_ENEMY_RANKS)-1);
		}
		if(subClass.is(HeroSubClass.AU400)){
			ArrayList<InstructionTool.Drone> drones = InstructionTool.getDroneAlly();
			if(drones!=null){
				int num_drones=0;
				for(InstructionTool.Drone d:drones){
					if(d instanceof AuxiliaryDrone.ProtectDrone){
						num_drones++;
					}
				}
				dr += num_drones * Random.IntRange(1,3);
			}
		}
        FightStance fightStance = buff(FightStance.class);
        if(fightStance!=null){
            if(fightStance.stance==fightStance.balance){
                dr*=1.1f+Math.min(1,pointsInTalent(Talent.STANCE_MASTERY))*0.05f;
            }else if(fightStance.stance==fightStance.parry){
                dr*=1.2f+hero.pointsInTalent(Talent.STANCE_MASTERY)/2*0.1f;
            }
        }
		if(hero.pointsNegative(Talent.SHELL_CRY)>0){
			dr = (int)(dr*(1-((float)(HT-HP)/HT/2)*hero.pointsNegative(Talent.SHELL_CRY)));
		}

		
		return dr;
	}
	
	@Override
	public int damageRoll() {
		KindOfWeapon wep = belongings.attackingWeapon();
		boolean unarmed = RingOfForce.fightingUnarmed(this);
		boolean shadowSurprise = hasTalent(Talent.SHADOW_KILLER)
				&& enemy instanceof Mob && ((Mob) enemy).surprisedBy(hero);
		int dmg;
		if (!unarmed) {
			dmg = wep.damageRoll( this );
			if (!shadowSurprise) {
				// Weapon abilities retain their flat bonus, including multi-hit attacks.
				if (belongings.abilityWeapon != null && belongings.thrownWeapon == null) {
					if (!(wep instanceof MissileWeapon)) dmg += RingOfForce.armedDamageBonus(this);
				} else {
					dmg += RingOfForce.armedDamageBonus(this, wep);
				}
			}
		} else {
			if (shadowSurprise){
				int min=100000000;
				int max=0;
				for(int i =0;i<1000;i++){
					int d=RingOfForce.damageRoll(this);
					if(d>max){
						max=d;
					}
					if(d<min){
						min=d;
					}
				}
				float mult = 0.5f+0.25f*pointsInTalent(Talent.SHADOW_KILLER);
				//deals 75% toward max to max on surprise, instead of min to max.
				int diff = max - min;
				dmg=min+ Math.round(diff*mult)+(int)(enemy.drRoll()*(0.5f+0.5f*pointsInTalent(Talent.SHADOW_KILLER)));
				if (RingOfForce.unarmedGetsWeaponAugment(this)){
					dmg = ((Weapon)belongings.attackingWeapon()).augment.damageFactor(dmg);
				}
			}else{
				dmg = RingOfForce.damageRoll(this);
				if (RingOfForce.unarmedGetsWeaponAugment(this)){
					dmg = ((Weapon)belongings.attackingWeapon()).augment.damageFactor(dmg);
				}
			}


		}
		if (shadowSurprise && !unarmed) {
			float mult = 0.5f+0.25f*pointsInTalent(Talent.SHADOW_KILLER);
			//deals 75% toward max to max on surprise, instead of min to max.
			int minimum = wep.min();
			int maximum = Hunger.towerDamageMaximum(this, minimum, wep.max());
			int diff = maximum - minimum;
			int damage = ((Weapon)belongings.attackingWeapon()).augment.damageFactor(Hero.heroDamageIntRange(
					minimum + Math.round(diff*mult),
					maximum));
			int exStr = hero.STR() - ((Weapon)belongings.attackingWeapon()).STRReq();
			if (exStr > 0) {
				damage += wep instanceof MeleeWeapon
						? ((MeleeWeapon) wep).excessStrengthDamage(this)
						: heroDamageIntRange(0, exStr);
			}
			int ringdmg=0;
			if (hero.buff(RingOfForce.BrawlersStance.class) != null
					&& hero.buff(RingOfForce.BrawlersStance.class).active){
				int min=100000000;
				int max=0;
				for(int i =0;i<1000;i++){
					int d=RingOfForce.damageRoll(this);
					if(d>max){
						max=d;
					}
					if(d<min){
						min=d;
					}
				}
				//deals 75% toward max to max on surprise, instead of min to max.
				diff = max - min;
				ringdmg=min+ Math.round(diff*mult)+(int)(enemy.drRoll()*(0.5f+0.5f*pointsInTalent(Talent.SHADOW_KILLER)));
			}else{
				if (RingOfForce.usesFixedRangedBonus(wep)) {
					ringdmg = RingOfForce.armedDamageBonus(this, wep);
				} else if (!(wep instanceof MissileWeapon)) {
					ringdmg = RingOfForce.armedDamageBonus(this);
				}
			}
			dmg=damage+(int)(enemy.drRoll()*(0.5f+0.5f*pointsInTalent(Talent.SHADOW_KILLER)))+ringdmg;
		}

		AlternatingWeapons alternatingWeapons = buff(AlternatingWeapons.class);
		if (alternatingWeapons != null
				&& (wep instanceof MeleeWeapon || wep instanceof MissileWeapon && hasTalent(Talent.HUNTING_TECHNIQUE))
				&& !RingOfForce.fightingUnarmed(this)) {
			dmg = Math.round(dmg * alternatingWeapons.damageMultiplier());
		}

		PhysicalEmpower emp = buff(PhysicalEmpower.class);
		if (emp != null){
			dmg += emp.dmgBoost;
			emp.left--;
			if (emp.left <= 0) {
				emp.detach();
			}
			Sample.INSTANCE.play(Assets.Sounds.HIT_STRONG, 0.75f, 1.2f);
		}

		if (!MeleeWeapon.canUseWeaponAbility(this)
				&& hasTalent(Talent.WEAPON_RECHARGING)
				&& (hasBuffOfType(Recharging.class) || hasBuffOfType(ArtifactRecharge.class))){
			dmg = Math.round(dmg * (1.025f + 0.025f*pointsInTalent(Talent.WEAPON_RECHARGING)));
		}

		if (dmg < 0) dmg = 0;
		return dmg;
	}

	//damage rolls that come from the hero can have their RNG influenced by clover
	public static int heroDamageIntRange(int min, int max ){
		if (Random.Float() < ThirteenLeafClover.alterHeroDamageChance()){
			return ThirteenLeafClover.alterDamageRoll(min, max);
		} else {
			return Random.NormalIntRange(min, max);
		}
	}

	// Preserves uniform rolls for effects which historically used Random.IntRange.
	public static int heroDamageUniformIntRange(int min, int max ){
		if (Random.Float() < ThirteenLeafClover.alterHeroDamageChance()){
			return ThirteenLeafClover.alterDamageRoll(min, max);
		} else {
			return Random.IntRange(min, max);
		}
	}

	@Override
	public KindOfWeapon primaryWeapon() {
		return belongings.weapon();
	}

	@Override
	public float speed() {

		float speed = super.speed();

		speed *= RingOfHaste.speedMultiplier(this);
		Berserk berserk = buff(Berserk.class);
		if (berserk != null) speed *= berserk.actionSpeedMultiplier();

		if (belongings.armor() != null) {
			speed = belongings.armor().speedFactor(this, speed);
		}
		if (com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.tier6.OracleTerminal.hasEquippedOracle(this)
				&& com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.tier6.OracleTerminal.hasForm(
				this, com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.tier6.OracleTerminal.Form.THRUST)) {
			speed *= 1.2f;
		}

		
		Momentum momentum = buff(Momentum.class);
		if (momentum != null){
			if (sprite instanceof HeroSprite) {
				((HeroSprite)sprite).sprint( momentum.freerunning() ? 1.5f : 1f );
			}
			speed *= momentum.speedMultiplier();
		} else {
			if (sprite instanceof HeroSprite) {
				((HeroSprite)sprite).sprint( 1f );
			}
		}

		NaturesPower.naturesPowerTracker natStrength = buff(NaturesPower.naturesPowerTracker.class);
		if (natStrength != null){
			speed *= (2f + 0.25f*pointsInTalent(Talent.GROWING_POWER));
		}

		if (this.pointsInTalent(Talent.RUSH)==1){
			speed*=1.5;
		}else if(this.pointsInTalent(Talent.RUSH)==2){
			speed*=1.75;
		}
		if (hasTalent(Talent.NATURAL_STRIDE)
				&& Dungeon.level != null
				&& pos >= 0 && pos < Dungeon.level.length()
				&& (Dungeon.level.map[pos] == Terrain.HIGH_GRASS
				|| Dungeon.level.map[pos] == Terrain.FURROWED_GRASS)) {
			speed *= Talent.naturalStrideSpeedMultiplier(pointsInTalent(Talent.NATURAL_STRIDE));
		}
		if (this.pointsInTalent(Talent.OVERLOAD_CHARGE)==1 && (hasBuffOfType(Recharging.class) || hasBuffOfType(ArtifactRecharge.class))){
			speed*=1.5;
		}else if(this.pointsInTalent(Talent.OVERLOAD_CHARGE)==2 && (hasBuffOfType(Recharging.class) || hasBuffOfType(ArtifactRecharge.class))){
			speed*=1.75;
		}
		if(HP<HT*0.3 && hasTalent(Talent.AFRAID_DEATH)){
			speed*=1.2+pointsInTalent(Talent.AFRAID_DEATH)*0.1;
		}
		if(hasTalent(Talent.SEA_WIND) && Dungeon.level.water[pos]){
			speed*=1f+0.2f*pointsInTalent(Talent.SEA_WIND);
		}
		if(buff(OneSword.OKU_OneSword.class)!=null){
			float onespd=2f;
			if(hasTalent(Talent.GLIMPSE)){
				onespd+=0.375f*pointsInTalent(Talent.GLIMPSE);
			}
			speed*=onespd;
		}
		if(buff(Routine.OverLoad.class)!=null){
			speed*=2f;
		}
		if(hasTalent(Talent.SEAOFPEOPLE)){
			int n = 0;
			for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )) {
				if (Dungeon.level.heroFOV[mob.pos] && mob.alignment== Alignment.ENEMY) {
					n++;
				}
			}
			speed *= 1+(0.15f+0.15f*pointsInTalent(Talent.SEAOFPEOPLE))*n;
		}
        FightStance fightStance = buff(FightStance.class);
        if(fightStance!=null){
            if(fightStance.stance==fightStance.balance && pointsInTalent(Talent.STANCE_MASTERY)>2){
                speed*=1.15f;
            }
        }
        if(buff(MarchForward.Forward.class)!=null){
            speed*=1+buff(MarchForward.Forward.class).speed;
        }
		speed *= Exhilaration.encounterMovementMultiplier(this);
		// The war reward is a multiplier; Heaven Punishment is a final cap.
		boolean heavenPunishment = WarVictory.heavenPunishment(this);
		if (!heavenPunishment) speed = WarVictory.heroSpeed(this, speed);
		speed = AscensionChallenge.modifyHeroSpeed(speed);

		// Hometown Cloud lifts only the amulet cap, not encounter-specific caps.
		int hometownCloud = pointsInTalent(Talent.HOMETOWN_CLOUD);
		if (hometownCloud > 0 && belongings.getItem(Amulet.class) != null) {
			speed *= 1f + 0.2f * hometownCloud;
		}
		PlantPower.Active swift = PlantPower.Kind.SWIFTTHISTLE.active(this);
		if (swift != null) speed *= 1.25f + 0.1f * swift.level;
		if (buff(PostPlagueFatigue.class) != null) {
			speed /= PostPlagueFatigue.MOVE_DELAY_MULTIPLIER;
		}
		speed = HungerKnightMagicLease.capMovementSpeed(this, speed);
		speed *= com.shatteredpixel.shatteredpixeldungeon.actors.buffs.SwampEntanglement.movementMultiplier(this);
		return (heavenPunishment ? WarVictory.heroSpeed(this, speed) : speed) * Hunger.towerStatMultiplier(this);
		
	}

	@Override
	public boolean canSurpriseAttack(){
		KindOfWeapon w = belongings.attackingWeapon();
		if (!(w instanceof Weapon))             return true;
		if (RingOfForce.fightingUnarmed(this))  return true;
		if (STR() < ((Weapon)w).STRReq())       return false;
		if (MeleeWeapon.hasTrait(w, MeleeWeapon.WeaponTrait.FLAIL, this)) return false;
		if (w instanceof Tatteki || w instanceof Tatteki.Tamaru)                 return false;
		return super.canSurpriseAttack();
	}

	// Abilities keep normal weapon reach, but cannot borrow next-normal-attack bonuses.
	public boolean canAttackWithAbility(Char enemy) {
		boolean previous = checkingAbilityRange;
		checkingAbilityRange = true;
		try {
			return canAttack(enemy);
		} finally {
			checkingAbilityRange = previous;
		}
	}

	public boolean hasAccumulatedReach() {
		int points = pointsInTalent(Talent.ACCUMULATE_STEADILY);
		return points >= 3 || (points > 0 && hasTalent(Talent.AMAZING_EYESIGHT));
	}

	public int weaponReachForAbility() {
		boolean previous = checkingAbilityRange;
		checkingAbilityRange = true;
		try {
			KindOfWeapon weapon = belongings.attackingWeapon();
			return weapon == null ? 1 : weapon.reachFactor(this);
		} finally {
			checkingAbilityRange = previous;
		}
	}

	public boolean isCheckingAbilityRange() {
		return checkingAbilityRange;
	}

	public boolean canAttack(Char enemy){
		if (enemy == null || pos == enemy.pos || !Actor.chars().contains(enemy)) {
			return false;
		}

		//can always attack adjacent enemies
		if (Dungeon.level.adjacent(pos, enemy.pos)) {
			return true;
		}
        int reach = 1;
		if (hasAccumulatedReach()) reach++;
		if (buff(AscendedForm.AscendBuff.class) != null) {
			reach += 2;
		}
		Berserk berserk = buff(Berserk.class);
		boolean bloodthirstyReach = berserk != null
				&& berserk.isBerserking()
				&& hasTalent(Talent.BLOODTHIRSTY_BERSERK);
		if (bloodthirstyReach) reach++;
        if(belongings.getItem(RingOfKing.class)!=null && belongings.getItem(RingOfKing.class).isEquipped(this) && belongings.getItem(RingOfKing.class).enchantment!=null && belongings.getItem(RingOfKing.class).enchantment.getClass()== Projecting.class){
            reach+=(int)(1*belongings.getItem(RingOfKing.class).enchantment.genericProcChanceMultiplier(this));
        }

		KindOfWeapon wep = Dungeon.hero.belongings.attackingWeapon();

		if (wep != null){
			int extraReach = bloodthirstyReach && !(wep instanceof MissileWeapon) ? 1 : 0;
			return wep.canReach(this, enemy.pos, extraReach);
		} else{
			reach += KnightsLance.reachBonus(this);
			boolean[] passable = BArray.not(Dungeon.level.solid, null);
			for (Char ch : Actor.chars()) {
				if (ch != this) passable[ch.pos] = false;
			}

			PathFinder.buildDistanceMap(enemy.pos, passable, reach);

			return PathFinder.distance[pos] <= reach;
		}
	}
	
	public float attackDelay() {
		return attackDelay(-1);
	}

	private float attackDelay(int attackDistance) {
		return WarVictory.attackDelay(this, attackDelay(true, true, attackDistance));
	}

	/** Queries attack time without consuming momentum or rolling a free-attack chance. */
	public float peekAttackDelay() {
		return WarVictory.attackDelay(this, attackDelay(false, true, -1));
	}

	private float attackDelay(boolean resolveFreeAttack, boolean applyHunger, int attackDistance) {
		if (buff(Talent.LethalMomentumTracker.class) != null){
			if (resolveFreeAttack) buff(Talent.LethalMomentumTracker.class).detach();
			return 0;
		}
        if(resolveFreeAttack && buff(MarchForward.Forward.class)!=null && 3*pointsInTalent(Talent.RUN_ATTACK)>Random.Int(40)){
            return 0;
        }

		float delay = 1f / attackSpeedMultiplier(true, applyHunger);
		if (!RingOfForce.fightingUnarmed(this)) {
			return delay * belongings.attackingWeapon().delayFactor(this, attackDistance);
		} else {
			//Normally putting furor speed on unarmed attacks would be unnecessary
			//But there's going to be that one guy who gets a furor+force ring combo
			//This is for that one guy, you shall get your fists of fury!
			float speed = RingOfFuror.attackSpeedMultiplier(this);

			//ditto for furor + sword dance!
			if (buff(Scimitar.SwordDance.class) != null){
				speed += 0.6f;
			}

			for (ChampionEnemy buff : buffs(ChampionEnemy.class)){
				delay /= buff.attackSpeedFactor();
			}

			//and augments + brawler's stance! My goodness, so many options now compared to 2014!
			if (RingOfForce.unarmedGetsWeaponAugment(this)){
				delay = ((Weapon)belongings.weapon).augment.delayFactor(delay);
			}

			return delay/speed;
		}
	}

	/** Returns the shared attack-speed multiplier used by melee and thrown attacks. */
	public float attackSpeedMultiplier(boolean melee) {
		return attackSpeedMultiplier(melee, true);
	}

	private float attackSpeedMultiplier(boolean melee, boolean applyHunger) {
		float speed = 1f;
		Berserk berserk = buff(Berserk.class);
		if (berserk != null) speed *= berserk.actionSpeedMultiplier();
		Combo combo = buff(Combo.class);
		if (combo != null) {
			speed *= Combo.relentlessAttackSpeedMultiplier(combo.combatCount(),
					pointsInTalent(Talent.RELENTLESS_COMBAT));
		}
		if (buff(OneSword.OKU_OneSword.class) != null && (melee
				? belongings.attackingWeapon() instanceof MeleeWeapon
				: pointsInTalent(Talent.HUNTING_TECHNIQUE) >= 2)) {
			float oneSwordSpeed = 1.5f;
			if(hasTalent(Talent.OFFENSIVE)){
				oneSwordSpeed += 0.125f * pointsInTalent(Talent.OFFENSIVE);
			}
			speed *= oneSwordSpeed;
		}
		if (buff(Routine.OverLoad.class) != null) {
			speed *= 2f;
		}
		if (glyphLevel(Swiftness.class) >= 0 && subClass.is(HeroSubClass.COMBATMASTER)) {
			speed *= 1.0f + 0.75f * (0.2f + 0.04f * glyphLevel(Swiftness.class))
					* Swiftness.genericProcChanceMultiplier(this);
		}
		FightStance fightStance = buff(FightStance.class);
		if (fightStance != null) {
			if (fightStance.stance == fightStance.balance && pointsInTalent(Talent.STANCE_MASTERY) > 2) {
				speed *= 1.15f;
			}
		}
		if (buff(Suffering.Paranoia.class) != null) speed *= 1.2f;
		if (buff(Suffering.Ecstasy.class) != null) speed *= 1.5f;
		if (buff(PostPlagueFatigue.class) != null) {
			speed /= PostPlagueFatigue.ATTACK_DELAY_MULTIPLIER;
		}
		return applyHunger ? speed * Hunger.towerStatMultiplier(this) : speed;
	}

	@Override
	public void spend( float time ) {
		super.spend(time);
	}

	private transient volatile long actionSpendCount;

	/** Includes committed zero-time moves, but not waiting for input or opening a selector. */
	public long actionSpendCount() {
		return actionSpendCount;
	}

	@Override
	public void spendConstant(float time) {
		justMoved = false;
		if (time >= 0f) actionSpendCount++;
		super.spendConstant(time);
	}

	/** Advances the turn clock without applying speed modifiers or spending frozen time. */
	public void spendFixedActionTime(float time) {
		justMoved = false;
		if (time >= 0f) actionSpendCount++;
		postpone(cooldown() + time);
	}

	public void spendAndNextConstant(float time ) {
		busy();
		spendConstant( time );
		next();
	}

	public void spendAndNext( float time ) {
		if (automaticPickupInProgress) {
			return;
		}
		busy();
		spend( time );
		next();
	}
	
	@Override
	public boolean act() {
		HolyCavalryLance.syncCharge(this);
		WaterSolidification.sync(this, true);
		
		//calls to dungeon.observe will also update hero's local FOV.
		fieldOfView = Dungeon.level.heroFOV;
		if(Dungeon.level.water[this.pos] && this.buffs(Talent.AquaticRecover.class).isEmpty() && this.hasTalent(Talent.AQUATIC_RECOVER)){
			Buff.affect(this,Talent.AquaticRecover.class);

		}






		if (buff(Endure.EndureTracker.class) != null){
			buff(Endure.EndureTracker.class).endEnduring();
		}
		
		if (!ready) {
			Dungeon.level.onHeroTurnStarted(this);

			//do a full observe (including fog update) if not resting.
			if (!resting || hasBuffOfType(MindVision.class) || buff(Awareness.class) != null) {
				Dungeon.observe();
			} else {
				//otherwise just directly re-calculate FOV
				Dungeon.level.updateFieldOfView(this, fieldOfView);
			}
		}else{

        }
		
		checkVisibleMobs();
		TalismanOfForesight.Foresight talisman = buff(TalismanOfForesight.Foresight.class);
		if (talisman != null) {
			talisman.checkAwareness();
		}
		BuffIndicator.refreshHero();
		BuffIndicator.refreshBoss();
		// Fast movement can change terrain between two ninja energy ticks.
		if (ActionIndicator.action instanceof Ninja_Energy) ActionIndicator.refresh();
		
		if (paralysed > 0) {
			
			curAction = null;
			
			spendAndNext( TICK );

			return false;
		}
		
		if (WarCommander.protects(this)) {
			curAction = lastAction = null;
			resting = false;
		}
		boolean actResult;
		if (curAction == null) {
			
			if (resting) {
				spendConstant( TIME_TO_REST );
				Dungeon.level.onHeroWaited(this);

				if(hasTalent(Talent.GET_UP)){
					Buff.affect(this, Talent.NoSleep.class);
				}
				next();
			} else {
				ready();
			}


			// Process magical searching immediately on entering a level.
			if (Actor.now() == 0 && buff(Foresight.class) != null) {
				search(false);
			}
			
			actResult = false;
			
		} else {
			if(!buffs(Talent.NoSleep.class).isEmpty()){
				buff(Talent.NoSleep.class).detach();
			}
			
			resting = false;
			
			ready = false;
			if (curAction == guardedAction && actionGuard != null) {
				if (guardedActionStarted || !actionGuard.getAsBoolean()) {
					ready();
					return false;
				}
				guardedActionStarted = true;
			}
			AgentMinDatasetRecorder.onHeroActing(curAction);
			
			if (curAction instanceof HeroAction.Move) {
				actResult = actMove( (HeroAction.Move)curAction );
				
			} else if (curAction instanceof HeroAction.Interact) {
				actResult = actInteract( (HeroAction.Interact)curAction );
				
			} else if (curAction instanceof HeroAction.Buy) {
				actResult = actBuy( (HeroAction.Buy)curAction );
				
			}else if (curAction instanceof HeroAction.PickUp) {
				actResult = actPickUp( (HeroAction.PickUp)curAction );
				
			} else if (curAction instanceof HeroAction.OpenChest) {
				actResult = actOpenChest( (HeroAction.OpenChest)curAction );
				
			} else if (curAction instanceof HeroAction.Unlock) {
				actResult = actUnlock((HeroAction.Unlock) curAction);
				
			} else if (curAction instanceof HeroAction.Mine) {
				actResult = actMine( (HeroAction.Mine)curAction );

			}else if (curAction instanceof HeroAction.LvlTransition) {
				actResult = actTransition( (HeroAction.LvlTransition)curAction );
				
			} else if (curAction instanceof HeroAction.Attack) {
				actResult = actAttack( (HeroAction.Attack)curAction );
				
			} else if (curAction instanceof HeroAction.Alchemy) {
				actResult = actAlchemy( (HeroAction.Alchemy)curAction );
				
			} else if (curAction instanceof HeroAction.DisarmWhaleFoam) {
				if (Dungeon.level instanceof WhaleArenaLevel
						&& ((WhaleArenaLevel) Dungeon.level).tryDisarmFoam(this, curAction.dst)) {
					WhaleLiveEncounter.completeCell(this, curAction);
					curAction = null;
					spendConstant(TICK);
					actResult = true;
				} else {
					ready();
					actResult = false;
				}
			} else {
				actResult = false;
			}
		}
		
		if(hasTalent(Talent.BARKSKIN) && Dungeon.level.map[pos] == Terrain.FURROWED_GRASS){
			Barkskin.conditionallyAppend(this, (lvl*pointsInTalent(Talent.BARKSKIN))/2, 1 );
		}
		
		return actResult;
	}
	
	public void busy() {
		ready = false;
	}

	/** Called once a ranged action is committed, not while its selector is open. */
	public void beginRangedAction() {
		WhaleLiveEncounter.acknowledgeDirectAction(this);
		busy();
	}
	
	private void ready() {
		if (sprite.looping()) sprite.idle();
		curAction = null;
		guardedAction = null;
		actionGuard = null;
		if (buff(Talent.HandSlipVulnerability.class) != null){
			buff(Talent.HandSlipVulnerability.class).detach();
		}
		damageInterrupt = true;
		waitOrPickup = false;
		ready = true;
		canSelfTrample = true;

		AttackIndicator.updateState();

		GameScene.ready();
		warnAboutVaultInjuries();
		GameScene.requestCheckpoint();
		AgentMinRealtimeController.onHeroReady();
		AgentMinDatasetRecorder.onHeroReady();
		inputGeneration++;
		WhaleLiveEncounter.heroReady(this);
	}

	private void warnAboutVaultInjuries() {
		if (VaultLevel.isActive()
				&& HP < HT*0.334f
				&& !Statistics.vaultInjureWarned
				&& SPDSettings.vaultInjureWarns() < 3){
			SPDSettings.vaultInjureWarns(SPDSettings.vaultInjureWarns()+1);
			Statistics.vaultInjureWarned = true;
			Level warningLevel = Dungeon.level;
			GameScene.runInputOnRenderThread(new Callback() {
				@Override
				public void call() {
					if (Dungeon.hero != Hero.this || Dungeon.level != warningLevel || !isAlive()) return;
					String text = Messages.get(EscapeCrystal.class, "injure_warning_1");
					if (!Dungeon.level.locked) {
						text += "\n\n" + Messages.get(EscapeCrystal.class, "injure_warning_2");
					}
					text += "\n\n" + Messages.get(EscapeCrystal.class, "injure_warning_3");
					GameScene.show(new WndOptions(new ImpSprite(),
							Messages.titleCase(Messages.get(Imp.class, "name")),
							text,
							//recycling this one
							Messages.get(WelcomeScene.class, "controller_okay")){

						@Override
						protected void onSelect(int index) {
							super.onSelect(index);
						}

						@Override
						public void onBackPressed() {
							//do nothing, must close via button
						}
					});
				}
			}::call);
		}
	}
	
	public void interrupt() {
		if (isAlive() && curAction != null &&
			((curAction instanceof HeroAction.Move && curAction.dst != pos) ||
			(curAction instanceof HeroAction.LvlTransition))) {
			lastAction = curAction;
		}
		curAction = null;
		GameScene.resetKeyHold();
		resting = false;
	}
	
	public void resume() {
		curAction = lastAction;
		lastAction = null;
		damageInterrupt = false;
		next();
	}

	private boolean canSelfTrample = false;
	public boolean canSelfTrample(){
		return canSelfTrample && !rooted && !flying &&
				//standing in high grass
				(Dungeon.level.map[pos] == Terrain.HIGH_GRASS ||
				//standing in furrowed grass and not huntress
				(heroClass != HeroClass.HUNTRESS && Dungeon.level.map[pos] == Terrain.FURROWED_GRASS) ||
				//standing on a plant
				Dungeon.level.plants.get(pos) != null);
	}
	
	private boolean actMove( HeroAction.Move action ) {
		if(pointsInTalent(Talent.EXPLORATION_INTUITION)>Random.Int(2)){
			search(false);
		}


		if (getCloser( action.dst )) {
			canSelfTrample = false;
			return true;

		//Hero moves in place if there is grass to trample
		} else if (pos == action.dst && canSelfTrample()){
			canSelfTrample = false;
			Dungeon.level.pressCell(pos);
			spendAndNext( 1 / speed() );
			return false;
		} else {
			ready();
			return false;
		}
	}
	
	private boolean actInteract( HeroAction.Interact action ) {
		
		Char ch = action.ch;
		boolean tokenDoor = ch instanceof VaultTokenDoor;
		if (tokenDoor && VaultTokenDoor.findAt(ch.pos) != ch) {
			ready();
			return false;
		}

		if (ch.isAlive() && ch.canInteract(this)) {
			
			ready();
			sprite.turnTo( pos, ch.pos );
			return ch.interact(this);
			
		} else {
			
			// A previously discovered token door can be approached through fog, like a lock.
			if ((fieldOfView[ch.pos] || (tokenDoor
					&& (Dungeon.level.visited[ch.pos] || Dungeon.level.mapped[ch.pos])))
					&& getCloser( ch.pos )) {

				return true;

			} else {
				ready();
				return false;
			}
			
		}
	}
	
	private boolean actBuy( HeroAction.Buy action ) {
		int dst = action.dst;
		if (pos == dst) {

			ready();
			
			Level level = Dungeon.level;
			Heap heap = level.heaps.get(dst);
			if (heap != null && heap.type == Type.FOR_SALE && heap.size() == 1) {
				Item offered = heap.peek();
				long generation = inputGeneration();
				GameScene.showOnRenderThread(() -> Dungeon.hero == this && Dungeon.level == level
						&& isAlive() && pos == dst && ready && curAction == null && inputGeneration() == generation
						&& level.heaps.get(dst) == heap && heap.type == Type.FOR_SALE && heap.size() == 1
						&& heap.peek() == offered ? new WndTradeItem(heap) : null);
			}

			return false;

		} else if (getCloser( dst )) {

			return true;

		} else {
			ready();
			return false;
		}
	}

	private boolean actAlchemy( HeroAction.Alchemy action ) {
		int dst = action.dst;
		if (Dungeon.level.distance(dst, pos) <= 1) {

			ready();
			
			AlchemistsToolkit.kitEnergy kit = buff(AlchemistsToolkit.kitEnergy.class);
			if (kit != null && kit.isCursed()){
				GLog.w( Messages.get(AlchemistsToolkit.class, "cursed"));
				return false;
			}

			AlchemyScene.clearToolkit();
			ShatteredPixelDungeon.switchScene(AlchemyScene.class);
			return false;

		} else if (getCloser( dst )) {

			return true;

		} else {
			ready();
			return false;
		}
	}

	//used to keep track if the wait/pickup action was used
	// so that the hero spends a turn even if the fail to pick up an item
	public boolean waitOrPickup = false;
	private boolean automaticPickupInProgress = false;

	private void logPickedUpItem(Item item) {
		if (item instanceof Dewdrop
				|| item instanceof TimekeepersHourglass.sandBag
				|| item instanceof DriedRose.Petal
				|| item instanceof Key
				|| item instanceof Guidebook
				|| (item instanceof MissileWeapon
				&& !MissileWeapon.UpgradedSetTracker.pickupValid(this, (MissileWeapon) item))) {
			return;
		}

		if (item instanceof DarkGold) {
			DarkGold existing = belongings.getItem(DarkGold.class);
			if (existing != null) {
				if (existing.quantity() >= 40) {
					GLog.p(Messages.get(DarkGold.class, "you_now_have", existing.quantity()));
				} else {
					GLog.i(Messages.get(DarkGold.class, "you_now_have", existing.quantity()));
				}
			}
			return;
		}

		boolean important = item.unique && item.isIdentified()
				&& (item instanceof Scroll || item instanceof Potion);
		if (important) {
			GLog.p(Messages.capitalize(Messages.get(this, "you_now_have", item.name())));
		} else {
			GLog.i(Messages.capitalize(Messages.get(this, "you_now_have", item.name())));
		}
	}

	private void autoPickUpAtCurrentCell() {
		if (pointsInTalent(Talent.AUTO_PICK) < 2 || !isAlive()) {
			return;
		}

		Heap heap = Dungeon.level.heaps.get(pos);
		while (heap != null && heap.type == Type.HEAP && !heap.isEmpty() && isAlive()) {
			Item item = heap.peek();
			if (item instanceof Bag && TowerPotionRules.bagPickupExcess(this, (Bag) item) > 0) return;
			boolean pickedUp;
			automaticPickupInProgress = true;
			try {
				pickedUp = item.doPickUp(this);
			} finally {
				automaticPickupInProgress = false;
			}

			if (!pickedUp) {
				return;
			}

			heap.pickUp();
			logPickedUpItem(item);
			heap = Dungeon.level.heaps.get(pos);
		}
	}

	private void confirmHealingBagPickup(Heap heap, Bag bag, int excess) {
		Level level = Dungeon.level;
		int cell = pos;
		ready();
		long generation = inputGeneration();
		GameScene.showOnRenderThread(() -> {
			if (!canConfirmBagPickup(level, cell, heap, bag, generation, excess)) return null;
			return new WndOptions(bag.name(),
					Messages.get(TowerPotionRules.class, "bag_pickup", TowerPotionRules.HEALING_LIMIT, excess),
					Messages.get(TowerPotionRules.class, "pick_up"),
					Messages.get(TowerPotionRules.class, "cancel")) {
				@Override
				protected boolean optionCurrent(int index) {
					return index != 0 || canConfirmBagPickup(level, cell, heap, bag, generation, excess);
				}

				@Override
				protected void onSelect(int index) {
					if (index == 0) {
						curAction = new HeroAction.PickUp(cell, heap, bag, excess);
						lastAction = null;
						next();
					}
				}
			};
		});
	}

	private boolean canConfirmBagPickup(Level level, int cell, Heap heap, Bag bag, long generation, int excess) {
		return Dungeon.hero == this && Dungeon.level == level && pos == cell && isAlive()
				&& ready && curAction == null && inputGeneration() == generation
				&& !WarCommander.protects(this) && level.heaps.get(cell) == heap && heap.peek() == bag
				&& TowerPotionRules.bagPickupExcess(this, bag) == excess;
	}

	private boolean actPickUp( HeroAction.PickUp action ) {
		int dst = action.dst;
		boolean confirmed = action.confirmedBag != null;
		if (confirmed && (pos != dst || Dungeon.level.heaps.get(pos) != action.confirmedHeap
				|| action.confirmedHeap.peek() != action.confirmedBag
				|| TowerPotionRules.bagPickupExcess(this, action.confirmedBag) != action.confirmedExcess)) {
			ready();
			return false;
		}
		if (pos == dst) {
			
			Heap heap = Dungeon.level.heaps.get( pos );
			if (heap != null && !heap.isEmpty()) {
				Item item = heap.peek();
				if (!confirmed && item instanceof Bag) {
					int excess = TowerPotionRules.bagPickupExcess(this, (Bag) item);
					if (excess > 0) {
						confirmHealingBagPickup(heap, (Bag) item, excess);
						return false;
					}
				}
				if (confirmed ? action.confirmedBag.pickUpWithHealingLimit(this, heap) : item.doPickUp(this)) {
					if (!confirmed) heap.pickUp();
					logPickedUpItem(item);
					
					curAction = null;
				} else {

					if (waitOrPickup) {

						spendAndNextConstant(TIME_TO_REST);
					}

					//allow the hero to move between levels even if they can't collect the item
					if (!confirmed && Dungeon.level.getTransition(pos) != null){
						throwItems();
					} else if (heap.sprite != null) {
						heap.sprite.drop();
					}

					if (item instanceof Dewdrop
							|| item instanceof TimekeepersHourglass.sandBag
							|| item instanceof DriedRose.Petal
							|| item instanceof Key) {
						//Do Nothing
					} else {
						GLog.newLine();
						GLog.n(Messages.capitalize(Messages.get(this, "you_cant_have", item.name())));
					}

					ready();
				}
			} else {
				ready();
			}

			return false;

		} else if (getCloser( dst )) {

			return true;

		} else {
			ready();
			return false;
		}
	}
	
	private boolean actOpenChest( HeroAction.OpenChest action ) {
		int dst = action.dst;
		if (Dungeon.level.adjacent( pos, dst ) || pos == dst) {
			path = null;
			
			Heap heap = Dungeon.level.heaps.get( dst );
			if (heap != null && (heap.type != Type.HEAP && heap.type != Type.FOR_SALE)) {
				
				if ((heap.type == Type.LOCKED_CHEST && !hasGoldenKeyForChest(heap, dst))
					|| (heap.type == Type.CRYSTAL_CHEST && Notes.keyCount(new CrystalKey(Dungeon.depth)) < 1)){

						AgentMinRewardTracker.onLockedChestInteraction(false, dst);
						GLog.w( Messages.get(this, "locked_chest") );
						ready();
						return false;

				}
				
				switch (heap.type) {
				case TOMB:
					Sample.INSTANCE.play( Assets.Sounds.TOMB );
					PixelScene.shake( 1, 0.5f );
					break;
				case SKELETON:
				case REMAINS:
					break;
				default:
					Sample.INSTANCE.play( Assets.Sounds.UNLOCK );
				}
				
				sprite.operate( dst );
				
			} else {
				ready();
			}

			return false;

		} else if (getCloser( dst )) {

			return true;

		} else {
			ready();
			return false;
		}
	}

	private boolean hasGoldenKeyForChest(Heap heap, int cell) {
		if (Notes.keyCount(new GoldenKey(Dungeon.depth)) > 0) return true;
		if (!isLegacyTowerSecretChest(heap, cell)) return false;
		int legacyDepth = TowerLevel.legacyContentDepthForFloor(Dungeon.depth);
		return legacyDepth != Dungeon.depth
				&& Notes.keyCount(new GoldenKey(legacyDepth)) > 0;
	}

	private boolean isLegacyTowerSecretChest(Heap heap, int cell) {
		return heap != null && heap.type == Type.LOCKED_CHEST
				&& Dungeon.level instanceof TowerLevel
				&& Dungeon.branch == TowerLevel.BRANCH
				&& SecretChestChasmRoom.containsCell(Dungeon.level, cell);
	}
	
	private boolean actUnlock( HeroAction.Unlock action ) {
		int doorCell = action.dst;
		if (Dungeon.level.adjacent( pos, doorCell )) {
			path = null;
			Char doorActor = VaultTokenDoor.findAt(doorCell);
			if (doorActor instanceof VaultTokenDoor) {
				ready();
				sprite.turnTo(pos, doorCell);
				return doorActor.interact(this);
			}
			
			boolean hasKey = false;
			int door = Dungeon.level.map[doorCell];
			
			if (door == Terrain.LOCKED_DOOR
					&& Notes.keyCount(new IronKey(Dungeon.depth)) > 0) {
				
				hasKey = true;

			} else if (door == Terrain.HERO_LKD_DR){

				if (belongings.getItem(SkeletonKey.class) != null
						&& !belongings.getItem(SkeletonKey.class).cursed){
					GLog.i(Messages.get(SkeletonKey.class, "locked_with_key"));
					ready();
					return false;
				} else {
					hasKey = true;
				}

			} else if (door == Terrain.CRYSTAL_DOOR
					&& Notes.keyCount(new CrystalKey(Dungeon.depth)) > 0) {

				hasKey = true;

			} else if (door == Terrain.LOCKED_EXIT
					&& Notes.keyCount(new WornKey(Dungeon.depth)) > 0) {

				hasKey = true;
				
			}
			
			if (hasKey) {
				
				sprite.operate( doorCell );
				
				Sample.INSTANCE.play( Assets.Sounds.UNLOCK );
				
			} else {
				AgentMinRewardTracker.onLockedDoorInteraction(false, doorCell);
				GLog.w( Messages.get(this, "locked_door") );
				ready();
			}

			return false;

		} else if (getCloser( doorCell )) {

			return true;

		} else {
			ready();
			return false;
		}
	}

	private boolean actMine(HeroAction.Mine action){
		if (Dungeon.level.adjacent(pos, action.dst)){
			path = null;
			if ((Dungeon.level.map[action.dst] == Terrain.WALL
					|| Dungeon.level.map[action.dst] == Terrain.WALL_DECO
					|| Dungeon.level.map[action.dst] == Terrain.MINE_CRYSTAL
					|| Dungeon.level.map[action.dst] == Terrain.MINE_BOULDER
					|| Dungeon.level.map[action.dst] == Terrain.REGION_DECO
					|| Dungeon.level.map[action.dst] == Terrain.REGION_DECO_ALT)
				&& Dungeon.level.insideMap(action.dst)){
				sprite.attack(action.dst, new Callback() {
					@Override
					public void call() {

						boolean crystalAdjacent = false;
						for (int i : PathFinder.NEIGHBOURS8) {
							if (Dungeon.level.map[action.dst + i] == Terrain.MINE_CRYSTAL){
								crystalAdjacent = true;
								break;
							}
						}

						//1 hunger spent total
						if (Dungeon.level.map[action.dst] == Terrain.WALL_DECO){
							DarkGold gold = new DarkGold();
							if (gold.doPickUp( Dungeon.hero )) {
								DarkGold existing = Dungeon.hero.belongings.getItem(DarkGold.class);
								if (existing != null && existing.quantity()%5 == 0){
									if (existing.quantity() >= 40) {
										GLog.p(Messages.get(DarkGold.class, "you_now_have", existing.quantity()));
									} else {
										GLog.i(Messages.get(DarkGold.class, "you_now_have", existing.quantity()));
									}
								}
								spend(-Actor.TICK); //picking up the gold doesn't spend a turn here
							} else {
								Dungeon.level.drop( gold, pos ).sprite.drop();
							}
							PixelScene.shake(0.5f, 0.5f);
							CellEmitter.center( action.dst ).burst( Speck.factory( Speck.STAR ), 7 );
							Sample.INSTANCE.play( Assets.Sounds.EVOKE );
							Level.set( action.dst, Terrain.EMPTY_DECO );

							//mining gold doesn't break crystals
							crystalAdjacent = false;

						//4 hunger spent total
						} else if (Dungeon.level.map[action.dst] == Terrain.WALL){
							buff(Hunger.class).affectHunger(-3);
							PixelScene.shake(0.5f, 0.5f);
							CellEmitter.get( action.dst ).burst( Speck.factory( Speck.ROCK ), 2 );
							Sample.INSTANCE.play( Assets.Sounds.MINE );
							Level.set( action.dst, Terrain.EMPTY_DECO );

						//1 hunger spent total
						} else if (Dungeon.level.map[action.dst] == Terrain.MINE_CRYSTAL){
							Splash.at(action.dst, 0xFFFFFF, 5);
							Sample.INSTANCE.play( Assets.Sounds.SHATTER );
							Level.set( action.dst, Terrain.EMPTY );

						//1 hunger spent total
						} else if (Dungeon.level.map[action.dst] == Terrain.MINE_BOULDER){
							Splash.at(action.dst, 0x555555, 5);
							Sample.INSTANCE.play( Assets.Sounds.MINE, 0.6f );
							Level.set( action.dst, Terrain.EMPTY_DECO );
						} else if (Dungeon.level.map[action.dst] == Terrain.REGION_DECO
								|| Dungeon.level.map[action.dst] == Terrain.REGION_DECO_ALT){
							Splash.at(action.dst, 0x555555, 10);
							Sample.INSTANCE.play( Assets.Sounds.MINE, 0.6f );
                            if (Dungeon.depth < 6 && Dungeon.depth > 0){
                                Level.set( action.dst, Terrain.WATER );
                            }else if(Dungeon.depth < 11 && Dungeon.depth > 5 && Dungeon.level.map[action.dst] == Terrain.REGION_DECO_ALT){
                                Level.set( action.dst, Terrain.CHASM );
                            }else{
                                Level.set( action.dst, Terrain.EMPTY_DECO );
                                Dungeon.level.removeWallVisuals(CityLevel.GreenFlame.class, action.dst);
                            }

						}

						for (int i : PathFinder.NEIGHBOURS9) {
							Dungeon.level.discoverable[action.dst + i] = true;
						}
						for (int i : PathFinder.NEIGHBOURS9) {
							GameScene.updateMap( action.dst+i );
						}

						if (crystalAdjacent){
							sprite.parent.add(new Delayer(0.2f){
								@Override
								protected void onComplete() {
									boolean broke = false;
									for (int i : PathFinder.NEIGHBOURS8) {
										if (Dungeon.level.map[action.dst+i] == Terrain.MINE_CRYSTAL){
											Splash.at(action.dst+i, 0xFFFFFF, 5);
											Level.set( action.dst+i, Terrain.EMPTY );
											broke = true;
										}
									}
									if (broke){
										Sample.INSTANCE.play( Assets.Sounds.SHATTER );
									}

									for (int i : PathFinder.NEIGHBOURS9) {
										GameScene.updateMap( action.dst+i );
									}
									spendAndNext(TICK);
									ready();
								}
							});
						} else {
							spendAndNext(TICK);
							ready();
						}

						Dungeon.observe();
					}
				});
			} else {
				ready();
			}
			return false;
		} else if (getCloser( action.dst )) {

			return true;

		} else {
			ready();
			return false;
		}
	}
	
	private boolean actTransition(HeroAction.LvlTransition action ) {
		int stairs = action.dst;
		LevelTransition transition = Dungeon.level.getTransition(stairs);

		if (rooted) {
			PixelScene.shake(1, 1f);
			ready();
			return false;

		} else if (!Dungeon.level.locked && transition != null && transition.inside(pos)) {

			if (Dungeon.level.activateTransition(this, transition)){
				curAction = null;
			} else {
				ready();
			}

			return false;

		} else if (getCloser( stairs )) {

			return true;

		} else {
			ready();
			return false;
		}
	}
	
	private boolean actAttack( HeroAction.Attack action ) {

		enemy = action.target;
		if(Dungeon.isChallenged(Challenges.NO_FOOD) && Dungeon.isChallenged(Challenges.EXTREME_ENVIRONMENT)){
			buff(Hunger.class).affectHunger(-0.2f);
		}
		if (isCharmedBy( enemy )){
			GLog.w( Messages.get(Charm.class, "cant_attack"));
			ready();
			return false;
		}

		if (enemy.isAlive() && canAttack( enemy ) && enemy.invisible == 0) {

			tryAggressiveBarrier();
			action.started = true;
			WhaleLiveEncounter.completeCell(this, action);
			sprite.attack( enemy.pos );

			return false;

		} else {

			if (action.allowApproach && fieldOfView[enemy.pos] && getCloser( enemy.pos )) {

				return true;

			} else {
				ready();
				return false;
			}

		}
	}

	public Char enemy(){
		return enemy;
	}

	/** True only while resolving the attack animation that spends this hero's attack delay. */
	public boolean isResolvingAttackAction() {
		return resolvingAttackAction;
	}
	
	/** The deliberate, single-turn Wait command (not auto-wait or Rest). */
	public void waitTurn() {
		rest(false, true);
	}

	public void rest( boolean fullRest ) {
		rest(fullRest, false);
	}

	private void rest(boolean fullRest, boolean explicitWait) {
		if (WhaleAiRuntime.worldInputBlocked()) return;
		if (WarCommander.protects(this)) fullRest = false;
		if (explicitWait) WhaleLiveEncounter.explicitWait(this);
		else if (!fullRest) WhaleLiveEncounter.acknowledgeAction(this);
		else WhaleLiveEncounter.acknowledgeDirectAction(this);
		AgentMinDatasetRecorder.onWait(fullRest);
		spendAndNextConstant( TIME_TO_REST );
		Dungeon.level.onHeroWaited(this);
		if(pointsNegative(Talent.LIFE_SPORT)>0){
			damage(pointsNegative(Talent.LIFE_SPORT),Talent.LIFE_SPORT);
			if (!this.isAlive()) {
				Dungeon.fail( Talent.LIFE_SPORT );
				GLog.n( Messages.get(Talent.LIFE_SPORT, Talent.LIFE_SPORT.name()+".kill") );
			}
		}
		if (hasTalent(Talent.HOLD_FAST)){
			Buff.affect(this, HoldFast.class).pos = pos;
		}
		if (hasTalent(Talent.PATIENT_STRIKE)){
			Buff.affect(Dungeon.hero, Talent.PatientStrikeTracker.class).pos = Dungeon.hero.pos;
		}
		if(Dungeon.isChallenged(Challenges.NO_FOOD) && Dungeon.isChallenged(Challenges.EXTREME_ENVIRONMENT)){
			if(buff(Hunger.class)!=null){buff(Hunger.class).affectHunger(-0.2f);}
		}
		if (!fullRest) {
			if (sprite != null) {
				sprite.showStatus(CharSprite.DEFAULT, Messages.get(this, "wait"));
			}
		}
		resting = fullRest;

	}
	
	@Override
	public int attackProc( final Char enemy, int damage , DamageTag... damageTags) {
		damage = super.attackProc(enemy, damage, damageTags);


		KindOfWeapon wep;
		if (RingOfForce.fightingUnarmed(this) && !RingOfForce.unarmedGetsWeaponEnchantment(this)){
			wep = null;
		} else {
			wep = belongings.attackingWeapon();
		}

		Talent.AttackProcContext context = Talent.AttackProcContext.forHeroAttack(this, damageTags);
		damage = Talent.onAttackProc(this, this, enemy, damage, context, damageTags);
		GoldIngot existing = TrinketEffects.activeSource(Dungeon.hero, GoldIngot.class);
		if (existing != null){
			damage = (int)(damage * (1 + existing.level() * 0.075f));
		}
		if (wep != null) {
			boolean wasEnemy = enemy.alignment == Alignment.ENEMY;
			damage = wep.proc( this, enemy, damage );
			if (context.inherits(Talent.AttackProcChannel.MELEE_SPECIAL) && subClass.is(HeroSubClass.BATTLEMAGE)
					&& damage > 0 && enemy.isAlive() && (!wasEnemy || enemy.alignment == Alignment.ENEMY)) {
				KindOfWeapon staff = belongings.weapon();
				if (!(staff instanceof MagesStaff)) staff = belongings.secondWep();
				if (staff instanceof MagesStaff && ((MagesStaff) staff).wand() != null) {
					damage = staff.proc(this, enemy, damage);
				}
			}
		} else {
			boolean wasEnemy = enemy.alignment == Alignment.ENEMY;
			if (buff(BodyForm.BodyFormBuff.class) != null
					&& buff(BodyForm.BodyFormBuff.class).enchant() != null){
				damage = buff(BodyForm.BodyFormBuff.class).enchant().proc(new WornShortsword(), this, enemy, damage);
			}
            Weapon.Enchantment ringEnchant = null;
            RingOfKing ring = hero.belongings.getItem(RingOfKing.class);
            if (ring != null && ring.isEquipped(hero) && ring.enchantment != null && !ring.cursed){
                ringEnchant = ring.enchantment;
                damage = ring.procEnchantment(wep instanceof Weapon ? (Weapon) wep : null, this, enemy, damage);
            }
            if (hero.subClass.is(HeroSubClass.RUNEMAGE) && enemy!=this){
                RuneMark runeMark = enemy.buff(RuneMark.class);
                if(runeMark==null ){
                    runeMark = Buff.affect(enemy, RuneMark.class);
                }

                if(ringEnchant!=null){
                    runeMark.addEnchantment(ringEnchant);
                }
                if(runeMark.enchantments.isEmpty()){
                    runeMark.detach();
                }else{
                    if(hero.pointsInTalent(Talent.DARKMARK)>2){
                        Buff.affect(enemy, Weakness.class,3);
                    }
                    if(hero.pointsInTalent(Talent.DARKMARK)>1){
                        Buff.affect(enemy, Vulnerable.class,3);
                    }
                    if(hero.pointsInTalent(Talent.DARKMARK)>0){
                        Buff.affect(enemy, Hex.class,3);
                    }
                }
            }

			if (!wasEnemy || enemy.alignment == Alignment.ENEMY) {
				if (buff(HolyWeapon.HolyWepBuff.class) != null) {
					int dmg = (subClass.is(HeroSubClass.PALADIN)) ? 6 : 2;
					Weapon effectWeapon = wep instanceof Weapon ? (Weapon) wep : new WornShortsword();
					if (!effectWeapon.isCrystalEffectExhausted(this)) {
						enemy.damage(Math.round(dmg * Weapon.Enchantment.genericProcChanceMultiplier(this)), HolyWeapon.INSTANCE, DamageTag.MAGICAL);
					}
				}
				if (buff(Smite.SmiteTracker.class) != null) {
					enemy.damage(Smite.bonusDmg(this, enemy), Smite.INSTANCE, DamageTag.MAGICAL);
				}
			}
		}


        if (subClass.is(HeroSubClass.SNIPER)) {
            if (wep instanceof MissileWeapon && !(wep instanceof SpiritBow.SpiritArrow) && enemy != this) {
                Actor.add(new Actor() {

                    {
                        actPriority = VFX_PRIO;
                    }

                    @Override
                    protected boolean act() {
                        if (enemy.isAlive()) {
                            if (hasTalent(Talent.SHARED_UPGRADES)) {
                                int bonusTurns = wep.buffedLvl() * pointsInTalent(Talent.SHARED_UPGRADES);
                                // bonus dmg is 2.5% x talent lvl x weapon level x weapon tier
                                float bonusDmg = wep.buffedLvl() * ((MissileWeapon) wep).tier * pointsInTalent(Talent.SHARED_UPGRADES) * 0.025f;
                                Buff.prolong(Hero.this, SnipersMark.class, SnipersMark.DURATION + bonusTurns).set(enemy.id(), bonusDmg);
                            } else {
                                Buff.prolong(Hero.this, SnipersMark.class, SnipersMark.DURATION).set(enemy.id(), 0);
                            }
                        }
                        Actor.remove(this);
                        return true;
                    }
                });
            }
        }
		/*
		switch (subClass) {
		case SNIPER:
			if (wep instanceof MissileWeapon && !(wep instanceof SpiritBow.SpiritArrow) && enemy != this) {
				Actor.add(new Actor() {
					
					{
						actPriority = VFX_PRIO;
					}
					
					@Override
					protected boolean act() {
						if (enemy.isAlive()) {
							int bonusTurns = hasTalent(Talent.SHARED_UPGRADES) ? wep.buffedLvl() : 0;
							Buff.prolong(Hero.this, SnipersMark.class, SnipersMark.DURATION + bonusTurns).set(enemy.id(), bonusTurns);
						}
						Actor.remove(this);
						return true;
					}
				});
			}
			break;
		default:
		}

		 */


		
		return damage;
	}
	
	@Override
	public int defenseProc( Char enemy, int damage , DamageTag... damageTags) {
		if (enemy != null && DamageTag.of(damageTags).contains(DamageTag.PHYSICAL)) {
			damage = SoulMark.reducePhysicalDamage(
					damage,
					enemy.buff(SoulMark.class) != null,
					Char.hasProp(enemy, Property.BOSS),
					pointsInTalent(Talent.MIND_IMPRISONMENT));
		}
		
		if (damage > 0 && subClass.is(HeroSubClass.BERSERKER)){
			Berserk berserk = Buff.affect(this, Berserk.class);
			berserk.damage(damage);
		}
		if (enemy != null && enemy.alignment == Alignment.ENEMY
				&& hasTalent(Talent.MIRRORED_REVENGE)) {
			BrokenSeal.WarriorShield shield = buff(BrokenSeal.WarriorShield.class);
			if (shield != null) shield.accelerateRecovery(Random.IntRange(5, 10));
		}

		CapeOfThorns.Thorns thorns = buff( CapeOfThorns.Thorns.class );
		if (thorns != null) {
			damage = thorns.proc(damage, enemy, this);
		}
		CapeOfThorns.ThornsEffect thornsEffect = buff(CapeOfThorns.ThornsEffect.class);
		if (thornsEffect != null) {
			damage = thornsEffect.proc(damage, enemy);
		}

		if (belongings.armor() != null) {
			damage = belongings.armor().proc( enemy, this, damage );

		} else {
			if (buff(BodyForm.BodyFormBuff.class) != null
					&& buff(BodyForm.BodyFormBuff.class).glyph() != null){
				damage = buff(BodyForm.BodyFormBuff.class).glyph().proc(new ClothArmor(), enemy, this, damage);
			}
            Armor.Glyph ringGlyph = null;
            RingOfKing ring = hero.belongings.getItem(RingOfKing.class);
            if (ring != null && ring.glyph != null && !ring.cursed){
                ringGlyph = ring.glyph;
                damage = ringGlyph.proc( ring.getArmor(), enemy, this, damage );
            }
			if (buff(HolyWard.HolyArmBuff.class) != null){
				int blocking = subClass.is(HeroSubClass.PALADIN) ? 3 : 1;
				damage -= Math.round(blocking * Armor.Glyph.genericProcChanceMultiplier(enemy));
			}

		}
		WandOfLivingEarth.RockArmor rockArmor = buff(WandOfLivingEarth.RockArmor.class);
		if (rockArmor != null) {
			damage = rockArmor.absorb(damage);
		}
		damage = Talent.onDefenseProc(enemy, damage, damageTags);
		return super.defenseProc(enemy, damage, damageTags);
	}

	@Override
	public int glyphLevel(Class<? extends Armor.Glyph> cls) {
		if (suppressGlyphBenefits(this)) {
			return -1;
		}
        int lvl = -1;
        RingOfKing ring = belongings.getItem(RingOfKing.class);
        if (ring != null && ring.isEquipped(this) && ring.glyph != null && !ring.cursed && ring.glyph.getClass() == cls){
            lvl = ring.truelevel();
            //GLog.i(String.valueOf(lvl));
        }
		if (belongings.armor() != null && belongings.armor().glyph != null && belongings.armor().glyph.getClass() == cls){
            if(lvl==-1){
                lvl = 0;
            }
			return lvl+Math.max(super.glyphLevel(cls), belongings.armor.buffedLvl());
		} else if (buff(BodyForm.BodyFormBuff.class) != null
				&& buff(BodyForm.BodyFormBuff.class).glyph() != null
				&& buff(BodyForm.BodyFormBuff.class).glyph().getClass() == cls){
			return lvl+(belongings.armor() != null ? belongings.armor.buffedLvl() : 0);
		}else if(lvl>-1){
            return lvl;
        } else {
			return super.glyphLevel(cls);
		}
	}

	static boolean suppressGlyphBenefits(Char ch) {
		return ch != null && ch.buff(MagicImmune.class) != null;
	}

	@Override
	public void damage(int dmg, Object src, DamageTag... damageTags) {
		if (WarCommander.protects(this)) return;
		//Consume the pre-armor reduction only for this hit, not recursive damage calls.
		boolean reducedInAttack = directAttackReductionPending;
		directAttackReductionPending = false;
		boolean unavoidable = Arrays.asList(damageTags).contains(DamageTag.UNAVOIDABLE);
		DamageTag[] resolvedDamageTags = damageTags;
		if (!unavoidable && (buff(TimekeepersHourglass.timeStasis.class) != null
				|| buff(TimeStasis.class) != null)) {
			return;
		}

		// Direct hits already got the pre-armor reduction, but still mark their attacker here.
		dmg = DivineBody.onDamage(this, dmg, src, !unavoidable && !reducedInAttack);

		if(!unavoidable && !buffs(GreatShoper.GoldCurse.class).isEmpty() && !(src instanceof Viscosity.DeferedDamage)){
			src = new Viscosity.DeferedDamage();
			resolvedDamageTags = new DamageTag[]{DamageTag.DEFERRED};
		}
        if(src instanceof DeferredScorpio){
            src = new Viscosity.DeferedDamage();
			resolvedDamageTags = new DamageTag[]{DamageTag.DEFERRED};
        }


		//regular damage interrupt, triggers on any damage except specific mild DOT effects
		// unless the player recently hit 'continue moving', in which case this is ignored
		if (!(src instanceof Hunger || src instanceof Viscosity.DeferedDamage) && damageInterrupt) {
			interrupt();
		}

		if (this.buff(Drowsy.class) != null){
			Buff.detach(this, Drowsy.class);
			GLog.w( Messages.get(this, "pain_resist") );
		}

		Endure.EndureTracker endure = buff(Endure.EndureTracker.class);
		if (!reducedInAttack && endure != null){
			//Only the primary attack hit has already been reduced before armor.
			dmg = Math.round(endure.adjustDamageTaken(dmg));
		}
		if (!unavoidable && !reducedInAttack){
			//the same also applies to challenge scroll damage reduction
			if (buff(ScrollOfChallenge.ChallengeArena.class) != null){
				dmg *= 0.67f;
			}
			//and to monk meditate damage reduction
			if (buff(MonkEnergy.MonkAbility.Meditate.MeditateResistance.class) != null){
				dmg *= 0.2f;
			}
		}

		if (!unavoidable) {
			dmg = (int)Math.ceil(dmg * RingOfTenacity.damageMultiplier( this ));
		}





		dmg = Talent.onDamage(dmg, src, resolvedDamageTags);
		dmg = MountainGuard.interceptEnemyDamage(this, dmg, src, resolvedDamageTags);
		if(!unavoidable && hasTalent(Talent.KING_PROTECT) && pointsInTalent(Talent.KING_PROTECT)+1>=Random.Int(4) &&
				!(src instanceof Viscosity.DeferedDamage) && !(src instanceof Hunger)){
			processFriarReasonLoss(dmg, src, unavoidable);
			if (dmg >= 0) {
				Viscosity.DeferedDamage deferred = Buff.affect( this, Viscosity.DeferedDamage.class );
				deferred.prolong( (int)(dmg) );
				sprite.showStatus( CharSprite.WARNING, Messages.get(Viscosity.class, "deferred", dmg) );
			}
			return ;
		}
        int preHP = HP + shielding();
        if (src instanceof Hunger) preHP -= shielding();
        super.damage(dmg, src, resolvedDamageTags);




		int postHP = HP + shielding();
		if (src instanceof Hunger) postHP -= shielding();
		int effectiveDamage = preHP - postHP;
		MountainGuard.onHeroEffectiveDamage(this, src, effectiveDamage);

		if (effectiveDamage <= 0) return;
		TowerArmorWear.onHit(this, effectiveDamage, resolvedDamageTags);
		if (Dungeon.depth == 15 && DM300.hasSuperchargedDM300()){
			Statistics.qualifiedForBossChallengeBadge = false;
		}
		AgentMinRewardTracker.onHeroDamage(effectiveDamage);

		if (buff(Challenge.DuelParticipant.class) != null){
			buff(Challenge.DuelParticipant.class).addDamage(effectiveDamage);
		}

		//flash red when hit for serious damage.
		float percentDMG = effectiveDamage / (float)preHP; //percent of current HP that was taken
		float percentHP = 1 - ((HT - postHP) / (float)HT); //percent health after damage was taken
		// The flash intensity increases primarily based on damage taken and secondarily on missing HP.
		float flashIntensity = 0.25f * (percentDMG * percentDMG) / percentHP;
		//if the intensity is very low don't flash at all
		if (flashIntensity >= 0.05f){
			flashIntensity = Math.min(1/3f, flashIntensity); //cap intensity at 1/3
			GameScene.flash( (int)(0xFF*flashIntensity) << 16 );
			if (isAlive()) {
				if (flashIntensity >= 1/6f) {
					Sample.INSTANCE.play(Assets.Sounds.HEALTH_CRITICAL, 1/3f + flashIntensity * 2f);
				} else {
					Sample.INSTANCE.play(Assets.Sounds.HEALTH_WARN, 1/3f + flashIntensity * 4f);
				}
				//hero gets interrupted on taking serious damage, regardless of any other factor
				interrupt();
				damageInterrupt = true;
			}
		}

	}
	
	public void checkVisibleMobs() {
		ArrayList<Mob> visible = new ArrayList<>();

		boolean newMob = false;

		Mob target = null;
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
			if (fieldOfView[ m.pos ] && m.landmark() != null){
				Notes.add(m.landmark());
			}

			if (fieldOfView[ m.pos ] && m.alignment == Alignment.ENEMY
					&& m.isVisibleEnemyForHero()) {
				visible.add(m);
				if (!visibleEnemies.contains( m )) {
					newMob = true;
				}

				//only do a simple check for mind visioned enemies, better performance
				if ((!mindVisionEnemies.contains(m) && QuickSlotButton.autoAim(m) != -1)
						|| (mindVisionEnemies.contains(m) && new Ballistica( pos, m.pos, Ballistica.PROJECTILE ).collisionPos == m.pos)) {
					if (target == null) {
						target = m;
					} else if (distance(target) > distance(m)) {
						target = m;
					}
					if (m instanceof Snake && Dungeon.level.distance(m.pos, pos) <= 4
							&& !Document.ADVENTURERS_GUIDE.isPageRead(Document.GUIDE_EXAMINING)){
						GameScene.flashForDocument(Document.ADVENTURERS_GUIDE, Document.GUIDE_EXAMINING);
						//we set to read here to prevent this message popping up a bunch
						Document.ADVENTURERS_GUIDE.readPage(Document.GUIDE_EXAMINING);
					}
				}
			}
		}

		Char lastTarget = QuickSlotButton.lastTarget;
		if (target != null && (lastTarget == null ||
							!lastTarget.isAlive() || !lastTarget.isActive() ||
							lastTarget.alignment == Alignment.ALLY ||
							!fieldOfView[lastTarget.pos])){
			QuickSlotButton.target(target);
		}
		
		if (newMob) {
			if (resting){
				Dungeon.observe();
			}
			interrupt();
		}

		visibleEnemies = visible;

		//we also scan for blob landmarks here
		for (Blob b : Dungeon.level.blobs.values().toArray(new Blob[0])){
			if (b.volume > 0 && b.landmark() != null && !Notes.contains(b.landmark())){
				int cell;
				boolean found = false;
				//if a single cell within the blob is visible, we add the landmark
				for (int i=b.area.top; i < b.area.bottom; i++) {
					for (int j = b.area.left; j < b.area.right; j++) {
						cell = j + i* Dungeon.level.width();
						if (fieldOfView[cell] && b.cur[cell] > 0) {
							Notes.add( b.landmark() );
							found = true;
							break;
						}
					}
					if (found) break;
				}

				//Clear blobs that only exist for landmarks.
				// Might want to make this a properly if it's used more
				if (found && b instanceof WeakFloorRoom.WellID){
					b.fullyClear();
				}
			}
		}
	}
	
	public int visibleEnemies() {
		return visibleEnemies.size();
	}
	
	public Mob visibleEnemy( int index ) {
		return visibleEnemies.get(index % visibleEnemies.size());
	}

	public ArrayList<Mob> getVisibleEnemies(){
		return new ArrayList<>(visibleEnemies);
	}
	
	private boolean walkingToVisibleTrapInFog = false;
	private HeroAction deliberateTrapStep;
	
	//FIXME this is a fairly crude way to track this, really it would be nice to have a short
	//history of hero actions
	public boolean justMoved = false;
	
	private boolean getCloser( final int target ) {

		if (target == pos)
			return false;

		if (rooted) {
			PixelScene.shake( 1, 1f );
			return false;
		}
		
		int step = -1;
		
		if (Dungeon.level.adjacent( pos, target )) {

			path = null;

			if (Actor.findChar( target ) == null) {
				if (Dungeon.level.passable[target] || Dungeon.level.avoid[target]) {
					step = target;
				}
				if (walkingToVisibleTrapInFog
						&& Dungeon.level.traps.get(target) != null
						&& Dungeon.level.traps.get(target).visible
						&& Dungeon.level.traps.get(target).active){
					return false;
				}
			}
			
		} else {

			boolean newPath = false;
			if (path == null || path.isEmpty() || !Dungeon.level.adjacent(pos, path.getFirst()))
				newPath = true;
			else if (path.getLast() != target)
				newPath = true;
			else {
				if (!Dungeon.level.passable[path.get(0)] || Actor.findChar(path.get(0)) != null) {
					newPath = true;
				}
			}

			if (newPath) {

				int len = Dungeon.level.length();
				boolean[] p = Dungeon.level.passable;
				boolean[] v = Dungeon.level.visited;
				boolean[] m = Dungeon.level.mapped;
				boolean[] passable = new boolean[len];
				for (int i = 0; i < len; i++) {
					passable[i] = p[i] && (v[i] || m[i]);
				}

				PathFinder.Path newpath = Dungeon.findPath(this, target, passable, fieldOfView, true);
				if (newpath != null && path != null && newpath.size() > 2*path.size()){
					path = null;
				} else {
					path = newpath;
				}
			}

			if (path == null) return false;
			step = path.removeFirst();

		}

		if (step != -1) {
			Trap trap = Dungeon.level.traps == null ? null : Dungeon.level.traps.get(step);
			if (trap instanceof TowerRoomAbyssExplosiveTrap && trap.visible && trap.active
					&& (deliberateTrapStep == null || curAction != deliberateTrapStep || step != target)) {
				path = null;
				return false;
			}

			float delay = 1 ;

			if (buff(GreaterHaste.class) != null){
				delay = 0;
			}

			if (Dungeon.level.pit[step] && !Dungeon.level.solid[step]
					&& (!flying || buff(Levitation.class) != null && buff(Levitation.class).detachesWithinDelay(delay))){
				if (!Chasm.jumpConfirmed && !AgentMinBridgeConfig.ENABLED){
					Chasm.heroJump(this, step);
				} else {
					flying = false;
					remove(buff(Levitation.class)); //directly remove to prevent cell pressing
					Chasm.heroFall(target);
				}
				canSelfTrample = false;
				return false;
			}

			if (buff(GreaterHaste.class) != null){
				buff(GreaterHaste.class).spendMove();
			}

			if (subClass.is(HeroSubClass.FREERUNNER)){
				Buff.affect(this, Momentum.class).gainStack();
			}
			if(pointsNegative(Talent.WINTER_SWIMMING)>Random.Int(20) && Dungeon.level.water[pos]){
				Buff.affect(this, Chill.class,3);
			}
			if(pointsNegative(Talent.BURNOUT_CHAMPION)>Random.Int(50)){
				Buff.affect(this, Burning.class).reignite(this,3);
			}
			if(pointsNegative(Talent.HAND_SLIP)>0){
				Buff.affect(this, Talent.HandSlipVulnerability.class);
			}
			AgentMinDatasetRecorder.onHeroStep(step);
			// Vertigo resolves the actual destination inside Char.move(). Do not
			// place the sprite at the requested cell before that resolution.
			if (buff(Vertigo.class) == null || !Dungeon.level.adjacent(pos, step)) {
				sprite.move(pos, step);
			}
			int oldPos = pos;
			boolean wasFlying = flying;
			move(step);
            MarchForward.Forward f=buff(MarchForward.Forward.class);
			if(f!=null){
                if(f.speed<1.0f+0.125f*pointsInTalent(Talent.SPEEDUP)){
                    f.speed+=0.05f;
                }
                if(f.speed>1.0f+0.125f*pointsInTalent(Talent.SPEEDUP)){
                    f.speed=1.0f+0.125f*pointsInTalent(Talent.SPEEDUP);
				}
			}
			float movementTime = delay / speed();
			if (oldPos != pos) {
				MeleeWeapon.notifyHeroStep(this, oldPos, pos);
				WhaleLiveEncounter.completeCell(this, curAction);
				autoPickUpAtCurrentCell();
			}
			spend(movementTime);
			float foam = WhaleFoamTrap.onLiveOrdinaryStep(this, oldPos, wasFlying);
			if (foam > 0f) spendConstant(foam);
			justMoved = true;
			
			search(false);

			return true;

		} else {

			return false;
			
		}

	}
	
	public boolean handle( int cell ) {
		if (WhaleAiRuntime.worldInputBlocked()) return false;
		WarBattleController battle = WarCommander.source(this);
		if (battle != null) {
			Char occupant = Actor.findChar(cell);
			if (occupant instanceof PrimordialHero && battle.controls((PrimordialHero) occupant))
				occupant.interact(this);
			return false; // the free menu never schedules another turn
		}
		
		if (cell == -1) {
			return false;
		}

		if (fieldOfView == null || fieldOfView.length != Dungeon.level.length()){
			fieldOfView = new boolean[Dungeon.level.length()];
			Dungeon.level.updateFieldOfView( this, fieldOfView );
		}

		Char ch = Actor.findChar( cell );
		VaultTokenDoor tokenDoor = VaultTokenDoor.findAt(cell);
		Heap heap = Dungeon.level.heaps.get( cell );
		LevelTransition transition = Dungeon.level.getTransition( cell );

		if (Dungeon.level instanceof WhaleArenaLevel && !flying && fieldOfView[cell]
				&& Dungeon.level.adjacent(pos, cell)
				&& Dungeon.level.traps.get(cell) instanceof WhaleFoamTrap && Dungeon.level.traps.get(cell).active) {
			curAction = new HeroAction.DisarmWhaleFoam(cell);
		} else if (tokenDoor != null && (fieldOfView[cell] || Dungeon.level.visited[cell] || Dungeon.level.mapped[cell])) {
			// Keep this as a token interaction for the entire automatic walk.
			curAction = new HeroAction.Interact(tokenDoor);
		} else if (Dungeon.level.map[cell] == Terrain.ALCHEMY && cell != pos) {
			
			curAction = new HeroAction.Alchemy( cell );
			
		} else if (fieldOfView[cell] && ch instanceof Mob) {

			if (((Mob) ch).heroShouldInteract()) {
				curAction = new HeroAction.Interact( ch );
			} else {
				curAction = new HeroAction.Attack( ch );
			}

		//TODO perhaps only trigger this if hero is already adjacent? reducing mistaps
		} else if ((Dungeon.level instanceof MiningLevel &&
					belongings.getItem(Pickaxe.class) != null &&
				(Dungeon.level.map[cell] == Terrain.WALL
						|| Dungeon.level.map[cell] == Terrain.WALL_DECO
						|| Dungeon.level.map[cell] == Terrain.MINE_CRYSTAL
						|| Dungeon.level.map[cell] == Terrain.MINE_BOULDER))
				|| (belongings.getItem(Pickaxe.class) != null &&
				(Dungeon.level.map[cell] == Terrain.REGION_DECO
				|| Dungeon.level.map[cell] == Terrain.REGION_DECO_ALT))){

			curAction = new HeroAction.Mine( cell );

		} else if (heap != null
				//moving to an item doesn't auto-pickup when enemies are near...
				&& (visibleEnemies.size() == 0 || cell == pos ||
				//...but only for standard heaps. Chests and similar open as normal.
				(heap.type != Type.HEAP && heap.type != Type.FOR_SALE))) {

			switch (heap.type) {
			case HEAP:
				curAction = new HeroAction.PickUp( cell );
				break;
			case FOR_SALE:
				curAction = heap.size() == 1 && heap.peek().value() > 0 ?
					new HeroAction.Buy( cell ) :
					new HeroAction.PickUp( cell );
				break;
			default:
				curAction = new HeroAction.OpenChest( cell );
			}
			
		} else if (Dungeon.level.map[cell] == Terrain.LOCKED_DOOR
				|| Dungeon.level.map[cell] == Terrain.HERO_LKD_DR
				|| Dungeon.level.map[cell] == Terrain.CRYSTAL_DOOR
				|| Dungeon.level.map[cell] == Terrain.LOCKED_EXIT) {
			
			curAction = new HeroAction.Unlock( cell );
			
		} else if (transition != null
				//moving to a transition doesn't automatically trigger it when enemies are near
				&& (visibleEnemies.size() == 0 || cell == pos)
				&& !Dungeon.level.locked
				&& !Dungeon.level.plants.containsKey(cell)
				&& Dungeon.levelTransitionAllowed(Dungeon.depth, Dungeon.branch, transition.type)) {

			curAction = new HeroAction.LvlTransition( cell );
			
		}  else {
			
			curAction = new HeroAction.Move( cell );
			lastAction = null;
			
		}

		updateWalkingToTrap(cell);
		WhaleLiveEncounter.submitCell(this, curAction);
		AgentMinDatasetRecorder.onHeroActionSelected(curAction);

		return true;
	}

	private void updateWalkingToTrap(int cell) {
		Trap trap = Dungeon.level.traps.get(cell);
		walkingToVisibleTrapInFog = !Dungeon.level.visited[cell] && !Dungeon.level.mapped[cell]
				&& trap != null && trap.visible && trap.active;
		// An automatic walk eventually makes its target adjacent, so remember how the move was chosen.
		deliberateTrapStep = trap instanceof TowerRoomAbyssExplosiveTrap
				&& curAction instanceof HeroAction.Move && Dungeon.level.adjacent(pos, cell)
				? curAction : null;
	}

	private HeroAction guardedAction;
	private java.util.function.BooleanSupplier actionGuard;
	private boolean guardedActionStarted;

	/** Selects a normal action, but rechecks an explicit target before any approach fallback. */
	public void selectGuardedAction(HeroAction action, java.util.function.BooleanSupplier guard) {
		if (WarCommander.protects(this)) throw new IllegalStateException("HERO_CONTROLLED");
		if (action == null || guard == null || !guard.getAsBoolean()) {
			throw new IllegalArgumentException("INVALID_TARGET");
		}
		curAction = guardedAction = action;
		if (action instanceof HeroAction.Move) updateWalkingToTrap(action.dst);
		actionGuard = guard;
		guardedActionStarted = false;
		lastAction = null;
		WhaleLiveEncounter.submitCell(this, action);
		AgentMinDatasetRecorder.onHeroActionSelected(curAction);
		next();
	}

	/** Uses normal attack resolution; an invalidated target must not start a chase. */
	public HeroAction.Attack selectAttackInPlace(Char target) {
		if (WarCommander.protects(this)) throw new IllegalStateException("HERO_CONTROLLED");
		HeroAction.Attack action = new HeroAction.Attack(target, false);
		curAction = action;
		lastAction = null;
		WhaleLiveEncounter.submitCell(this, curAction);
		AgentMinDatasetRecorder.onHeroActionSelected(curAction);
		next();
		return action;
	}

	/** A directed step uses the normal move action without interpreting the cell as a click. */
	public void selectAdjacentStep(int cell) {
		if (WarCommander.protects(this)) return;
		if (!Dungeon.level.adjacent(pos, cell)) throw new IllegalArgumentException("NOT_ADJACENT");
		curAction = new HeroAction.Move(cell);
		updateWalkingToTrap(cell);
		lastAction = null;
		WhaleLiveEncounter.submitCell(this, curAction);
		AgentMinDatasetRecorder.onHeroActionSelected(curAction);
		next();
	}
	
	public void earnExp( int exp, Class source ) {

		//xp granted by ascension challenge is only for on-exp gain effects
		if (source != AscensionChallenge.class) {
			this.exp += exp;
		}
		float percent = exp/(float)maxExp();


		EtherealChains.chainsRecharge chains = buff(EtherealChains.chainsRecharge.class);
		if (chains != null) chains.gainExp(percent);
		Shuriken_Box.shurikenRecharge box = buff(Shuriken_Box.shurikenRecharge.class);
		if (box != null) box.gainExp(percent);

		HornOfPlenty.hornRecharge horn = buff(HornOfPlenty.hornRecharge.class);
		if (horn != null) horn.gainCharge(percent);
		
		AlchemistsToolkit.kitEnergy kit = buff(AlchemistsToolkit.kitEnergy.class);
		if (kit != null) kit.gainCharge(percent);

		if (source == PotionOfExperience.class) {
			CapeOfThorns.Thorns thorns = buff(CapeOfThorns.Thorns.class);
			if (thorns != null) thorns.gainCharge(percent);

			LloydsBeacon.beaconRecharge beacon = buff(LloydsBeacon.beaconRecharge.class);
			if (beacon != null) beacon.gainCharge(percent);
		}

		MasterThievesArmband.Thievery armband = buff(MasterThievesArmband.Thievery.class);
		if (armband != null) armband.gainCharge(percent);

		Berserk berserk = buff(Berserk.class);
		if (berserk != null) berserk.recover(percent);

		//Spsh3
		SpearShield.SpearShieldCooldown sscd = buff(SpearShield.SpearShieldCooldown.class);
		SpearShield spsh = TrinketEffects.activeSource(Dungeon.hero, SpearShield.class);
		if (sscd != null && spsh != null) {
			sscd.recover(percent);
		}

		if (source != PotionOfExperience.class) {
			for (Item i : belongings) {
				i.onHeroGainExp(percent, this);
			}
			if (buff(Talent.RejuvenatingStepsFurrow.class) != null){
				buff(Talent.RejuvenatingStepsFurrow.class).countDown(percent*200f);
				if (buff(Talent.RejuvenatingStepsFurrow.class).count() <= 0){
					buff(Talent.RejuvenatingStepsFurrow.class).detach();
				}
			}
			if (buff(Talent.NaturalChildFurrowCounter.class) != null){
				Talent.NaturalChildFurrowCounter counter = buff(Talent.NaturalChildFurrowCounter.class);
				counter.recoverFromExperience(percent, pointsInTalent(Talent.NATURAL_CHILD));
				if (counter.count() <= 0){
					counter.detach();
				}
			}
			if (buff(ElementalStrike.ElementalStrikeFurrowCounter.class) != null){
				buff(ElementalStrike.ElementalStrikeFurrowCounter.class).countDown(percent*20f);
				if (buff(ElementalStrike.ElementalStrikeFurrowCounter.class).count() <= 0){
					buff(ElementalStrike.ElementalStrikeFurrowCounter.class).detach();
				}
			}
			if (buff(HallowedGround.HallowedFurrowTracker.class) != null){
				buff(HallowedGround.HallowedFurrowTracker.class).countDown(percent*100f);
				if (buff(HallowedGround.HallowedFurrowTracker.class).count() <= 0){
					buff(HallowedGround.HallowedFurrowTracker.class).detach();
				}
			}
		} else {
			for (Item i : belongings) {
				if (i instanceof PrecognitiveEye || i instanceof Necronomicon) {
					i.onHeroGainExp(percent, this);
				}
			}
		}
		
		boolean levelUp = false;
		while (this.exp >= maxExp()) {
			this.exp -= maxExp();
			levelUp = upLevel();
			// At the level cap a full experience bar still counts as a refill.
			if (!levelUp && lvl == MAX_LEVEL) SacredRunes.refill(this);
		}
		
		if (levelUp) {
			if (sprite != null) {
				GLog.newLine();
				GLog.p( Messages.get(this, "new_level") );
				sprite.showStatus( CharSprite.POSITIVE, Messages.get(Hero.class, "level_up") );
				Sample.INSTANCE.play( Assets.Sounds.LEVELUP );
				if (lvl < Talent.tierLevelThresholds[Talent.MAX_TALENT_TIERS+1]){
					GLog.newLine();
					GLog.p( Messages.get(this, "new_talent") );
					StatusPane.talentBlink = 10f;
					WndHero.lastIdx = 1;
				}
			}
			
			Item.updateQuickslot();
			if (AgentMinBridgeConfig.ENABLED) {
				AgentMinRealtimeController.onHeroLevelUp();
			}
			
			Badges.validateLevelReached();
		}
	}

	public boolean upLevel() {
		return upLevel(1);
	}

	public boolean upLevel(int level) {
		if (buff(Talent.WandPreservationCounter.class) != null
				&& pointsInTalent(Talent.WAND_PRESERVATION) == 2){
			buff(Talent.WandPreservationCounter.class).detach();
		}

		if (lvl+level <= MAX_LEVEL || level<0) {
			lvl+=level;
			if (level > 0) SacredRunes.refill(this);


			if (buff(ElixirOfMight.HTBoost.class) != null){
				buff(ElixirOfMight.HTBoost.class).onLevelUp();
			}
			if(hasTalent(Talent.BEYOND_LIMIT) && level>0){
				Buff.affect(this, Haste.class,20*pointsInTalent(Talent.BEYOND_LIMIT));
				Buff.affect(this, Adrenaline.class,20*pointsInTalent(Talent.BEYOND_LIMIT));
			}

			updateHT( true );
			attackSkill+=level;
			defenseSkill+=level;
			if(hasTalent(Talent.HERO_NAME) && level>0){
                heal(HT*pointsInTalent(Talent.HERO_NAME)/5);
			}

			if(hasTalent(Talent.ACTIVE_MUSCLES) && level>0){
				Buff.affect(this, AdrenalineSurge.class).reset(pointsInTalent(Talent.ACTIVE_MUSCLES)*2,400);
			}
			if(belongings.armor instanceof SlimeArmor || belongings.armor instanceof SlimeGirlArmor){
				this.belongings.armor.tier = Math.min(1 + this.lvl/6,5);
			}
			if(level<0){
				earnExp(0,null);
			}
			return true;
		} else {
			Buff.prolong(this, Bless.class, Bless.DURATION);
			this.exp = 0;

			GLog.newLine();
			GLog.p( Messages.get(this, "level_cap"));
			Sample.INSTANCE.play( Assets.Sounds.LEVELUP );
			return false;
		}


	}

	
	public int maxExp() {
		return maxExp( lvl );
	}
	
	public static int maxExp( int lvl ){
		return 5 + lvl * 5;
	}
	
	public boolean isStarving() {
		return Buff.affect(this, Hunger.class).isStarving();
	}
	
	@Override
	public boolean add( Buff buff ) {

		if (buff.type == Buff.buffType.NEGATIVE &&
				(buff(TimekeepersHourglass.timeStasis.class) != null || buff(TimeStasis.class) != null)) {
			return false;
		}

		boolean added = super.add( buff );

		if (sprite != null && added) {
			String msg = buff.heroMessage();
			if (msg != null){
				GLog.w(msg);
			}

			if (buff instanceof Paralysis || buff instanceof Vertigo) {
				interrupt();
			}

		}
		
		BuffIndicator.refreshHero();

		return added;
	}
	
	@Override
	public boolean remove( Buff buff ) {
		if (super.remove( buff )) {
			BuffIndicator.refreshHero();
			return true;
		}
		return false;
	}
	
	@Override
	public float stealth() {
		float stealth = super.stealth();
		/*
		if (belongings.armor() != null){
			stealth = belongings.armor().stealthFactor(this, stealth);
		}

		 */
		
		return stealth;
	}
	
	@Override
	public void die( Object cause ) {
		
		curAction = null;
		if (com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleChallengeRun.onHeroDefeated(this)) {
			return;
		}
		if (com.shatteredpixel.shatteredpixeldungeon.levels.minigame.extraction
				.ExtractionRaidRun.handleHeroDeath(this, cause)) {
			return;
		}
		if(!this.buffs(Resurrection.REsurrection.class).isEmpty()){
			Buff b=this.buff(Resurrection.REsurrection.class);
			b.detach();
			DeathKnightExecutionMark.clearAll(this);
			this.HP=1;
			if(this.pointsInTalent(Talent.RESURRECTION)==3){
				Buff.affect(this, Bless.class,20);
			}
			return;
		}

		Ankh ankh = null;

		//look for ankhs in player inventory, prioritize ones which are blessed.
		for (Ankh i : belongings.getAllItems(Ankh.class)){
			if (ankh == null || i.isBlessed()) {
				ankh = i;
			}
		}

		if (ankh != null) {
			interrupt();

			if (ankh.isBlessed()) {
				DeathKnightExecutionMark.clearAll(this);

				this.HP = HT / 4;
				com.shatteredpixel.shatteredpixeldungeon.actors.buffs.returnboss.Radiation.onBlessedResurrection(this);

				PotionOfHealing.cure(this);
				Buff.prolong(this, Invulnerability.class, Invulnerability.DURATION);

				SpellSprite.show(this, SpellSprite.ANKH);
				GameScene.flash(0x80FFFF40);
				Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
				GLog.w(Messages.get(this, "revive"));
				Statistics.ankhsUsed++;
				Badges.validateDeathKnightBlessedAnkh(cause);
				Catalog.countUse(Ankh.class);

				ankh.detach(belongings.backpack);

				for (Char ch : Actor.chars()) {
					if (ch instanceof DriedRose.GhostHero) {
						((DriedRose.GhostHero) ch).sayAnhk();
						return;
					}
				}
                if(hero.buff(Reason.class)!=null){
                    Reason.gainReason(this,50);
                    if(hero.buff(Suffering.Fear.class)!=null){
                        hero.buff(Suffering.Fear.class).detach();
                    }else if(hero.buff(Suffering.Despair.class)!=null){
                        hero.buff(Suffering.Despair.class).detach();
                    }else if(hero.buff(Suffering.Paranoia.class)!=null){
                        hero.buff(Suffering.Paranoia.class).detach();
                    }else if(hero.buff(Suffering.Ecstasy.class)!=null){
                        hero.buff(Suffering.Ecstasy.class).detach();
                    }
                    if(hero.buff(Virtue.Firm.class)!=null){
                        Buff.extend(hero,Virtue.Firm.class,50);
                    }else if(hero.buff(Virtue.Fearless.class)!=null){
                        Buff.extend(hero,Virtue.Fearless.class,50);

                    }else if(hero.buff(Virtue.Inspire.class)!=null){
                        Buff.extend(hero,Virtue.Inspire.class,50);
                    }
                }
			} else {


				//this is hacky, basically we want to declare that a wndResurrect exists before
				//it actually gets created. This is important so that the game knows to not
				//delete the run or submit it to rankings, because a WndResurrect is about to exist
				//this is needed because the actual creation of the window is delayed here
				Object pendingResurrection = new Object();
				Level deathLevel = Dungeon.level;
				WndResurrect.instance = pendingResurrection;
				com.shatteredpixel.shatteredpixeldungeon.actors.buffs.returnboss.Radiation.awaitingResurrection(this);
				Ankh finalAnkh = ankh;

				if (cause instanceof Hero.Doom) {
					((Hero.Doom)cause).onDeath();
				}

				SacrificialFire.Marked sacMark = buff(SacrificialFire.Marked.class);
				if (sacMark != null){
					sacMark.detach();
				}

				Game.runOnRenderThread(() -> {
					if (!(Game.scene() instanceof GameScene) || Dungeon.hero != this
							|| Dungeon.level != deathLevel || isAlive()) {
						if (WndResurrect.instance == pendingResurrection) WndResurrect.instance = null;
						return;
					}
					// A recreated GameScene may already have opened the window for this death.
					if (WndResurrect.instance == pendingResurrection) {
						if (!Game.switchingScene()) GameScene.show(new WndResurrect(finalAnkh));
					} else if (!(WndResurrect.instance instanceof WndResurrect)) {
						return;
					}
					try {
						Dungeon.saveAll();
					} catch (IOException e) {
						ShatteredPixelDungeon.reportException(e);
					}
				});

			}
			return;
		}
		
		AgentMinRewardTracker.onHeroDeath();
		if (AgentMinBridgeConfig.ENABLED && AgentMinTrainingBootstrap.startNewWarriorRun("hero death")) {
			return;
		}
		Actor.fixTime();
		super.die( cause );
		reallyDie( cause );
	}
	
	public static void reallyDie( Object cause ) {
		
		int length = Dungeon.level.length();
		int[] map = Dungeon.level.map;
		boolean[] visited = Dungeon.level.visited;
		boolean[] discoverable = Dungeon.level.discoverable;
		
		for (int i=0; i < length; i++) {
			
			int terr = map[i];
			
			if (discoverable[i]) {
				
				visited[i] = true;
				if ((Terrain.flags[terr] & Terrain.SECRET) != 0) {
					Dungeon.level.discover( i );
				}
			}
		}
		
		Bones.leave();
		
		Dungeon.observe();
		GameScene.updateFog();
				
		Dungeon.hero.belongings.identify();

		int pos = Dungeon.hero.pos;

		ArrayList<Integer> passable = new ArrayList<>();
		for (Integer ofs : PathFinder.NEIGHBOURS8) {
			int cell = pos + ofs;
			if ((Dungeon.level.passable[cell] || Dungeon.level.avoid[cell]) && Dungeon.level.heaps.get( cell ) == null) {
				passable.add( cell );
			}
		}
		Collections.shuffle( passable );

		ArrayList<Item> items = new ArrayList<>(Dungeon.hero.belongings.backpack.items);
		for (Integer cell : passable) {
			if (items.isEmpty()) {
				break;
			}

			Item item = Random.element( items );
			Dungeon.level.drop( item, cell ).sprite.drop( pos );
			items.remove( item );



		}

		for (Char c : Actor.chars()){
			if (c instanceof DriedRose.GhostHero){
				((DriedRose.GhostHero) c).sayHeroKilled();
			}
		}

		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				GameScene.gameOver();
				Sample.INSTANCE.play( Assets.Sounds.DEATH );
			}
		});

		if (BossDeathAttribution.deathMessageCause(cause) != null) {
			Dungeon.fail(cause);
		}
		if (cause instanceof Hero.Doom) {
			((Hero.Doom)cause).onDeath();
		}
		//Statistics.reset();

		Dungeon.deleteGame( GamesInProgress.curSlot, true );

	}

	//effectively cache this buff to prevent having to call buff(...) a bunch.
	//This is relevant because we call isAlive during drawing, which has both performance
	//and thread coordination implications if that method calls buff(...) frequently
	private Berserk berserk;

	@Override
	public boolean isAlive() {
		
		if (HP <= 0){
			if (berserk == null) berserk = buff(Berserk.class);
			return berserk != null && berserk.berserking();
		} else {
			berserk = null;
			return super.isAlive();
		}
	}

	@Override
	public void move(int step, boolean travelling) {
		if (WarCommander.protects(this)) return;
		boolean wasHighGrass = Dungeon.level.map[step] == Terrain.HIGH_GRASS;
		int oldPos = pos;

		super.move( step, travelling);
		if (oldPos != pos && !flying && Dungeon.level.map[pos] == Terrain.GRASS
				&& PlantPower.Kind.FIREBLOOM.active(this) != null) {
			Level.set(pos, Terrain.EMBERS);
			GameScene.updateMap(pos);
		}
		com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.tier6.MountainGuard
				.onHeroMoved(this, oldPos, pos);
		Talent.onHeroMoved(this, oldPos);
		if (oldPos != pos) WhaleLiveEncounter.observe();
		AgentMinRewardTracker.onHeroMove(oldPos, pos, travelling);
		
		if (!flying && travelling) {
			if (Dungeon.level.water[pos]) {
				Sample.INSTANCE.play( Assets.Sounds.WATER, 1, Random.Float( 0.8f, 1.25f ) );
			} else if (Dungeon.level.map[pos] == Terrain.EMPTY_SP) {
				Sample.INSTANCE.play( Assets.Sounds.STURDY, 1, Random.Float( 0.96f, 1.05f ) );
			} else if (Dungeon.level.map[pos] == Terrain.GRASS
					|| Dungeon.level.map[pos] == Terrain.EMBERS
					|| Dungeon.level.map[pos] == Terrain.FURROWED_GRASS){
				if (step == pos && wasHighGrass) {
					Sample.INSTANCE.play(Assets.Sounds.TRAMPLE, 1, Random.Float( 0.96f, 1.05f ) );
				} else {
					Sample.INSTANCE.play( Assets.Sounds.GRASS, 1, Random.Float( 0.96f, 1.05f ) );
				}
			} else {
				Sample.INSTANCE.play( Assets.Sounds.STEP, 1, Random.Float( 0.96f, 1.05f ) );
			}
		}
	}

	@Override
	protected void onAttackResolved(Char enemy, boolean hit, int damageDealt, DamageTag... damageTags) {
		super.onAttackResolved(enemy, hit, damageDealt, damageTags);
		SpiritBow bow = belongings.getItem(SpiritBow.class);
		Talent.onHeroAttackResolved(this, enemy, hit && bow != null && bow.sniperSpecial);
	}
	
	@Override
	public void onAttackComplete() {
		if (WarCommander.protects(this)) {
			curAction = null; super.onAttackComplete(); return;
		}

		KindOfWeapon completedWeapon = belongings.attackingWeapon();
		if (enemy == null){
			if (completedWeapon instanceof MeleeWeapon) {
				((MeleeWeapon) completedWeapon).afterHeroAttackDelayResolved(this);
			}
			curAction = null;
			super.onAttackComplete();
			return;
		}
		
		if (sprite != null && sprite.parent != null) AttackIndicator.target(enemy);
		boolean wasEnemy = enemy.alignment == Alignment.ENEMY
				|| (enemy instanceof Mimic && enemy.alignment == Alignment.NEUTRAL);
		int attackDistance = Dungeon.level.distance(pos, enemy.pos);

		boolean hit;
		resolvingAttackAction = true;
		try {
			hit = attack( enemy );
		} finally {
			resolvingAttackAction = false;
		}
		Invisibility.dispel();

        spend( attackDelay(attackDistance) );
		HolyCavalryLance.afterAttack(this);
		if (completedWeapon instanceof MeleeWeapon) {
			((MeleeWeapon) completedWeapon).afterHeroAttackDelayResolved(this);
		}

		if (hit && subClass.is(HeroSubClass.GLADIATOR) && wasEnemy){
			Buff.affect(this, Combo.class).hit(enemy, sealComboBonus());
		}

		if (hit && MeleeWeapon.canUseWeaponAbility(this) && wasEnemy){
			Buff.affect( this, Sai.ComboStrikeTracker.class).addHit(enemy);
		}


		curAction = null;

		super.onAttackComplete();
		tryInvasionStrike(enemy, wasEnemy);
	}

	private boolean tryInvasionStrike(Char target, boolean wasEnemy) {
		FightStance stance = buff(FightStance.class);
		return stance != null && stance.stance == stance.invasion
				&& 3 + 2 * pointsInTalent(Talent.STANCE_MASTERY) / 3 > Random.Int(10)
				&& wasEnemy && target != null && target.isAlive() && target.alignment != alignment && isAlive()
				&& attack(target, 1f, 0, 1f);
	}

	private void tryAggressiveBarrier() {
		if (!MeleeWeapon.canUseWeaponAbility(this) && hasTalent(Talent.AGGRESSIVE_BARRIER)
				&& buff(Talent.AggressiveBarrierCooldown.class) == null && HP < 0.5f * HT) {
			int shield = 1 + 2 * pointsInTalent(Talent.AGGRESSIVE_BARRIER);
			Buff.affect(this, Barrier.class).setShield(shield);
			if (sprite != null) sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(shield), FloatingText.SHIELDING);
			Buff.affect(this, Talent.AggressiveBarrierCooldown.class, 50f);
		}
	}

	@Override
	protected DamageTag physicalAttackDeliveryTag() {
		return belongings.attackingWeapon() instanceof MissileWeapon
				? DamageTag.RANGED
				: DamageTag.MELEE;
	}

	private int sealComboBonus() {
		BrokenSeal.SealComboTracker tracker = buff(BrokenSeal.SealComboTracker.class);
		if (tracker == null && subClass.is(HeroSubClass.GLADIATOR)
				&& belongings.armor() != null && belongings.armor().checkSeal() != null) {
			tracker = Buff.affect(this, BrokenSeal.SealComboTracker.class);
		}
		return tracker == null ? 0 : tracker.consumeBonus();
	}
	@Override
	protected synchronized void onRemove() {
		//same as super, except we retain charger for rankings purposes
		for (Buff buff : buffs()) {
			if (buff instanceof MeleeWeapon.Charger){
				Actor.remove(buff);
			} else {
				buff.detach();
			}
		}
	}
	
	@Override
	public void onMotionComplete() {
		GameScene.checkKeyHold();
	}
	
	@Override
	public void onOperateComplete() {
		if (WarCommander.protects(this)) {
			curAction=null;
			if (!ready) super.onOperateComplete();
			return;
		}
		
		if (curAction instanceof HeroAction.Unlock) {

			int doorCell = ((HeroAction.Unlock)curAction).dst;
			int door = Dungeon.level.map[doorCell];

			SkeletonKey.keyRecharge skele = buff(SkeletonKey.keyRecharge.class);
			SkeletonKey.KeyReplacementTracker keyUseTrack = buff(SkeletonKey.KeyReplacementTracker.class);

			if (skele != null && skele.isCursed() && Random.Int(6) != 0){
				AgentMinRewardTracker.onLockedDoorInteraction(false, doorCell);
				GLog.n(Messages.get(this, "key_distracted"));
				spendAndNext(2*Key.TIME_TO_UNLOCK);
				Buff.affect(this, Hunger.class).affectHunger(-4);
			} else if (Dungeon.level.distance(pos, doorCell) <= 1) {
				boolean hasKey = true;
				if (door == Terrain.LOCKED_DOOR) {
					hasKey = Notes.remove(new IronKey(Dungeon.depth));
					if (hasKey) {
						if (keyUseTrack != null){
							keyUseTrack.processIronLockOpened();
						}
						Level.set(doorCell, Terrain.DOOR);
					}
				} else if (door == Terrain.HERO_LKD_DR) {
					hasKey = true;
					Level.set(doorCell, Terrain.DOOR);
					GLog.i( Messages.get(SkeletonKey.class, "force_lock"));
				} else if (door == Terrain.CRYSTAL_DOOR) {
					hasKey = Notes.remove(new CrystalKey(Dungeon.depth));
					if (hasKey) {
						if (keyUseTrack != null){
							keyUseTrack.processCrystalLockOpened();
						}
						Level.set(doorCell, Terrain.EMPTY);
						Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
						CellEmitter.get( doorCell ).start( Speck.factory( Speck.DISCOVER ), 0.025f, 20 );
					}
				} else {
					hasKey = Notes.remove(new WornKey(Dungeon.depth));
					if (hasKey) {
						Level.set(doorCell, Terrain.UNLOCKED_EXIT);
					}
				}
				
				if (hasKey) {
					AgentMinRewardTracker.onLockedDoorInteraction(true, doorCell);
					GameScene.updateKeyDisplay();
					GameScene.updateMap(doorCell);
					spend(Key.TIME_TO_UNLOCK);
				}
			}
			
		} else if (curAction instanceof HeroAction.OpenChest) {
			
			Heap heap = Dungeon.level.heaps.get( ((HeroAction.OpenChest)curAction).dst );

			SkeletonKey.keyRecharge skele = buff(SkeletonKey.keyRecharge.class);
			SkeletonKey.KeyReplacementTracker keyUseTrack = buff(SkeletonKey.KeyReplacementTracker.class);

			if (skele != null && skele.isCursed()
					&& (heap.type == Type.LOCKED_CHEST || heap.type == Type.CRYSTAL_CHEST)
					&& Random.Int(6) != 0){
				AgentMinRewardTracker.onLockedChestInteraction(false, heap.pos);
				GLog.n(Messages.get(this, "key_distracted"));
				spend(2*Key.TIME_TO_UNLOCK);
				Buff.affect(this, Hunger.class).affectHunger(-4);
			} else if (Dungeon.level.distance(pos, heap.pos) <= 1){
				boolean hasKey = true;
				if (heap.type == Type.SKELETON || heap.type == Type.REMAINS) {
					Sample.INSTANCE.play( Assets.Sounds.BONES );
				} else if (heap.type == Type.LOCKED_CHEST){
					hasKey = Notes.remove(new GoldenKey(Dungeon.depth));
					if (!hasKey && isLegacyTowerSecretChest(heap, heap.pos)) {
						int legacyDepth = TowerLevel.legacyContentDepthForFloor(Dungeon.depth);
						if (legacyDepth != Dungeon.depth) {
							hasKey = Notes.remove(new GoldenKey(legacyDepth));
						}
					}
					if (hasKey && keyUseTrack != null){
						keyUseTrack.processGoldLockOpened();
					}
				} else if (heap.type == Type.CRYSTAL_CHEST){
					hasKey = Notes.remove(new CrystalKey(Dungeon.depth));
					if (hasKey && keyUseTrack != null){
						keyUseTrack.processCrystalLockOpened();
					}
				}

				if (hasKey) {
					if (heap.type == Type.LOCKED_CHEST || heap.type == Type.CRYSTAL_CHEST) {
						AgentMinRewardTracker.onLockedChestInteraction(true, heap.pos);
					}
					GameScene.updateKeyDisplay();
					heap.open(this);
					spend(Key.TIME_TO_UNLOCK);
				}
			}

		}
		curAction = null;

		if (!ready) {
			super.onOperateComplete();
		}
	}

	@Override
	public boolean isImmune(Class effect) {
		if (effect == Burning.class
				&& belongings.armor() != null
				&& belongings.armor().hasGlyph(Brimstone.class, this)){
			return true;
		}
		return super.isImmune(effect);
	}

	public boolean search( boolean intentional ) {
		if (intentional && WarCommander.protects(this)) return false;

		if (!isAlive()) return false;
		
		boolean smthFound = false;

		boolean circular = pointsInTalent(Talent.WIDE_SEARCH) == 1;
		int distance = heroClass == HeroClass.ROGUE ? 2 : 1;
		distance = heroClass == HeroClass.NINJA ? 2 : distance;
		if (hasTalent(Talent.WIDE_SEARCH)) distance++;

		boolean foresight = buff(Foresight.class) != null;
		boolean foresightScan = foresight && !Dungeon.level.mapped[pos];

		if (foresightScan){
			Dungeon.level.mapped[pos] = true;
		}

		if (foresight) {
			distance = Foresight.DISTANCE;
			circular = true;
		}

		Point c = Dungeon.level.cellToPoint(pos);

		TalismanOfForesight.Foresight talisman = buff( TalismanOfForesight.Foresight.class );
		boolean cursed = talisman != null && talisman.isCursed();

		int[] rounding = ShadowCaster.rounding[distance];

		int left, right;
		int curr;
		for (int y = Math.max(0, c.y - distance); y <= Math.min(Dungeon.level.height()-1, c.y + distance); y++) {
			if (!circular){
				left = c.x - distance;
			} else if (rounding[Math.abs(c.y - y)] < Math.abs(c.y - y)) {
				left = c.x - rounding[Math.abs(c.y - y)];
			} else {
				left = distance;
				while (rounding[left] < rounding[Math.abs(c.y - y)]){
					left--;
				}
				left = c.x - left;
			}
			right = Math.min(Dungeon.level.width()-1, c.x + c.x - left);
			left = Math.max(0, left);
			for (curr = left + y * Dungeon.level.width(); curr <= right + y * Dungeon.level.width(); curr++){

				if ((foresight || fieldOfView[curr]) && curr != pos) {

					if ((foresight && (!Dungeon.level.mapped[curr] || foresightScan))){
						GameScene.effectOverFog(GameScene.checkedCell(curr, foresightScan ? pos : curr));
					} else if (intentional) {
						GameScene.effectOverFog(GameScene.checkedCell(curr, pos));
					}

					if (foresight){
						Dungeon.level.mapped[curr] = true;
					}
					
					boolean hiddenTrap = Dungeon.level.hiddenTrapAt(curr);
					if (Dungeon.level.secret[curr] || hiddenTrap){
						
						Trap trap = Dungeon.level.traps.get( curr );
						float chance;

						//searches aided by foresight always succeed, even if trap isn't searchable
						if (foresight){
							chance = 1f;

						//otherwise if the trap isn't searchable, searching always fails
						} else if (trap != null && !trap.canBeSearched){
							chance = 0f;

						//intentional searches always succeed against regular traps and doors
						} else if (intentional){
							chance = 1f;
						
						//unintentional searches always fail with a cursed talisman
						} else if (cursed) {
							chance = 0f;
							
						//unintentional trap detection scales from 40% at floor 0 to 30% at floor 25
						} else if (hiddenTrap || Dungeon.level.map[curr] == Terrain.SECRET_TRAP) {
							chance = 0.4f - (Dungeon.scalingDepth() / 250f);
							
						//unintentional door detection scales from 20% at floor 0 to 0% at floor 20
						} else {
							chance = 0.2f - (Dungeon.scalingDepth() / 100f);
						}

						//don't want to let the player search though hidden doors in tutorial
						if (SPDSettings.intro()){
							chance = 0;
						}
						
						if (Random.Float() < chance) {
						
							int oldValue = Dungeon.level.map[curr];
							
							GameScene.discoverTile( curr, oldValue );
							
							Dungeon.level.discover( curr );
							
							ScrollOfMagicMapping.discover( curr );
							
							if (fieldOfView[curr]) smthFound = true;
	
							if (talisman != null){
								if (hiddenTrap || oldValue == Terrain.SECRET_TRAP){
									talisman.charge(2);
								} else if (oldValue == Terrain.SECRET_DOOR){
									talisman.charge(10);
								}
							}
						}
					}
				}
			}
		}
		
		if (intentional) {
			sprite.showStatus( CharSprite.DEFAULT, Messages.get(this, "search") );
			sprite.operate( pos );
			if (!Dungeon.level.locked) {
				if (cursed) {
					GLog.n(Messages.get(this, "search_distracted"));
					Buff.affect(this, Hunger.class).affectHunger(TIME_TO_SEARCH - (2 * HUNGER_FOR_SEARCH));
				} else {
					if(hero.hasTalent(Talent.QUICK_SEARCH)){
						Buff.affect(this, Hunger.class).affectHunger(pointsInTalent(Talent.QUICK_SEARCH) == 2 ? 0 : -1);
					}else{
						Buff.affect(this, Hunger.class).affectHunger(TIME_TO_SEARCH - HUNGER_FOR_SEARCH);
					}

				}
			}
			if(hero.hasTalent(Talent.QUICK_SEARCH)){
				spendAndNext(1f);
			}else{
				spendAndNext(TIME_TO_SEARCH);
			}

			
		}
		
		if (smthFound) {
			GLog.w( Messages.get(this, "noticed_smth") );
			Sample.INSTANCE.play( Assets.Sounds.SECRET );
			interrupt();
		}

		if (foresight){
			GameScene.updateFog(pos, Foresight.DISTANCE+1);
		}

		if (talisman != null){
			talisman.checkAwareness();
		}
		
		return smthFound;
	}
	
	public void resurrect() {
		HP = HT;
		com.shatteredpixel.shatteredpixeldungeon.actors.buffs.returnboss.Radiation.onUnblessedResurrection(this);
		TwinDemonEyes.cancelLockForTransition(this);
		live();

		MagicalHolster holster = belongings.getItem(MagicalHolster.class);

		Buff.affect(this, LostInventory.class);
		Buff.affect(this, Invisibility.class, 3f);
		//lost inventory is dropped in interlevelscene

		//activate items that persist after lost inventory
		//FIXME this is very messy, maybe it would be better to just have one buff that
		// handled all items that recharge over time?
        boolean ritual=false;
		for (Item i : belongings){
			if (i instanceof EquipableItem && i.isEquipped(this)){
				((EquipableItem) i).activate(this);
			} else if (i instanceof CloakOfShadows && i.keptThroughLostInventory() && hasTalent(Talent.LIGHT_CLOAK)){
				((CloakOfShadows) i).activate(this);
			} else if (i instanceof HolyTome  && i.keptThroughLostInventory() && hasTalent(Talent.LIGHT_READING)) {
				((HolyTome) i).activate(this);
			} else if (i instanceof Shuriken_Box  && i.keptThroughLostInventory() && hasTalent(Talent.LIGHT_BOX)) {
				((Shuriken_Box) i).activate(this);
			}else if (i instanceof InstructionTool  && i.keptThroughLostInventory() && hasTalent(Talent.QUICK_TOOL)) {
				((InstructionTool) i).activate(this);
			} else if (i instanceof Wand && i.keptThroughLostInventory()){
				if (holster != null && holster.contains(i)){
					((Wand) i).charge(this, MagicalHolster.HOLSTER_SCALE_FACTOR);
				} else {
					((Wand) i).charge(this);
				}
			} else if (i instanceof MagesStaff && i.keptThroughLostInventory()){
				((MagesStaff) i).applyWandChargeBuff(this);
			}else if(i instanceof RitualDagger && i.keptThroughLostInventory()){
                ritual=true;
            }
		}
        if(buff(RitualDagger.RitualTracker.class)!=null && !ritual){
            buff(RitualDagger.RitualTracker.class).detach();
        }



		updateHT(false);
	}

	@Override
	public void next() {
		if (isAlive())
			super.next();
	}

	public static interface Doom {
		public void onDeath();
	}
}
