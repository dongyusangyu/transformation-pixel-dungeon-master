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

import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import java.util.function.*;

public class LibraryHallRoom extends StandardRoom {



	//TODO this room could probably have a giant variant?
	// possible with three lines of bookcases instead of 2, and/or will holes in the middle


    @Override
    public void paint(Level level) {
        paintHall(this, () -> level.map, level::width,
                (p, tile) -> Painter.set(level, p, tile), null);
    }

    public static void paint(Room room, int[] map, int width, java.util.Random generator) {
        java.util.Random previous = generator == null ? null : room.swapLayoutRandom(generator);
        try {
            paintHall(room, () -> map, () -> width,
                    (p, tile) -> map[p.x+p.y*width] = tile, generator);
        } finally {
            if (generator != null) room.swapLayoutRandom(previous);
        }
    }

    private static void paintHall(Room room, Supplier<int[]> map, IntSupplier width,
            ObjIntConsumer<Point> set, java.util.Random generator) {
		StandardBridgeRoom.fill(map, width, room, 0, Terrain.WALL);
		StandardBridgeRoom.fill(map, width, room, 1, Terrain.EMPTY);

		//we decide which way to lay out the room based on a few factors:
		float topBottomBooks = 0;
		float leftRightBooks = 0;

		//primarily we decide based on whether it is taller or wider
		if (room.width() > room.height()){
			topBottomBooks += (room.width() - room.height());
		} else if (room.height() > room.width()){
			leftRightBooks += (room.height() - room.width());
		}

		//but if one dimension is odd and the other's even, favor the odd one
		if (room.width()%2 == 0 && room.height()%2 != 0){
			topBottomBooks += 2;
		} else if (room.width()%2 != 0 && room.height()%2 == 0){
			leftRightBooks += 2;
		}

		//lastly, if all else is equal, prefer to leave the sides with the most doors open
		for (Door door : room.connected.values()) {
			if (door.x == room.left || door.x == room.right){
				topBottomBooks += 0.1f;
			} else {
				leftRightBooks += 0.1f;
			}
		}

		boolean layingOutLeftToRight = topBottomBooks > leftRightBooks
				|| (topBottomBooks == leftRightBooks && Random.Int(2, generator) == 0);

		int majorDim = layingOutLeftToRight ? room.height() : room.width();
		int minorDim = layingOutLeftToRight ? room.width() : room.height();

		//if room is sufficiently small/big, place row of bookcases along edges
		if (majorDim >= 11 || majorDim < 9){
			if (layingOutLeftToRight) {
				Painter.drawLine(map, width, new Point(room.left + 1, room.top + 1), new Point(room.right - 1, room.top + 1), Terrain.BOOKSHELF);
				Painter.drawLine(map, width, new Point(room.left + 1, room.bottom - 1), new Point(room.right - 1, room.bottom - 1), Terrain.BOOKSHELF);
			} else {
				Painter.drawLine(map, width, new Point(room.left+1, room.top+1), new Point(room.left+1, room.bottom-1), Terrain.BOOKSHELF);
				Painter.drawLine(map, width, new Point(room.right-1, room.top+1), new Point(room.right-1, room.bottom-1), Terrain.BOOKSHELF);
			}

		}

		Point center = room.center();

		//if room is sufficiently big, place rows inset as well
		int lengthInset = 2;
		if (majorDim >= 9){
			if (minorDim >= 13){
				lengthInset++;
			}

			if (layingOutLeftToRight) {
				Painter.drawLine(map, width, new Point(room.left + lengthInset, center.y - 2), new Point(room.right - lengthInset, center.y - 2), Terrain.BOOKSHELF);
				Painter.drawLine(map, width, new Point(room.left + lengthInset, center.y + 2), new Point(room.right - lengthInset, center.y + 2), Terrain.BOOKSHELF);
			} else {
				Painter.drawLine(map, width, new Point(center.x-2, room.top+lengthInset), new Point(center.x-2, room.bottom-lengthInset), Terrain.BOOKSHELF);
				Painter.drawLine(map, width, new Point(center.x+2, room.top+lengthInset), new Point(center.x+2, room.bottom-lengthInset), Terrain.BOOKSHELF);
			}
		}

		if (minorDim % 2 == 1 && minorDim < 9){
			set.accept(center, Terrain.REGION_DECO);
		} else {
			int pedestalInset = 2;
			if (minorDim >= 10){
				pedestalInset++;
				if (minorDim >= 13){
					pedestalInset++;
				}
			}
			if (layingOutLeftToRight) {
				set.accept(new Point(room.left+pedestalInset, center.y), Terrain.REGION_DECO);
				set.accept(new Point(room.right-pedestalInset, center.y), Terrain.REGION_DECO);
			} else {
				set.accept(new Point(center.x, room.top+pedestalInset), Terrain.REGION_DECO);
				set.accept(new Point(center.x, room.bottom-pedestalInset), Terrain.REGION_DECO);
			}
		}

		//ensure doors can still be accessed
		for (Door door : room.connected.values()) {
			Painter.drawInside(map, width, room, door, 1, Terrain.EMPTY);
			door.set( Door.Type.REGULAR );
		}

    }
}
