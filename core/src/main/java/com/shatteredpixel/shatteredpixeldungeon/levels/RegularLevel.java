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

package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.Bones;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.SacrificialFire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.EbonyMimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GoldenMimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Statue;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.TransformMimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Ghost;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.ContentPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.ContentRewards;
import com.shatteredpixel.shatteredpixeldungeon.items.GenerationPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Torch;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose;
import com.shatteredpixel.shatteredpixeldungeon.items.food.SupplyRation;
import com.shatteredpixel.shatteredpixeldungeon.items.journal.DocumentPage;
import com.shatteredpixel.shatteredpixeldungeon.items.journal.GuidePage;
import com.shatteredpixel.shatteredpixeldungeon.items.journal.RegionLorePage;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.CrystalKey;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.GoldenKey;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.Key;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfMetamorphosis;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.CrackedSpyglass;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ExoticCrystals;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.MimicTooth;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TrinketCatalyst;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.tier6.LakeSword;
import com.shatteredpixel.shatteredpixeldungeon.journal.Document;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.levels.builders.Builder;
import com.shatteredpixel.shatteredpixeldungeon.levels.builders.FigureEightBuilder;
import com.shatteredpixel.shatteredpixeldungeon.levels.builders.LoopBuilder;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.CryptRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.MagicalFireRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.PitRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SacrificeRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.ShopRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.StatueRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.entrance.EntranceRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.exit.ExitRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.BlazingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.BurningTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ChillingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.DisintegrationTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ExplosiveTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.FrostTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.PitfallTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.WornDartTrap;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.ShadowCaster;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntConsumer;
import java.util.function.IntPredicate;
import java.util.function.IntSupplier;
import java.util.function.IntUnaryOperator;
import java.util.function.ObjIntConsumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;

public abstract class RegularLevel extends Level {
	
	protected ArrayList<Room> rooms;
	
	protected Builder builder;
	
	protected Room roomEntrance;
	protected Room roomExit;

	ArrayList<Item> plannedNaturalItems;

	void prepareNaturalItems() {
		plannedNaturalItems = null;
		if (Dungeon.generationVersion < 4 || Dungeon.branch != 0
				|| Dungeon.depth < 1 || Dungeon.depth > 24 || Dungeon.bossLevel()) return;
		GenerationPlan.Context context = GenerationPlan.Context.capture();
		Generator.State state = Generator.snapshot();
		plannedNaturalItems = new ArrayList<>();
		java.util.List<GenerationPlan.Drop> natural = itemGenerationRandom() == null
				? GenerationPlan.naturalItems(levelSeed(), feeling == Feeling.LARGE, state, context)
				: GenerationPlan.naturalItems(itemGenerationRandom(), feeling == Feeling.LARGE, state, context);
		for (GenerationPlan.Drop drop : natural) {
			plannedNaturalItems.add(drop.create());
		}
		Generator.restore(state);
	}
	
	@Override
	protected boolean build() {
		
		builder = builder();
		
		ArrayList<Room> initRooms = initRooms();
		if (Dungeon.generationVersion >= GenerationPlan.SHARED_RULES_VERSION && generationRandom != null) {
			rooms = build(builder, initRooms, Dungeon.depth, generationRandom);
		} else {
			Random.shuffle(initRooms);
			do {
				for (Room r : initRooms){
					r.neigbours.clear();
					r.connected.clear();
				}
				rooms = builder.build(new ArrayList<>(initRooms));
			} while (rooms == null);
		}
		return painter().paint(this, rooms);
		
	}

	/** Retries geometry only, retaining the prepared rooms and their contents. */
	public static ArrayList<Room> build(Builder builder, ArrayList<Room> initRooms,
			int depth, java.util.Random generator) {
		java.util.Objects.requireNonNull(builder, "builder");
		java.util.Objects.requireNonNull(initRooms, "rooms");
		java.util.Objects.requireNonNull(generator, "generator");
		Random.shuffle(initRooms, generator);
		final int maxAttempts = 1000;
		for (int attempt = 0; attempt < maxAttempts; attempt++) {
			for (Room room : initRooms) {
				room.neigbours.clear();
				room.connected.clear();
			}
			ArrayList<Room> rooms = builder.build(new ArrayList<>(initRooms), depth, generator);
			if (rooms != null) return rooms;
		}
		StringBuilder details = new StringBuilder();
		for (Room room : initRooms) {
			details.append(' ').append(room.layoutType().getName()).append('[')
					.append(room.left).append(',').append(room.top).append(',')
					.append(room.right).append(',').append(room.bottom).append(']');
		}
		throw new IllegalStateException("Layout build exhausted " + maxAttempts
				+ " attempts: seed=" + Dungeon.seed + ", depth=" + depth
				+ ", builder=" + builder.getClass().getName() + ", rooms=" + initRooms.size() + details);
	}
	
	protected ArrayList<Room> initRooms() {
		if (contentBuild != null) {
			java.util.Objects.requireNonNull(generationRandom, "Content geometry source");
			ArrayList<Room> result = new ArrayList<>();
			Random.pushGenerator(generationRandom);
			try {
				roomEntrance = Reflection.newInstance(EntranceRoom.selectEntrance(Dungeon.depth, generationRandom));
				roomExit = Reflection.newInstance(ExitRoom.selectExit(Dungeon.depth, generationRandom));
				roomEntrance.swapLayoutRandom(generationRandom);
				roomExit.swapLayoutRandom(generationRandom);
				result.add(roomEntrance);
				result.add(roomExit);
				result.addAll(contentBuild.createRooms(generationRandom));
			} finally { Random.popGenerator(); }
			return result;
		}
		if (Dungeon.generationVersion >= GenerationPlan.SHARED_RULES_VERSION && generationRandom != null) {
			SpecialRoom.State specials = SpecialRoom.snapshot();
			SecretRoom.State secrets = SecretRoom.snapshotSecrets();
			ArrayList<Room> result = selectBaseRooms(Dungeon.depth, feeling, Dungeon.shopOnLevel(),
					specials, secrets, generationRandom, type -> type == ShopRoom.class
							? new ShopRoom(itemGenerationRandom()) : Reflection.newInstance(type),
					() -> standardRooms(feeling == Feeling.LARGE), () -> specialRooms(feeling == Feeling.LARGE));
			roomEntrance = result.get(0);
			roomExit = result.get(1);
			SpecialRoom.restore(specials);
			SecretRoom.restoreSecrets(secrets);
			return result;
		}
		ArrayList<Room> initRooms = new ArrayList<>();
		initRooms.add ( roomEntrance = EntranceRoom.createEntrance());
		initRooms.add( roomExit = ExitRoom.createExit());

		//force max standard rooms and multiple by 1.5x for large levels
		int standards = standardRooms(feeling == Feeling.LARGE);
		if (feeling == Feeling.LARGE){
			standards = (int)Math.ceil(standards * 1.5f);
		}
		for (int i = 0; i < standards; i++) {
			StandardRoom s;
			do {
				s = StandardRoom.createRoom();
			} while (!s.setSizeCat( standards-i ));
			i += s.sizeFactor()-1;
			initRooms.add(s);
		}
		
		if (Dungeon.shopOnLevel())
			initRooms.add(new ShopRoom());

		//force max special rooms and add one more for large levels
		int specials = specialRooms(feeling == Feeling.LARGE);
		if (feeling == Feeling.LARGE){
			specials++;
		}
		SpecialRoom.initForFloor();
		for (int i = 0; i < specials; i++) {
			SpecialRoom s = SpecialRoom.createRoom();
			if (s instanceof PitRoom) specials++;
			initRooms.add(s);
		}
		
		int secrets = SecretRoom.secretsForFloor(Dungeon.depth);
		//one additional secret for secret levels
		if (feeling == Feeling.SECRETS) secrets++;
		for (int i = 0; i < secrets; i++) {
			initRooms.add(SecretRoom.createRoom());
		}
		
		return initRooms;
	}

