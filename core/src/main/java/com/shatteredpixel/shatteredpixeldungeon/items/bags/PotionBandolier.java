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

package com.shatteredpixel.shatteredpixeldungeon.items.bags;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;

public class PotionBandolier extends Bag {

	{
		image = Bag.image(getClass());
	}

	@Override
	public boolean canHold( Item item ) {
		return canHold(getClass(), item == null ? null : item.getClass()) && super.canHold(item);
	}

	public int capacity(){
		return Bag.capacity(getClass());
	}

	@Override
    public int value() {
        return value(quantity);
    }

    public static int value(int quantity) {
		return 40;
	}

}
