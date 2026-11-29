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

package com.shatteredpixel.shatteredpixeldungeon.levels.painters;

import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TrapMechanism;
import com.shatteredpixel.shatteredpixeldungeon.journal.Document;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Patch;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.connection.ConnectionRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.AlarmTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.BlazingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.BurningTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ChillingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ConfusionTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.CorrosionTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.CursingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.DisarmingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.DisintegrationTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.DistortionTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ExplosiveTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.FlashingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.FlockTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.FrostTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GatewayTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GeyserTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GrimTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GrippingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GuardianTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.OozeTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.PitfallTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.PoisonDartTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.RockfallTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ShockingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.StormTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.SummoningTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.TeleportationTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ToxicTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.WarpingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.WeakeningTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.WornDartTrap;
import com.watabou.noosa.Game;
import com.watabou.utils.Graph;
import com.watabou.utils.Point;
import com.watabou.utils.Random;
import com.watabou.utils.Rect;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.AbstractMap;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.IntPredicate;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public abstract class RegularPainter extends Painter {
	
	private float waterFill = 0f;
	private int waterSmoothness;
	
	public RegularPainter setWater(float fill, int smoothness){
		waterFill = fill;
		if(Dungeon.isChallenged(Challenges.NO_HERBALISM) && Dungeon.isChallenged(Challenges.EXTREME_ENVIRONMENT)){
			waterFill *= 2/3;
		}
		waterSmoothness = smoothness;
		return this;
	}
	
	private float grassFill = 0f;
	private int grassSmoothness;
	
	public RegularPainter setGrass(float fill, int smoothness){
		grassFill = fill;
		if(Dungeon.isChallenged(Challenges.NO_HERBALISM) && Dungeon.isChallenged(Challenges.EXTREME_ENVIRONMENT)){
			grassFill *= 2/3;
		}
		grassSmoothness = smoothness;
		return this;
	}
	
	private int nTraps = 0;
	private Class<? extends Trap>[] trapClasses;
	private float[] trapChances;

	private static final Class<?>[] RANDOM_MODE_TRAP_CLASSES = new Class<?>[]{
			WornDartTrap.class, ChillingTrap.class, ShockingTrap.class, ToxicTrap.class,
			AlarmTrap.class, OozeTrap.class, ConfusionTrap.class, FlockTrap.class,
			SummoningTrap.class, TeleportationTrap.class, GatewayTrap.class,
			BurningTrap.class, GrippingTrap.class, PoisonDartTrap.class, RockfallTrap.class,
			FlashingTrap.class, GuardianTrap.class, WeakeningTrap.class,
			DisarmingTrap.class, WarpingTrap.class, CursingTrap.class,
			FrostTrap.class, StormTrap.class, CorrosionTrap.class, BlazingTrap.class,
			DisintegrationTrap.class, GrimTrap.class, PitfallTrap.class, DistortionTrap.class,
			GeyserTrap.class
	};
	private static final float[] RANDOM_MODE_TRAP_CHANCES = new float[RANDOM_MODE_TRAP_CLASSES.length];
	static {
		for (int i = 0; i < RANDOM_MODE_TRAP_CHANCES.length; i++) {
			RANDOM_MODE_TRAP_CHANCES[i] = 1;
		}
	}
	
	public RegularPainter setTraps(int num, Class<?>[] classes, float[] chances){
		return setTraps(num, classes, chances, Dungeon.hero != null && Dungeon.hero.randomMode);
	}

	public RegularPainter setTraps(int num, Class<?>[] classes, float[] chances, boolean randomMode){
		nTraps = num;
		if (randomMode) {
			trapClasses = (Class<? extends Trap>[]) RANDOM_MODE_TRAP_CLASSES;
			trapChances = RANDOM_MODE_TRAP_CHANCES;
		} else {
			trapClasses = (Class<? extends Trap>[]) classes;
			trapChances = chances;
		}
		return this;
	}

	protected int padding(Level level){
		return level.feeling == Level.Feeling.CHASM ? 2 : 1;
	}
	
	@Override
	public boolean paint(Level level, ArrayList<Room> rooms) {
		
		//painter can be used without rooms
		if (rooms != null) {
			
			Point size = prepareRooms(rooms, padding(level));
			level.setSize(size.x, size.y);
		} else {
			//check if the level's size was already initialized by something else
			if (level.length() == 0) return false;
			
			//easier than checking for null everywhere
			rooms = new ArrayList<>();
		}
		
		ArrayList<Room> paintingRooms = rooms;
		return paint(rooms, null, r -> r.paint(level), r ->
				Game.reportException(new RuntimeException("Painting a room with no connections! Room:" + r.getClass().getSimpleName() + " Seed:" + Dungeon.seed + " Depth:" + Dungeon.depth)),
				() -> paintDoors(level, paintingRooms),
				random -> { if (waterFill > 0f) paintWater(level, paintingRooms); },
				random -> { if (grassFill > 0f) paintGrass(level, paintingRooms); },
				random -> { if (nTraps > 0) paintTraps(level, paintingRooms); },
				random -> decorate(level, paintingRooms));
	}

	protected abstract void decorate(Level level, ArrayList<Room> rooms);

	/** The explicit path owns a child stream; the live path retains virtual methods and the RNG stack. */
	public static boolean paint(ArrayList<Room> rooms, java.util.Random common,
			Consumer<Room> contents, Consumer<Room> disconnected, Runnable doors,
			Consumer<java.util.Random> water, Consumer<java.util.Random> grass,
			Consumer<java.util.Random> traps, Consumer<java.util.Random> decoration) {
		if (doors == null || water == null || grass == null || traps == null || decoration == null) {
			throw new IllegalArgumentException("Painting phases must not be null");
		}
		if (!paint(rooms, common, contents, disconnected)) return false;
		doors.run();
		java.util.Random child;
		if (common == null) {
			Random.pushGenerator(Random.Long());
			child = null;
		} else {
			child = Random.seeded(common.nextLong());
		}
		try {
			water.accept(child);
			grass.accept(child);
			traps.accept(child);
			decoration.accept(child);
		} finally {
			if (common == null) Random.popGenerator();
		}
		return true;
	}

	/** Shares the interleaved door/content schedule without requiring a live level. */
	public static boolean paint(ArrayList<Room> rooms, java.util.Random generator,
			Consumer<Room> contents, Consumer<Room> disconnected) {
		if (rooms == null || contents == null || disconnected == null || rooms.contains(null)) {
			throw new IllegalArgumentException("Rooms and painting callbacks must not be null");
		}
		Random.shuffle(rooms, generator);
		for (Room room : rooms.toArray(new Room[0])) {
			if (room.connected.isEmpty()) {
				disconnected.accept(room);
				if (room instanceof SpecialRoom) return false;
			}
			placeDoors(room, generator);
			java.util.Random previous = generator == null ? null : room.swapLayoutRandom(generator);
			try {
				contents.accept(room);
			} finally {
				if (generator != null) room.swapLayoutRandom(previous);
			}
		}
		return true;
	}
	
	/** Normalizes the layout in place, without allocating a level or changing room order. */
	public static Point prepareRooms(ArrayList<Room> rooms, int padding) {
		int leftMost = Integer.MAX_VALUE, topMost = Integer.MAX_VALUE;
		for (Room room : rooms) {
			if (room.left < leftMost) leftMost = room.left;
			if (room.top < topMost) topMost = room.top;
		}
		leftMost -= padding;
		topMost -= padding;
		int rightMost = 0, bottomMost = 0;
		for (Room room : rooms) {
			room.shift(-leftMost, -topMost);
			if (room.right > rightMost) rightMost = room.right;
			if (room.bottom > bottomMost) bottomMost = room.bottom;
		}
		return new Point(rightMost + padding + 1, bottomMost + padding + 1);
	}

	/** Called per room immediately before its contents, preserving painting-time RNG order. */
	public static void placeDoors(Room r, java.util.Random generator) {
		java.util.Random previous = generator == null ? null : r.swapLayoutRandom(generator);
		try {
			for (Room n : r.connected.keySet()) {
				java.util.Random neighborPrevious = generator == null || n == r ? null : n.swapLayoutRandom(generator);
				try {
					Room.Door door = r.connected.get( n );
					if (door == null) {
						Rect i = r.intersect( n );
						ArrayList<Point> doorSpots = new ArrayList<>();
						for (Point p : i.getPoints()){
							if (r.canConnect(p) && n.canConnect(p))
								doorSpots.add(p);
						}
						if (doorSpots.isEmpty()){
							ShatteredPixelDungeon.reportException(
									new RuntimeException("Could not place a door! " +
											"r=" + r.getClass().getSimpleName() +
											" n=" + n.getClass().getSimpleName()));
							continue;
						}
						door = new Room.Door(Random.element(doorSpots, generator));
						r.connected.put( n, door );
						n.connected.put( r, door );
					}
				} finally {
					if (generator != null && n != r) n.swapLayoutRandom(neighborPrevious);
				}
			}
		} finally {
			if (generator != null) r.swapLayoutRandom(previous);
		}
	}
	
	public float hiddenDoorChance(Level l) {
		return hiddenDoorChance(Dungeon.depth, l.feeling == Level.Feeling.SECRETS,
				Dungeon.hero == null ? 0 : Dungeon.hero.pointsNegative(Talent.NO_DOOR));
	}

	public static float hiddenDoorChance(int depth, boolean secrets, int noDoorPoints) {
		float hiddenDoorChance = 0;
		if (depth > 1){
			//chance for a hidden door scales from 2/20 on floor 2 to 20/20 on floor 20
			hiddenDoorChance = Math.min(1f, depth / 20f);
		}
		if (secrets){
			//pull the value of extra secret doors toward 50% on secrets level feel
			hiddenDoorChance = (0.5f + hiddenDoorChance)/2f;
		}

		//门都没有只调整普通门转为隐藏门的概率；不要额外消耗随机数，
		//也不要影响后续的房间连通性校验。
		if (noDoorPoints == 2) {
			hiddenDoorChance *= 2f;
		} else if (noDoorPoints == 1) {
			hiddenDoorChance *= 1.5f;
		}
		hiddenDoorChance = Math.min(1f, hiddenDoorChance);
		return hiddenDoorChance;
	}

	protected void paintDoors( Level l, ArrayList<Room> rooms ) {
		boolean hideEntrance = (Dungeon.depth == 1 && SPDSettings.intro())
				|| (Dungeon.depth == 2 && !Document.ADVENTURERS_GUIDE.isPageFound(Document.GUIDE_SEARCHING));
		paintDoors(l.map, l.width(), Dungeon.depth, l.tunnelTile(), l.feeling == Level.Feeling.SECRETS,
				hiddenDoorChance(l), hideEntrance, rooms, null);
	}

	/** Rooms must already contain their painted contents and shared door objects. */
	public void paintDoors(int[] map, int width, int depth, int tunnelTile, boolean secrets,
			float hiddenDoorChance, boolean hideEntrance, ArrayList<Room> rooms, java.util.Random generator) {
		HashMap<Room, Room> roomMerges = new HashMap<>();

		for (Room r : rooms) {
			for (Room n : r.connected.keySet()) {

				//normal sized rooms can be merged at most once. Large and Giant rooms can be merged many times
				if (roomMerges.get(r) == n || roomMerges.get(n) == r){
					continue;
				} else if (!roomMerges.containsKey(r) && !roomMerges.containsKey(n) &&
						mergeRooms(map, width, depth, r, n, r.connected.get(n), Terrain.EMPTY, generator)) {
					if (((StandardRoom) r).sizeCat == StandardRoom.SizeCategory.NORMAL) roomMerges.put(r, n);
					if (((StandardRoom) n).sizeCat == StandardRoom.SizeCategory.NORMAL) roomMerges.put(n, r);
					continue;
				}
				
				Room.Door d = r.connected.get(n);
				int door = d.x + d.y * width;
				
				if (d.type == Room.Door.Type.REGULAR){
					if (Random.Float(generator) < hiddenDoorChance) {
						d.type = Room.Door.Type.HIDDEN;
						//all standard rooms must have an unbroken path to all other standard rooms
						if (!secrets){
							Graph.buildDistanceMap(rooms, r);
							if (n.distance == Integer.MAX_VALUE){
								d.type = Room.Door.Type.UNLOCKED;
							}
						//on a secrets level, rooms just have to not be totally isolated
						} else {
							int roomsInGraph = 0;
							Graph.buildDistanceMap(rooms, r);
							for (Room rDest : rooms){
								if (rDest.distance != Integer.MAX_VALUE
										&& !ConnectionRoom.class.isAssignableFrom(rDest.layoutType())){
									roomsInGraph++;
								}
							}
							if (roomsInGraph < 2){
								d.type = Room.Door.Type.UNLOCKED;
							} else {
								roomsInGraph = 0;
								Graph.buildDistanceMap(rooms, n);
								for (Room nDest : rooms){
									if (nDest.distance != Integer.MAX_VALUE
												&& !ConnectionRoom.class.isAssignableFrom(nDest.layoutType())){
										roomsInGraph++;
									}
								}
								if (roomsInGraph < 2){
									d.type = Room.Door.Type.UNLOCKED;
								}
							}
						}
						Graph.buildDistanceMap(rooms, r);
						//don't hide if it would make this room only accessible by hidden doors
						//unless we're on a secrets depth
						if (!secrets && n.distance == Integer.MAX_VALUE){
							d.type = Room.Door.Type.UNLOCKED;
						}
					} else {
						d.type = Room.Door.Type.UNLOCKED;
					}

					//entrance doors on floor 1 are hidden during tutorial
					//entrance doors on floor 2 are hidden if the player hasn't picked up 2nd guidebook page
					if (r.isEntrance() || n.isEntrance()){
						if (hideEntrance) {
							d.type = Room.Door.Type.HIDDEN;
						}
					}
				}
				
				switch (d.type) {
					case EMPTY:
						map[door] = Terrain.EMPTY;
						break;
					case TUNNEL:
						map[door] = tunnelTile;
						break;
					case WATER:
						map[door] = Terrain.WATER;
						break;
					case UNLOCKED:
						map[door] = Terrain.DOOR;
						break;
					case HIDDEN:
						map[door] = Terrain.SECRET_DOOR;
						break;
					case BARRICADE:
						map[door] = Terrain.BARRICADE;
						break;
					case LOCKED:
						map[door] = Terrain.LOCKED_DOOR;
						break;
					case CRYSTAL:
						map[door] = Terrain.CRYSTAL_DOOR;
						break;
					case WALL:
						map[door] = Terrain.WALL;
						break;
				}
			}
		}
	}

	protected boolean mergeRooms( Level l, Room r, Room n, Point start, int mergeTerrain){
		return mergeRooms(l.map, l.width(), Dungeon.depth, r, n, start, mergeTerrain, null);
	}

	public static boolean mergeRooms(int[] map, int width, int depth, Room r, Room n,
			Point start, int mergeTerrain, java.util.Random generator){
		java.util.Random previousR = generator == null ? null : r.swapLayoutRandom(generator);
		java.util.Random previousN = generator == null ? null : n.swapLayoutRandom(generator);
		try {
			Rect intersect = r.intersect( n );
			if (intersect.left == intersect.right) {

				Rect merge = new Rect();
				merge.left = merge.right = intersect.left;
				merge.top = merge.bottom = start != null ? start.y : intersect.center(generator).y;

				Point p = new Point(merge.left, merge.top);
				while(merge.top > intersect.top && n.canMerge(map, width, depth, r, p, mergeTerrain) && r.canMerge(map, width, depth, n, p, mergeTerrain)) {
					merge.top--;
					p.y--;
				}
				p.y = merge.bottom;
				while(merge.bottom < intersect.bottom && n.canMerge(map, width, depth, r, p, mergeTerrain) && r.canMerge(map, width, depth, n, p, mergeTerrain)) {
					merge.bottom++;
					p.y++;
				}

				if (merge.height() >= 3) {
					r.merge(map, width, n, new Rect(merge.left, merge.top + 1, merge.left+1, merge.bottom), mergeTerrain);
					return true;
				} else {
					return false;
				}

			} else if (intersect.top == intersect.bottom) {

				Rect merge = new Rect();
				merge.left = merge.right = start != null ? start.x : intersect.center(generator).x;
				merge.top = merge.bottom = intersect.top;

				Point p = new Point(merge.left, merge.top);
				while(merge.left > intersect.left && n.canMerge(map, width, depth, r, p, mergeTerrain) && r.canMerge(map, width, depth, n, p, mergeTerrain)) {
					merge.left--;
					p.x--;
				}
				p.x = merge.right;
				while(merge.right < intersect.right && n.canMerge(map, width, depth, r, p, mergeTerrain) && r.canMerge(map, width, depth, n, p, mergeTerrain)) {
					merge.right++;
					p.x++;
				}

				if (merge.width() >= 3) {
					r.merge(map, width, n, new Rect(merge.left + 1, merge.top, merge.right, merge.top+1), mergeTerrain);
					return true;
				} else {
					return false;
				}
			} else {
				return false;
			}
		} finally {
			if (generator != null) {
				n.swapLayoutRandom(previousN);
				r.swapLayoutRandom(previousR);
			}
		}
	}
	
	protected void paintWater( Level l, ArrayList<Room> rooms ){
		paintWater(l.map, l.width(), l.height(), rooms, waterFill, waterSmoothness, null);
	}

	public static void paintWater(int[] map, int width, int height, ArrayList<Room> rooms,
			float fill, int smoothness, java.util.Random generator) {
		boolean[] lake = Patch.generate(width, height, fill, smoothness, true, generator);
		
		if (!rooms.isEmpty()){
			for (Room r : rooms){
				java.util.Random previous = generator == null ? null : r.swapLayoutRandom(generator);
				try {
					for (Point p : r.waterPlaceablePoints()){
						int i = p.x + p.y * width;
						if (lake[i] && map[i] == Terrain.EMPTY){
							map[i] = Terrain.WATER;
						}
					}
				} finally {
					if (generator != null) r.swapLayoutRandom(previous);
				}
			}
		} else {
			for (int i = 0; i < width * height; i ++) {
				if (lake[i] && map[i] == Terrain.EMPTY){
					map[i] = Terrain.WATER;
				}
			}
		}
		
	}
	
	protected void paintGrass( Level l, ArrayList<Room> rooms ) {
		paintGrass(l.map, l.width(), l.height(), rooms, grassFill, grassSmoothness,
				cell -> l.heaps.get(cell) != null || l.findMob(cell) != null, null);
	}

	public static void paintGrass(int[] map, int width, int height, ArrayList<Room> rooms,
			float fill, int smoothness, IntPredicate occupied, java.util.Random generator) {
		boolean[] grass = Patch.generate(width, height, fill, smoothness, true, generator);
		
		ArrayList<Integer> grassCells = new ArrayList<>();
		
		if (!rooms.isEmpty()){
			for (Room r : rooms){
				java.util.Random previous = generator == null ? null : r.swapLayoutRandom(generator);
				try {
					for (Point p : r.grassPlaceablePoints()){
						int i = p.x + p.y * width;
						if (grass[i] && map[i] == Terrain.EMPTY){
							grassCells.add(i);
						}
					}
				} finally {
					if (generator != null) r.swapLayoutRandom(previous);
				}
			}
		} else {
			for (int i = 0; i < width * height; i ++) {
				if (grass[i] && map[i] == Terrain.EMPTY){
					grassCells.add(i);
				}
			}
		}
		
		//Adds chaos to grass height distribution. Ratio of high grass depends on fill and smoothing
		//Full range is 8.3% to 75%, but most commonly (20% fill with 3 smoothing) is around 60%
		//low smoothing, or very low fill, will begin to push the ratio down, normally to 50-30%
		int[] neighbors = {-width - 1, -width, -width + 1, -1, 1, width - 1, width, width + 1};
		for (int i : grassCells) {
			if (occupied.test(i)) {
				map[i] = Terrain.GRASS;
				continue;
			}
			
			int count = 1;
			for (int n : neighbors) {
				if (grass[i + n]) {
					count++;
				}
			}
			map[i] = (Random.Float(generator) < count / 12f) ? Terrain.HIGH_GRASS : Terrain.GRASS;
		}
	}
	
	protected void paintTraps( Level l, ArrayList<Room> rooms ) {
		boolean revealDistortion = Dungeon.hero != null && Dungeon.hero.randomMode
				&& ((Dungeon.depth >= 1 && Dungeon.depth <= 4)
					|| (Dungeon.depth >= 6 && Dungeon.depth <= 9)
					|| (Dungeon.depth >= 11 && Dungeon.depth <= 14));
		paintTraps(l.map, l.width(), l.height(), Dungeon.depth, rooms, l.passable, l.feeling == Level.Feeling.TRAPS,
				TrapMechanism.revealHiddenTrapChance(), revealDistortion, (trap, cell) -> {
					if (trap.visible) trap.reveal();
					else trap.hide();
					l.setTrap(trap, cell);
				}, null);
	}

	public void paintTraps(int[] map, int width, int height, ArrayList<Room> rooms, boolean[] passable,
			boolean extraTraps, float revealedChance, boolean revealDistortion,
			BiConsumer<Trap, Integer> place, java.util.Random generator) {
		paintTraps(map, width, height, Dungeon.depth, rooms, passable, extraTraps,
				revealedChance, revealDistortion, place, generator);
	}

	/** The painter and all supplied mutable state belong to this generation run. */
	public void paintTraps(int[] map, int width, int height, int depth, ArrayList<Room> rooms, boolean[] passable,
			boolean extraTraps, float revealedChance, boolean revealDistortion,
			BiConsumer<Trap, Integer> place, java.util.Random generator) {
		paintTraps(map, width, height, depth, rooms, passable, extraTraps, revealedChance,
				revealDistortion, Reflection::newInstance, place, null, generator);
	}

	/** Emits immutable (type, (position, visible)) entries before writing each trap tile, without entities. */
	public void paintTrapDescriptors(int[] map, int width, int height, int depth, ArrayList<Room> rooms,
			boolean[] passable, boolean extraTraps, float revealedChance, boolean revealDistortion,
			Consumer<Map.Entry<Class<? extends Trap>, Map.Entry<Integer, Boolean>>> place,
			java.util.Random generator) {
		paintTraps(map, width, height, depth, rooms, passable, extraTraps, revealedChance,
				revealDistortion, null, null, place, generator);
	}

	private void paintTraps(int[] map, int width, int height, int depth, ArrayList<Room> rooms,
			boolean[] passable, boolean extraTraps, float revealedChance, boolean revealDistortion,
			Function<Class<? extends Trap>, Trap> create, BiConsumer<Trap, Integer> livePlace,
			Consumer<Map.Entry<Class<? extends Trap>, Map.Entry<Integer, Boolean>>> describe,
			java.util.Random generator) {
		ArrayList<Integer> validCells = new ArrayList<>();
		
		if (!rooms.isEmpty()){
			for (Room r : rooms){
				java.util.Random previous = generator == null ? null : r.swapLayoutRandom(generator);
				try {
					for (Point p : r.trapPlaceablePoints(depth)){
						int i = p.x + p.y * width;
						if (map[i] == Terrain.EMPTY){
							validCells.add(i);
						}
					}
				} finally {
					if (generator != null) r.swapLayoutRandom(previous);
				}
			}
		} else {
			for (int i = 0; i < width * height; i ++) {
				if (map[i] == Terrain.EMPTY){
					validCells.add(i);
				}
			}
		}
		
		//no more than one trap every 5 valid tiles.
		nTraps = Math.min(nTraps, validCells.size()/5);

		//For traps that need open space rather than an enclosed corridor.
		ArrayList<Integer> validOpenSpace = new ArrayList<>();

		//temporarily use the passable array for the next step
		for (int i = 0; i < width * height; i++){
			passable[i] = (Terrain.flags[map[i]] & Terrain.PASSABLE) != 0;
		}

		int[] circle4 = {-width, 1, width, -1};
		for (int i : validCells){
			if ((passable[i+circle4[0]] || passable[i+circle4[2]])
					&& (passable[i+circle4[1]] || passable[i+circle4[3]])){
				validOpenSpace.add(i);
			}
		}

		//no more than one trap every 5 valid tiles.
		nTraps = Math.min(nTraps, validCells.size()/5);

		float revealInc = 0;

		//5x traps on traps level feeling, but the extra traps are all visible
		for (int i = 0; i < (extraTraps ? 5*nTraps : nTraps); i++) {

			Class<? extends Trap> type = trapClasses[Random.chances(trapChances, generator)];
			Trap trap = create == null ? null : create.apply(type);
			boolean avoidsClosedSpaces = create == null
					? Trap.generationAvoidsClosedSpaces(type) : trap.avoidsClosedSpaces;

			Integer trapPos;
			if (avoidsClosedSpaces && !validOpenSpace.isEmpty()){
				trapPos = Random.element(validOpenSpace, generator);
			} else {
				trapPos = Random.element(validCells, generator);
			}
			//removes the integer object, not at the index
			validCells.remove(trapPos);
			validOpenSpace.remove(trapPos);
			if (avoidsClosedSpaces) {
				for (int j = 0; j < circle4.length; j++) {
					validOpenSpace.remove((Integer) (trapPos + circle4[j]));
				}
			}

			revealInc += revealedChance;
			boolean revealRandomDistortionTrap = revealDistortion && DistortionTrap.class.isAssignableFrom(type);
			boolean visible;
			if (i >= nTraps || revealInc >= 1 || revealRandomDistortionTrap) {
				visible = true;
				if (!revealRandomDistortionTrap || i >= nTraps || revealInc >= 1) {
					revealInc--;
				}
			} else {
				visible = !(create == null ? Trap.generationCanBeHidden(type) : trap.canBeHidden);
			}

			if (create == null) {
				describe.accept(new AbstractMap.SimpleImmutableEntry<>(type,
						new AbstractMap.SimpleImmutableEntry<>(trapPos, visible)));
			} else {
				trap.visible = visible;
				livePlace.accept(trap, trapPos);
				visible = trap.visible;
			}
			//some traps will not be hidden
			map[trapPos] = visible ? Terrain.TRAP : Terrain.SECRET_TRAP;
		}
	}
	
}