	/** Base regional roster only; caller supplies prepared shop capacity and owns pool/RNG advancement. */
	public static ArrayList<Room> planBaseRooms(int depth, Feeling feeling, Integer shopCapacity,
			SpecialRoom.State specials, SecretRoom.State secrets, java.util.Random generator) {
		return planBaseRooms(depth, feeling, shopCapacity, specials, secrets, generator, null);
	}

	/** Unprepared stock is requested lazily by the shop's first geometry read, not roster selection. */
	public static ArrayList<Room> planBaseRooms(int depth, Feeling feeling, Integer shopCapacity,
			SpecialRoom.State specials, SecretRoom.State secrets, java.util.Random generator, IntSupplier prepareShop) {
		boolean shop = depth == 6 || depth == 11 || depth == 16;
		if (depth < 1 || depth > 24 || Dungeon.bossLevel(depth) || feeling == null
				|| specials == null || secrets == null || generator == null
				|| (shop && shopCapacity == null && prepareShop == null)
				|| (shopCapacity != null && shopCapacity < 0)
				|| (prepareShop != null && (!shop || shopCapacity != null))) {
			throw new IllegalArgumentException("A regional floor and complete planning inputs are required");
		}
		int region = (depth - 1) / 5;
		boolean large = feeling == Feeling.LARGE;
		return selectBaseRooms(depth, feeling, shop, specials, secrets, generator, type -> {
			if (StandardRoom.class.isAssignableFrom(type)) {
				Class<? extends StandardRoom> standard = type.asSubclass(StandardRoom.class);
				return StandardRoom.forLayout(standard, StandardRoom.selectSize(standard, 0, 2, generator), false);
			}
			return SpecialRoom.forLayout(type, shopCapacity, type == ShopRoom.class ? prepareShop : null);
		}, () -> StandardRoom.roomCount(region, large, generator),
				() -> SpecialRoom.roomCount(region, large, generator));
	}

	private static ArrayList<Room> selectBaseRooms(int depth, Feeling feeling, boolean shop,
			SpecialRoom.State specials, SecretRoom.State secrets, java.util.Random generator,
			Function<Class<? extends Room>, Room> construct, IntSupplier standardCount, IntSupplier specialCount) {
		ArrayList<Room> result = new ArrayList<>();
		result.add(construct.apply(EntranceRoom.selectEntrance(depth, generator)));
		result.add(construct.apply(ExitRoom.selectExit(depth, generator)));
		int standards = standardCount.getAsInt();
		if (feeling == Feeling.LARGE) standards = (int) Math.ceil(standards * 1.5f);
		for (int i = 0; i < standards; i++) {
			StandardRoom room;
			StandardRoom.SizeCategory size;
			do {
				room = (StandardRoom) construct.apply(StandardRoom.selectRoom(depth, generator));
				size = StandardRoom.selectSize(room.layoutType(), 0, standards - i - 1, generator);
			} while (size == null);
			room.sizeCat = size;
			i += room.sizeFactor() - 1;
			result.add(room);
		}
		if (shop) result.add(construct.apply(ShopRoom.class));
		int specialRooms = specialCount.getAsInt() + (feeling == Feeling.LARGE ? 1 : 0);
		specials.initForFloor(depth, generator);
		for (int i = 0; i < specialRooms; i++) {
			Class<? extends Room> type = specials.nextRoom(depth, Dungeon.bossLevel(depth + 1), generator);
			if (type == PitRoom.class) specialRooms++;
			result.add(construct.apply(type));
		}
		int secretRooms = secrets.secretsForFloor(depth, generator) + (feeling == Feeling.SECRETS ? 1 : 0);
		for (int i = 0; i < secretRooms; i++) result.add(construct.apply(secrets.nextRoom(generator)));
		return result;
	}
	
	protected int standardRooms(boolean forceMax){
		return 0;
	}
	
	protected int specialRooms(boolean forceMax){
		return 0;
	}
	
	protected Builder builder(){
		return builder(Dungeon.generationVersion >= GenerationPlan.SHARED_RULES_VERSION ? generationRandom : null);
	}

	public static Builder builder(java.util.Random generator) {
		if (Random.Int(2, generator) == 0){
			return new LoopBuilder()
					.setLoopShape( 2 ,
							Random.Float(0f, 0.65f, generator),
							Random.Float(0f, 0.50f, generator));
		} else {
			return new FigureEightBuilder()
					.setLoopShape( 2 ,
							Random.Float(0.3f, 0.8f, generator),
							0f);
		}

	}
	
	protected abstract Painter painter();
	
	protected int nTraps() {
		return Random.NormalIntRange( 2, 3 + (Dungeon.depth/5) );
	}
	
	protected Class<?>[] trapClasses(){
		return new Class<?>[]{WornDartTrap.class};
	}

	protected float[] trapChances() {
		return new float[]{1};
	}
	
	@Override
	public int mobLimit() {
		return mobLimit(Dungeon.depth, Statistics.amuletObtained, feeling, null);
	}

	public static int mobLimit(int depth, boolean amuletObtained, Feeling feeling, java.util.Random generator) {
		if (depth <= 1){
			if (!amuletObtained) return 0;
			else                            return 10;
		}

		int mobs = 3 + depth % 5 + Random.Int(3, generator);
		if (feeling == Feeling.LARGE){
			mobs = (int)Math.ceil(mobs * 1.33f);
		}
		return mobs;
	}
	
