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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.AmbitiousImpRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.MassGraveRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.MineSecretRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.RotGardenRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.sewerboss.SewerBossEntranceRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.ImpShopRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.vault.VaultFinalRoom;
import com.watabou.utils.Point;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.function.IntSupplier;

public abstract class SpecialRoom extends Room {
	private static final int[] MIN_COUNTS = {1, 1, 2, 2, 2};
	private static final float[][] COUNT_CHANCES = {{1, 4}, {1, 3, 1}, {4, 1}, {2, 1}, {1, 1}};

	public static int roomCount(int region, boolean forceMax, java.util.Random generator) {
		if (region < 0 || region >= MIN_COUNTS.length) throw new IllegalArgumentException("Invalid room region: " + region);
		return MIN_COUNTS[region] + (forceMax ? COUNT_CHANCES[region].length - 1
				: Random.chances(COUNT_CHANCES[region], generator));
	}
	
	private Integer plannedCapacity;
	private final IntSupplier prepareCapacity;

	public SpecialRoom() {
		plannedCapacity = null;
		prepareCapacity = null;
	}

	private SpecialRoom(Integer plannedCapacity, IntSupplier prepareCapacity) {
		this.plannedCapacity = plannedCapacity;
		this.prepareCapacity = prepareCapacity;
	}

	@Override
	public Class<? extends SpecialRoom> layoutType() {
		return getClass();
	}

	/** Creates a geometry-only room with optional prepared shop capacity. */
	public static SpecialRoom forLayout(Class<?> type, Integer capacity) {
		return forLayout(type, capacity, null);
	}

	/** Defers stock generation to the same first dimension read as the live shop. */
	public static SpecialRoom forLayout(Class<?> type, Integer capacity, IntSupplier prepareCapacity) {
		if (type == null || !SpecialRoom.class.isAssignableFrom(type)) {
			throw new IllegalArgumentException("A special room type is required");
		}
		boolean shop = ShopRoom.class.isAssignableFrom(type) && !ImpShopRoom.class.isAssignableFrom(type);
		if (prepareCapacity != null && (!shop || capacity != null)) {
			throw new IllegalArgumentException("Only an unprepared shop accepts a capacity factory");
		}
		if (shop && ((capacity == null && prepareCapacity == null) || (capacity != null && capacity < 0))) {
			throw new IllegalArgumentException("A prepared shop capacity is required");
		}
		return new LayoutRoom(type.asSubclass(SpecialRoom.class), capacity, prepareCapacity);
	}

	private static final class LayoutRoom extends SpecialRoom {
		private final Class<? extends SpecialRoom> type;

		private LayoutRoom(Class<? extends SpecialRoom> type, Integer capacity, IntSupplier prepareCapacity) {
			super(capacity, prepareCapacity);
			this.type = type;
		}

		@Override public Class<? extends SpecialRoom> layoutType() { return type; }

		@Override public Door entrance() {
			return ImpShopRoom.class.isAssignableFrom(type) && connected.isEmpty()
					? ImpShopRoom.unconnectedEntrance(this) : super.entrance();
		}

		@Override public void paint(com.shatteredpixel.shatteredpixeldungeon.levels.Level level) {
			throw new UnsupportedOperationException("A layout room has no game contents");
		}
	}

