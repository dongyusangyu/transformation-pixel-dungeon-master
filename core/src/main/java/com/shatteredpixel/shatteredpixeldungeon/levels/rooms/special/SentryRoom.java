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

package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special;

import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Eye;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.effects.Beam;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.GenerationPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHaste;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.journal.Bestiary;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.EmptyRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Bundle;
import com.watabou.utils.Point;
import com.watabou.utils.Random;
import com.watabou.utils.Rect;

import java.util.function.IntConsumer;
import java.util.function.ObjIntConsumer;

public class SentryRoom extends SpecialRoom {

	@Override
	public int minWidth() { return 7; }
	public int minHeight() { return 7; }

	@Override
	public void paint(Level level) {
		Sentry[] sentry = new Sentry[1];
		paint(this, level.map, level.width(), null, cell -> {
			// Construction must precede the temporary EmptyRoom's size draw.
			sentry[0] = new Sentry();
			sentry[0].pos = cell;
		}, (range, dangerDist) -> {
			sentry[0].room = (EmptyRoom) range;
			sentry[0].initialChargeDelay = sentry[0].curChargeDelay = dangerDist / 3f + 0.1f;
			level.mobs.add(sentry[0]);
		},
				cell -> level.drop(level.contentBuild == null ? prize(level)
						: level.contentBuild.takeOne(this, 0), cell).type = Heap.Type.CHEST,
				() -> level.addItemToSpawn(level.contentBuild == null ? new PotionOfHaste()
						: level.contentBuild.takeOne(this, level.contentBuild.source(this).rewards.size() - 1)));
	}

	/** Publishes position, range/danger distance, treasure and haste without constructing an NPC. */
	public static void paint(Room room, int[] map, int width, java.util.Random generator,
			IntConsumer position, ObjIntConsumer<Room> publish, IntConsumer treasure, Runnable haste) {
		java.util.Random previous = generator == null ? null : room.swapLayoutRandom(generator);
		try {
			Painter.fill(map, width, room.left, room.top, room.width(), room.height(), Terrain.WALL);
			Painter.fill(map, width, room.left+1, room.top+1, room.width()-2, room.height()-2, Terrain.EMPTY_SP);

			Door entrance = room instanceof SpecialRoom ? ((SpecialRoom) room).entrance()
					: room.connected.values().iterator().next();

			Point center;
			do {
				center = room.center();
			} while (center.x == entrance.x || center.y == entrance.y);

			Point sentryPos = new Point();
			Point treasurePos = new Point();

			//length of dangerous path from entrance to treasure and back
			int dangerDist = 0;

			//determine position of sentry, treasure, and paint safe tiles / statues
			if (entrance.x == room.left){
				sentryPos.set(room.right-1, center.y);
				Painter.fill(map, width, room.left+1, room.top+1, 1, room.height()-2, Terrain.EMPTY);
				if (entrance.y > center.y){
					treasurePos.set(room.left+1, (room.top + 1 + center.y)/2);
					Painter.fill(map, width, room.left+1, room.top+1, 2, center.y-room.top-1, Terrain.EMPTY);
				} else {
					treasurePos.set(room.left+1, (room.bottom + center.y)/2);
					Painter.fill(map, width, room.left+1, center.y+1, 2, room.bottom-center.y-1, Terrain.EMPTY);
				}
				for (int x = room.right-3; x > room.left; x--){
					if (map[x + (center.y * width)] == Terrain.EMPTY_SP){
						map[x + center.y * width] = Terrain.STATUE_SP;
					} else {
						map[x + center.y * width] = Terrain.STATUE;
					}
				}
				dangerDist = 2*(room.width()-5);
			} else if (entrance.x == room.right){
				sentryPos.set(room.left+1, center.y);
				Painter.fill(map, width, room.right-1, room.top+1, 1, room.height()-2, Terrain.EMPTY);
				if (entrance.y > center.y){
					treasurePos.set(room.right-1, (room.top + 1 + center.y)/2);
					Painter.fill(map, width, room.right-2, room.top+1, 2, center.y-room.top-1, Terrain.EMPTY);
				} else {
					treasurePos.set(room.right-1, (room.bottom + 1 + center.y)/2);
					Painter.fill(map, width, room.right-2, center.y+1, 2, room.bottom-center.y-1, Terrain.EMPTY);
				}
				for (int x = room.left+3; x < room.right; x++){
					if (map[x + (center.y * width)] == Terrain.EMPTY_SP){
						map[x + center.y * width] = Terrain.STATUE_SP;
					} else {
						map[x + center.y * width] = Terrain.STATUE;
					}
				}
				dangerDist = 2*(room.width()-5);
			} else if (entrance.y == room.top){
				sentryPos.set(center.x, room.bottom-1);
				Painter.fill(map, width, room.left+1, room.top+1, room.width()-2, 1, Terrain.EMPTY);
				if (entrance.x > center.x){
					treasurePos.set((room.left + 1 + center.x)/2, room.top+1);
					Painter.fill(map, width, room.left+1, room.top+1, center.x-room.left-1, 2, Terrain.EMPTY);
				} else {
					treasurePos.set((room.right + center.x)/2, room.top+1);
					Painter.fill(map, width, center.x+1, room.top+1, room.right - center.x-1, 2, Terrain.EMPTY);
				}
				for (int y = room.bottom-3; y > room.top; y--){
					if (map[center.x + (y * width)] == Terrain.EMPTY_SP){
						map[center.x + y * width] = Terrain.STATUE_SP;
					} else {
						map[center.x + y * width] = Terrain.STATUE;
					}
				}
				dangerDist = 2*(room.height()-5);
			} else  if (entrance.y == room.bottom){
				sentryPos.set(center.x, room.top+1);
				Painter.fill(map, width, room.left+1, room.bottom-1, room.width()-2, 1, Terrain.EMPTY);
				if (entrance.x > center.x){
					treasurePos.set((room.left + 1 + center.x)/2, room.bottom-1);
					Painter.fill(map, width, room.left+1, room.bottom-2, center.x-room.left-1, 2, Terrain.EMPTY);
				} else {
					treasurePos.set((room.right + center.x)/2, room.bottom-1);
					Painter.fill(map, width, center.x+1, room.bottom-2, room.right - center.x-1, 2, Terrain.EMPTY);
				}
				for (int y = room.top+3; y < room.bottom; y++){
					if (map[center.x + (y * width)] == Terrain.EMPTY_SP){
						map[center.x + y * width] = Terrain.STATUE_SP;
					} else {
						map[center.x + y * width] = Terrain.STATUE;
					}
				}
				dangerDist = 2*(room.height()-5);
			}

			map[sentryPos.x + sentryPos.y * width] = Terrain.PEDESTAL;
			position.accept(sentryPos.x + sentryPos.y * width);
			// Keep the constructor draw on the caller stack when no local source is supplied.
			Room range = generator == null ? new EmptyRoom() : StandardRoom.forLayout(EmptyRoom.class,
					StandardRoom.selectSize(EmptyRoom.class, 0, 2, generator), false);
			if (generator != null) range.swapLayoutRandom(generator);
			range.set((Rect)room);
			publish.accept(range, dangerDist);

			map[treasurePos.x + treasurePos.y * width] = Terrain.PEDESTAL;
			treasure.accept(treasurePos.x + treasurePos.y * width);

			haste.run();

			entrance.set( Door.Type.REGULAR );
		} finally {
			if (generator != null) room.swapLayoutRandom(previous);
		}
	}