	@Override
	protected void createMobs() {
		//on floor 1, 8 pre-set mobs are created so the player can get level 2.
		int mobsToSpawn = Dungeon.depth == 1 ? 8 : mobLimit();

		ArrayList<Room> stdRooms = mobSpawnRooms(rooms, null);

		//enemies cannot be within a 8-tile FOV or 8-tile open space walk from the entrance
		boolean[] entranceFOV = new boolean[length()];
		Point c = cellToPoint(entrance());
		ShadowCaster.castShadow(c.x, c.y, width(), entranceFOV, losBlocking, 8);

		boolean[] entranceWalkable = entranceWalkable(() -> roomEntrance, () -> width(), () -> passable, solid);

		PathFinder.buildDistanceMap(entrance(), entranceWalkable, 8);

		createMobs(width(), Dungeon.depth, mobsToSpawn, stdRooms, this::createMob,
				(mob, cell) -> mob.pos = cell, (mob, room) -> !(findMob(mob.pos) != null
					|| entranceFOV[mob.pos] || PathFinder.distance[mob.pos] != Integer.MAX_VALUE
					|| !passable[mob.pos]
					|| !canSpawnCharacterAt(mob, mob.pos)
					|| solid[mob.pos]
					|| !room.canPlaceCharacter(cellToPoint(mob.pos), this)
					|| mob.pos == exit()
					|| traps.get(mob.pos) != null || plants.get(mob.pos) != null
					|| (!openSpace[mob.pos] && mob.properties().contains(Char.Property.LARGE))),
				mob -> {
					mobs.add(mob);
					onNaturalMobPlaced(mob);
				}, null);

		for (Mob m : mobs){
			if (map[m.pos] == Terrain.HIGH_GRASS || map[m.pos] == Terrain.FURROWED_GRASS) {
				map[m.pos] = Terrain.GRASS;
				losBlocking[m.pos] = false;
			}

		}

		rollRandomModeMiniBoss();

	}

	public static ArrayList<Room> mobSpawnRooms(Iterable<Room> rooms, java.util.Random generator) {
		ArrayList<Room> weighted = new ArrayList<>();
		for (Room room : rooms) {
			if (room instanceof StandardRoom) {
				for (int i = 0; i < ((StandardRoom) room).mobSpawnWeight(); i++) weighted.add(room);
			}
		}
		Random.shuffle(weighted, generator);
		return weighted;
	}

	/** Interior passable doors do not block the entrance exclusion walk; boundary doors still do. */
	public static boolean[] entranceWalkable(Room entrance, IntSupplier width,
			Supplier<boolean[]> passable, boolean[] solid) {
		return entranceWalkable(() -> entrance, width, passable, solid);
	}

	private static boolean[] entranceWalkable(Supplier<Room> entrance, IntSupplier width,
			Supplier<boolean[]> passable, boolean[] solid) {
		boolean[] walkable = BArray.not(solid, null);
		for (int y = entrance.get().top + 1; y < entrance.get().bottom; y++) {
			for (int x = entrance.get().left + 1; x < entrance.get().right; x++) {
				int cell = x + y * width.getAsInt();
				if (passable.get()[cell]) walkable[cell] = true;
			}
		}
		return walkable;
	}

	/** Uses the already weighted/shuffled room list; failed placement retains the same candidate. */
	public static <T> void createMobs(int width, int depth, int mobsToSpawn, ArrayList<Room> spawnRooms,
			Supplier<T> create, ObjIntConsumer<T> position, BiPredicate<T, Room> canPlace,
			Consumer<T> accept, java.util.Random generator) {
		Iterator<Room> iterator = spawnRooms.iterator();
		T mob = null;
		while (mobsToSpawn > 0) {
			if (mob == null) mob = create.get();
			if (!iterator.hasNext()) iterator = spawnRooms.iterator();
			Room room = iterator.next();
			java.util.Random previous = generator == null ? null : room.swapLayoutRandom(generator);
			try {
				for (int inRoom = 0; inRoom < 2; inRoom++) {
					if (inRoom == 1) mob = create.get();
					int tries = 30;
					do {
						Point point = room.random();
						position.accept(mob, point.x + point.y * width);
						tries--;
					} while (tries >= 0 && !canPlace.test(mob, room));
					if (tries < 0) break;
					mobsToSpawn--;
					accept.accept(mob);
					mob = null;
					if (inRoom == 1 || depth <= 1 || mobsToSpawn == 0 || Random.Int(4, generator) != 0) break;
				}
			} finally {
				if (generator != null) room.swapLayoutRandom(previous);
			}
		}
	}

	private void rollRandomModeMiniBoss() {
		rollRandomModeMiniBoss(Dungeon.hero != null && Dungeon.hero.randomMode, Dungeon.depth,
				Dungeon.generationVersion, mobs,
				m -> ChampionEnemy.RandomMiniBoss.validTarget(m, this instanceof MiningLevel), m -> m.pos, null,
				m -> Buff.affect(m, ChampionEnemy.RandomMiniBoss.class));
	}

	/** Preserves input iteration order; null common uses the live RNG stack. */
	public static <T> void rollRandomModeMiniBoss(boolean randomMode, int depth, Iterable<T> mobs,
			Predicate<T> valid, java.util.Random common, Consumer<T> apply) {
		rollRandomModeMiniBoss(randomMode, depth, 4, mobs, valid, null, common, apply);
	}

	/** Version 5+ orders eligible, uniquely occupied generation cells without using actor identity. */
	public static <T> void rollRandomModeMiniBoss(boolean randomMode, int depth, int generationVersion,
			Iterable<T> mobs, Predicate<T> valid, ToIntFunction<T> position,
			java.util.Random common, Consumer<T> apply) {
		if (!randomMode || depth <= 1) {
			return;
		}
		ArrayList<T> candidates = new ArrayList<>();
		for (T m : mobs) {
			if (valid.test(m)) {
				candidates.add(m);
			}
		}
		if (!candidates.isEmpty()) {
			if (generationVersion >= GenerationPlan.SEPARATE_ITEM_RANDOM_VERSION) {
				candidates.sort(Comparator.comparingInt(position));
			}
			apply.accept(Random.element(candidates, common));
		}
	}

	protected boolean canSpawnCharacterAt(Char ch, int cell) {
		return true;
	}

	@Override
	public int randomRespawnCell( Char ch ) {
		return randomRespawnCell(width(), heroFOV, passable, solid, openSpace, this::exit,
				rooms, roomEntrance, property -> Char.hasProp(ch, property),
				cell -> Actor.findChar(cell) != null, cell -> canSpawnCharacterAt(ch, cell),
				room -> point -> room.canPlaceCharacter(point, this), null);
	}

	/** Grid state and lazy character rules; null RNG retains live room bindings/stack. */
	public static int randomRespawnCell(int width, boolean[] heroFOV, boolean[] passable,
			boolean[] solid, boolean[] openSpace, IntSupplier exit, ArrayList<Room> rooms, Room entrance,
			Predicate<Char.Property> hasProperty, Predicate<Integer> occupied, Predicate<Integer> canSpawn,
			Function<Room, Predicate<Point>> canPlaceCharacter, java.util.Random generator) {
		int count = 0;

		while (true) {

			if (++count > 30) {
				return -1;
			}

			Room room = randomRoom(rooms, StandardRoom.class, generator);
			if (room == null || room == entrance) {
				continue;
			}

			java.util.Random previous = generator == null ? null : room.swapLayoutRandom(generator);
			try {
				Point point = room.random(1);
				int cell = point.x + point.y * width;
				if (!heroFOV[cell]
						&& !occupied.test(cell)
						&& passable[cell]
						&& canSpawn.test(cell)
						&& !solid[cell]
						&& (!hasProperty.test(Char.Property.LARGE) || openSpace[cell])
						&& canPlaceCharacter.apply(room).test(new Point(cell % width, cell / width))
						&& cell != exit.getAsInt()) {
					return cell;
				}
			} finally {
				if (generator != null) room.swapLayoutRandom(previous);
			}

		}
	}
	
