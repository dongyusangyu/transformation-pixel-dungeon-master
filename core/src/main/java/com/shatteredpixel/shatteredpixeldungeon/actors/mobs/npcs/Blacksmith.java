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

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;
import static com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfWealth.genLowValueConsumable;
import static com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfWealth.genMidValueConsumable;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.GenerationPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.ContentPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.DarkGold;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.Pickaxe;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ParchmentScrap;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.BlacksmithRoom;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.BlacksmithSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBlacksmith;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndQuest;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.List;
import java.util.Collection;

public class Blacksmith extends NPC {
	
	{
		spriteClass = BlacksmithSprite.class;

		properties.add(Property.IMMOVABLE);
	}

	@Override
	public Notes.Landmark landmark() {
		return (!Quest.completed() || Quest.rewardsAvailable()) ? Notes.Landmark.TROLL : null;
	}

	@Override
	protected boolean act() {
		if (hero.buff(AscensionChallenge.class) != null){
			die(null);
			Notes.remove( landmark() );
			return true;
		} else if (!Quest.rewardsAvailable() && Quest.completed()){
			Notes.remove( landmark() );
		}
		return super.act();
	}
	
	@Override
	public boolean interact(Char c) {
		
		sprite.turnTo( pos, c.pos );

		if (c != hero){
			return true;
		}
		if(Dungeon.hero.pointsInTalent(Talent.DUNGEON_HERO)==2 && buff(Talent.SuckerPunchTracker.class)==null){
			Dungeon.level.drop(genMidValueConsumable(), Dungeon.hero.pos).sprite.drop();
			Dungeon.level.drop(genMidValueConsumable(), Dungeon.hero.pos).sprite.drop();
			Buff.affect(this,Talent.SuckerPunchTracker.class);
		}else if(Dungeon.hero.pointsInTalent(Talent.DUNGEON_HERO)>0 && buff(Talent.SuckerPunchTracker.class)==null){
			Dungeon.level.drop(genLowValueConsumable(), Dungeon.hero.pos).sprite.drop();
			Dungeon.level.drop(genLowValueConsumable(), Dungeon.hero.pos).sprite.drop();
			Buff.affect(this,Talent.SuckerPunchTracker.class);
		}
		
		if (!Quest.given) {
			Hero visitor = Dungeon.hero;
			Level level = Dungeon.level;
			int questType = Quest.type;

			String msg1 = "";
			String msg2 = "";

			if (Quest.type == Quest.OLD){
				//pre-v2.2.0 saves
				msg1 = Quest.alternative ? Messages.get(Blacksmith.this, "blood_1") : Messages.get(Blacksmith.this, "gold_1");
			} else {
                msg1 += Messages.get(Blacksmith.this, "intro_quest_" + Dungeon.hero.heroClass.name());
                /*
				switch (hero.heroClass){
					case WARRIOR:   msg1 += Messages.get(Blacksmith.this, "intro_quest_warrior"); break;
					case MAGE:      msg1 += Messages.get(Blacksmith.this, "intro_quest_mage"); break;
					case ROGUE:     msg1 += Messages.get(Blacksmith.this, "intro_quest_rogue"); break;
					case HUNTRESS:  msg1 += Messages.get(Blacksmith.this, "intro_quest_huntress"); break;
					case DUELIST:   msg1 += Messages.get(Blacksmith.this, "intro_quest_duelist"); break;
					case CLERIC: msg1 += Messages.get(Blacksmith.this, "intro_quest_cleric"); break;
					case FREEMAN: msg1 += Messages.get(Blacksmith.this, "intro_quest_freeman"); break;
					case SLIMEGIRL: msg1 += Messages.get(Blacksmith.this, "intro_quest_slimegirl"); break;
					case NINJA: msg1 += Messages.get(Blacksmith.this, "intro_quest_ninja"); break;
					case DM400: msg1 += Messages.get(Blacksmith.this, "intro_quest_dm400"); break;
                    case PRINCESS: msg1 += Messages.get(Blacksmith.this, "intro_quest_princess"); break;
                    case FRIAR: msg1 += Messages.get(Blacksmith.this, "intro_quest_friar"); break;

				}

                 */

				msg1 += "\n\n" + Messages.get(Blacksmith.this, "intro_quest_start");

				switch (Quest.type){
					case Quest.CRYSTAL: msg2 += Messages.get(Blacksmith.this, "intro_quest_crystal"); break;
					case Quest.GNOLL:   msg2 += Messages.get(Blacksmith.this, "intro_quest_gnoll"); break;
					case Quest.FUNGI:   msg2 += Messages.get(Blacksmith.this, "intro_quest_fungi"); break;
				}

			}

			final String msg1Final = msg1;
			final String msg2Final = msg2;
			showConversation(() -> Quest.given || Quest.type != questType ? null : new WndQuest(this, msg1Final) {
				@Override
				public void hide() {
					super.hide();
					if (!canContinueConversation(visitor, level) || Quest.given || Quest.type != questType) return;

					Quest.given = true;
					Quest.completed = false;
					Item pick = Quest.pickaxe != null ? Quest.pickaxe : new Pickaxe();
					if (pick.doPickUp(visitor)) {
						GLog.i(Messages.capitalize(Messages.get(visitor, "you_now_have", pick.name())));
					} else {
						level.drop(pick, visitor.pos).sprite.drop();
					}
					Quest.pickaxe = null;
					if (!msg2Final.isEmpty()) GameScene.show(new WndQuest(Blacksmith.this, msg2Final));
				}
			});
			
		} else if (!Quest.completed) {

			if (Quest.type == Quest.OLD) {
				if (Quest.alternative) {

					Pickaxe pick = hero.belongings.getItem(Pickaxe.class);
					if (pick == null) {
						tell(Messages.get(this, "lost_pick"));
					} else {
						if (pick.isEquipped(hero)) {
							boolean wasCursed = pick.cursed;
							pick.cursed = false; //so that it can always be removed
							pick.doUnequip(hero, false);
							pick.cursed = wasCursed;
						}
						pick.detach(hero.belongings.backpack);
						Quest.pickaxe = pick;
						tell(Messages.get(this, "completed"));

						Quest.completed = true;
						Statistics.questScores[2] = 3000;
					}

				} else {

					Pickaxe pick = hero.belongings.getItem(Pickaxe.class);
					DarkGold gold = hero.belongings.getItem(DarkGold.class);
					if (pick == null) {
						tell(Messages.get(this, "lost_pick"));
					} else if (gold == null || gold.quantity() < 15) {
						tell(Messages.get(this, "gold_2"));
					} else {
						if (pick.isEquipped(hero)) {
							boolean wasCursed = pick.cursed;
							pick.cursed = false; //so that it can always be removed
							pick.doUnequip(hero, false);
							pick.cursed = wasCursed;
						}
						pick.detach(hero.belongings.backpack);
						Quest.pickaxe = pick;
						gold.detachAll(hero.belongings.backpack);
						tell(Messages.get(this, "completed"));

						Quest.completed = true;
						Statistics.questScores[2] = 3000;
					}

				}
			} else {

				String msg = Messages.get(this, "reminder") + "\n\n";
				switch (Quest.type){
					case Quest.CRYSTAL: msg += Messages.get(Blacksmith.this, "reminder_crystal"); break;
					case Quest.GNOLL:   msg += Messages.get(Blacksmith.this, "reminder_gnoll"); break;
					case Quest.FUNGI:   msg += Messages.get(Blacksmith.this, "reminder_fungi"); break;
				}
				tell(msg);

			}
		} else if (Quest.type == Quest.OLD && Quest.reforges == 0) {
			
			showConversation(() -> Quest.completed && Quest.type == Quest.OLD && Quest.reforges == 0
					? new WndBlacksmith.WndReforge(this, null) : null);

		} else if (Quest.rewardsAvailable()) {

			Hero visitor = Dungeon.hero;
			showConversation(() -> {
				if (!Quest.completed || !Quest.rewardsAvailable()) return null;
				// Resume a paid reward selection instead of charging for it again.
				return Quest.smithRewards != null && Quest.smiths > 0
						? new WndBlacksmith.WndSmith(this, visitor) : new WndBlacksmith(this, visitor);
			});

		} else {
			
			tell( Messages.get(this, "get_lost") );
			
		}

		return true;
	}
	