	private static final Map<Class<?>, int[]> SIZE_BOUNDS;
	static {
		Map<Class<?>, int[]> bounds = new HashMap<>();
		bounds.put(AmbitiousImpRoom.class, new int[]{9, 9, 9, 9});
		bounds.put(MassGraveRoom.class, new int[]{11, 11, 10, 10});
		bounds.put(MineSecretRoom.class, new int[]{5, 7, 5, 7});
		bounds.put(RotGardenRoom.class, new int[]{10, 10, 10, 10});
		bounds.put(VaultFinalRoom.class, new int[]{21, 21, 21, 21});
		bounds.put(com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.vault.spd40.VaultFinalRoom.class,
				new int[]{21, 21, 21, 21});
		bounds.put(SecretChestChasmRoom.class, new int[]{8, 9, 8, 9});
		bounds.put(RatKingRoom.class, new int[]{7, 7, 7, 7});
		bounds.put(SecretLarderRoom.class, new int[]{6, 10, 6, 10});
		bounds.put(SecretLibraryRoom.class, new int[]{7, 10, 7, 10});
		bounds.put(SecretMazeRoom.class, new int[]{14, 18, 14, 18});
		bounds.put(SecretSummoningRoom.class, new int[]{5, 8, 5, 8});
		bounds.put(CrystalChoiceRoom.class, new int[]{7, 10, 7, 10});
		bounds.put(CrystalPathRoom.class, new int[]{7, 10, 7, 10});
		bounds.put(CrystalVaultRoom.class, new int[]{7, 7, 7, 7});
		bounds.put(MagicalFireRoom.class, new int[]{7, 10, 7, 10});
		bounds.put(PitRoom.class, new int[]{6, 9, 6, 9});
		bounds.put(PoolRoom.class, new int[]{6, 10, 6, 10});
		bounds.put(RunestoneRoom.class, new int[]{6, 10, 6, 10});
		bounds.put(SacrificeRoom.class, new int[]{7, 10, 7, 10});
		bounds.put(SentryRoom.class, new int[]{7, 10, 7, 10});
		bounds.put(ToxicGasRoom.class, new int[]{7, 10, 7, 10});
		bounds.put(TrapsRoom.class, new int[]{6, 8, 6, 8});
		bounds.put(ImpShopRoom.class, new int[]{9, 9, 9, 9});
		SIZE_BOUNDS = Collections.unmodifiableMap(bounds);
	}

	private int[] bounds() {
		for (Class<?> type = layoutType(); type != null; type = type.getSuperclass()) {
			int[] value = SIZE_BOUNDS.get(type);
			if (value != null) return value;
		}
		return new int[]{5, 10, 5, 10};
	}

	private int shopSpaces() {
		if (plannedCapacity != null) return plannedCapacity;
		if (prepareCapacity == null) return ((ShopRoom) this).spacesNeeded();
		int capacity = prepareCapacity.getAsInt();
		if (capacity < 0) throw new IllegalArgumentException("Negative shop capacity");
		plannedCapacity = capacity;
		return capacity;
	}

	@Override public int minWidth() {
		int[] bounds = bounds();
		if (ShopRoom.class.isAssignableFrom(layoutType()) && !ImpShopRoom.class.isAssignableFrom(layoutType())) {
			return Math.max(7, (int)(Math.sqrt(shopSpaces()) + 3));
		}
		return bounds[0];
	}
	@Override public int maxWidth() { return bounds()[1]; }
	@Override public int minHeight() {
		int[] bounds = bounds();
		if (ShopRoom.class.isAssignableFrom(layoutType()) && !ImpShopRoom.class.isAssignableFrom(layoutType())) {
			return Math.max(7, (int)(Math.sqrt(shopSpaces()) + 3));
		}
		return bounds[2];
	}
	@Override public int maxHeight() { return bounds()[3]; }
	
	@Override
	public int maxConnections(int direction) {
		return 1;
	}

	@Override public boolean isExit() {
		return VaultFinalRoom.class.isAssignableFrom(layoutType())
				|| com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.vault.spd40.VaultFinalRoom.class
						.isAssignableFrom(layoutType());
	}

	@Override public boolean canPlaceGrass(Point p) {
		if (AmbitiousImpRoom.class.isAssignableFrom(layoutType())) return Point.distance(p, center()) >= 5;
		return !DemonSpawnerRoom.class.isAssignableFrom(layoutType())
				&& !CrystalPathRoom.class.isAssignableFrom(layoutType())
                && !RatKingRoom.class.isAssignableFrom(layoutType())
                && !PitRoom.class.isAssignableFrom(layoutType())
				&& !SecretRunestoneRoom.class.isAssignableFrom(layoutType())
				&& !MagicalFireRoom.class.isAssignableFrom(layoutType()) && super.canPlaceGrass(p);
	}