	@Override
	public int randomDestination( Char ch ) {
		boolean large = Char.hasProp(ch, Char.Property.LARGE);
		for (int attempt = 0; attempt < 30; attempt++) {
			Room room = Random.element( rooms );
			if (room == null) {
				continue;
			}

			ArrayList<Point> points = room.charPlaceablePoints(this);
			if (!points.isEmpty()){
				int cell = pointToCell(Random.element(points));
				if (passable[cell] && (!large || openSpace[cell])) {
					return cell;
				}
			}
		}

		ArrayList<Integer> fallback = new ArrayList<>();
		for (int i = 0; i < length(); i++) {
			if (passable[i] && (!large || openSpace[i]) && !(room(i) instanceof ShopRoom)) {
				fallback.add(i);
			}
		}
		return fallback.isEmpty() ? (ch == null ? -1 : ch.pos) : Random.element(fallback);
	}
	
	protected void createNaturalItems() {
		if (contentBuild != null) {
			for (com.shatteredpixel.shatteredpixeldungeon.items.ContentPlan.Source source : contentBuild.floor.sources) {
				if (source.kind != com.shatteredpixel.shatteredpixeldungeon.items.ContentPlan.Kind.NATURAL) continue;
				for (int i = 0; i < source.containers.size(); i++) {
					int cell = randomDropCell();
					if (cell < 0) throw new IllegalStateException("No landing cell for planned natural item");
					clearDropCellGrass(cell);
					contentBuild.placeContainer(this, source, i, cell);
				}
			}
			return;
		}
		
		// drops 3/4/5 items 60%/30%/10% of the time
		int nItems;
		if (Dungeon.generationVersion < GenerationPlan.SHARED_RULES_VERSION) {
			nItems = 3 + Random.chances(new float[]{6, 3, 1});
			if (feeling == Feeling.LARGE) nItems += 2;
		} else {
			nItems = plannedNaturalItems == null
					? GenerationPlan.naturalItemCount(feeling == Feeling.LARGE, itemGenerationRandom())
					: plannedNaturalItems.size();
		}
		
		for (int i=0; i < nItems; i++) {

			Item toDrop = Dungeon.generationVersion < GenerationPlan.SHARED_RULES_VERSION || plannedNaturalItems == null
					? generateItem(null, false) : plannedNaturalItems.get(i);
			if (toDrop == null) continue;

			int cell = randomDropCell();
			clearDropCellGrass(cell);

			Heap.Type type = naturalItemHeap(naturalItemMimicDecision(toDrop, cell),
					() -> findMob(cell) != null, () -> Dungeon.depth, toDrop instanceof Artifact,
					toDrop::isUpgradable, toDrop::level, MimicTooth::mimicChanceMultiplier,
					mimic -> mobs.add(Mimic.spawnAt(cell, mimic, true, this, toDrop)), null);
			if (type == null) continue;
			if (type == Heap.Type.LOCKED_CHEST) {
				Heap dropped = drop(toDrop, cell);
				if (heaps.get(cell) == dropped) {
					dropped.type = Heap.Type.LOCKED_CHEST;
					addItemToSpawn(new GoldenKey(Dungeon.depth));
				}
			} else {
				Heap dropped = drop( toDrop, cell );
				dropped.type = type;
				if (type == Heap.Type.SKELETON){
					dropped.setHauntedIfCursed();
				}
			}
			
		}

	}

