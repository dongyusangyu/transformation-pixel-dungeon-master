/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2024 Evan Debenham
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

package com.shatteredpixel.shatteredpixeldungeon;

import com.shatteredpixel.shatteredpixeldungeon.items.Dewdrop;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.watabou.noosa.Image;

public class Challenges {

	//Some of these internal IDs are outdated and don't represent what these challenges do
	public static final int NO_FOOD				= 1;
	public static final int NO_ARMOR			= 2;
	public static final int NO_HEALING			= 4;
	public static final int NO_HERBALISM		= 8;
	public static final int SWARM_INTELLIGENCE	= 16;
	public static final int DARKNESS			= 32;
	public static final int NO_SCROLLS		    = 64;
	public static final int CHAMPION_ENEMIES	= 128;
	public static final int STRONGER_BOSSES 	= 256;
	public static final int WEAKENED_TALENT 	= 512;
	public static final int RED_ENVELOPE 	    = 1024;
	public static final int MAX_WHEAT 	        = 2048;
	public static final int NEGATIVE 	        = 4096;
	//public static final int NO_FOOD2			= 8192;
	public static final int HARSH_ENVIRONMENT	= 8192;

	public static final int EXTREME_ENVIRONMENT = 16384;
	//public static final int NO_FOOD3			= 16384;
	public static final int TEST_MODE = 32768;

	public static final int MAX_VALUE           = 65536;

	public static final String[] NAME_IDS = {
			"harsh_environment",
			"extreme_environment",
			"champion_enemies",
			"stronger_bosses",
			"no_food",
			"no_armor",
			"no_healing",
			"no_herbalism",
			"swarm_intelligence",
			"darkness",
			"no_scrolls",
			"weakened_talent",
			"max_wheat",
			"negative",
			"red_envelope",
			"test_mode"
	};

	public static final int[] MASKS = {
			HARSH_ENVIRONMENT,EXTREME_ENVIRONMENT,CHAMPION_ENEMIES, STRONGER_BOSSES, NO_FOOD,  NO_ARMOR, NO_HEALING, NO_HERBALISM,
			SWARM_INTELLIGENCE, DARKNESS, NO_SCROLLS,WEAKENED_TALENT,MAX_WHEAT,
			NEGATIVE,RED_ENVELOPE,TEST_MODE
	};

	public static int activeChallenges(){
		int chCount = 0;
		for (int ch : Challenges.MASKS){
			if ((Dungeon.challenges & ch) != 0) chCount++;
		}

		return chCount;
	}

	public static boolean isItemBlocked( Item item ){
		return isItemBlocked(item == null ? null : item.getClass(), Dungeon.challenges);
	}

	public static boolean isItemBlocked(Class<? extends Item> type, int challenges) {
		return (challenges & NO_HERBALISM) != 0 && type != null && Dewdrop.class.isAssignableFrom(type);
	}
	public static Image icon(int value) {

		return new Image(Assets.Interfaces.CHALLENGES_ICONS, Math.floorMod(value,13) * 16, 0+16*(int)(value/13), 16, 16);
	}

}