	private void tell( String text ) {
		showConversation(() -> new WndQuest(this, text));
	}

	@Override
	public int defenseSkill( Char enemy ) {
		return INFINITE_EVASION;
	}
	
	@Override
	public void damage(int dmg, Object src, DamageTag... damageTags) {
		//do nothing
	}

	@Override
	public boolean add( Buff buff ) {
		if(buff instanceof Talent.SuckerPunchTracker){
			return super.add(buff);

		}
		return false;
	}
	
	@Override
	public boolean reset() {
		return true;
	}

	public static class Quest {

		private static int type = 0;
		public static final int OLD = 0;
		public static final int CRYSTAL = 1;
		public static final int GNOLL = 2;
		public static final int FUNGI = 3; //The fungi quest is not implemented, only exists partially in code
		//pre-v2.2.0
		private static boolean alternative; //false for mining gold, true for bat blood

		//quest state information
		private static boolean spawned;
		private static boolean given;
		private static boolean started;
		private static boolean bossBeaten;
		private static boolean completed;

		//reward tracking. Stores remaining favor, the pickaxe, and how many of each reward has been chosen
		public static int favor;
		public static Item pickaxe;
		public static boolean freePickaxe;
		public static int reforges;
		public static int hardens;
		public static int upgrades;
		public static int smiths;

