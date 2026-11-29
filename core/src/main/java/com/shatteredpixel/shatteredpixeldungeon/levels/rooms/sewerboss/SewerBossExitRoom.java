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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.exit.ExitRoom;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.watabou.noosa.Image;
import com.watabou.noosa.Tilemap;
import com.watabou.utils.Point;

public class SewerBossExitRoom extends ExitRoom {
	
	
	
	public void paint(Level level) {
        paintCore(this, () -> level.map, level::width, null, level::pointToCell, (c, cell) -> {
            LevelTransition transition = new LevelTransition(level, cell, LevelTransition.Type.REGULAR_EXIT);
            transition.top--; transition.left--; transition.right++;
            level.transitions.add(transition);
            CustomTilemap vis = new SewerExit();
            vis.pos(c.x-1, c.y);
            level.customTiles.add(vis);
            vis = new SewerExitOverhang();
            vis.pos(c.x-1, c.y-2);
            level.customWalls.add(vis);
        });
    }

    public static void paint(Room room, int[] map, int width, java.util.Random generator,
            java.util.function.Consumer<Point> publish) {
        paintCore(room, () -> map, () -> width, generator, p -> p.x + p.y * width,
                (point, cell) -> publish.accept(point));
    }

    private static void paintCore(Room room, java.util.function.Supplier<int[]> map,
            java.util.function.IntSupplier width, java.util.Random generator,
            java.util.function.ToIntFunction<Point> pointToCell,
            java.util.function.BiConsumer<Point, Integer> publish) {
        java.util.Random previous = generator == null ? null : room.swapLayoutRandom(generator);
        try {
            Painter.fill(map, width.getAsInt(), room.left, room.top, room.width(), room.height(), Terrain.WALL);
            Painter.fill(map, width.getAsInt(), room.left+1, room.top+1, room.width()-2, room.height()-2, Terrain.EMPTY);
            for (Room.Door door : room.connected.values()) door.set(Room.Door.Type.REGULAR);
            Point c = room.center();
            Painter.fill(map, width.getAsInt(), c.x-1, c.y-1, 3, 2, Terrain.WALL);
            Painter.fill(map, width.getAsInt(), c.x-1, c.y+1, 3, 1, Terrain.EMPTY_SP);
            int cell = pointToCell.applyAsInt(c);
            map.get()[cell] = Terrain.LOCKED_EXIT;
            publish.accept(c, cell);
        } finally {
            if (generator != null) room.swapLayoutRandom(previous);
        }
    }
	
	public static class SewerExit extends CustomTilemap {
		
		{
			texture = Assets.Environment.SEWER_BOSS;
			
			tileW = 3;
			tileH = 3;
		}
		
		private static final int[] layout = new int[]{
				21, -1, 22,
				23, 23, 23,
				24, 24, 24
		};
		
		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			v.map(layout, 3);
			return v;
		}
		
		@Override
		public Image image(int tileX, int tileY) {
			if ((tileX == 1 && tileY == 0) || tileY == 2){
				return null;
			}
			return super.image(tileX, tileY);
		}
	}
	
	public static class SewerExitOverhang extends CustomTilemap {
		
		{
			texture = Assets.Environment.SEWER_BOSS;
			
			tileW = 3;
			tileH = 2;
		}
		
		private static final int[] layout = new int[]{
				16, 17, 18,
				19, -1, 20
		};
		
		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			v.map(layout, 3);
			return v;
		}
		
		@Override
		public Image image(int tileX, int tileY) {
			return null;
		}
	}
}
