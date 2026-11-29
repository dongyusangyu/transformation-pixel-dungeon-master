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

import static com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfWealth.genLowValueConsumable;
import static com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfWealth.genMidValueConsumable;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Elemental;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.RotHeart;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.GenerationPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.ContentPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Necronomicon;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.CeremonialCandle;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.CorpseDust;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.Embers;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.MassGraveRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.RitualSiteRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.RotGardenRoom;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Rotberry;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.WandmakerSprite;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndQuest;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndWandmaker;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntPredicate;

public class Wandmaker extends NPC {

	{
		spriteClass = WandmakerSprite.class;

		properties.add(Property.IMMOVABLE);
	}

	@Override
	public Notes.Landmark landmark() {
		return Notes.Landmark.WANDMAKER;
	}

	@Override
	protected boolean act() {
		if (Dungeon.hero.buff(AscensionChallenge.class) != null){
			die(null);
			return true;
		}
		return super.act();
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
	
	@Override
	public boolean interact(Char c) {
		sprite.turnTo( pos, Dungeon.hero.pos );

		if (c != Dungeon.hero){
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
		Hero visitor = Dungeon.hero;
		Level level = Dungeon.level;
		int questType = Quest.type;
		if (Quest.shouldHandleInteraction(Quest.given, Quest.active())) {
			Item item = Quest.itemForQuest(visitor.belongings.backpack, questType);

			if (item != null) {
				Wand firstReward = Quest.wand1;
				Wand secondReward = Quest.wand2;
				showConversation(() -> Quest.given && Quest.type == questType
						&& firstReward != null && secondReward != null
						&& Quest.wand1 == firstReward && Quest.wand2 == secondReward
						&& Quest.itemForQuest(visitor.belongings.backpack, questType) == item
						? new WndWandmaker(this, item) : null);
			} else {
				String msg;
				switch(questType){
					case 1: default:
						msg = Messages.get(this, "reminder_dust", Messages.titleCase(Dungeon.hero.name()));
						break;
					case 2:
						msg = Messages.get(this, "reminder_ember", Messages.titleCase(Dungeon.hero.name()));
						break;
					case 3:
						msg = Messages.get(this, "reminder_berry", Messages.titleCase(Dungeon.hero.name()));
						break;
				}
				showConversation(() -> Quest.given && Quest.type == questType
						&& Quest.itemForQuest(visitor.belongings.backpack, questType) == null
						? new WndQuest(this, msg) : null);
			}
			
		} else {

			String msg1 = "";
			String msg2 = "";
            if(Dungeon.hero.heroClass== HeroClass.MAGE){
                msg1 += Messages.get(this, "intro_mage", Messages.titleCase(Dungeon.hero.name()));
            }else{
                msg1 += Messages.get(this, "intro_" + Dungeon.hero.heroClass.name());
            }
            /*
			switch(Dungeon.hero.heroClass){
				case WARRIOR:
					msg1 += Messages.get(this, "intro_warrior");
					break;
				case ROGUE:
					msg1 += Messages.get(this, "intro_rogue");
					break;
				case MAGE:
					msg1 += Messages.get(this, "intro_mage", Messages.titleCase(Dungeon.hero.name()));
					break;
				case HUNTRESS:
					msg1 += Messages.get(this, "intro_huntress");
					break;
				case DUELIST:
					msg1 += Messages.get(this, "intro_duelist");
					break;
				case CLERIC:
					msg1 += Messages.get(this, "intro_cleric");
					break;
				case FREEMAN:
					msg1 += Messages.get(this, "intro_freeman");
					break;
				case SLIMEGIRL:
					msg1 += Messages.get(this, "intro_slimegirl");
					break;
				case NINJA:
					msg1 += Messages.get(this, "intro_ninja");
					break;
				case DM400:
					msg1 += Messages.get(this, "intro_dm400");
					break;
                case PRINCESS:
                        msg1 += Messages.get(this, "intro_princess");
                    break;
                case FRIAR:
                    msg1 += Messages.get(this, "intro_friar");
                    break;
			}

             */

			msg1 += Messages.get(this, "intro_1");

			switch (questType){
				case 1:
					msg2 += Messages.get(this, "intro_dust");
					break;
				case 2:
					msg2 += Messages.get(this, "intro_ember");
					break;
				case 3:
					msg2 += Messages.get(this, "intro_berry");
					break;
			}

			msg2 += Messages.get(this, "intro_2");
			final String msg1Final = msg1;
			final String msg2Final = msg2;
			
			Quest.given = true;
			showConversation(() -> {
				if (!Quest.given || Quest.type != questType) return null;
				return new WndQuest(this, msg1Final) {
					@Override
					public void hide() {
						super.hide();
						if (canContinueConversation(visitor, level) && Quest.given && Quest.type == questType) {
							GameScene.show(new WndQuest(Wandmaker.this, msg2Final));
						}
					}
				};
			});
		}

		return true;
	}
	
	public static class Quest {

		private static int type;
		// 1 = corpse dust quest
		// 2 = elemental embers quest
		// 3 = rotberry quest
		
		private static boolean spawned;
		
		private static boolean given;
		
		public static Wand wand1;
		public static Wand wand2;

		public static boolean shouldAwardBookQuestScore(int depth, int branch, boolean carriesBook) {
			return depth >= 10 && branch == 0 && carriesBook;
		}

		public static boolean hasNecronomicon(Belongings belongings) {
			return belongings != null && (belongings.getItem(Necronomicon.class) != null
					|| findInBag(belongings.backpack, Necronomicon.class) != null);
		}

		public static void checkBookQuestCompletion(int depth, int branch, Belongings belongings) {
			if (shouldAwardBookQuestScore(depth, branch, hasNecronomicon(belongings))) {
				completeWithoutReward();
			}
		}

		public static boolean isQuestItemConsumed(Class<?> itemClass) {
			return itemClass != null && (CorpseDust.class.isAssignableFrom(itemClass)
					|| Embers.class.isAssignableFrom(itemClass)
					|| Rotberry.Seed.class.isAssignableFrom(itemClass));
		}

		static boolean shouldHandleInteraction(boolean questGiven, boolean encounterActive) {
			// Encounter activity controls quest-room state and music, not NPC turn-in availability.
			return questGiven;
		}

		static Item itemForQuest(Bag backpack, int questType) {
			if (backpack == null) return null;
			switch (questType) {
				case 1:
				default:
					return findInBag(backpack, CorpseDust.class);
				case 2:
					return findInBag(backpack, Embers.class);
				case 3:
					return findInBag(backpack, Rotberry.Seed.class);
			}
		}

		private static <T extends Item> T findInBag(Bag bag, Class<T> itemClass) {
			for (Item item : bag.items) {
				if (itemClass.isInstance(item)) return itemClass.cast(item);
				if (item instanceof Bag) {
					T nested = findInBag((Bag) item, itemClass);
					if (nested != null) return nested;
				}
			}
			return null;
		}
		
		public static void reset() {
			spawned = false;
			type = 0;

			wand1 = null;
			wand2 = null;
		}
		
		private static final String NODE		= "wandmaker";
		
		private static final String SPAWNED		= "spawned";
		private static final String TYPE		= "type";
		private static final String GIVEN		= "given";
		private static final String WAND1		= "wand1";
		private static final String WAND2		= "wand2";

		private static final String RITUALPOS	= "ritualpos";
		
		public static void storeInBundle( Bundle bundle ) {
			
			Bundle node = new Bundle();
			
			node.put( SPAWNED, spawned );
			
			if (spawned) {
				
				node.put( TYPE, type );
				
				node.put( GIVEN, given );
				
				node.put( WAND1, wand1 );
				node.put( WAND2, wand2 );

				if (type == 2){
					node.put( RITUALPOS, CeremonialCandle.ritualPos );
				}

			}
			
			bundle.put( NODE, node );
		}
		
		public static void restoreFromBundle( Bundle bundle ) {

			Bundle node = bundle.getBundle( NODE );
			
			if (!node.isNull() && (spawned = node.getBoolean( SPAWNED ))) {

				type = node.getInt(TYPE);
				
				given = node.getBoolean( GIVEN );
				
				wand1 = (Wand)node.get( WAND1 );
				wand2 = (Wand)node.get( WAND2 );

				if (type == 2){
					CeremonialCandle.ritualPos = node.getInt( RITUALPOS );
				}

			} else {
				reset();
			}
		}
		public static int type(){return type;}
		
		private static boolean questRoomSpawned;

		static Runnable preserveGenerationState() {
			boolean oldSpawned = spawned, oldGiven = given, oldRoomSpawned = questRoomSpawned;
			int oldType = type, oldRitualPos = CeremonialCandle.ritualPos;
			Wand oldWand1 = wand1, oldWand2 = wand2;
			return () -> {
				spawned = oldSpawned; given = oldGiven; questRoomSpawned = oldRoomSpawned;
				type = oldType; CeremonialCandle.ritualPos = oldRitualPos;
				wand1 = oldWand1; wand2 = oldWand2;
			};
		}
		
		public static void spawnWandmaker( Level level, Room room ) {
			ContentPlan.Source planned = level.contentBuild == null ? null
					: level.contentBuild.floor.sources.stream().filter(source -> source.kind == ContentPlan.Kind.QUEST
					&& source.carrier == Wandmaker.class).findFirst().orElse(null);
			if (level.contentBuild != null && planned == null) return;
			if (planned != null || questRoomSpawned) {
				
				questRoomSpawned = false;
				
				Wandmaker npc = new Wandmaker();
				npc.pos = spawnPosition(room, level.width(), level.entrance(), level.map, level.solid,
						level.passable, cell -> level.traps.get(cell) != null, null);
				level.mobs.add( npc );

				spawned = true;

				given = false;
				if (planned != null) {
					type = planned.taskType;
					List<Item> rewards = level.contentBuild.take(planned);
					if (rewards.size() != 2) throw new IllegalStateException("Invalid planned wandmaker offers");
					wand1 = (Wand) rewards.get(0);
					wand2 = (Wand) rewards.get(1);
					return;
				}
				if (Dungeon.generationVersion >= GenerationPlan.SHARED_RULES_VERSION) {
					java.util.Random source = level.itemGenerationRandom();
					Generator.State state = source == null ? null : Generator.snapshot();
					List<GenerationPlan.Drop> rewards = GenerationPlan.questRewards(Wandmaker.class,
							GenerationPlan.Context.capture(), state, source);
					if (state != null) Generator.restore(state);
					wand1 = (Wand) rewards.get(0).create();
					wand2 = (Wand) rewards.get(1).create();
					return;
				}
				wand1 = (Wand) Generator.random(Generator.Category.WAND);
				wand1.cursed = false;
				wand1.upgrade();

				wand2 = (Wand) Generator.random(Generator.Category.WAND);
				ArrayList<Item> toUndo = new ArrayList<>();
				while (wand2.getClass() == wand1.getClass()) {
					toUndo.add(wand2);
					wand2 = (Wand) Generator.random(Generator.Category.WAND);
				}
				for (Item i :toUndo){
					Generator.undoDrop(i);
				}
				wand2.cursed = false;
				wand2.upgrade();
				
			}
		}
		
		/** Shared placement rules; a null source retains the room's existing random binding. */
		public static int spawnPosition(Room room, int width, int entrance, int[] map, boolean[] solid,
				boolean[] passable, IntPredicate trapped, java.util.Random generator) {
			if (room == null || width < 3 || map == null || map.length == 0 || map.length % width != 0
					|| solid == null || solid.length != map.length || passable == null || passable.length != map.length
					|| trapped == null || room.left < 0 || room.top < 0 || room.right >= width
					|| room.bottom >= map.length / width || room.width() < 3 || room.height() < 3) {
				throw new IllegalArgumentException("Complete wandmaker placement inputs are required");
			}
			for (Point door : room.connected.values()) {
				if (door == null) throw new IllegalArgumentException("Task room doors must be prepared");
			}
			java.util.Random previous = generator == null ? null : room.swapLayoutRandom(generator);
			try {
				int margin = room.width() > 6 && room.height() > 6 ? 2 : 1;
				int[] neighbours = {-width, -1, 1, width};
				int pos;
				boolean valid;
				do {
					Point point = room.random(margin);
					pos = point.x + point.y * width;
					valid = true;
					if (pos == entrance || solid[pos]) valid = false;
					for (Point door : room.connected.values()) {
						int doorCell = door.x + door.y * width;
						int dx = pos % width - doorCell % width, dy = pos / width - doorCell / width;
						if ((long)dx * dx + (long)dy * dy <= 1) valid = false;
					}
					for (int offset : neighbours) if (map[pos + offset] == Terrain.DOOR) valid = false;
					if (trapped.test(pos) || !passable[pos] || map[pos] == Terrain.EMPTY_SP) valid = false;
				} while (!valid);
				return pos;
			} finally {
				if (generator != null) room.swapLayoutRandom(previous);
			}
		}

		public static ArrayList<Room> spawnRoom( ArrayList<Room> rooms) {
			questRoomSpawned = false;
			QuestGenerationState activation = QuestGenerationState.select(Wandmaker.class,
					Dungeon.depth, Dungeon.branch, spawned, type, null, selected -> {
						type = selected.type;
						if (selected.roomType == RitualSiteRoom.class) rooms.add(new RitualSiteRoom());
						else if (selected.roomType == RotGardenRoom.class) rooms.add(new RotGardenRoom());
						else rooms.add(new MassGraveRoom());
					});
			questRoomSpawned = activation.spawn;
			return rooms;
		}

		//quest is active if:
		public static boolean active(){
			//it is not completed
			if (wand1 == null || wand2 == null
					|| !(Dungeon.level instanceof RegularLevel) || Dungeon.hero == null){
				return false;
			}

			//and...
			if (type == 1){
				//hero is in the mass grave room
				if (((RegularLevel) Dungeon.level).room(Dungeon.hero.pos) instanceof MassGraveRoom) {
					return true;
				}

				//or if they are corpse dust cursed
				for (Buff b : Dungeon.hero.buffs()) {
					if (b instanceof CorpseDust.DustGhostSpawner) {
						return true;
					}
				}

				return false;
			} else if (type == 2){
				//hero has summoned the newborn elemental
				for (Mob m : Dungeon.level.mobs) {
					if (m instanceof Elemental.NewbornFireElemental) {
						return true;
					}
				}

				//or hero is in the ritual room and all 4 candles are with them
				if (((RegularLevel) Dungeon.level).room(Dungeon.hero.pos) instanceof RitualSiteRoom) {
					int candles = 0;
					if (Dungeon.hero.belongings.getItem(CeremonialCandle.class) != null){
						candles += Dungeon.hero.belongings.getItem(CeremonialCandle.class).quantity();
					}

					if (candles >= 4){
						return true;
					}

					for (Heap h : Dungeon.level.heaps.valueList()){
						if (((RegularLevel) Dungeon.level).room(h.pos) instanceof RitualSiteRoom){
							for (Item i : h.items){
								if (i instanceof CeremonialCandle){
									candles += i.quantity();
								}
							}
						}
					}

					if (candles >= 4){
						return true;
					}

				}

				return false;
			} else {
				//hero is in the rot garden room and the rot heart is alive
				if (((RegularLevel) Dungeon.level).room(Dungeon.hero.pos) instanceof RotGardenRoom) {
					for (Mob m : Dungeon.level.mobs) {
						if (m instanceof RotHeart) {
							return true;
						}
					}
				}

				return false;
			}
		}
		
		public static void complete() {
			completeWithoutReward();
		}

		public static void completeWithoutReward() {
			spawned = true;
			given = true;
			wand1 = null;
			wand2 = null;
			
			Notes.remove( Notes.Landmark.WANDMAKER );
			Statistics.questScores[1] = 2000;
		}
	}
}