		//pre-generate these so they are consistent between seeds
		public static ArrayList<Item> smithRewards;
		public static Weapon.Enchantment smithEnchant;
		public static Armor.Glyph smithGlyph;
		public static ArrayList<Item> nextSmithRewards;
		public static Weapon.Enchantment nextSmithEnchant;
		public static Armor.Glyph nextSmithGlyph;
		
		public static void reset() {
			type        = 0;
			alternative = false;

			spawned		= false;
			given		= false;
			started     = false;
			bossBeaten  = false;
			completed	= false;

			favor       = 0;
			pickaxe     = new Pickaxe().identify();
			freePickaxe = false;
			reforges    = 0;
			hardens     = 0;
			upgrades    = 0;
			smiths      = 0;

			smithRewards = null;
			smithEnchant = null;
			smithGlyph = null;
			nextSmithRewards = null;
			nextSmithEnchant = null;
			nextSmithGlyph = null;
		}
		public static int type(){return type;}

		static Runnable preserveGenerationState() {
			int oldType = type, oldFavor = favor, oldReforges = reforges,
					oldHardens = hardens, oldUpgrades = upgrades, oldSmiths = smiths;
			boolean oldAlternative = alternative, oldSpawned = spawned, oldGiven = given,
					oldStarted = started, oldBossBeaten = bossBeaten, oldCompleted = completed,
					oldFreePickaxe = freePickaxe;
			Item oldPickaxe = pickaxe;
			ArrayList<Item> oldRewards = smithRewards, oldNextRewards = nextSmithRewards;
			ArrayList<Item> rewards = oldRewards == null ? null : new ArrayList<>(oldRewards);
			ArrayList<Item> nextRewards = oldNextRewards == null ? null : new ArrayList<>(oldNextRewards);
			Weapon.Enchantment oldEnchant = smithEnchant, oldNextEnchant = nextSmithEnchant;
			Armor.Glyph oldGlyph = smithGlyph, oldNextGlyph = nextSmithGlyph;
			return () -> {
				type = oldType; favor = oldFavor; reforges = oldReforges;
				hardens = oldHardens; upgrades = oldUpgrades; smiths = oldSmiths;
				alternative = oldAlternative; spawned = oldSpawned; given = oldGiven;
				started = oldStarted; bossBeaten = oldBossBeaten; completed = oldCompleted;
				freePickaxe = oldFreePickaxe; pickaxe = oldPickaxe;
				smithRewards = oldRewards; nextSmithRewards = oldNextRewards;
				if (smithRewards != null) { smithRewards.clear(); smithRewards.addAll(rewards); }
				if (nextSmithRewards != null) { nextSmithRewards.clear(); nextSmithRewards.addAll(nextRewards); }
				smithEnchant = oldEnchant; nextSmithEnchant = oldNextEnchant;
				smithGlyph = oldGlyph; nextSmithGlyph = oldNextGlyph;
			};
		}
		
		private static final String NODE	= "blacksmith";

		private static final String TYPE    	= "type";
		private static final String ALTERNATIVE	= "alternative";

		private static final String SPAWNED		= "spawned";
		private static final String GIVEN		= "given";
		private static final String STARTED		= "started";
		private static final String BOSS_BEATEN	= "boss_beaten";
		private static final String COMPLETED	= "completed";

