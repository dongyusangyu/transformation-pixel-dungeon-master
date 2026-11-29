/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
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
import com.shatteredpixel.shatteredpixeldungeon.tiles.EnvironmentVisualProfile;
import com.shatteredpixel.shatteredpixeldungeon.tiles.custom.Carpet;
import com.watabou.utils.Point;
import com.watabou.utils.Random;
import com.watabou.utils.Rect;

//FIXME some copypasta from segmented room with changed constants in here, might want to externalize
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import java.util.function.*;

public class SegmentedLibraryRoom extends StandardRoom {



    @Override
    public void paint(Level level) {
        paintSegments(this, () -> level.map, level::width,
                (p, tile) -> Painter.set(level, p, tile), null, area -> {
                    if (EnvironmentVisualProfile.usesSpdCityCarpet(level.tilesTex())
                            && area.width()+1 >= 2 && area.height()+1 >= 2) {
                        Carpet carpet = new Carpet();
                        carpet.setRect(area.left, area.top, area.width()+1, area.height()+1);
                        level.customTiles.add(carpet);
                    }
                });
    }

    public static void paint(Room room, int[] map, int width, java.util.Random generator) {
        java.util.Random previous = generator == null ? null : room.swapLayoutRandom(generator);
        try {
            paintSegments(room, () -> map, () -> width,
                    (p, tile) -> map[p.x+p.y*width] = tile, generator, area -> {});
        } finally {
            if (generator != null) room.swapLayoutRandom(previous);
        }
    }

    private static void paintSegments(Room room, Supplier<int[]> map, IntSupplier width,
            ObjIntConsumer<Point> set, java.util.Random generator, Consumer<Rect> carpet) {
		StandardBridgeRoom.fill(map, width, room, 0, Terrain.WALL);
		StandardBridgeRoom.fill(map, width, room, 1, Terrain.BOOKSHELF);
		StandardBridgeRoom.fill(map, width, room, 2, Terrain.EMPTY_SP);

		for (Door door : room.connected.values()) {
			door.set( Door.Type.REGULAR );
			//set door areas to be empty to help with create walls logic
			Painter.drawInside(map, width, room, door, 2, Terrain.EMPTY_SP);
		}

		createWalls(map, width, set, generator, carpet, new Rect(room.left+2, room.top+2, room.right-2, room.bottom-2));

	}

	private static void createWalls(Supplier<int[]> map, IntSupplier width, ObjIntConsumer<Point> set, java.util.Random generator, Consumer<Rect> carpet, Rect area ){
		if (Math.max(area.width()+1, area.height()+1) >= 4
			&& Math.min(area.width()+1, area.height()+1) >= 3) {
			int tries = 10;

			//splitting room.top/room.bottom
			if (area.width() > area.height() || (area.width() == area.height() && Random.Int(2, generator) == 0)) {

				do {
					int splitX = Random.Int(area.left + 2, area.right - 2 + 1, generator);

					if (map.get()[splitX + width.getAsInt() * (area.top - 1)] == Terrain.BOOKSHELF
							&& map.get()[splitX + width.getAsInt() * (area.bottom + 1)] == Terrain.BOOKSHELF) {

						Painter.drawLine(map, width, new Point(splitX, area.top), new Point(splitX, area.bottom), Terrain.BOOKSHELF);

						int spaceTop = Random.Int(area.top, area.bottom - 1 + 1, generator);
						set.accept(new Point(splitX, spaceTop), Terrain.EMPTY_SP);
						//Painter.set(level, splitX, spaceTop+1, Terrain.EMPTY);

						createWalls(map, width, set, generator, carpet, new Rect(area.left, area.top, splitX - 1, area.bottom));
						createWalls(map, width, set, generator, carpet, new Rect(splitX + 1, area.top, area.right, area.bottom));
						return;
					}

				} while (--tries > 0);

				//splitting room.left/room.right
			} else {

				do {
					int splitY = Random.Int(area.top + 2, area.bottom - 2 + 1, generator);

					if (map.get()[area.left - 1 + width.getAsInt() * splitY] == Terrain.BOOKSHELF
							&& map.get()[area.right + 1 + width.getAsInt() * splitY] == Terrain.BOOKSHELF) {

						Painter.drawLine(map, width, new Point(area.left, splitY), new Point(area.right, splitY), Terrain.BOOKSHELF);

						int spaceLeft = Random.Int(area.left, area.right - 1 + 1, generator);
						set.accept(new Point(spaceLeft, splitY), Terrain.EMPTY_SP);
						//Painter.set(level, spaceLeft+1, splitY, Terrain.EMPTY);

						createWalls(map, width, set, generator, carpet, new Rect(area.left, area.top, area.right, splitY - 1));
						createWalls(map, width, set, generator, carpet, new Rect(area.left, splitY + 1, area.right, area.bottom));
						return;
					}

				} while (--tries > 0);

			}
		}

		//try to place a carpet if we didn't segment room area for any reason
        carpet.accept(area);
    }
}
