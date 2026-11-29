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

package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.sewerboss;

import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.entrance.EntranceRoom;

public class SewerBossEntranceRoom extends EntranceRoom {



	public void paint(Level level) {
        paintCore(this, () -> level.map, level::width, null, level::pointToCell, cell -> level.findMob(cell) != null, cell -> level.transitions.add(new LevelTransition(level, cell, LevelTransition.Type.REGULAR_ENTRANCE)));
    }

    public static void paint(Room room, int[] map, int width, java.util.Random generator,
            java.util.function.IntPredicate occupied, java.util.function.IntConsumer publish) {
        paintCore(room, () -> map, () -> width, generator, p -> p.x + p.y * width, occupied, publish);
    }

    private static void paintCore(Room room, java.util.function.Supplier<int[]> map,
            java.util.function.IntSupplier width, java.util.Random generator,
            java.util.function.ToIntFunction<com.watabou.utils.Point> pointToCell,
            java.util.function.IntPredicate occupied, java.util.function.IntConsumer publish) {
        java.util.Random previous = generator == null ? null : room.swapLayoutRandom(generator);
        try {
            Painter.fill(map, width.getAsInt(), room.left, room.top, room.width(), room.height(), Terrain.WALL);
            Painter.fill(map, width.getAsInt(), room.left+1, room.top+1, room.width()-2, room.height()-2, Terrain.EMPTY);
            Painter.fill(map, width.getAsInt(), room.left+1, room.top+1, room.width()-2, 1, Terrain.WALL_DECO);
            Painter.fill(map, width.getAsInt(), room.left+1, room.top+2, room.width()-2, 1, Terrain.WATER);
            int cell;
            do {
                com.watabou.utils.Point p = room.random(3);
                cell = pointToCell.applyAsInt(p);
            } while (occupied.test(cell));
            map.get()[cell] = Terrain.ENTRANCE;
            publish.accept(cell);
            for (Room.Door door : room.connected.values()) {
                door.set(Room.Door.Type.REGULAR);
                if (door.y == room.top || door.y == room.top+1)
                    Painter.drawInside(map, width, room, door, 1, Terrain.WATER);
            }
        } finally {
            if (generator != null) room.swapLayoutRandom(previous);
        }
    }
	
}