	@Override public boolean canPlaceWater(Point p) {
		if (AmbitiousImpRoom.class.isAssignableFrom(layoutType())) return Point.distance(p, center()) >= 5;
		return !DemonSpawnerRoom.class.isAssignableFrom(layoutType())
				&& !CrystalPathRoom.class.isAssignableFrom(layoutType())
				&& !RatKingRoom.class.isAssignableFrom(layoutType())
				&& !SecretRunestoneRoom.class.isAssignableFrom(layoutType()) && super.canPlaceWater(p);
	}

	@Override public boolean canPlaceTrap(Point p, int depth) {
		return !DemonSpawnerRoom.class.isAssignableFrom(layoutType())
				&& !AmbitiousImpRoom.class.isAssignableFrom(layoutType())
				&& !CrystalPathRoom.class.isAssignableFrom(layoutType())
                && !RatKingRoom.class.isAssignableFrom(layoutType())
                && !PitRoom.class.isAssignableFrom(layoutType())
				&& !SecretHoardRoom.class.isAssignableFrom(layoutType())
				&& !ToxicGasRoom.class.isAssignableFrom(layoutType()) && super.canPlaceTrap(p, depth);
	}

	@Override public boolean canConnect(int direction) {
		if (MassGraveRoom.class.isAssignableFrom(layoutType())) {
			return super.canConnect(direction) && direction == BOTTOM;
		}
		return super.canConnect(direction);
	}

	@Override public boolean canConnect(Point p) {
		if (MassGraveRoom.class.isAssignableFrom(layoutType())) return Math.abs(p.x - center().x) <= 2;
		if (VaultFinalRoom.class.isAssignableFrom(layoutType())
				|| com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.vault.spd40.VaultFinalRoom.class
						.isAssignableFrom(layoutType())) {
			return Math.abs(p.x - center().x) <= 5 || Math.abs(p.y - center().y) <= 5;
		}
		if (SecretWellRoom.class.isAssignableFrom(layoutType())
				|| CrystalPathRoom.class.isAssignableFrom(layoutType())) {
			if (!super.canConnect(p)) return false;
			if (SecretWellRoom.class.isAssignableFrom(layoutType())) {
				return (p.x > left+1 && p.x < right-1) || (p.y > top+1 && p.y < bottom-1);
			}
			return Math.abs(p.x - (right - (width()-1)/2f)) < 1f
					|| Math.abs(p.y - (bottom - (height()-1)/2f)) < 1f;
		}
		if (SentryRoom.class.isAssignableFrom(layoutType())) {
			if (!super.canConnect(p)) return false;
			if (width() % 2 == 1 && p.x == center().x) return false;
			if (height() % 2 == 1 && p.y == center().y) return false;
		}
		return super.canConnect(p);
	}

	@Override public boolean canConnect(Room room) {
		if (RatKingRoom.class.isAssignableFrom(layoutType())
				&& SewerBossEntranceRoom.class.isAssignableFrom(room.layoutType())) return false;
		if (MassGraveRoom.class.isAssignableFrom(layoutType())
				|| VaultFinalRoom.class.isAssignableFrom(layoutType())
				|| com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.vault.spd40.VaultFinalRoom.class
						.isAssignableFrom(layoutType())) {
			if (room.isEntrance()) return false;
			for (Room first : room.connected.keySet()) {
				if (first.isEntrance()) return false;
				for (Room second : first.connected.keySet()) {
					if (second.isEntrance()) return false;
					for (Room third : second.connected.keySet()) if (third.isEntrance()) return false;
				}
			}
		}
		return super.canConnect(room);
	}