	@Override
	protected void createItems() {
		createNaturalItems();
		createItems(itemsToSpawn, this::randomDropCell, item -> item instanceof TrinketCatalyst,
				item -> Dungeon.isChallenged(Challenges.EXTREME_ENVIRONMENT)
						&& Dungeon.isChallenged(Challenges.MAX_WHEAT) && item instanceof ScrollOfMetamorphosis,
				this::drop, (heap, type) -> heap.type = type,
				cell -> drop(contentBuild == null ? new GoldenKey(Dungeon.depth)
						: contentBuild.takeLevelObjective(TrinketCatalyst.class, GoldenKey.class), cell).type = Heap.Type.HEAP,
				(item, cell) -> mobs.add(TransformMimic.spawnAt(cell, TransformMimic.class, item)),
				this::clearDropCellGrass);

		//use separate generator(s) for this to prevent held items, meta progress, and talents from affecting levelgen
		//we can use a random long for these as they will be the same longs every time

		Random.pushGenerator( Random.Long() );
		try {
			if (contentBuild == null) {
				createTorches(() -> Dungeon.isChallenged(Challenges.DARKNESS), () -> feeling == Feeling.LARGE,
						this::randomDropCell, this::clearDropCellGrass, cell -> drop(new Torch(), cell));
			} else {
				for (com.shatteredpixel.shatteredpixeldungeon.items.ContentPlan.Source source : contentBuild.floor.sources) {
					if (!source.isDarknessTorchSupply()) continue;
					for (Item torch : contentBuild.take(source)) {
						int cell = randomDropCell();
						clearDropCellGrass(cell);
						drop(torch, cell);
					}
				}
			}
		} finally {
			Random.popGenerator();
		}

		Random.pushGenerator( Random.Long() );
			ArrayList<Item> bones = Bones.get();
			if (bones != null) {
				int cell = randomDropCell();
				clearDropCellGrass(cell);
				for (Item item : bones) drop(item, cell).setHauntedIfCursed().type = Heap.Type.REMAINS;
			}
		Random.popGenerator();

		Random.pushGenerator( Random.Long() );
			DriedRose rose = Dungeon.hero.belongings.getItem( DriedRose.class );
			if (driedRosePetalGenerationEnabled()
					&& rose != null && rose.isIdentified() && !rose.cursed && Ghost.Quest.completed()){
				//aim to drop 1 petal every 2 floors
				int petalsNeeded = (int) Math.ceil((float)((driedRosePetalProgressDepth() / 2)
						- rose.droppedPetals) / 3);

				for (int i=1; i <= petalsNeeded; i++) {
					//the player may miss a single petal and still max their rose.
					if (driedRosePetalGenerationAllowed(rose)) {
						Item item = new DriedRose.Petal();
						int cell = randomDropCell();
						drop( item, cell ).type = Heap.Type.HEAP;
						clearDropCellGrass(cell);
						rose.droppedPetals++;
					}
				}
			}
		Random.popGenerator();

		Random.pushGenerator( Random.Long() );
			createLakeSwordScabbard();
		Random.popGenerator();

		//cached rations try to drop in a special room on floors 2/4/7, to a max of 2/3
		//we incremented dropped by 2 for compatibility with pre-v2.4 saves (when the talent dropped 4/6 items)
		Random.pushGenerator( Random.Long() );
			if (Dungeon.hero.hasTalent(Talent.CACHED_RATIONS)){
				Talent.CachedRationsDropped dropped = Buff.affect(Dungeon.hero, Talent.CachedRationsDropped.class);
				int targetFloor = (int)(2 + dropped.count());
				if (dropped.count() > 4) targetFloor++;
				if (Dungeon.depth >= targetFloor && dropped.count() < 2 + 2*Dungeon.hero.pointsInTalent(Talent.CACHED_RATIONS)){
					int cell = cachedRationCell();
					if (cell >= 0) {
						clearDropCellGrass(cell);
						drop(new SupplyRation(), cell).type = Heap.Type.CHEST;
						dropped.countUp(2);
					}
				}
			}
		Random.popGenerator();

		//guide pages
		Random.pushGenerator( Random.Long() );
			Collection<String> allPages = Document.ADVENTURERS_GUIDE.pageNames();
			ArrayList<String> missingPages = new ArrayList<>();
			for ( String page : allPages){
				if (!Document.ADVENTURERS_GUIDE.isPageFound(page)){
					missingPages.add(page);
				}
			}

			//a total of 6 pages drop randomly, the rest are specially dropped or are given at the start
			missingPages.remove(Document.GUIDE_SEARCHING);
			missingPages.remove(Document.GUIDE_METAMORPHOSIS_PRISM);

			//chance to find a page is 0/25/50/75/100% for floors 1/2/3/4/5+
			//float dropChance = 0.25f*(Dungeon.depth-1);
			float dropChance = 1f;
			if (!missingPages.isEmpty() && Random.Float() < dropChance){
				GuidePage p = new GuidePage();
				p.page(missingPages.get(0));
				int cell = randomDropCell();
				clearDropCellGrass(cell);
				drop( p, cell );
			}
		Random.popGenerator();

		//lore pages
		//TODO a fair bit going on here, I might want to refactor/externalize this in the future
		Random.pushGenerator( Random.Long() );
			if (Document.ADVENTURERS_GUIDE.allPagesFound()){

				int region = 1+(Dungeon.depth-1)/5;

				Document regionDoc;
				switch( region ){
					default: regionDoc = null; break;
					case 1: regionDoc = Document.SEWERS_GUARD; break;
					case 2: regionDoc = Document.PRISON_WARDEN; break;
					case 3: regionDoc = Document.CAVES_EXPLORER; break;
					case 4: regionDoc = Document.CITY_WARLOCK; break;
					case 5: regionDoc = Document.HALLS_KING; break;
				}

				if (regionDoc != null && !regionDoc.allPagesFound()) {

					Dungeon.LimitedDrops limit = limitedDocs.get(regionDoc);

					if (limit == null || !limit.dropped()) {

						float totalPages = 0;
						float pagesFound = 0;
						String pageToDrop = null;
						for (String page : regionDoc.pageNames()) {
							totalPages++;
							if (!regionDoc.isPageFound(page)) {
								if (pageToDrop == null) {
									pageToDrop = page;
								}
							} else {
								pagesFound++;
							}
						}
						float percentComplete = pagesFound / totalPages;

						// initial value is the first floor in a region
						int targetFloor = 5*(region-1) + 1;
						targetFloor += Math.round(3*percentComplete);

						//TODO maybe drop last page in boss floor with custom logic?
						if (Dungeon.depth >= targetFloor){
							DocumentPage page = RegionLorePage.pageForDoc(regionDoc);
							page.page(pageToDrop);
							int cell = randomDropCell();
							clearDropCellGrass(cell);
							drop(page, cell);
							if (limit != null) limit.drop();
						}

					}

				}

			}
		Random.popGenerator();

		// Keep the legacy draw so other placements retain their original stream.
		long ebonySeed = Random.Long();
		if (contentBuild == null) {
			Random.pushGenerator(ebonySeed);
			try {
				createEbonyMimic(MimicTooth::ebonyMimicChance, () -> heaps.valueList(),
						heap -> heap.type == Heap.Type.HEAP && !(room(heap.pos) instanceof SpecialRoom)
								&& findMob(heap.pos) == null, heap -> heap.pos,
						this::exit, cell -> findMob(cell) != null, this::length, cell -> map[cell],
						cell -> {
							if (itemGenerationRandom() == null) {
								mobs.add(Mimic.spawnAt(cell, EbonyMimic.class, false, this));
							} else {
								Generator.State base = Generator.snapshot();
								Mimic mimic = Mimic.spawnAt(cell, EbonyMimic.class, false,
										GenerationPlan.Context.capture(), MimicTooth.stealthyMimics(),
										Dungeon.challenges, base.copy(), Random.seeded(Random.Long()));
								for (Item item : mimic.items) if (item instanceof Artifact) {
									Generator.claimArtifact(item.getClass().asSubclass(Artifact.class), base);
								}
								Generator.restore(base);
								mobs.add(mimic);
							}
						}, null);
			} finally {
				Random.popGenerator();
			}
		}
		//extra spyglass loot
		java.util.Random source = Dungeon.generationVersion >= GenerationPlan.SEPARATE_ITEM_RANDOM_VERSION
				? itemGenerationRandom() : null;
		Generator.State base = source == null ? null : Generator.snapshot();
		Generator.State extra = base == null ? null : base.copy();
		java.util.Random extraSource = source == null ? null : Random.seeded(source.nextLong());
		GenerationPlan.Context context = source == null ? null : GenerationPlan.Context.capture();
		try {
			createItems(source == null ? this::itemGenerationRandom : () -> extraSource,
					CrackedSpyglass::extraLootChance, this::randomDropCell,
					this::clearDropCellGrass, () -> {
						if (extra == null) return generateItem(null, true);
						Item item = extra.nextItem(null, context, true, extraSource).create();
						if (item instanceof Artifact) {
							Generator.claimArtifact(item.getClass().asSubclass(Artifact.class), base);
						}
						return item;
					}, this::drop, heap -> heap.hidden = true, null);
		} finally {
			if (base != null) Generator.restore(base);
		}

	}

	// The seed plan normally predates talent selection. Leave all planned drops in place.
	void placeWantAllKeys() {
		int points = Dungeon.hero == null ? 0 : Dungeon.hero.pointsInTalent(Talent.WANT_ALL);
		if (points <= contentBuild.floor.context.wantAllPoints) return;
		java.util.Random random = Random.seeded(levelSeed() ^ 0x57414E54414C4CL);
		for (ContentPlan.Source source : contentBuild.floor.sources) {
			if (!ContentRewards.extraCrystalKey(source.carrier, points)
					|| ContentRewards.extraCrystalKey(source.carrier, contentBuild.floor.context.wantAllPoints)) continue;
			int cell = randomDropCell(StandardRoom.class, null, random);
			if (cell >= 0) {
				clearDropCellGrass(cell);
				drop(new CrystalKey(Dungeon.depth), cell);
			}
		}
	}

