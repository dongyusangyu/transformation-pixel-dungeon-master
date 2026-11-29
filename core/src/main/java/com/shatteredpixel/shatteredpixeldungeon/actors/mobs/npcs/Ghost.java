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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.FetidRat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GnollTrickster;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GreatCrab;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.GenerationPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.ContentPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.watabou.utils.Reflection;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.LeatherArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.MailArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.PlateArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ScaleArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ParchmentScrap;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.SewerLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GhostSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndQuest;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndSadGhost;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.List;

public class Ghost extends NPC {

	{
		spriteClass = GhostSprite.class;
		
		flying = true;

		WANDERING = new Wandering();
		state = WANDERING;

		//not actually large of course, but this makes the ghost stick to the exit room
		properties.add(Property.LARGE);
	}

	protected class Wandering extends Mob.Wandering{
		@Override
		protected int randomDestination() {
			int pos = super.randomDestination();
			//cannot wander onto heaps or the level exit
			if (Dungeon.level.heaps.get(pos) != null || pos == Dungeon.level.exit()){
				return -1;
			}
			return pos;
		}
	}

	@Override
	public Notes.Landmark landmark() {
		return Notes.Landmark.GHOST;
	}

	@Override
	protected boolean act() {
		if (Dungeon.hero.buff(AscensionChallenge.class) != null){
			die(null);
			Notes.remove( landmark() );
			return true;
		}
		return super.act();
	}

	@Override
	public int defenseSkill( Char enemy ) {
		return INFINITE_EVASION;
	}
	
	@Override
	public float speed() {
		return 0.5f * com.shatteredpixel.shatteredpixeldungeon.actors.buffs
				.SwampEntanglement.movementMultiplier(this);
	}
	