	private static Item prize(Level level ) {
		if (Dungeon.generationVersion >= 4) {
			java.util.Random source = level.itemGenerationRandom();
			Generator.State state = source == null ? null : Generator.snapshot();
			Item reward = GenerationPlan.roomPrize(SentryRoom.class, GenerationPlan.Context.capture(),
					level::findPrizeItem, GenerationPlan.Drop::create, state, source);
			if (state != null) Generator.restore(state);
			return reward;
		}

		Item prize;

		//50% chance for prize item
		if (Random.Int(2) == 0){
			prize = level.findPrizeItem();
			if (prize != null)
				return prize;
		}

		//1 floor set higher in probability, never cursed
		switch (Random.Int(5)){
			case 0: case 1: default:
				prize = Generator.randomWeapon((Dungeon.depth / 5) + 1);
				if (((Weapon)prize).hasCurseEnchant()){
					((Weapon) prize).enchant(null);
				}
				break;
			case 2:
				prize = Generator.randomMissile((Dungeon.depth / 5) + 1);
				if (((Weapon)prize).hasCurseEnchant()){
					((Weapon) prize).enchant(null);
				}
				break;
			case 3: case 4:
				prize = Generator.randomArmor((Dungeon.depth / 5) + 1);
				if (((Armor)prize).hasCurseGlyph()){
					((Armor) prize).inscribe(null);
				}
				break;
		}
		prize.cursed = false;
		prize.cursedKnown = true;

		//33% chance for an extra update.
		if (Random.Int(3) == 0){
			prize.upgrade();
		}

		return prize;
	}

	public static class Sentry extends NPC {

		{
			spriteClass = SentrySprite.class;

			properties.add(Property.IMMOVABLE);
		}

		private float initialChargeDelay;
		private float curChargeDelay;

		private EmptyRoom room;

		public boolean guardsFloor(Level level, int cell) {
			return room != null && cell >= 0 && cell < level.length()
					&& level.map[cell] == Terrain.EMPTY_SP && room.inside(level.cellToPoint(cell));
		}