	void createExoticCrystalsLoot() {
		if (Dungeon.bossLevel()) return;
		float chance = ExoticCrystals.extraConsumableChance();
		if (chance <= 0f) return;

		// This optional drop must neither advance a floor's streams nor draw from the shared decks.
		java.util.Random bonusRandom = Random.seeded(levelSeed() ^ 0x45584F544943L);
		if (bonusRandom.nextFloat() >= chance) return;

		int cell = randomDropCell(StandardRoom.class,
				(room, point) -> traps.get(pointToCell(point)) == null && !pit[pointToCell(point)], bonusRandom);
		if (cell < 0) return;
		Generator.Category category = bonusRandom.nextBoolean() ? Generator.Category.POTION : Generator.Category.SCROLL;
		Item item = Generator.snapshot().nextItem(category, GenerationPlan.Context.capture(), bonusRandom).create();
		clearDropCellGrass(cell);
		drop(item, cell);
	}

	/** Child-stream ownership remains with the caller, including empty and failing stages. */
	public static void createTorches(BooleanSupplier darkness, BooleanSupplier large,
			IntSupplier randomCell, IntConsumer trim, IntConsumer drop) {
		if (darkness.getAsBoolean()) {
			int cell = randomCell.getAsInt();
			trim.accept(cell);
			drop.accept(cell);
			if (large.getAsBoolean()) {
				cell = randomCell.getAsInt();
				trim.accept(cell);
				drop.accept(cell);
			}
		}
	}

	void placeContentEbonyMimic() {
		if (Dungeon.bossLevel()) return;
		float chance = MimicTooth.ebonyMimicChance();
		if (chance <= 0) return;
		java.util.Random random = Random.seeded(levelSeed() ^ 0x45424f4e59544f4fL);
		createEbonyMimic(() -> chance, () -> heaps.valueList(),
				heap -> heap.type == Heap.Type.HEAP && !(room(heap.pos) instanceof SpecialRoom)
						&& !solid[heap.pos] && !pit[heap.pos] && traps.get(heap.pos) == null
						&& findMob(heap.pos) == null, heap -> heap.pos,
				this::exit, cell -> cell < 0 || cell >= length() || traps.get(cell) != null
						|| findMob(cell) != null, this::length, cell -> map[cell],
				cell -> contentBuild.placeToothEbonyMimic(this, cell, random), random);
	}

	/** Heap traversal order and dynamic exit/map reads match the live selection. */
	public static <H> void createEbonyMimic(Supplier<Float> chance, Supplier<? extends Iterable<H>> heaps,
			Predicate<H> eligible, ToIntFunction<H> position, IntSupplier exit, IntPredicate occupied,
			IntSupplier length, IntUnaryOperator terrain, IntConsumer spawn, java.util.Random generator) {
		if (Random.Float(generator) < chance.get()) {
			ArrayList<Integer> candidates = new ArrayList<>();
			if (Random.Int(2, generator) == 0) {
				for (H heap : heaps.get()) if (eligible.test(heap)) candidates.add(position.applyAsInt(heap));
			}
			if (candidates.isEmpty()) {
				if (Random.Int(5, generator) == 0 && !occupied.test(exit.getAsInt())) candidates.add(exit.getAsInt());
				else for (int i = 0; i < length.getAsInt(); i++) {
					if (terrain.applyAsInt(i) == Terrain.DOOR && !occupied.test(i)) candidates.add(i);
				}
			}
			Integer cell = Random.element(candidates, generator);
			if (cell != null) spawn.accept(cell);
		}
	}

	/** Final spyglass loot only; retain the original child-stream and failure prefix. */
	public static <T, H> void createItems(Supplier<java.util.Random> itemRandom, Supplier<Float> extraLootChance,
			IntSupplier randomCell, IntConsumer trim, Supplier<T> generateItem,
			BiFunction<T, Integer, H> drop, Consumer<H> hide, java.util.Random common) {
		Random.pushGenerator(common == null ? Random.Long() : common.nextLong());
		createItems(itemRandom, extraLootChance, randomCell, trim, generateItem, drop, hide);
		Random.popGenerator();
	}

	/** Unbound final-loot core; pure callers own the child stream and bind it through their callbacks. */
	public static <T, H> void createItems(Supplier<java.util.Random> itemRandom, Supplier<Float> extraLootChance,
			IntSupplier randomCell, IntConsumer trim, Supplier<T> generateItem,
			BiFunction<T, Integer, H> drop, Consumer<H> hide) {
		int items = (int)(Random.Float(itemRandom.get()) + extraLootChance.get());
		for (int i = 0; i < items; i++){
			int cell = randomCell.getAsInt();
			trim.accept(cell);
			hide.accept(drop.apply(generateItem.get(), cell));
		}
	}

	protected int driedRosePetalProgressDepth() {
		return Dungeon.depth;
	}

	protected boolean driedRosePetalGenerationEnabled() {
		return Dungeon.branch == 0;
	}

	protected boolean driedRosePetalGenerationAllowed(DriedRose rose) {
		return rose.droppedPetals < 11;
	}

	protected boolean lakeSwordScabbardGenerationEnabled() {
		return Dungeon.branch == 0;
	}

	protected void createLakeSwordScabbard() {
		if (!lakeSwordScabbardGenerationEnabled() || Dungeon.hero == null
				|| !LakeSword.hasUnsheathedSword(Dungeon.hero)) return;
		int cell = lakeSwordScabbardDropCell();
		if (cell < 0) return;
		drop(new LakeSword.Scabbard(), cell).type = Heap.Type.HEAP;
		clearDropCellGrass(cell);
	}

	private void clearDropCellGrass(int cell) {
		if (map[cell] == Terrain.HIGH_GRASS || map[cell] == Terrain.FURROWED_GRASS) {
			map[cell] = Terrain.GRASS;
			losBlocking[cell] = false;
		}
	}

	public enum NaturalItemMimicDecision {
		DEFAULT,
		MIMIC,
		NORMAL
	}

	/** Uses the original pending iterator; catalysts publish their key before either grass trim. */
	public static <T, H> void createItems(Iterable<T> pending, IntSupplier randomCell,
			Predicate<T> catalyst, Predicate<T> transform, BiFunction<T, Integer, H> drop,
			BiConsumer<H, Heap.Type> setType, IntConsumer key, ObjIntConsumer<T> spawn, IntConsumer trim) {
		for (T item : pending) {
			int cell = randomCell.getAsInt();
			if (catalyst.test(item)) {
				setType.accept(drop.apply(item, cell), Heap.Type.LOCKED_CHEST);
				int keyCell = randomCell.getAsInt();
				key.accept(keyCell);
				trim.accept(keyCell);
			} else if (transform.test(item)) {
				spawn.accept(item, cell);
			} else {
				setType.accept(drop.apply(item, cell), Heap.Type.HEAP);
			}
			trim.accept(cell);
		}
	}