		private static final String FAVOR	    = "favor";
		private static final String PICKAXE	    = "pickaxe";
		private static final String FREE_PICKAXE= "free_pickaxe";
		private static final String REFORGES	= "reforges";
		private static final String HARDENS	    = "hardens";
		private static final String UPGRADES	= "upgrades";
		private static final String SMITHS	    = "smiths";
		private static final String SMITH_REWARDS = "smith_rewards";
		private static final String NEXT_SMITH_REWARDS = "next_smith_rewards";
		private static final String NEXT_SMITH_ENCHANT = "next_smith_enchant";
		private static final String NEXT_SMITH_GLYPH = "next_smith_glyph";
		private static final String ENCHANT		= "enchant";
		private static final String GLYPH		= "glyph";
		
		public static void storeInBundle( Bundle bundle ) {
			
			Bundle node = new Bundle();
			
			node.put( SPAWNED, spawned );
			
			if (spawned) {
				node.put( TYPE, type );
				node.put( ALTERNATIVE, alternative );

				node.put( GIVEN, given );
				node.put( STARTED, started );
				node.put( BOSS_BEATEN, bossBeaten );
				node.put( COMPLETED, completed );

				node.put( FAVOR, favor );
				if (pickaxe != null) node.put( PICKAXE, pickaxe );
				node.put( FREE_PICKAXE, freePickaxe );
				node.put( REFORGES, reforges );
				node.put( HARDENS, hardens );
				node.put( UPGRADES, upgrades );
				node.put( SMITHS, smiths );

				if (smithRewards != null) {
					node.put( SMITH_REWARDS, smithRewards );
					if (smithEnchant != null) {
						node.put(ENCHANT, smithEnchant);
						node.put(GLYPH, smithGlyph);
					}
				}
				if (nextSmithRewards != null) {
					node.put(NEXT_SMITH_REWARDS, nextSmithRewards);
					if (nextSmithEnchant != null) {
						node.put(NEXT_SMITH_ENCHANT, nextSmithEnchant);
						node.put(NEXT_SMITH_GLYPH, nextSmithGlyph);
					}
				}
			}
			
			bundle.put( NODE, node );
		}
		
		public static void restoreFromBundle( Bundle bundle ) {

			nextSmithRewards = null;
			nextSmithEnchant = null;
			nextSmithGlyph = null;
			Bundle node = bundle.getBundle( NODE );
			
			if (!node.isNull() && (spawned = node.getBoolean( SPAWNED ))) {
				type = node.getInt(TYPE);
				alternative	=  node.getBoolean( ALTERNATIVE );

				given = node.getBoolean( GIVEN );
				started = node.getBoolean( STARTED );
				bossBeaten = node.getBoolean( BOSS_BEATEN );
				completed = node.getBoolean( COMPLETED );

				favor = node.getInt( FAVOR );
				if (node.contains(PICKAXE)) {
					pickaxe = (Item) node.get(PICKAXE);
				} else {
					pickaxe = null;
				}
				if (node.contains(FREE_PICKAXE)){
					freePickaxe = node.getBoolean(FREE_PICKAXE);
				} else {
					//some for pre-3.1 saves, some from incorrect values from v3.1-BETA-1.0
					if (favor >= 2500){
						freePickaxe = true;
					} else {
						freePickaxe = false;
					}
				}
				reforges = node.getInt( REFORGES );
				hardens = node.getInt( HARDENS );
				upgrades = node.getInt( UPGRADES );
				smiths = node.getInt( SMITHS );

				if (node.contains( SMITH_REWARDS )){
					smithRewards = new ArrayList<>((Collection<Item>) ((Collection<?>) node.getCollection( SMITH_REWARDS )));
					if (node.contains(ENCHANT)) {
						smithEnchant = (Weapon.Enchantment) node.get(ENCHANT);
						smithGlyph   = (Armor.Glyph) node.get(GLYPH);
					}
				} else {
					smithRewards = null;
				}
				if (node.contains(NEXT_SMITH_REWARDS)) {
					nextSmithRewards = new ArrayList<>((Collection<Item>) ((Collection<?>) node.getCollection(NEXT_SMITH_REWARDS)));
					if (node.contains(NEXT_SMITH_ENCHANT)) {
						nextSmithEnchant = (Weapon.Enchantment) node.get(NEXT_SMITH_ENCHANT);
						nextSmithGlyph = (Armor.Glyph) node.get(NEXT_SMITH_GLYPH);
					}
				}

			} else {
				reset();
			}
		}
		
		public static ArrayList<Room> spawn( ArrayList<Room> rooms ) {
			return spawn(rooms, null);
		}