		@Override
		protected boolean act() {
			if (Dungeon.level.heroFOV[pos]){
				Bestiary.setSeen(getClass());
			}

			if (fieldOfView == null || fieldOfView.length != Dungeon.level.length()){
				fieldOfView = new boolean[Dungeon.level.length()];
			}
			Dungeon.level.updateFieldOfView( this, fieldOfView );

			if (properties().contains(Property.IMMOVABLE)){
				throwItems();
			}

			Hero hero = Dungeon.hero;
			if (hero != null){
				float heroCooldown = hero.cooldown();
				if (fieldOfView[hero.pos]
						&& guardsFloor(Dungeon.level, hero.pos)
						&& !hero.belongings.lostInventory()){

					if (curChargeDelay > 0.001f){ //helps prevent rounding errors
						if (curChargeDelay == initialChargeDelay) {
							if (sprite instanceof SentrySprite) {
								((SentrySprite) sprite).charge();
							}
						}
						curChargeDelay -= heroCooldown;
						//pity mechanic so mistaps don't get people instakilled
						if (heroCooldown >= 0.34f){
							hero.interrupt();
						}
					}

					if (curChargeDelay <= .001f){
						curChargeDelay = 1f;
						if (sprite != null) {
							sprite.zap(hero.pos);
						}
						if (sprite instanceof SentrySprite) {
							((SentrySprite) sprite).charge();
						}
					}

					spend(heroCooldown);
					return true;

				} else {
					curChargeDelay = initialChargeDelay;
					if (sprite != null) {
						sprite.idle();
					}
				}

				spend(heroCooldown);
			} else {
				spend(1f);
			}
			return true;
		}

		public void onZapComplete(){
			Hero hero = Dungeon.hero;
			if (hero == null) {
				return;
			}
				if (hit(this, hero, DamageTag.MAGICAL)) {
				hero.damage(Random.NormalIntRange(2 + Dungeon.scalingDepth() / 2, 4 + Dungeon.scalingDepth()), new Eye.DeathGaze(), DamageTag.MAGICAL);
				if (!hero.isAlive()) {
					Badges.validateDeathFromEnemyMagic();
					Dungeon.fail(this);
					GLog.n(Messages.capitalize(Messages.get(Char.class, "kill", name())));
				}
			} else {
				hero.sprite.showStatus( CharSprite.NEUTRAL,  hero.defenseVerb() );
			}
		}

		@Override
		public int attackSkill(Char target) {
			return 20 + Dungeon.scalingDepth() * 2;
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
			return false;
		}

		@Override
		public boolean reset() {
			return true;
		}

		@Override
		public boolean interact(Char c) {
			return true;
		}

		private static final String INITIAL_DELAY = "initial_delay";
		private static final String CUR_DELAY = "cur_delay";
		private static final String ROOM = "room";

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(INITIAL_DELAY, initialChargeDelay);
			bundle.put(CUR_DELAY, curChargeDelay);
			bundle.put(ROOM, room);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			initialChargeDelay = bundle.getFloat(INITIAL_DELAY);
			curChargeDelay = bundle.getFloat(CUR_DELAY);
			room = (EmptyRoom) bundle.get(ROOM);
		}
	}

	public static class SentrySprite extends MobSprite {

		private final Animation charging;
		private Emitter chargeParticles;

		public SentrySprite(){
			texture( Assets.Sprites.RED_SENTRY );

			idle = new Animation(1, true);
			idle.frames(texture.uvRect(0, 0, 8, 15));

			run = idle.clone();
			attack = idle.clone();
			charging = idle.clone();
			die = idle.clone();
			zap = idle.clone();

			play( idle );
		}

		@Override
		public void zap( int pos ) {
			idle();
			flash();
			emitter().burst(MagicMissile.WardParticle.UP, 2);
			if (Actor.findChar(pos) != null){
				parent.add(new Beam.DeathRay(center(), Actor.findChar(pos).sprite.center()));
			} else {
				parent.add(new Beam.DeathRay(center(), DungeonTilemap.raisedTileCenterToWorld(pos)));
			}
			((Sentry)ch).onZapComplete();
		}

		@Override
		public void link(Char ch) {
			super.link(ch);

			chargeParticles = centerEmitter();
			chargeParticles.autoKill = false;
			chargeParticles.pour(MagicMissile.MagicParticle.ATTRACTING, 0.05f);
			chargeParticles.on = false;

			if (((Sentry)ch).curChargeDelay != ((Sentry) ch).initialChargeDelay){
				play(charging);
			}
		}

		@Override
		public void die() {
			super.die();
			if (chargeParticles != null){
				chargeParticles.on = false;
			}
		}

		@Override
		public void kill() {
			super.kill();
			if (chargeParticles != null){
				chargeParticles.killAndErase();
			}
		}

		public void charge(){
			play(charging);
			if (visible) Sample.INSTANCE.play( Assets.Sounds.CHARGEUP );
		}

		@Override
		public void play(Animation anim) {
			if (chargeParticles != null) chargeParticles.on = anim == charging;
			super.play(anim);
		}

		private float baseY = Float.NaN;

		@Override
		public void place(int cell) {
			super.place(cell);
			baseY = y;
		}

		@Override
		public void turnTo(int from, int to) {
			//do nothing
		}

		@Override
		public void update() {
			super.update();
			if (chargeParticles != null){
				chargeParticles.pos( center() );
				chargeParticles.visible = visible;
			}

			if (!paused){
				if (Float.isNaN(baseY)) baseY = y;
				y = baseY + (float) Math.sin(Game.timeTotal);
				shadowOffset = 0.25f - 0.8f*(float) Math.sin(Game.timeTotal);
			}
		}

	}

}