	protected NaturalItemMimicDecision naturalItemMimicDecision(Item item, int cell) {
		return NaturalItemMimicDecision.DEFAULT;
	}

	/** Null denotes an already published mimic; item and heap construction stay at the caller boundary. */
	public static Heap.Type naturalItemHeap(NaturalItemMimicDecision decision, BooleanSupplier occupied,
			IntSupplier depth, boolean artifact, BooleanSupplier upgradable, IntSupplier level,
			Supplier<Float> mimicMultiplier, Consumer<Class<? extends Mimic>> spawn, java.util.Random common) {
		return naturalItemHeap(decision, occupied, depth, artifact, upgradable, level,
				mimicMultiplier, spawn, () -> {}, common);
	}

	public static Heap.Type naturalItemHeap(NaturalItemMimicDecision decision, BooleanSupplier occupied,
			IntSupplier depth, boolean artifact, BooleanSupplier upgradable, IntSupplier level,
			Supplier<Float> mimicMultiplier, Consumer<Class<? extends Mimic>> spawn,
			Runnable ordinaryChestRoll, java.util.Random common) {
		if (decision == NaturalItemMimicDecision.MIMIC && !occupied.getAsBoolean()) {
			spawn.accept(Mimic.class);
			return null;
		}
		boolean allowBase = decision == NaturalItemMimicDecision.DEFAULT;
		Heap.Type type;
		switch (Random.Int(20, common)) {
		case 0:
			type = Heap.Type.SKELETON;
			break;
		case 1: case 2: case 3: case 4:
			ordinaryChestRoll.run();
			if (allowBase && Random.Float(common) < (mimicMultiplier.get() - 1f) / 4f
					&& !occupied.getAsBoolean()) {
				spawn.accept(Mimic.class);
				return null;
			}
			type = Heap.Type.CHEST;
			break;
		case 5:
			if (allowBase && depth.getAsInt() > 1 && !occupied.getAsBoolean()) {
				spawn.accept(Mimic.class);
				return null;
			}
			type = Heap.Type.CHEST;
			break;
		default:
			type = Heap.Type.HEAP;
		}
		if ((artifact && Random.Int(2, common) == 0)
				|| (upgradable.getAsBoolean() && Random.Int(4 - level.getAsInt(), common) == 0)) {
			float mimicChance = 1 / 10f * mimicMultiplier.get();
			if (allowBase && depth.getAsInt() > 1 && Random.Float(common) < mimicChance
					&& !occupied.getAsBoolean()) {
				spawn.accept(GoldenMimic.class);
				return null;
			}
			return Heap.Type.LOCKED_CHEST;
		}
		return type;
	}

	protected int lakeSwordScabbardDropCell() {
		int cell = randomDropCell();
		if (cell != -1) return cell;
		for (int i = 0; i < length(); i++) {
			if (passable[i] && !solid[i] && i != entrance() && i != exit()
					&& heaps.get(i) == null && findMob(i) == null) return i;
		}
		return entrance();
	}

	private static HashMap<Document, Dungeon.LimitedDrops> limitedDocs = new HashMap<>();
	static {
		limitedDocs.put(Document.SEWERS_GUARD, Dungeon.LimitedDrops.LORE_SEWERS);
		limitedDocs.put(Document.PRISON_WARDEN, Dungeon.LimitedDrops.LORE_PRISON);
		limitedDocs.put(Document.CAVES_EXPLORER, Dungeon.LimitedDrops.LORE_CAVES);
		limitedDocs.put(Document.CITY_WARLOCK, Dungeon.LimitedDrops.LORE_CITY);
		limitedDocs.put(Document.HALLS_KING, Dungeon.LimitedDrops.LORE_HALLS);
	}
	
	public ArrayList<Room> rooms() {
		return new ArrayList<>(rooms);
	}

	void clearLockedRoomCarrierTraps() {
		for (Trap trap : traps.valueList()) {
			int cell = trap.pos;
			if (map[cell] != Terrain.TRAP && map[cell] != Terrain.SECRET_TRAP) continue;
			Room room = room(cell);
			Heap heap = room instanceof CryptRoom ? heaps.get(cell) : null;
			if ((room instanceof StatueRoom && findMob(cell) instanceof Statue)
					|| (heap != null && heap.type == Heap.Type.TOMB)) {
				Level.set(cell, Terrain.EMPTY, this);
			}
		}
	}
	
	protected Room randomRoom( Class<?extends Room> type ) {
		return randomRoom(rooms, type, null);
	}

	/** Mutates the supplied roster just like the live shuffle, including unsuccessful searches. */
	public static Room randomRoom(ArrayList<Room> rooms, Class<? extends Room> type,
			java.util.Random generator) {
		Random.shuffle(rooms, generator);
		for (Room room : rooms) {
			if (type.isAssignableFrom(room.layoutType())) return room;
		}
		return null;
	}

	public Room room (Class<?extends Room> type){
		for (Room r : rooms) {
			if (type.isInstance(r)) {
				return r;
			}
		}

		return null;
	}
	
	public Room room( int pos ) {
		for (Room room : rooms) {
			if (room.inside( cellToPoint(pos) )) {
				return room;
			}
		}
		
		return null;
	}

	protected int randomDropCell(){
		return randomDropCell(StandardRoom.class);
	}
	
	protected int randomDropCell( Class<?extends Room> roomType ) {
		return randomDropCell(roomType, null);
	}

	private int cachedRationCell() {
		IntPredicate validTerrain = cell -> map[cell] != Terrain.EMPTY_SP
				&& map[cell] != Terrain.WATER && map[cell] != Terrain.PEDESTAL;
		if (contentBuild != null) {
			int cell = randomDropCell(SpecialRoom.class, (room, point) -> !(room instanceof SecretRoom)
					&& !(room instanceof ShopRoom) && validTerrain.test(pointToCell(point)));
			if (cell >= 0) return cell;
			return randomDropCell(StandardRoom.class, (room, point) -> validTerrain.test(pointToCell(point)));
		}

		int tries = 100;
		do {
			int cell = randomDropCell(SpecialRoom.class);
			if (cell >= 0 && !(room(cell) instanceof SecretRoom)
					&& !(room(cell) instanceof ShopRoom) && validTerrain.test(cell)) return cell;
		} while (tries-- > 0);
		return -1;
	}

	private int randomDropCell(Class<? extends Room> roomType, BiPredicate<Room, Point> extraFilter) {
		return randomDropCell(roomType, extraFilter, null);
	}

