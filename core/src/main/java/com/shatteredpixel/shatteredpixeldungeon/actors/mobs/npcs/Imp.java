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

import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.PlateArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.AmbitiousImpRoom;
import java.util.ArrayList;

import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;
import static com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfWealth.genLowValueConsumable;
import static com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfWealth.genMidValueConsumable;

import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Golem;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Monk;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.GenerationPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.ContentPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.DwarfToken;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.levels.CityLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ImpSprite;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndImp;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndQuest;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class Imp extends NPC {

	{
		spriteClass = ImpSprite.class;

		properties.add(Property.IMMOVABLE);
	}
	
	private boolean seenBefore = false;

	@Override
	public Notes.Landmark landmark() {
		return Quest.isCompleted() ? null : Notes.Landmark.IMP;
	}

	@Override
	protected boolean act() {
		if (hero.buff(AscensionChallenge.class) != null){
			die(null);
			return true;
		}
		if (Quest.pendingReward != null && Quest.isCompleted()) {
			Dungeon.level.drop(Quest.pendingReward, pos);
			throwItems();
			Quest.pendingReward = null;
		}
		if (!Quest.isOld() && Quest.earnedShop() && fieldOfView != null && !fieldOfView[hero.pos]) {
			flee();
			return true;
		}
		if (!Quest.given && Dungeon.level.visited[pos]) {
			if (!seenBefore && Dungeon.level.heroFOV[pos]) {
				yell(Messages.get(this, "hey", Messages.titleCase(hero.name())));
				seenBefore = true;
			}
		} else {
			seenBefore = false;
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
		
		sprite.turnTo( pos, hero.pos );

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

		Hero visitor = Dungeon.hero;
		Level level = Dungeon.level;
		if (!Quest.isOld()) {
			if (!Quest.given()) {
				showConversation(() -> {
					if (Quest.isOld() || Quest.given()) return null;
					return new WndQuest(this, Messages.get(this, "quest_intro_1")) {
						@Override public void hide() {
							super.hide();
							if (!canContinueConversation(visitor, level) || Quest.isOld() || Quest.given()) return;
							Quest.given = true;
							Quest.completed = false;
							tell(Messages.get(Imp.this, "quest_intro_2"));
						}
					};
				});
			} else if (!Quest.isCompleted()) {
				tell(Messages.get(this, "quest_in_progress"));
			} else {
				tell(Messages.get(this, !Quest.earnedShop() ? "quest_completed_bad" : Quest.score < 4000 ? "quest_completed_good" : "quest_completed_great"));
			}
			return true;
		}

		if (Quest.given) {
			
			DwarfToken tokens = visitor.belongings.getItem(DwarfToken.class);
			if (Quest.hasRequiredTokens(tokens)) {
				Ring reward = Quest.reward;
				int tokenCount = tokens.quantity();
				showConversation(() -> Quest.isOld() && Quest.given() && !Quest.isCompleted()
						&& reward != null && Quest.reward == reward && visitor.belongings.contains(tokens)
						&& tokens.quantity() == tokenCount && Quest.hasRequiredTokens(tokens)
						? new WndImp(this, tokens) : null);
			} else {
				tell( Quest.alternative ?
						Messages.get(this, "monks_2", Messages.titleCase(hero.name()))
						: Messages.get(this, "golems_2", Messages.titleCase(hero.name())) );
				/*
				if(Dungeon.isChallenged(Challenges.RED_ENVELOPE)){
					Dungeon.level.drop(new DwarfToken().quantity(5),hero.pos).sprite.drop(hero.pos);
				}

				 */
			}
			
		} else {
			tell( Messages.get(this, "intro") + "\n\n" + (Quest.alternative ?
					Messages.get(this, "monks_1", Messages.titleCase(hero.name()))
					: Messages.get(this, "golems_1", Messages.titleCase(hero.name()))) );
			Quest.given = true;
			Quest.completed = false;
		}

		return true;
	}
	
	private void tell( String text ) {
		showConversation(() -> new WndQuest(this, text));
	}
	
	public void flee() {
		
		yell( Messages.get(this, "cya", Messages.titleCase(hero.name())) );
		
		destroy();
		sprite.die();
	}

	public static class Quest {
		
		private static boolean alternative;
		
		private static boolean spawned;
		private static boolean given;
		private static boolean completed;
		
		public static Ring reward;
		private static boolean oldQuest;
		public static com.shatteredpixel.shatteredpixeldungeon.items.Item pendingReward;
		public static ArrayList<com.shatteredpixel.shatteredpixeldungeon.items.Item> rewardOptions = new ArrayList<>();
		public static int hazardFreebies = 2;
		public static boolean mirrorUsed;
		private static int score;
		public static int mirrorPackageChoice;

		public static boolean isOld() { return oldQuest; }
		public static boolean given() { return given; }
		public static boolean hasRequiredTokens(DwarfToken tokens) {
			return tokens != null && tokens.quantity() >= (alternative ? 5 : 4);
		}
		public static int score() { return score; }

		static Runnable preserveGenerationState() {
			boolean oldAlternative = alternative, oldSpawned = spawned, oldGiven = given,
					oldCompleted = completed, wasOldQuest = oldQuest, oldMirrorUsed = mirrorUsed;
			int oldFreebies = hazardFreebies, oldScore = score, oldPackageChoice = mirrorPackageChoice;
			Ring oldReward = reward;
			Item oldPending = pendingReward;
			ArrayList<Item> oldOptions = rewardOptions;
			ArrayList<Item> options = new ArrayList<>(rewardOptions);
			return () -> {
				alternative = oldAlternative; spawned = oldSpawned; given = oldGiven;
				completed = oldCompleted; oldQuest = wasOldQuest; mirrorUsed = oldMirrorUsed;
				hazardFreebies = oldFreebies; score = oldScore; mirrorPackageChoice = oldPackageChoice;
				reward = oldReward; pendingReward = oldPending;
				rewardOptions = oldOptions;
				rewardOptions.clear(); rewardOptions.addAll(options);
			};
		}
		public static final int VAULT_SHOP_SCORE = 1000;

		public static boolean earnedShop() { return isCompleted() && (oldQuest || score >= VAULT_SHOP_SCORE); }

		public static boolean earnedCityShop() { return !oldQuest && earnedShop(); }

		public static void complete(int score) {
			if (completed || oldQuest) return;
			completed = true;
			Quest.score = score;
			Statistics.questScores[3] += score;
			Notes.removeAll(Notes.Landmark.IMP);
		}
		
		public static void reset() {
			spawned = false;
			given = false;
			completed = false;

			reward = null;
			pendingReward = null;
			oldQuest = false;
			alternative = false;
			rewardOptions.clear();
			hazardFreebies = 2;
			mirrorUsed = false;
			score = 0;
			mirrorPackageChoice = 0;
		}
		
		private static final String NODE		= "demon";
		
		private static final String ALTERNATIVE	= "alternative";
		private static final String SPAWNED		= "spawned";
		private static final String GIVEN		= "given";
		private static final String COMPLETED	= "completed";
		private static final String REWARD		= "reward";
		
		public static void storeInBundle( Bundle bundle ) {
			
			Bundle node = new Bundle();
			
			node.put( SPAWNED, spawned );
			//Persist the quest format even before its entrance has been generated.
			node.put("old_quest", oldQuest);
			
			if (spawned) {
				node.put("pending_reward", pendingReward);
				node.put("reward_options", rewardOptions);
				node.put("hazard_freebies", hazardFreebies);
				node.put("mirror_used", mirrorUsed);
				node.put("score", score);
				node.put("mirror_package_choice", mirrorPackageChoice);
				node.put( ALTERNATIVE, alternative );
				
				node.put( GIVEN, given );
				node.put( COMPLETED, completed );
				node.put( REWARD, reward );
			}
			
			bundle.put( NODE, node );
		}
		
		public static void restoreFromBundle( Bundle bundle ) {

			reset();
			Bundle node = bundle.getBundle( NODE );
			oldQuest = !node.contains("old_quest") || node.getBoolean("old_quest");
			
			if (!node.isNull() && (spawned = node.getBoolean( SPAWNED ))) {
				alternative = node.getBoolean(ALTERNATIVE);
				if (!oldQuest) {
					pendingReward = (com.shatteredpixel.shatteredpixeldungeon.items.Item) node.get("pending_reward");
					for (com.watabou.utils.Bundlable item : node.getCollection("reward_options"))
						if (item instanceof com.shatteredpixel.shatteredpixeldungeon.items.Item) rewardOptions.add((com.shatteredpixel.shatteredpixeldungeon.items.Item)item);
					hazardFreebies = node.contains("hazard_freebies") ? node.getInt("hazard_freebies") : 2;
					mirrorUsed = node.getBoolean("mirror_used");
					score = node.getInt("score");
					mirrorPackageChoice = node.getInt("mirror_package_choice");
				}
				
				given = node.getBoolean( GIVEN );
				completed = node.getBoolean( COMPLETED );
				reward = (Ring)node.get( REWARD );
			}
		}
		
		public static ArrayList<Room> spawnRoom( ArrayList<Room> rooms ) {
			return spawnRoom(rooms, null);
		}

		public static ArrayList<Room> spawnRoom(ArrayList<Room> rooms, Level level) {
			ContentPlan.Source planned = level == null || level.contentBuild == null ? null
					: level.contentBuild.floor.sources.stream().filter(source -> source.kind == ContentPlan.Kind.QUEST
					&& source.carrier == AmbitiousImpRoom.class).findFirst().orElse(null);
			if (level != null && level.contentBuild != null && planned == null) return rooms;
			if (planned == null && oldQuest) return rooms;
			if (planned != null && rooms.stream().noneMatch(room -> room.getClass() == AmbitiousImpRoom.class))
				throw new IllegalStateException("Missing planned imp room");
			QuestGenerationState activation = planned == null ? QuestGenerationState.select(AmbitiousImpRoom.class,
					Dungeon.depth, Dungeon.branch, spawned, 0, null,
					selected -> rooms.add(new AmbitiousImpRoom())) : null;
			if (planned != null || activation.spawn) {
				spawned = true;

				oldQuest = false;
				reward = null;
				pendingReward = null;
				completed = false;
				hazardFreebies = 2;
				score = 0;

				given = false;
				mirrorUsed = false;

				rewardOptions.clear();
				if (planned != null) {
					rewardOptions.addAll(level.contentBuild.take(planned));
					return rooms;
				}
				if (Dungeon.generationVersion >= GenerationPlan.SHARED_RULES_VERSION) {
					java.util.Random source = level == null ? null : level.itemGenerationRandom();
					Generator.State state = source == null ? null : Generator.snapshot();
					for (GenerationPlan.Drop drop : GenerationPlan.questRewards(
							AmbitiousImpRoom.class, GenerationPlan.Context.capture(), state, source)) {
						rewardOptions.add(drop.create());
					}
					if (state != null) Generator.restore(state);
					return rooms;
				}
				Item artif = Generator.randomArtifact();
				//generate a ring instead
				if (artif != null){
					((Artifact)artif.identify(false)).transferUpgrade(5);
				} else {
					artif = Generator.random(Generator.Category.RING);
					//we delay the ID on rings until the boss is defeated
					artif.level(Random.IntRange(2, 4));
				}
				rewardOptions.add(artif);

				Item ring;
				do {
					ring = Generator.random(Generator.Category.RING);
				} while (ring.getClass() == artif.getClass()); //rare cases of the same kind of ring twice
				//we delay the ID on rings until the boss is defeated
				ring.level(Random.IntRange(2, 4));
				rewardOptions.add(ring);

				if (Random.Int(2) == 0) {
					rewardOptions.add(prepareEquipment(((Weapon)Generator.random(Generator.Category.WEP_T5)).enchant(), Random.IntRange(2, 4)));
					rewardOptions.add(prepareEquipment(((Weapon)Generator.random(Generator.Category.MIS_T4)).enchant(), Random.IntRange(3, 5)));
				} else {
					rewardOptions.add(prepareEquipment(((Weapon)Generator.random(Generator.Category.MIS_T5)).enchant(), Random.IntRange(2, 4)));
					rewardOptions.add(prepareEquipment(((Weapon)Generator.random(Generator.Category.WEP_T4)).enchant(), Random.IntRange(3, 5)));
				}
				rewardOptions.add(prepareEquipment(new PlateArmor().inscribe(), Random.IntRange(2, 4)));
				Wand w = (Wand) Generator.random(Generator.Category.WAND);
				w.identify(false).level(Random.IntRange(2, 4));
				w.curCharges = w.maxCharges;
				rewardOptions.add(w);

				for (Item i : rewardOptions){
					i.cursed = false;
				}
			}

			return rooms;
		}

		private static Item prepareEquipment(Item item, int level) {
			item.identify(false);
			item.level(level);
			return item;
		}

		public static int spawnPosition(int width, int[] map, boolean[] passable,
				java.util.function.IntSupplier chooseCell, java.util.function.IntPredicate occupied) {
			if (width <= 0 || map == null || passable == null || map.length == 0
					|| map.length % width != 0 || map.length != passable.length
					|| chooseCell == null || occupied == null) {
				throw new IllegalArgumentException("A rectangular map, matching passability and placement callbacks are required");
			}
			int pos, tries = 30;
			do {
				pos = chooseCell.getAsInt();
				tries--;
			} while (pos == -1
					// Only the visibility preference expires; invalid or occupied cells still retry.
					|| (tries > 0 && map[pos] == Terrain.EMPTY_SP)
					|| occupied.test(pos)
					|| !passable[pos - width] || !passable[pos + 1]
					|| !passable[pos + width] || !passable[pos - 1]);
			return pos;
		}

		public static void spawn( CityLevel level ) {
			if (oldQuest && QuestGenerationState.select(Imp.class, Dungeon.depth,
					Dungeon.branch, spawned, 0, null).spawn) {

				Imp npc = new Imp();
				npc.pos = spawnPosition(level.width(), level.map, level.passable,
						() -> npc.pos = level.randomRespawnCell(npc),
						pos -> level.heaps.get(pos) != null || level.traps.get(pos) != null
								|| level.findMob(pos) != null);
				level.mobs.add( npc );
				
				spawned = true;

				//imp always spawns on an empty tile, for better visibility
				Level.set( npc.pos, Terrain.EMPTY, level);

				//always assigns monks on floor 17, golems on floor 19, and 50/50 between either on 18
				switch (Dungeon.depth){
					case 17: default:
						alternative = true;
						break;
					case 18:
						alternative = Random.Int(2) == 0;
						break;
					case 19:
						alternative = false;
						break;
				}
				
				given = false;
				
				if (Dungeon.generationVersion >= GenerationPlan.SHARED_RULES_VERSION) {
					java.util.Random source = level.itemGenerationRandom();
					Generator.State state = source == null ? null : Generator.snapshot();
					reward = (Ring) GenerationPlan.questRewards(Imp.class,
							GenerationPlan.Context.capture(), state, source).get(0).create();
					if (state != null) Generator.restore(state);
					return;
				}
				do {
					reward = (Ring)Generator.random( Generator.Category.RING );
				} while (reward.cursed);
				reward.upgrade( 2 );
				reward.cursed = true;
			}
		}
		
		public static void process( Mob mob ) {
			if (oldQuest && spawned && given && !completed && Dungeon.depth != 20) {
				if ((alternative && mob instanceof Monk) ||
					(!alternative && mob instanceof Golem)) {
					
					Dungeon.level.drop( new DwarfToken(), mob.pos ).sprite.drop();
				}
			}
		}
		
		public static void complete() {
			reward = null;
			completed = true;

			Statistics.questScores[3] = 4000;
			Notes.removeAll( Notes.Landmark.IMP );
		}
		
		public static boolean isCompleted() {
			return spawned && completed;
		}
	}
}
