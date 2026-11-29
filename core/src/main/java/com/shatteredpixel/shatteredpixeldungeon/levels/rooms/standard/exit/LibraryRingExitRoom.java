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

package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.exit;

import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.LibraryRingRoom;
import com.shatteredpixel.shatteredpixeldungeon.tiles.EnvironmentVisualProfile;
import com.shatteredpixel.shatteredpixeldungeon.tiles.custom.Carpet;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import java.util.function.*;

import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardBridgeRoom;

public class LibraryRingExitRoom extends LibraryRingRoom {






    @Override
    public void paint(Level level) {
        super.paint(level);
        paintStair(this, () -> level.map, level::width, level::pointToCell,
                (p, tile) -> Painter.set(level, p, tile),
                p -> level.transitions.add(new LevelTransition(level, level.pointToCell(p), LevelTransition.Type.REGULAR_EXIT)),
                p -> {
                    if (EnvironmentVisualProfile.usesSpdCityCarpet(level.tilesTex())) {
                        Carpet carpet = new Carpet();
                        carpet.setRect(left+5, top+5, width()-10, height()-10);
                        carpet.overrideTile(level, p.x, p.y, Carpet.SKIP);
                        level.customTiles.add(carpet);
                    }
                }, null);
    }

    public static void paint(Room room, int[] map, int width, java.util.Random generator,
            BiConsumer<Integer, LevelTransition.Type> transition) {
        java.util.Random previous = generator == null ? null : room.swapLayoutRandom(generator);
        try {
            LibraryRingRoom.paint(room, map, width, generator);
            paintStair(room, () -> map, () -> width, p -> p.x+p.y*width,
                    (p, tile) -> map[p.x+p.y*width] = tile,
                    p -> transition.accept(p.x+p.y*width, LevelTransition.Type.REGULAR_EXIT),
                    p -> {}, generator);
        } finally {
            if (generator != null) room.swapLayoutRandom(previous);
        }
    }

    private static void paintStair(Room room, Supplier<int[]> map, IntSupplier width,
            ToIntFunction<Point> cell, ObjIntConsumer<Point> set, Consumer<Point> transition,
            Consumer<Point> carpet, java.util.Random generator) {
        Painter.fill(map, width.getAsInt(), room.left+5, room.top+5, room.width()-10, room.height()-10, Terrain.EMPTY_SP);
        Point p = room.center();
        set.accept(p, Terrain.EXIT);
        transition.accept(p);
        carpet.accept(p);
        int dirX = 0, dirY = 0;
        if (Random.Int(2, generator) == 0) {
            dirX = Random.Int(2, generator) == 0 ? +1 : -1;
        } else {
            dirY = Random.Int(2, generator) == 0 ? +1 : -1;
        }
        p.x += dirX;
        p.y += dirY;
        while (map.get()[cell.applyAsInt(p)] != Terrain.EMPTY) {
            set.accept(p, Terrain.EMPTY_SP);
            p.x += dirX;
            p.y += dirY;
        }
    }

	@Override
	public boolean canPlaceCharacter(Point p, Level l) {
		return super.canPlaceCharacter(p, l) && l.pointToCell(p) != l.exit();
	}

}