	private int randomDropCell(Class<? extends Room> roomType, BiPredicate<Room, Point> extraFilter,
			java.util.Random generator) {
		return randomDropCell(width(), passable, solid, this::exit, rooms, roomEntrance, roomType,
				cell -> heaps.get(cell) != null, cell -> findMob(cell) != null,
				room -> point -> room.canPlaceItem(point, this)
						&& (extraFilter == null || extraFilter.test(room, point)), cell -> {
					Trap t = traps.get(cell);
					return t instanceof BurningTrap || t instanceof BlazingTrap
							|| t instanceof ChillingTrap || t instanceof FrostTrap
							|| t instanceof ExplosiveTrap || t instanceof DisintegrationTrap
							|| t instanceof PitfallTrap;
				}, generator);
	}

	/** Item-destroying traps are rejected only after all other placement checks succeed. */
	public static int randomDropCell(int width, boolean[] passable, boolean[] solid, IntSupplier exit,
			ArrayList<Room> rooms, Room entrance, Class<? extends Room> roomType,
			Predicate<Integer> hasHeap, Predicate<Integer> occupied,
			Function<Room, Predicate<Point>> canPlaceItem, Predicate<Integer> destructiveTrap,
			java.util.Random generator) {
		int tries = 100;
		while (tries-- > 0) {
			Room room = randomRoom(rooms, roomType, generator);
			if (room == null){
				return -1;
			}
			if (room != entrance) {
				java.util.Random previous = generator == null ? null : room.swapLayoutRandom(generator);
				try {
					Point point = room.random();
					int pos = point.x + point.y * width;
					if (passable[pos] && !solid[pos]
							&& pos != exit.getAsInt()
							&& !hasHeap.test(pos)
							&& canPlaceItem.apply(room).test(new Point(pos % width, pos / width))
							&& !occupied.test(pos)
							&& !destructiveTrap.test(pos)) {
						return pos;
					}
				} finally {
					if (generator != null) room.swapLayoutRandom(previous);
				}
			}
		}
		// Keep the sampling stream unchanged; only exhaustively search after it fails.
		for (Room room : rooms) {
			if (room == entrance || !roomType.isAssignableFrom(room.layoutType())) continue;
			java.util.Random previous = generator == null ? null : room.swapLayoutRandom(generator);
			try {
				for (int y = Math.max(1, room.top + 1); y < Math.min(room.bottom, passable.length / width - 1); y++) {
					for (int x = Math.max(1, room.left + 1); x < Math.min(room.right, width - 1); x++) {
						int pos = x + y * width;
						if (passable[pos] && !solid[pos]
								&& pos != exit.getAsInt()
								&& !hasHeap.test(pos)
								&& canPlaceItem.apply(room).test(new Point(x, y))
								&& !occupied.test(pos)
								&& !destructiveTrap.test(pos)) {
							return pos;
						}
					}
				}
			} finally {
				if (generator != null) room.swapLayoutRandom(previous);
			}
		}
		return -1;
	}
	
	@Override
	public int fallCell( boolean fallIntoPit ) {
		if (fallIntoPit) {
			for (Room room : rooms) {
				if (room instanceof PitRoom) {
					ArrayList<Integer> candidates = new ArrayList<>();
					for (Point p : room.getPoints()){
						int cell = pointToCell(p);
						if (passable[cell] &&
								findMob(cell) == null){
							candidates.add(cell);
						}
					}

					if (!candidates.isEmpty()){
						return Random.element(candidates);
					}
				}
			}
		}
		
		return super.fallCell( fallIntoPit );
	}

	@Override
	public float levelExplorePercent( int depth ) {

		//A room is considered not explored if:
		HashSet<Room> missedRooms = new HashSet<>();

		//There are levelgen heaps which are undiscovered, in an openable container, or which contain keys
		for (Heap h : heaps.valueList()){
			if (h.autoExplored) continue;

			//we ignore crystal chests too as not all are openable
			if (!h.seen || (h.type != Heap.Type.HEAP && h.type != Heap.Type.FOR_SALE && h.type != Heap.Type.CRYSTAL_CHEST)){
				missedRooms.add(room(h.pos));
			} else {
				for (Item i : h.items){
					if (i instanceof Key){
						missedRooms.add(room(h.pos));
						break;
					}
				}
			}
		}

		//There is magical fire (blocks items) or sacrificial fire (contains items) in it
		for (Blob b : blobs.values()){
			if (b.volume > 0) {
				if (b instanceof MagicalFireRoom.EternalFire) {
					missedRooms.add(room(MagicalFireRoom.class));
				} else if (b instanceof SacrificialFire) {
					missedRooms.add(room(SacrificeRoom.class));
				}
			}
		}

		//There are undefeated statues or mimics in it
		for (Mob m : mobs.toArray(new Mob[0])){
			if (m.alignment != Char.Alignment.ALLY){
				if (m instanceof Statue && ((Statue) m).levelGenStatue){
					missedRooms.add(room(StatueRoom.class)); //use room the statue came from
				} else if (m instanceof Mimic){
					missedRooms.add(room(m.pos));
				}
			}
		}

		//it contains a barricade, locked door, or hidden door
		for (int i = 0; i < length; i++){
			if (map[i] == Terrain.BARRICADE || map[i] == Terrain.LOCKED_DOOR || map[i] == Terrain.SECRET_DOOR){
				//we use adjacent cells to find the room this is connected to
				// we ignore connection rooms and prefer rooms already missed
				// note that if the tile borders two non-connection rooms, it only counts one
				Room candidate = null;
				for (int j : PathFinder.NEIGHBOURS4){
					if (room(i+j) != null){
						if (candidate == null || !missedRooms.contains(candidate)){
							candidate = room(i+j);
						}
					}
				}
				if (candidate != null) {
					missedRooms.add(candidate);
				}

			}
		}

		//There are unused crystal keys for this room (only one crystal key room can be on each floor)
		// we ignore regular and golden keys as earlier checks would have already caught them
		for (Notes.KeyRecord rec : Notes.getRecords(Notes.KeyRecord.class)){
			if (rec.depth() == depth && rec.type() == CrystalKey.class){
				for (Room r : rooms()){
					if (SpecialRoom.CRYSTAL_KEY_SPECIALS.contains(r.getClass())){
						missedRooms.add(r);
					}
				}
			}
		}


		//Note that it is NOT required for the player to see every tile or discover every trap.

		//score is reduced by 50%/30%/20% for each room missed
		// at 3 rooms missed this gives a score of 0 for the floor.
		//Yes this is a bit harsh, but it's to preserve balance from older versions
		// where a single missed room gave a score of 0.
		switch (missedRooms.size()){
			case 0:
				return 1f;
			case 1:
				return 0.5f;
			case 2:
				return 0.2f;
			default:
				return 0f;
		}


	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( "rooms", rooms );
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		
		rooms = new ArrayList<>( (Collection<Room>) ((Collection<?>) bundle.getCollection( "rooms" )) );
		for (Room r : rooms) {
			r.onLevelLoad( this );
			if (r.isEntrance()){
				roomEntrance = r;
			} else if (r.isExit()){
				roomExit = r;
			}
		}
	}
	
}
