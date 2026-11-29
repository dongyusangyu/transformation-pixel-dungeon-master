package com.shatteredpixel.shatteredpixeldungeon.levels.towers;

import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.TrapsRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.TowerRoomAbyssExplosiveTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.watabou.utils.Point;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

public class TowerTrapsRoom extends TrapsRoom {

	@Override
	public void paint(Level level) {
		paint(level, (chasm, door, prizeCell) -> {
			if (chasm) {
				for (int cell : TowerTrapRoomAbyss.trapCells(this, door, prizeCell, level.width())) {
					level.setTrap(new TowerRoomAbyssExplosiveTrap().reveal(), cell);
				}
				return;
			}

			ArrayList<Point> cells = new ArrayList<>();
			for (Point point : getPoints()) {
				if (level.map[level.pointToCell(point)] == Terrain.TRAP) cells.add(point);
			}
			Class<? extends Trap>[] traps = TowerTrapRoomTraps.denseTraps(cells, door);
			for (int i = 0; i < cells.size(); i++) {
				level.setTrap(Reflection.newInstance(traps[i]).reveal(), level.pointToCell(cells.get(i)));
			}
		});
	}

	@Override
	public boolean canPlaceTrap(Point point, int depth) {
		return false;
	}
}
