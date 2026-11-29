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

package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.extraction.rooms.RaidRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.MineEntrance;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.MineSmallRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.MineLargeRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.MineGiantRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.BlacksmithRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.RitualSiteRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.vault.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.vault.spd40.VaultRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.vault.spd40.VaultTokensRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.vault.spd40.VaultLongRingsRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.vault.spd40.treasure.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.sewerboss.GooBossRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.sewerboss.SewerBossEntranceRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.sewerboss.SewerBossExitRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.entrance.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.exit.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.zeroroom.TestStatueRoom;
import com.watabou.utils.Point;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;
import com.watabou.utils.Rect;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public abstract class StandardRoom extends Room {
	private static final int[] MIN_COUNTS = {4, 5, 6, 6, 8};
	private static final float[][] COUNT_CHANCES = {{1, 3, 1}, {1, 1}, {2, 1}, {1, 3, 1}, {2, 1}};

	public static int roomCount(int region, boolean forceMax, java.util.Random generator) {
		if (region < 0 || region >= MIN_COUNTS.length) throw new IllegalArgumentException("Invalid room region: " + region);
		return MIN_COUNTS[region] + (forceMax ? COUNT_CHANCES[region].length - 1
				: Random.chances(COUNT_CHANCES[region], generator));
	}
	
	public enum SizeCategory {
		
		NORMAL(4, 10, 1),
		LARGE(10, 14, 2),
		GIANT(14, 18, 3);
		
		public final int minDim, maxDim;
		public final int roomValue;
		
		SizeCategory(int min, int max, int val){
			minDim = min;
			maxDim = max;
			roomValue = val;
		}
		
	}
	
	public SizeCategory sizeCat;
	boolean[] burnedPatch;

	public StandardRoom() {
		setSizeCat();
	}

	protected StandardRoom(SizeCategory size) {
		sizeCat = size;
	}

	@Override
	public Class<? extends StandardRoom> layoutType() {
		return getClass();
	}

	/** Reuses new-room layout rules without constructing contents or drawing constructor RNG. */
	public static StandardRoom forLayout(Class<? extends StandardRoom> type, SizeCategory size, boolean wide) {
		sizeBounds(type, size, wide);
		return new LayoutRoom(type, size, wide);
	}

	private static final class LayoutRoom extends StandardRoom {
		private final Class<? extends StandardRoom> type;
		private final boolean initialWide;

		private LayoutRoom(Class<? extends StandardRoom> type, SizeCategory size, boolean wide) {
			super(size);
			this.type = type;
			initialWide = wide;
		}

		@Override public Class<? extends StandardRoom> layoutType() { return type; }

		@Override protected SizeBounds sizeBounds() {
			boolean wide = initialWide;
			if (com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.vault.spd40.VaultLongRoom.class.isAssignableFrom(type)
					&& width() != height()) wide = width() > height();
			return StandardRoom.sizeBounds(type, sizeCat, wide);
		}

		@Override public void paint(Level level) {
			throw new UnsupportedOperationException("A layout room has no game contents");
		}
	}

	private static final Map<Class<?>, Boolean> ROOM_ROLES;
	static {
		Map<Class<?>, Boolean> roles = new HashMap<>();
		roles.put(MineEntrance.class, true);
		roles.put(VaultEntranceRoom.class, true);
		roles.put(com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.vault.spd40.VaultEntranceRoom.class, true);
		roles.put(CaveEntranceRoom.class, true);
		roles.put(CavesFissureEntranceRoom.class, true);
		roles.put(CellBlockEntranceRoom.class, true);
		roles.put(ChasmBridgeEntranceRoom.class, true);
		roles.put(ChasmEntranceRoom.class, true);
		roles.put(CircleBasinEntranceRoom.class, true);
		roles.put(EntranceRoom.class, true);
		roles.put(HallwayEntranceRoom.class, true);
		roles.put(LibraryHallEntranceRoom.class, true);
		roles.put(LibraryRingEntranceRoom.class, true);
		roles.put(PillarsEntranceRoom.class, true);
		roles.put(RegionDecoBridgeEntranceRoom.class, true);
		roles.put(RegionDecoPatchEntranceRoom.class, true);
		roles.put(RingEntranceRoom.class, true);
		roles.put(RitualEntranceRoom.class, true);
		roles.put(RuinsEntranceRoom.class, true);
		roles.put(StatueLineEntranceRoom.class, true);
		roles.put(StatuesEntranceRoom.class, true);
		roles.put(WaterBridgeEntranceRoom.class, true);
		roles.put(CaveExitRoom.class, false);
		roles.put(CavesFissureExitRoom.class, false);
		roles.put(CellBlockExitRoom.class, false);
		roles.put(ChasmBridgeExitRoom.class, false);
		roles.put(ChasmExitRoom.class, false);
		roles.put(CircleBasinExitRoom.class, false);
		roles.put(CircleWallEntranceRoom.class, true);
		roles.put(CircleWallExitRoom.class, false);
		roles.put(ExitRoom.class, false);
		roles.put(HallwayExitRoom.class, false);
		roles.put(LibraryHallExitRoom.class, false);
		roles.put(LibraryRingExitRoom.class, false);
		roles.put(PillarsExitRoom.class, false);
		roles.put(RegionDecoBridgeExitRoom.class, false);
		roles.put(RegionDecoPatchExitRoom.class, false);
		roles.put(RingExitRoom.class, false);
		roles.put(RitualExitRoom.class, false);
		roles.put(RuinsExitRoom.class, false);
		roles.put(StatueLineExitRoom.class, false);
		roles.put(StatuesExitRoom.class, false);
		roles.put(WaterBridgeExitRoom.class, false);
		ROOM_ROLES = Collections.unmodifiableMap(roles);
	}

	private boolean isLayout(Class<?> type) {
		return type.isAssignableFrom(layoutType());
	}

	@Override public boolean isEntrance() {
		return Boolean.TRUE.equals(roomRole());
	}

	@Override public boolean isExit() {
		return Boolean.FALSE.equals(roomRole());
	}

	private Boolean roomRole() {
		for (Class<?> type = layoutType(); type != null; type = type.getSuperclass()) {
			Boolean role = ROOM_ROLES.get(type);
			if (role != null) return role;
		}
		return null;
	}

	@Override public Rect resize(int w, int h) {
		super.resize(w, h);
		if (isLayout(CircleBasinRoom.class)) {
			if (width() % 2 == 0) right--;
			if (height() % 2 == 0) bottom--;
		} else if (isLayout(LibraryRingRoom.class) && sizeCat == SizeCategory.GIANT) {
			if (width() % 2 == 1) right--;
			if (height() % 2 == 1) bottom--;
		}
		return this;
	}

	@Override public int maxConnections(int direction) {
		if (isLayout(VaultEntranceRoom.class) && (direction == LEFT || direction == BOTTOM)) return 0;
		if (isLayout(BlacksmithRoom.class) && direction == TOP) return 1;
		if (isLayout(VaultTreasureRoom.class)) return 1;
		return super.maxConnections(direction);
	}

	@Override public boolean canConnect(Point p) {
		if (isLayout(com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.vault.spd40.VaultEntranceRoom.class)) {
			return (p.x > left+1 && p.x < right-1) || (p.y > top+1 && p.y < bottom-1);
		}
		if (isLayout(SewerPipeRoom.class)) {
			return super.canConnect(p) && ((p.x > left+1 && p.x < right-1) || (p.y > top+1 && p.y < bottom-1));
		}
		if (isLayout(BlacksmithRoom.class)) {
			if (p.y == top && p.x != left+1 && p.x != right-1 || p.y == top+1) return false;
		}
		if (isLayout(RitualSiteRoom.class) && p.y == top && (p.x-left) % 3 == 0) return false;
		if (isLayout(VaultTokensRoom.class)) {
			if (!super.canConnect(p)) return false;
			return sizeBounds().minWidth > sizeBounds().minHeight
					? p.x < left+5 || p.x > right-5 : p.y < top+5 || p.y > bottom-5;
		}
		if (isLayout(VaultCrossRoom.class)
				|| isLayout(com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.vault.spd40.VaultCrossRoom.class)) {
			Point c = center();
			return (Math.abs(c.x-p.x) <= 1 || Math.abs(c.y-p.y) <= 1) && super.canConnect(p);
		}
		if (isLayout(VaultQuadrantsRoom.class)
				|| isLayout(com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.vault.spd40.VaultQuadrantsRoom.class)) {
			Point c = center();
			return c.x != p.x && c.y != p.y && super.canConnect(p);
		}
		if (isLayout(VaultMultipleEnemyTreasureRoom.class)) {
			Point c = center();
			return (Math.abs(c.x-p.x) <= 3 || Math.abs(c.y-p.y) <= 3) && super.canConnect(p);
		}
		if (isLayout(VaultSingleEnemyTreasureRoom.class) || isLayout(VaultFlamesTreasureRoom.class)) {
			Point c = center();
			return (Math.abs(c.x-p.x) <= 2 || Math.abs(c.y-p.y) <= 2) && super.canConnect(p);
		}
		if (isLayout(VaultFlamePathRoom.class) || isLayout(VaultCircleScanTreasureRoom.class)) {
			Point c = center();
			return (Math.abs(c.x-p.x) > 1 && Math.abs(c.y-p.y) > 1) && super.canConnect(p);
		}
		return super.canConnect(p);
	}

	@Override public boolean canConnect(Room room) {
		if (isLayout(BlacksmithRoom.class) && room.isExit()) return false;
		if (isLayout(VaultTokensRoom.class)) {
			if (room.isEntrance()) return false;
			for (Room first : room.connected.keySet()) {
				if (first.isEntrance()) return false;
				for (Room second : first.connected.keySet()) if (second.isEntrance()) return false;
			}
		}
		Class<? extends Room> vaultEntrance =
				com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.vault.spd40.VaultEntranceRoom.class;
		if ((isLayout(VaultLongRingsRoom.class) && vaultEntrance.isAssignableFrom(room.layoutType()))
				|| (isLayout(vaultEntrance) && VaultLongRingsRoom.class.isAssignableFrom(room.layoutType()))) {
			return false;
		}
		return super.canConnect(room);
	}

	public static final class SizeBounds {
		public final int minWidth, maxWidth, minHeight, maxHeight;

		private SizeBounds(int minWidth, int maxWidth, int minHeight, int maxHeight) {
			this.minWidth = minWidth;
			this.maxWidth = maxWidth;
			this.minHeight = minHeight;
			this.maxHeight = maxHeight;
		}
	}

	private static final SizeBounds WIDE_BOUNDS = new SizeBounds(21, 21, 11, 11);
	private static final SizeBounds TALL_BOUNDS = new SizeBounds(11, 11, 21, 21);
	private static final Map<Class<? extends StandardRoom>, SizeBounds[]> SIZE_BOUNDS;
	static {
		Map<Class<? extends StandardRoom>, SizeBounds[]> bounds = new HashMap<>();
		minimumBounds(bounds, StandardRoom.class, 0, 0);
		minimumBounds(bounds, CaveRoom.class, 5, 0);
		minimumBounds(bounds, ChasmRoom.class, 5, 0);
		minimumBounds(bounds, FissureRoom.class, 5, 0);
		minimumBounds(bounds, HallwayRoom.class, 5, 0);
		minimumBounds(bounds, PlantsRoom.class, 5, 0);
		minimumBounds(bounds, RegionDecoPatchRoom.class, 5, 0);
		minimumBounds(bounds, StandardBridgeRoom.class, 5, 0);
		minimumBounds(bounds, StatueLineRoom.class, 5, 0);
		minimumBounds(bounds, SuspiciousChestRoom.class, 5, 0);
		minimumBounds(bounds, EntranceRoom.class, 5, 0);
		minimumBounds(bounds, ExitRoom.class, 5, 0);
		minimumBounds(bounds, PlatformRoom.class, 6, 0);
		minimumBounds(bounds, MineSmallRoom.class, 6, 0);
		minimumBounds(bounds, AquariumRoom.class, 7, 0);
		minimumBounds(bounds, CavesFissureRoom.class, 7, 0);
		minimumBounds(bounds, LibraryHallRoom.class, 7, 0);
		minimumBounds(bounds, PillarsRoom.class, 7, 0);
		minimumBounds(bounds, RingRoom.class, 7, 0);
		minimumBounds(bounds, SegmentedRoom.class, 7, 0);
		minimumBounds(bounds, SewerPipeRoom.class, 7, 0);
		minimumBounds(bounds, SkullsRoom.class, 7, 0);
		minimumBounds(bounds, StatuesRoom.class, 7, 0);
		minimumBounds(bounds, StudyRoom.class, 7, 0);
		minimumBounds(bounds, MineEntrance.class, 7, 0);
		minimumBounds(bounds, CaveEntranceRoom.class, 7, 0);
		minimumBounds(bounds, ChasmBridgeEntranceRoom.class, 7, 0);
		minimumBounds(bounds, ChasmEntranceRoom.class, 7, 0);
		minimumBounds(bounds, RegionDecoPatchEntranceRoom.class, 7, 0);
		minimumBounds(bounds, RuinsEntranceRoom.class, 7, 0);
		minimumBounds(bounds, StatueLineEntranceRoom.class, 7, 0);
		minimumBounds(bounds, WaterBridgeEntranceRoom.class, 7, 0);
		minimumBounds(bounds, CaveExitRoom.class, 7, 0);
		minimumBounds(bounds, ChasmBridgeExitRoom.class, 7, 0);
		minimumBounds(bounds, ChasmExitRoom.class, 7, 0);
		minimumBounds(bounds, RegionDecoPatchExitRoom.class, 7, 0);
		minimumBounds(bounds, RuinsExitRoom.class, 7, 0);
		minimumBounds(bounds, StatueLineExitRoom.class, 7, 0);
		minimumBounds(bounds, WaterBridgeExitRoom.class, 7, 0);
		minimumBounds(bounds, com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.exit.LibraryHallRoom.class, 7, 0);
		minimumBounds(bounds, SewerBossEntranceRoom.class, 7, 0);
		minimumBounds(bounds, CirclePitRoom.class, 8, 0);
		minimumBounds(bounds, BlacksmithRoom.class, 8, 0);
		minimumBounds(bounds, RegionDecoBridgeEntranceRoom.class, 8, 0);
		minimumBounds(bounds, RegionDecoBridgeExitRoom.class, 8, 0);
		minimumBounds(bounds, SewerBossExitRoom.class, 8, 0);
		minimumBounds(bounds, LibraryRingRoom.class, 9, 0);
		minimumBounds(bounds, RitualRoom.class, 9, 0);
		minimumBounds(bounds, RitualSiteRoom.class, 10, 0);
		minimumBounds(bounds, CircleWallEntranceRoom.class, 11, 0);
		minimumBounds(bounds, CircleWallExitRoom.class, 11, 0);
		minimumBounds(bounds, LibraryRingEntranceRoom.class, 13, 0);
		minimumBounds(bounds, LibraryRingExitRoom.class, 13, 0);
		minimumBounds(bounds, CircleBasinRoom.class, 0, 1);
		SizeBounds[] mineLarge = new SizeBounds[SizeCategory.values().length];
		SizeBounds[] vault = new SizeBounds[mineLarge.length];
		SizeBounds[] statue = new SizeBounds[mineLarge.length];
		for (SizeCategory size : SizeCategory.values()) {
			mineLarge[size.ordinal()] = new SizeBounds(11, size.maxDim, 11, size.maxDim);
			vault[size.ordinal()] = new SizeBounds(11, 11, 11, 11);
			statue[size.ordinal()] = new SizeBounds(size.minDim, 7, size.minDim, 7);
		}
		bounds.put(MineLargeRoom.class, mineLarge);
		bounds.put(VaultRoom.class, vault);
		bounds.put(TestStatueRoom.class, statue);
		SIZE_BOUNDS = Collections.unmodifiableMap(bounds);
	}

	private static void minimumBounds(Map<Class<? extends StandardRoom>, SizeBounds[]> bounds,
			Class<? extends StandardRoom> type, int floor, int offset) {
		SizeBounds[] values = new SizeBounds[SizeCategory.values().length];
		for (SizeCategory size : SizeCategory.values()) {
			int min = Math.max(floor, size.minDim + offset);
			values[size.ordinal()] = new SizeBounds(min, size.maxDim, min, size.maxDim);
		}
		bounds.put(type, values);
	}

	public static SizeBounds sizeBounds(Class<? extends StandardRoom> type, SizeCategory size) {
		if (type == null || !StandardRoom.class.isAssignableFrom(type) || size == null) {
			throw new IllegalArgumentException("A standard room type and size are required");
		}
		if (hasOrientedBounds(type)) {
			throw new IllegalArgumentException("A long room requires an explicit orientation");
		}
		for (Class<?> current = type; current != null; current = current.getSuperclass()) {
			SizeBounds[] bounds = SIZE_BOUNDS.get(current);
			if (bounds != null) return bounds[size.ordinal()];
		}
		throw new IllegalArgumentException("Unknown standard room type: " + type);
	}

	public static SizeBounds sizeBounds(Class<? extends StandardRoom> type, SizeCategory size, boolean wide) {
		if (type != null && size != null && hasOrientedBounds(type)) return wide ? WIDE_BOUNDS : TALL_BOUNDS;
		return sizeBounds(type, size);
	}

	private static boolean hasOrientedBounds(Class<?> type) {
		return VaultLongRoom.class.isAssignableFrom(type)
				|| com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.vault.spd40.VaultLongRoom.class.isAssignableFrom(type);
	}

	protected SizeBounds sizeBounds() {
		return sizeBounds(layoutType(), sizeCat);
	}

	// Shared metadata also allows room selection without constructing a room.
	private static final Map<Class<? extends StandardRoom>, float[]> SIZE_CHANCES;
	static {
		Map<Class<? extends StandardRoom>, float[]> sizes = new HashMap<>();
		sizes.put(RaidRoom.class, new float[]{4, 1, 0});
		sizes.put(MineEntrance.class, new float[]{1, 0, 0});
		sizes.put(MineGiantRoom.class, new float[]{0, 0, 1});
		sizes.put(MineLargeRoom.class, new float[]{0, 1, 0});
		sizes.put(MineSmallRoom.class, new float[]{1, 0, 0});
		sizes.put(AlternatingTrapsRoom.class, new float[]{0, 1, 0});
		sizes.put(VaultRoom.class, new float[]{0, 1, 0});
		sizes.put(VaultCircleRoom.class, new float[]{0, 1, 0});
		sizes.put(VaultCrossRoom.class, new float[]{0, 1, 0});
		sizes.put(VaultEnemyCenterRoom.class, new float[]{0, 1, 0});
		sizes.put(VaultEntranceRoom.class, new float[]{0, 1, 0});
		sizes.put(VaultLasersRoom.class, new float[]{0, 1, 0});
		sizes.put(VaultLongRoom.class, new float[]{0, 0, 1});
		sizes.put(VaultQuadrantsRoom.class, new float[]{0, 1, 0});
		sizes.put(VaultRingRoom.class, new float[]{0, 1, 0});
		sizes.put(VaultRingsRoom.class, new float[]{0, 1, 0});
		sizes.put(VaultSimpleEnemyTreasureRoom.class, new float[]{0, 1, 0});
		sizes.put(GooBossRoom.class, new float[]{0, 1, 0});
		sizes.put(AquariumRoom.class, new float[]{3, 1, 0});
		sizes.put(BurnedRoom.class, new float[]{4, 1, 0});
		sizes.put(CaveRoom.class, new float[]{4, 2, 1});
		sizes.put(CavesFissureRoom.class, new float[]{9, 3, 1});
		sizes.put(CellBlockRoom.class, new float[]{0, 3, 1});
		sizes.put(ChasmRoom.class, new float[]{4, 2, 1});
		sizes.put(CircleBasinRoom.class, new float[]{0, 3, 1});
		sizes.put(CirclePitRoom.class, new float[]{4, 2, 1});
		sizes.put(CircleWallRoom.class, new float[]{0, 3, 1});
		sizes.put(CaveEntranceRoom.class, new float[]{2, 1, 0});
		sizes.put(CavesFissureEntranceRoom.class, new float[]{3, 1, 0});
		sizes.put(CellBlockEntranceRoom.class, new float[]{0, 1, 0});
		sizes.put(ChasmEntranceRoom.class, new float[]{2, 1, 0});
		sizes.put(CircleBasinEntranceRoom.class, new float[]{0, 1, 0});
		sizes.put(LibraryRingEntranceRoom.class, new float[]{0, 1, 0});
		sizes.put(PillarsEntranceRoom.class, new float[]{3, 1, 0});
		sizes.put(RingEntranceRoom.class, new float[]{0, 1, 0});
		sizes.put(RitualEntranceRoom.class, new float[]{0, 1, 0});
		sizes.put(RuinsEntranceRoom.class, new float[]{2, 1, 0});
		sizes.put(StatuesEntranceRoom.class, new float[]{3, 1, 0});
		sizes.put(CaveExitRoom.class, new float[]{2, 1, 0});
		sizes.put(CavesFissureExitRoom.class, new float[]{3, 1, 0});
		sizes.put(CellBlockExitRoom.class, new float[]{0, 1, 0});
		sizes.put(ChasmExitRoom.class, new float[]{2, 1, 0});
		sizes.put(CircleBasinExitRoom.class, new float[]{0, 1, 0});
		sizes.put(CircleWallEntranceRoom.class, new float[]{0, 1, 0});
		sizes.put(CircleWallExitRoom.class, new float[]{0, 1, 0});
		sizes.put(com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.exit.LibraryHallRoom.class, new float[]{2, 1, 0});
		sizes.put(LibraryRingExitRoom.class, new float[]{0, 1, 0});
		sizes.put(PillarsExitRoom.class, new float[]{3, 1, 0});
		sizes.put(RingExitRoom.class, new float[]{0, 1, 0});
		sizes.put(RitualExitRoom.class, new float[]{0, 1, 0});
		sizes.put(RuinsExitRoom.class, new float[]{2, 1, 0});
		sizes.put(StatuesExitRoom.class, new float[]{3, 1, 0});
		sizes.put(FissureRoom.class, new float[]{6, 3, 1});
		sizes.put(LibraryHallRoom.class, new float[]{2, 1, 0});
		sizes.put(LibraryRingRoom.class, new float[]{4, 2, 1});
		sizes.put(MinefieldRoom.class, new float[]{4, 1, 0});
		sizes.put(PillarsRoom.class, new float[]{9, 3, 1});
		sizes.put(PlantsRoom.class, new float[]{3, 1, 0});
		sizes.put(PlatformRoom.class, new float[]{6, 3, 1});
		// Can be large because the internal line breaks the space up.
		sizes.put(RegionDecoBridgeRoom.class, new float[]{2, 1, 0});
		sizes.put(RingRoom.class, new float[]{9, 3, 1});
		sizes.put(RitualRoom.class, new float[]{6, 3, 1});
		sizes.put(RuinsRoom.class, new float[]{4, 2, 1});
		sizes.put(SegmentedLibraryRoom.class, new float[]{0, 3, 1});
		sizes.put(SegmentedRoom.class, new float[]{9, 3, 1});
		sizes.put(SewerPipeRoom.class, new float[]{3, 2, 1});
		sizes.put(SkullsRoom.class, new float[]{0, 3, 1});
		sizes.put(StandardRoom.class, new float[]{1, 0, 0});
		sizes.put(StatuesRoom.class, new float[]{9, 3, 1});
		sizes.put(StripedRoom.class, new float[]{2, 1, 0});
		sizes.put(StudyRoom.class, new float[]{2, 1, 0});
		SIZE_CHANCES = Collections.unmodifiableMap(sizes);
	}
	
	//Note that if a room wishes to allow itself to be forced to a certain size category,
	//but would (effectively) never roll that size category, consider using Float.MIN_VALUE
	public float[] sizeCatProbs(){
		return sizeCatProbs(layoutType());
	}

	public static float[] sizeCatProbs(Class<? extends StandardRoom> type) {
		if (type == null) throw new IllegalArgumentException("Missing room type");
		for (Class<?> current = type; current != null; current = current.getSuperclass()) {
			float[] probabilities = SIZE_CHANCES.get(current);
			if (probabilities != null) return probabilities.clone();
		}
		throw new IllegalArgumentException("Not a standard room: " + type);
	}

	public static SizeCategory selectSize(Class<? extends StandardRoom> type, int minOrdinal,
			int maxOrdinal, java.util.Random generator) {
		return selectSize(sizeCatProbs(type), minOrdinal, maxOrdinal, generator);
	}
	
	public boolean setSizeCat(){
		return setSizeCat(0, SizeCategory.values().length-1);
	}
	
	//assumes room value is always ordinal+1
	public boolean setSizeCat( int maxRoomValue ){
		return setSizeCat(0, maxRoomValue-1);
	}
	
	//returns false if size cannot be set
	public boolean setSizeCat( int minOrdinal, int maxOrdinal ) {
		SizeCategory chosen = selectSize(sizeCatProbs(), minOrdinal, maxOrdinal, null);
		if (chosen == null) return false;
		sizeCat = chosen;
		return true;
	}

	private static SizeCategory selectSize(float[] probs, int minOrdinal, int maxOrdinal,
			java.util.Random generator) {
		SizeCategory[] categories = SizeCategory.values();
		
		if (probs.length != categories.length) return null;
		
		for (int i = 0; i < minOrdinal; i++)                    probs[i] = 0;
		for (int i = maxOrdinal+1; i < categories.length; i++)  probs[i] = 0;
		
		int ordinal = Random.chances(probs, generator);
		return ordinal == -1 ? null : categories[ordinal];
	}
	
	@Override
	public int minWidth() { return sizeBounds().minWidth; }
	public int maxWidth() { return sizeBounds().maxWidth; }
	
	@Override
	public int minHeight() { return sizeBounds().minHeight; }
	public int maxHeight() { return sizeBounds().maxHeight; }

	//larger standard rooms generally count as multiple rooms for various counting/weighting purposes
	//but there can be exceptions
	public int sizeFactor(){
		if (isLayout(com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.vault.spd40.VaultLongRoom.class)) return 2;
		if (isLayout(VaultRoom.class)) return 1;
		return sizeCat.roomValue;
	}

	public int mobSpawnWeight(){
		if (isEntrance() || isLayout(MineLargeRoom.class) || isLayout(MineGiantRoom.class)){
			return 1; //entrance rooms don't have higher mob spawns even if they're larger
		}
		return sizeFactor();
	}

	public int connectionWeight(){
		return sizeFactor() * sizeFactor();
	}

	@Override
	public boolean canPlaceWater(Point p) {
		if (this instanceof LayoutRoom && isLayout(BlacksmithRoom.class)) return false;
		if (isLayout(BurnedRoom.class) && burnedPatch != null) return BurnedRoom.canPlace(this, p, burnedPatch);
		return !isLayout(SewerPipeRoom.class) && !isLayout(WaterBridgeRoom.class)
				&& !isLayout(com.shatteredpixel.shatteredpixeldungeon.levels.rooms.sewerboss.DiamondGooRoom.class)
				&& !isLayout(com.shatteredpixel.shatteredpixeldungeon.levels.rooms.sewerboss.WalledGooRoom.class)
				&& super.canPlaceWater(p);
	}

	@Override
	public boolean canPlaceGrass(Point p) {
		if (this instanceof LayoutRoom && isLayout(BlacksmithRoom.class)) return false;
		if (isLayout(BurnedRoom.class) && burnedPatch != null) return BurnedRoom.canPlace(this, p, burnedPatch);
		return super.canPlaceGrass(p);
	}

	@Override
	public boolean canPlaceTrap(Point p, int depth) {
		if (this instanceof LayoutRoom && isLayout(BlacksmithRoom.class)) return false;
		if (isLayout(BurnedRoom.class) && burnedPatch != null) return BurnedRoom.canPlace(this, p, burnedPatch);
		return !(depth == 1 && (isLayout(EntranceRoom.class) || isLayout(WaterBridgeEntranceRoom.class)
				|| isLayout(RegionDecoPatchEntranceRoom.class))) && super.canPlaceTrap(p, depth);
	}

	@Override
	public boolean canMerge(int[] map, int width, int depth, Room other, Point p, int mergeTerrain) {
		if (isLayout(SewerPipeRoom.class) || isLayout(GooBossRoom.class)
				|| isLayout(AlternatingTrapsRoom.class) || isLayout(VaultCircleRoom.class)
				|| isLayout(VaultCrossRoom.class) || isLayout(VaultEnemyCenterRoom.class)
				|| isLayout(VaultEntranceRoom.class) || isLayout(VaultLongRoom.class)
				|| isLayout(VaultQuadrantsRoom.class) || isLayout(VaultRingRoom.class)
				|| isLayout(VaultRingsRoom.class) || isLayout(VaultSimpleEnemyTreasureRoom.class)
				|| isLayout(VaultRoom.class)) return false;
		// Layout proxies describe fresh blacksmith rooms, not legacy saved layouts.
		if (this instanceof LayoutRoom && isLayout(BlacksmithRoom.class)) return false;
		if (depth <= 2 && (isLayout(EntranceRoom.class) || isLayout(RegionDecoPatchEntranceRoom.class)
				|| isLayout(WaterBridgeEntranceRoom.class))) return false;
		if (isLayout(RuinsRoom.class)) return true;
		if (isLayout(HallwayRoom.class) && !HallwayRoom.class.isAssignableFrom(other.layoutType())) return false;
		if (isLayout(CavesFissureRoom.class) && mergeTerrain == Terrain.CHASM) return true;
		Point inside = pointInside(p, 1);
		int cell = inside.x + inside.y*width;
		if (isLayout(BurnedRoom.class) || isLayout(MinefieldRoom.class)) return map[cell] == Terrain.EMPTY;
		if (isLayout(CavesFissureRoom.class)) return map[cell] != Terrain.CHASM;
		if (isLayout(StandardBridgeRoom.class)) {
			int space = this instanceof StandardBridgeRoom ? ((StandardBridgeRoom) this).spaceTile()
					: StandardBridgeRoom.spaceTile(layoutType());
			return map[cell] != space;
		}
		return (Terrain.flags[map[cell]] & Terrain.SOLID) == 0;
	}

	@Override
	public void merge(int[] map, int width, Room other, Rect merge, int mergeTerrain) {
		Class<?> neighbor = other.layoutType();
		boolean chasmNeighbor = ChasmRoom.class.isAssignableFrom(neighbor)
				|| PlatformRoom.class.isAssignableFrom(neighbor);
		int doorTerrain = -1;
		if (isLayout(ChasmRoom.class) && mergeTerrain == Terrain.EMPTY && chasmNeighbor) {
			mergeTerrain = Terrain.CHASM;
			doorTerrain = Terrain.EMPTY;
		} else if (isLayout(PlatformRoom.class) && mergeTerrain != Terrain.CHASM
				&& connected.containsKey(other) && chasmNeighbor) {
			mergeTerrain = Terrain.CHASM;
			doorTerrain = Terrain.EMPTY_SP;
		} else if (mergeTerrain == Terrain.EMPTY) {
			if ((isLayout(PlantsRoom.class) || isLayout(GrassyGraveRoom.class))
					&& (PlantsRoom.class.isAssignableFrom(neighbor) || GrassyGraveRoom.class.isAssignableFrom(neighbor))) {
				mergeTerrain = Terrain.GRASS;
			} else if (isLayout(StripedRoom.class) && StripedRoom.class.isAssignableFrom(neighbor)) {
				mergeTerrain = Terrain.EMPTY_SP;
			}
		}
		super.merge(map, width, other, merge, mergeTerrain);
		if (isLayout(HallwayRoom.class)) doorTerrain = Terrain.EMPTY_SP;
		if (doorTerrain != -1) {
			Door door = connected.get(other);
			map[door.x + door.y*width] = doorTerrain;
		}
	}

	//FIXME this is a very messy way of handing variable standard rooms
	private static ArrayList<Class<?extends StandardRoom>> rooms = new ArrayList<>();
	static {
		rooms.add(SewerPipeRoom.class);
		rooms.add(RingRoom.class);
		rooms.add(WaterBridgeRoom.class);
		rooms.add(RegionDecoPatchRoom.class);
		rooms.add(CircleBasinRoom.class);

		rooms.add(RegionDecoLineRoom.class);
		rooms.add(SegmentedRoom.class);
		rooms.add(PillarsRoom.class);
		rooms.add(ChasmBridgeRoom.class);
		rooms.add(CellBlockRoom.class);

		rooms.add(CaveRoom.class);
		rooms.add(RegionDecoBridgeRoom.class);
		rooms.add(CavesFissureRoom.class);
		rooms.add(CirclePitRoom.class);
		rooms.add(CircleWallRoom.class);

		rooms.add(HallwayRoom.class);
		rooms.add(LibraryHallRoom.class);
		rooms.add(LibraryRingRoom.class);
		rooms.add(StatuesRoom.class);
		rooms.add(SegmentedLibraryRoom.class);

		rooms.add(RuinsRoom.class);
		rooms.add(RegionDecoPatchRoom.class);
		rooms.add(ChasmRoom.class);
		rooms.add(SkullsRoom.class);
		rooms.add(RitualRoom.class);


		rooms.add(PlantsRoom.class);
		rooms.add(AquariumRoom.class);
		rooms.add(PlatformRoom.class);
		rooms.add(BurnedRoom.class);
		rooms.add(FissureRoom.class);
		rooms.add(GrassyGraveRoom.class);
		rooms.add(StripedRoom.class);
		rooms.add(StudyRoom.class);
		rooms.add(SuspiciousChestRoom.class);
		rooms.add(MinefieldRoom.class);
	}
	
	private static float[][] chances = new float[27][];
	static {
		chances[1] =  new float[]{16,8,8,4,4,   0,0,0,0,0, 0,0,0,0,0, 0,0,0,0,0, 0,0,0,0,0,  1,0,1,0,1,0,1,1,0,0};
		chances[2] =  new float[]{16,8,8,4,4,   0,0,0,0,0, 0,0,0,0,0, 0,0,0,0,0, 0,0,0,0,0,  1,1,1,1,1,1,1,1,1,1};
		chances[4] =  chances[3] = chances[2];
		chances[5] =  new float[]{16,8,8,4,0,   0,0,0,0,0, 0,0,0,0,0, 0,0,0,0,0, 0,0,0,0,0,  0,0,0,0,0,0,0,0,0,0};

		chances[6] =  new float[]{0,0,0,0,0, 10,10,10,5,5, 0,0,0,0,0, 0,0,0,0,0, 0,0,0,0,0,  1,1,1,1,1,1,1,1,1,1};
		chances[10] = chances[9] = chances[8] = chances[7] = chances[6];

		chances[11] = new float[]{0,0,0,0,0, 0,0,0,0,0, 16,8,8,4,4,   0,0,0,0,0, 0,0,0,0,0,  1,1,1,1,1,1,1,1,1,1};
		chances[15] = chances[14] = chances[13] = chances[12] = chances[11];

		chances[16] = new float[]{0,0,0,0,0, 0,0,0,0,0, 0,0,0,0,0, 10,10,10,5,5, 0,0,0,0,0,  1,1,1,1,1,1,1,1,1,1};
		chances[20] = chances[19] = chances[18] = chances[17] = chances[16];

		chances[21] = new float[]{0,0,0,0,0, 0,0,0,0,0, 0,0,0,0,0, 0,0,0,0,0, 10,10,10,5,5,  1,1,1,1,1,1,1,1,1,1};
		chances[26] = chances[25] = chances[24] = chances[23] = chances[22] = chances[21];
	}
	
	
	public static StandardRoom createRoom(){
		return Reflection.newInstance(selectRoom(Dungeon.depth, null));
	}

	public static Class<? extends StandardRoom> selectRoom(int depth, java.util.Random generator) {
		if (depth < 1 || depth >= chances.length) throw new IllegalArgumentException("Invalid room depth: " + depth);
		return rooms.get(Random.chances(chances[depth], generator));
	}
	
}