	@Override
	protected Char chooseEnemy() {
		return null;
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

	/**
	 * Teleports the ghost within the exit room instead of using a global destination.
	 * The ghost's LARGE property is a room-containment rule, not a reason to strand it.
	 */
	public boolean teleportWithinQuestArea() {
		if (!(Dungeon.level instanceof RegularLevel)) {
			return false;
		}

		RegularLevel level = (RegularLevel) Dungeon.level;
		Room homeRoom = level.room(Dungeon.level.exit());
		if (homeRoom == null) {
			return false;
		}

		ArrayList<Integer> candidates = new ArrayList<>();
		for (Point point : homeRoom.charPlaceablePoints(level)) {
			int cell = level.pointToCell(point);
			Char occupant = Actor.findChar(cell);
			if (cell != Dungeon.level.exit()
					&& Dungeon.level.passable[cell]
					&& !Dungeon.level.solid[cell]
					&& Dungeon.level.openSpace[cell]
					&& Dungeon.level.heaps.get(cell) == null
					&& (occupant == null || occupant == this)) {
				candidates.add(cell);
			}
		}

		return !candidates.isEmpty()
				&& ScrollOfTeleportation.teleportToLocation(this, Random.element(candidates));
	}
	
	@Override
	public boolean interact(Char c) {
		sprite.turnTo( pos, c.pos );
		
		Sample.INSTANCE.play( Assets.Sounds.GHOST );

		if (c != Dungeon.hero){
			return super.interact(c);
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
		
		int questType = Quest.type;
		if (Quest.given) {
			if (Quest.weapon != null) {
				if (Quest.processed) {
					Weapon weapon = Quest.weapon;
					Armor armor = Quest.armor;
					showConversation(() -> Quest.given && Quest.processed && Quest.type == questType
							&& Quest.weapon == weapon && Quest.armor == armor ? new WndSadGhost(this, questType) : null);
				} else {
					String reminder = questType == 2 ? "gnoll_2" : questType == 3 ? "crab_2" : "rat_2";
					showConversation(() -> Quest.given && !Quest.processed && Quest.weapon != null && Quest.type == questType
							? new WndQuest(this, Messages.get(this, reminder)) : null);
				}
			}
		} else {
			Mob questBoss;
			String txt_quest;

			switch (questType){
				case 1: default:
					questBoss = new FetidRat();
					txt_quest = Messages.get(this, "rat_1", Messages.titleCase(Dungeon.hero.name())); break;
				case 2:
					questBoss = new GnollTrickster();
					txt_quest = Messages.get(this, "gnoll_1", Messages.titleCase(Dungeon.hero.name())); break;
				case 3:
					questBoss = new GreatCrab();
					txt_quest = Messages.get(this, "crab_1", Messages.titleCase(Dungeon.hero.name())); break;
			}

			questBoss.pos = Dungeon.level.randomRespawnCell( questBoss );

			if (questBoss.pos != -1) {
				GameScene.add(questBoss);
				Quest.given = true;
				showConversation(() -> Quest.given && !Quest.processed && Quest.type == questType
						? new WndQuest(this, txt_quest) {
					@Override
					public void hide() {
						super.hide();
						Music.INSTANCE.fadeOut(1f, () -> {
							if (Dungeon.level != null) Dungeon.level.playLevelMusic();
						});
					}
				} : null);
			}

		}

		return true;
	}

	public static class Quest {
		
		private static boolean spawned;

		private static int type;

		private static boolean given;
		private static boolean processed;
		
		private static int depth;
		
		public static Weapon weapon;
		public static Armor armor;
		public static Weapon.Enchantment enchant;
		public static Armor.Glyph glyph;
		
		public static void reset() {
			spawned = false;
			
			weapon = null;
			armor = null;
			enchant = null;
			glyph = null;
		}
		
		private static final String NODE		= "sadGhost";

		/** Restores task fields after failed generation without deserializing reward items. */
		static Runnable preserveGenerationState() {
			boolean oldSpawned = spawned, oldGiven = given, oldProcessed = processed;
			int oldType = type, oldDepth = depth;
			Weapon oldWeapon = weapon;
			Armor oldArmor = armor;
			Weapon.Enchantment oldEnchant = enchant;
			Armor.Glyph oldGlyph = glyph;
			return () -> {
				spawned = oldSpawned; given = oldGiven; processed = oldProcessed;
				type = oldType; depth = oldDepth;
				weapon = oldWeapon; armor = oldArmor; enchant = oldEnchant; glyph = oldGlyph;
			};
		}
		
		private static final String SPAWNED		= "spawned";
		private static final String TYPE        = "type";
		private static final String GIVEN		= "given";
		private static final String PROCESSED	= "processed";
		private static final String DEPTH		= "depth";
		private static final String WEAPON		= "weapon";
		private static final String ARMOR		= "armor";
		private static final String ENCHANT		= "enchant";
		private static final String GLYPH		= "glyph";
		
		public static void storeInBundle( Bundle bundle ) {
			
			Bundle node = new Bundle();
			
			node.put( SPAWNED, spawned );
			
			if (spawned) {
				
				node.put( TYPE, type );
				
				node.put( GIVEN, given );
				node.put( DEPTH, depth );
				node.put( PROCESSED, processed );
				
				node.put( WEAPON, weapon );
				node.put( ARMOR, armor );

				if (enchant != null) {
					node.put(ENCHANT, enchant);
					node.put(GLYPH, glyph);
				}
			}
			
			bundle.put( NODE, node );
		}
		
		public static void restoreFromBundle( Bundle bundle ) {
			
			Bundle node = bundle.getBundle( NODE );

			if (!node.isNull() && (spawned = node.getBoolean( SPAWNED ))) {

				type = node.getInt(TYPE);
				given	= node.getBoolean( GIVEN );
				processed = node.getBoolean( PROCESSED );

				depth	= node.getInt( DEPTH );
				
				weapon	= (Weapon)node.get( WEAPON );
				armor	= (Armor)node.get( ARMOR );

				if (node.contains(ENCHANT)) {
					enchant = (Weapon.Enchantment) node.get(ENCHANT);
					glyph   = (Armor.Glyph) node.get(GLYPH);
				}
			} else {
				reset();
			}
		}
		
		public static int spawnPosition(Room room, int width, int exit, boolean[] solid,
				java.util.Random generator) {
			if (room == null || width <= 0 || solid == null || solid.length == 0
					|| solid.length % width != 0 || room.left < 0 || room.top < 0
					|| room.right >= width || room.bottom >= solid.length / width
					|| (long) room.right - room.left < 2 || (long) room.bottom - room.top < 2) {
				throw new IllegalArgumentException("A room interior within the solid grid is required");
			}
			java.util.Random previous = generator == null ? null : room.swapLayoutRandom(generator);
			try {
				int position;
				do {
					Point point = room.random();
					position = point.x + point.y * width;
				} while (position == -1 || solid[position] || position == exit);
				return position;
			} finally {
				if (generator != null) room.swapLayoutRandom(previous);
			}
		}

		public static void spawn( SewerLevel level, Room room ) {
			ContentPlan.Source planned = level.contentBuild == null ? null
					: level.contentBuild.floor.sources.stream().filter(source -> source.kind ==
					ContentPlan.Kind.QUEST && source.carrier == Ghost.class)
					.findFirst().orElse(null);
			if (level.contentBuild != null && planned == null) return;
			QuestGenerationState activation = planned == null ? QuestGenerationState.select(Ghost.class,
					Dungeon.depth, Dungeon.branch, spawned, type, null) : null;
			if (planned != null || activation.spawn) {
				
				Ghost ghost = new Ghost();
				ghost.pos = spawnPosition(room, level.width(), level.exit(), level.solid, null);
				level.mobs.add( ghost );
				
				spawned = true;
				//dungeon depth determines type of quest.
				//depth2=fetid rat, 3=gnoll trickster, 4=great crab
				type = planned == null ? activation.type : planned.taskType;
				
				given = false;
				processed = false;
				depth = Dungeon.depth;
				if (planned != null) {
					List<Item> rewards = level.contentBuild.take(planned);
					if (rewards.size() != 2) throw new IllegalStateException("Invalid planned ghost offers");
					weapon = (Weapon) rewards.get(0);
					armor = (Armor) rewards.get(1);
					Class<? extends Weapon.Enchantment> enchantType = planned.rewards.get(0).attributes.enchantment;
					Class<? extends Armor.Glyph> glyphType = planned.rewards.get(1).attributes.glyph;
					enchant = enchantType == null ? null : Reflection.newInstance(enchantType);
					glyph = glyphType == null ? null : Reflection.newInstance(glyphType);
					return;
				}

				if (Dungeon.generationVersion >= GenerationPlan.SHARED_RULES_VERSION) {
					java.util.Random source = level.itemGenerationRandom();
					Generator.State state = source == null ? null : Generator.snapshot();
					List<GenerationPlan.Drop> rewards = GenerationPlan.questRewards(Ghost.class,
							GenerationPlan.Context.capture(), state, source);
					if (state != null) Generator.restore(state);
					weapon = (Weapon) rewards.get(0).create();
					armor = (Armor) rewards.get(1).create();
					Class<? extends Weapon.Enchantment> enchantType = rewards.get(0).attributes.enchantment;
					Class<? extends Armor.Glyph> glyphType = rewards.get(1).attributes.glyph;
					enchant = enchantType == null ? null : Reflection.newInstance(enchantType);
					glyph = glyphType == null ? null : Reflection.newInstance(glyphType);
					return;
				}

				//50%:tier2, 30%:tier3, 15%:tier4, 5%:tier5
				switch (Random.chances(new float[]{0, 0, 10, 6, 3, 1})){
					default:
					case 2: armor = new LeatherArmor(); break;
					case 3: armor = new MailArmor();    break;
					case 4: armor = new ScaleArmor();   break;
					case 5: armor = new PlateArmor();   break;
				}
				//50%:tier2, 30%:tier3, 15%:tier4, 5%:tier5
				int wepTier = Random.chances(new float[]{0, 0, 10, 6, 3, 1});
				weapon = (Weapon) Generator.random(Generator.wepTiers[wepTier - 1]);

				//clear weapon's starting properties
				weapon.level(0);
				weapon.enchant(null);
				weapon.cursed = false;

				//50%:+0, 30%:+1, 15%:+2, 5%:+3
				float itemLevelRoll = Random.Float();
				int itemLevel;
				if (itemLevelRoll < 0.5f){
					itemLevel = 0;
				} else if (itemLevelRoll < 0.8f){
					itemLevel = 1;
				} else if (itemLevelRoll < 0.95f){
					itemLevel = 2;
				} else {
					itemLevel = 3;
				}
				weapon.upgrade(itemLevel);
				armor.upgrade(itemLevel);

				// 20% base chance to be enchanted, stored separately so status isn't revealed early
				//we generate first so that the outcome doesn't affect the number of RNG rolls
				enchant = Weapon.Enchantment.random();
				glyph = Armor.Glyph.random();

				float enchantRoll = Random.Float();
				if (enchantRoll > 0.2f * ParchmentScrap.enchantChanceMultiplier()){
					enchant = null;
					glyph = null;
				}

			}
		}
		
		public static void process() {
			if (spawned && given && !processed && (depth == Dungeon.depth)) {
				GLog.n( Messages.get(Ghost.class, "find_me") );
				Sample.INSTANCE.play( Assets.Sounds.GHOST );
				processed = true;
				Statistics.questScores[0] = 1000;

				Game.runOnRenderThread(new Callback() {
					@Override
					public void call() {
						Music.INSTANCE.fadeOut(1f, new Callback() {
							@Override
							public void call() {
								if (Dungeon.level != null) {
									Dungeon.level.playLevelMusic();
								}
							}
						});
					}
				});
			}
		}

		public static boolean active(){
			return spawned && given && !processed && depth == Dungeon.depth;
		}
		
		public static void complete() {
			spawned = true;
			given = true;
			processed = true;
			weapon = null;
			armor = null;
			enchant = null;
			glyph = null;
			
			Notes.remove( Notes.Landmark.GHOST );
		}

		public static boolean processed(){
			return spawned && processed;
		}
		
		public static boolean completed(){
			return processed() && weapon == null && armor == null;
		}
	}
}