		public static ArrayList<Room> spawn(ArrayList<Room> rooms, Level level) {
			ContentPlan.Source planned = level == null || level.contentBuild == null ? null
					: level.contentBuild.floor.sources.stream().filter(source -> source.kind == ContentPlan.Kind.QUEST
					&& source.carrier == BlacksmithRoom.class).findFirst().orElse(null);
			if (level != null && level.contentBuild != null && planned == null) return rooms;
			if (planned != null) {
				if (rooms.stream().noneMatch(room -> room.getClass() == BlacksmithRoom.class))
					throw new IllegalStateException("Missing planned blacksmith room");
				List<Item> rewards = level.contentBuild.take(planned);
				if (rewards.size() != 8) throw new IllegalStateException("Invalid planned smith offers");
				pickaxe = level.contentBuild.takeLevelObjective(Blacksmith.class, Pickaxe.class);
				spawned = true;
				type = planned.taskType;
				given = false;
				smithRewards = new ArrayList<>(rewards.subList(0, 4));
				nextSmithRewards = new ArrayList<>(rewards.subList(4, 8));
				Class<? extends Weapon.Enchantment> enchant = planned.rewards.get(0).attributes.enchantment;
				Class<? extends Armor.Glyph> glyph = planned.rewards.get(3).attributes.glyph;
				Class<? extends Weapon.Enchantment> nextEnchant = planned.rewards.get(4).attributes.enchantment;
				Class<? extends Armor.Glyph> nextGlyph = planned.rewards.get(7).attributes.glyph;
				smithEnchant = enchant == null ? null : Reflection.newInstance(enchant);
				smithGlyph = glyph == null ? null : Reflection.newInstance(glyph);
				nextSmithEnchant = nextEnchant == null ? null : Reflection.newInstance(nextEnchant);
				nextSmithGlyph = nextGlyph == null ? null : Reflection.newInstance(nextGlyph);
				return rooms;
			}
			QuestGenerationState activation = QuestGenerationState.select(BlacksmithRoom.class,
					Dungeon.depth, Dungeon.branch, spawned, type, null, selected -> {
						rooms.add(new BlacksmithRoom());
						spawned = true;
					});
			if (activation.spawn) {
				//Currently cannot roll the fungi quest, as it is not fully implemented
				type = activation.type;
				
				given = false;
				java.util.Random source = level == null ? null : level.itemGenerationRandom();
				generateRewards(true, false, source);
				generateNextRewards(source);
				
			}
			return rooms;
		}

		private static void generateNextRewards(java.util.Random source) {
			ArrayList<Item> firstRewards = smithRewards;
			Weapon.Enchantment firstEnchant = smithEnchant;
			Armor.Glyph firstGlyph = smithGlyph;
			if (source == null) Random.pushGenerator(Dungeon.seedForDepth(Dungeon.depth, Dungeon.branch) ^ 0x534D495448324CL);
			try {
				generateRewards(true, true, source);
				nextSmithRewards = smithRewards;
				nextSmithEnchant = smithEnchant;
				nextSmithGlyph = smithGlyph;
			} finally {
				if (source == null) Random.popGenerator();
				smithRewards = firstRewards;
				smithEnchant = firstEnchant;
				smithGlyph = firstGlyph;
			}
		}

		public static void prepareSmithReward() {
			if (smiths >= 2 && nextSmithRewards != null) {
				smithRewards = nextSmithRewards;
				smithEnchant = nextSmithEnchant;
				smithGlyph = nextSmithGlyph;
				nextSmithRewards = null;
				nextSmithEnchant = null;
				nextSmithGlyph = null;
			}
		}

		public static void generateRewards( boolean useDecks ){
			generateRewards(useDecks, false);
		}

		private static void generateRewards(boolean useDecks, boolean keepDropDecks) {
			generateRewards(useDecks, keepDropDecks, null);
		}

