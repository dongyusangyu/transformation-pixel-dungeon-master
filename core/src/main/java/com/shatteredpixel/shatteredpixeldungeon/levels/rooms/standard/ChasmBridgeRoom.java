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

import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.watabou.utils.Rect;
import java.util.function.Consumer;

public class ChasmBridgeRoom extends StandardBridgeRoom {

    @Override public void paint(Level level) {
        paint(this, level.map, level.width(), null);
    }

    public static void paint(Room room, int[] map, int width, java.util.Random generator) {
        paint(room, map, width, generator, ignored -> {});
    }

    public static void paint(Room room, int[] map, int width, java.util.Random generator, Consumer<Rect> cacheSpace) {
        if (room instanceof ChasmBridgeRoom) {
            ChasmBridgeRoom live = (ChasmBridgeRoom) room;
            StandardBridgeRoom.paint(room, map, width, generator, live::maxBridgeWidth, live::spaceTile, live::bridgeTile,
                    value -> { live.spaceRect = value; cacheSpace.accept(value); }, value -> live.bridgeRect = value);
        } else {
            StandardBridgeRoom.paint(room, map, width, generator, dimension -> dimension >= 7 ? 2 : 1,
                    () -> Terrain.CHASM, () -> Terrain.EMPTY_SP, cacheSpace, ignored -> {});
        }
    }

	protected int maxBridgeWidth( int roomDimension ) {
		return roomDimension >= 7 ? 2 : 1;
	}

	protected int spaceTile(){
		return spaceTile(ChasmBridgeRoom.class);
	}

}