	@Override public boolean connect(Room room) {
		if (DemonSpawnerRoom.class.isAssignableFrom(layoutType()) && room.isExit()) return false;
		return super.connect(room);
	}
	
	private Door entrance;
	
	public Door entrance() {
		if (entrance == null){
			if (connected.isEmpty()){
				return null;
			} else {
				entrance = connected.values().iterator().next();
			}
		}
		return entrance;
	}
	
	private static final String ENTRANCE = "entrance";
	
	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		if (entrance() != null){
			bundle.put(ENTRANCE, entrance());
		}
	}
	
	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		if (bundle.contains(ENTRANCE)){
			entrance = (Door)bundle.get(ENTRANCE);
		}
	}

	//9 special rooms which give equipment more often than consumables (or as often as)
	private static final ArrayList<Class<? extends SpecialRoom>> EQUIP_SPECIALS = new ArrayList<>( Arrays.asList(
			WeakFloorRoom.class, CryptRoom.class, PoolRoom.class, ArmoryRoom.class, SentryRoom.class,
			StatueRoom.class, CrystalVaultRoom.class, CrystalChoiceRoom.class, SacrificeRoom.class
	));

	//10 special rooms which give consumables more often than equipment
	//note that alchemy rooms are spawned separately
	private static final ArrayList<Class<? extends SpecialRoom>> CONSUMABLE_SPECIALS = new ArrayList<>( Arrays.asList(
			RunestoneRoom.class, GardenRoom.class, LibraryRoom.class, StorageRoom.class,
			TreasuryRoom.class, MagicWellRoom.class, ToxicGasRoom.class, MagicalFireRoom.class,
			TrapsRoom.class, CrystalPathRoom.class
	) );

	//only one special that uses crystal keys per floor
	public static final ArrayList<Class<? extends SpecialRoom>> CRYSTAL_KEY_SPECIALS = new ArrayList<>( Arrays.asList(
			PitRoom.class, CrystalVaultRoom.class, CrystalChoiceRoom.class, CrystalPathRoom.class
	) );

	//only one special that generates a potion per floor
	private static final ArrayList<Class<? extends SpecialRoom>> POTION_SPAWN_ROOMS = new ArrayList<>( Arrays.asList(
			PoolRoom.class, SentryRoom.class, StorageRoom.class, ToxicGasRoom.class, MagicalFireRoom.class, TrapsRoom.class
	) );

	public static ArrayList<Class<? extends Room>> runSpecials = new ArrayList<>();
	public static ArrayList<Class<? extends Room>> floorSpecials = new ArrayList<>();
	
	private static int pitNeededDepth = -1;
	
	public static void initForRun() {
		State state = initialState(Dungeon.LimitedDrops.LAB_ROOM.count, null);
		runSpecials = state.run;
		pitNeededDepth = state.pit;
	}
	
	public static void initForFloor(){
		State state = currentState();
		state.initForFloor(Dungeon.depth, null);
		floorSpecials = state.floor;
		Dungeon.LimitedDrops.LAB_ROOM.count = state.laboratories;
	}

	public static void resetPitRoom(int depth){
		if (pitNeededDepth == depth) pitNeededDepth = -1;
	}
	
	public static SpecialRoom createRoom(){
		State state = currentState();
		Class<? extends Room> type = state.nextRoom(Dungeon.depth, Dungeon.bossLevel(Dungeon.depth + 1), null);
		pitNeededDepth = state.pit;
		return (SpecialRoom) Reflection.newInstance(type);
	}

	public static State initialState(int laboratories, java.util.Random generator) {
		ArrayList<Class<? extends Room>> equipment = new ArrayList<>();
		ArrayList<Class<? extends Room>> consumables = new ArrayList<>();
		equipment.addAll(EQUIP_SPECIALS);
		consumables.addAll(CONSUMABLE_SPECIALS);
		if (generator == null) {
			Random.shuffle(equipment);
			Random.shuffle(consumables);
		} else {
			Collections.shuffle(equipment, generator);
			Collections.shuffle(consumables, generator);
		}
		ArrayList<Class<? extends Room>> run = new ArrayList<>();
		run.add(consumables.remove(0));
		while (!equipment.isEmpty() || !consumables.isEmpty()) {
			if (!equipment.isEmpty()) run.add(equipment.remove(0));
			if (!consumables.isEmpty()) run.add(consumables.remove(0));
		}
		return new State(run, new ArrayList<>(), -1, laboratories);
	}

	/** Local room-pool state used by the existing live entry and seed planning. */
	public static final class State {
		private final ArrayList<Class<? extends Room>> run;
		private ArrayList<Class<? extends Room>> floor;
		private int pit;
		private int laboratories;

		private State(ArrayList<Class<? extends Room>> run, ArrayList<Class<? extends Room>> floor,
					  int pit, int laboratories) {
			this.run = run;
			this.floor = floor;
			this.pit = pit;
			this.laboratories = laboratories;
		}

		public State copy() {
			return new State(new ArrayList<>(run), new ArrayList<>(floor), pit, laboratories);
		}

		public int laboratories() {
			return laboratories;
		}

		public void initForFloor(int depth, java.util.Random generator) {
			floor = new ArrayList<>(run);
			if (Dungeon.labRoomNeededAt(depth, laboratories, generator)) {
				laboratories++;
				floor.add(0, LaboratoryRoom.class);
			}
		}

		public Class<? extends Room> nextRoom(int depth, boolean bossNext, java.util.Random generator) {
			Class<? extends Room> type;
			if (depth == pit) {
				pit = -1;
				type = PitRoom.class;
			} else if (floor.contains(LaboratoryRoom.class)) {
				type = LaboratoryRoom.class;
			} else {
				if (bossNext) floor.remove(WeakFloorRoom.class);
				if (floor.isEmpty()) throw new IllegalStateException("No eligible special rooms");
				int index = Random.chances(new float[]{6, 3, 1}, generator);
				while (index >= floor.size()) index--;
				type = floor.get(index);
				if (type == WeakFloorRoom.class) pit = depth + 1;
			}
			useType(type);
			return type;
		}

		private void useType(Class<? extends Room> type) {
			floor.remove(type);
			if (CRYSTAL_KEY_SPECIALS.contains(type)) floor.removeAll(CRYSTAL_KEY_SPECIALS);
			if (POTION_SPAWN_ROOMS.contains(type)) floor.removeAll(POTION_SPAWN_ROOMS);
			if (run.remove(type)) run.add(type);
		}
	}

	private static State currentState() {
		return new State(runSpecials, floorSpecials, pitNeededDepth,
				Dungeon.LimitedDrops.LAB_ROOM.count);
	}

	public static State snapshot() {
		return currentState().copy();
	}

	public static void restore(State state) {
		State copy = state.copy();
		runSpecials = copy.run;
		floorSpecials = copy.floor;
		pitNeededDepth = copy.pit;
		Dungeon.LimitedDrops.LAB_ROOM.count = copy.laboratories;
	}
	
	private static final String ROOMS	= "special_rooms";
	private static final String PIT	    = "pit_needed";
	
	public static void restoreRoomsFromBundle( Bundle bundle ) {
		runSpecials.clear();
		if (bundle.contains( ROOMS )) {
			for (Class<? extends Room> type : bundle.getClassArray(ROOMS)) {
				runSpecials.add(type);
			}
		} else {
			initForRun();
			ShatteredPixelDungeon.reportException(new Exception("specials array didn't exist!"));
		}
		pitNeededDepth = bundle.getInt(PIT);
	}
	
	public static void storeRoomsInBundle( Bundle bundle ) {
		bundle.put( ROOMS, runSpecials.toArray(new Class[0]) );
		bundle.put( PIT, pitNeededDepth );
	}
}