		private static void generateRewards(boolean useDecks, boolean keepDropDecks, java.util.Random source) {
			if (Dungeon.generationVersion >= GenerationPlan.SHARED_RULES_VERSION) {
				Generator.State state = source == null ? null : Generator.snapshot();
				List<GenerationPlan.Drop> rewards =
						GenerationPlan.smithRewards(GenerationPlan.Context.capture(),
								useDecks, keepDropDecks, state, source);
				if (state != null) Generator.restore(state);
				smithRewards = new ArrayList<>();
				for (GenerationPlan.Drop drop : rewards) smithRewards.add(drop.create());
				Class<? extends Weapon.Enchantment> enchant = rewards.get(0).attributes.enchantment;
				Class<? extends Armor.Glyph> glyph = rewards.get(3).attributes.glyph;
				smithEnchant = enchant == null ? null : Reflection.newInstance(enchant);
				smithGlyph = glyph == null ? null : Reflection.newInstance(glyph);
				return;
			}
			smithRewards = new ArrayList<>();
			smithRewards.add(Generator.randomWeapon(3, useDecks));
			smithRewards.add(Generator.randomWeapon(3, useDecks));
			ArrayList<Item> toUndo = new ArrayList<>();
			while (smithRewards.get(0).getClass() == smithRewards.get(1).getClass()) {
				if (useDecks && !keepDropDecks) toUndo.add(smithRewards.get(1));
				smithRewards.remove(1);
				smithRewards.add(Generator.randomWeapon(3, useDecks));
			}
			for (Item i : toUndo){
				Generator.undoDrop(i);
			}
			smithRewards.add(Generator.randomMissile(3, useDecks));
			smithRewards.add(Generator.randomArmor(3));

			//30%:+0, 45%:+1, 20%:+2, 5%:+3
			int rewardLevel;
			float itemLevelRoll = Random.Float();
			if (itemLevelRoll < 0.3f){
				rewardLevel = 0;
			} else if (itemLevelRoll < 0.75f){
				rewardLevel = 1;
			} else if (itemLevelRoll < 0.95f){
				rewardLevel = 2;
			} else {
				rewardLevel = 3;
			}

			for (Item i : smithRewards){
				i.level(rewardLevel);
				if (i instanceof Weapon) {
					((Weapon) i).enchant(null);
				} else if (i instanceof Armor){
					((Armor) i).inscribe(null);
				}
				i.cursed = false;
			}

			// 30% base chance to be enchanted, stored separately so status isn't revealed early
			//we generate first so that the outcome doesn't affect the number of RNG rolls
			smithEnchant = Weapon.Enchantment.random();
			smithGlyph = Armor.Glyph.random();

			float enchantRoll = Random.Float();
			if (enchantRoll > 0.3f * ParchmentScrap.enchantChanceMultiplier()){
				smithEnchant = null;
				smithGlyph = null;
			}

		}

		public static int Type(){
			return type;
		}

		public static boolean given(){
			return given;
		}

		public static boolean started(){
			return started;
		}

		public static void start(){
			started = true;
		}

		public static boolean beatBoss(){
			return bossBeaten = true;
		}

		public static boolean bossBeaten(){
			return bossBeaten;
		}

		public static boolean completed(){
			return given && completed;
		}

		public static void complete(){
			completed = true;

			favor = 0;
			int goldValue = 50;
			int maxFavor = 3000;
			if(hero!=null && hero.hasTalent(Talent.MORE_FAVORS)){
				goldValue *= 1+ 0.5f*hero.pointsInTalent(Talent.MORE_FAVORS);
				if(hero.pointsInTalent(Talent.MORE_FAVORS) == 2){
					maxFavor += 1000;
				}
			}
			DarkGold gold = hero.belongings.getItem(DarkGold.class);
			if (gold != null){
				favor += Math.min(maxFavor, gold.quantity()*goldValue);
				gold.detachAll(hero.belongings.backpack);
			}

			Pickaxe pick = hero.belongings.getItem(Pickaxe.class);
			if (pick.isEquipped(hero)) {
				boolean wasCursed = pick.cursed;
				pick.cursed = false; //so that it can always be removed
				pick.doUnequip(hero, false);
				pick.cursed = wasCursed;
			}
			pick.detach(hero.belongings.backpack);
			Quest.pickaxe = pick;

			if (bossBeaten) favor += 1000;
			favor = Math.min(maxFavor, favor);
			Statistics.questScores[2] += Math.min(3000, favor);

			if (favor >= 2500){
				freePickaxe = true;
			}
		}

		public static boolean rewardsAvailable(){
			return favor > 0
					|| (Quest.smithRewards != null && Quest.smiths > 0)
					|| (pickaxe != null && freePickaxe);
		}

		public static boolean oldBloodQuest(){
			return type == OLD && alternative;
		}

		public static boolean oldMiningQuest(){
			return type == OLD && !alternative;
		}
	}
}
