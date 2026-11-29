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

package com.shatteredpixel.shatteredpixeldungeon.levels.traps;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Reason;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.journal.Bestiary;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.TowerLevel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;

public abstract class Trap implements Bundlable {

	public static final boolean GENERATION_CAN_BE_HIDDEN = true;
	public static final boolean GENERATION_AVOIDS_CLOSED_SPACES = false;

	public static boolean generationCanBeHidden(Class<? extends Trap> type) {
		return generationFlag(type, "GENERATION_CAN_BE_HIDDEN");
	}

	public static boolean generationAvoidsClosedSpaces(Class<? extends Trap> type) {
		return generationFlag(type, "GENERATION_AVOIDS_CLOSED_SPACES");
	}

	// Public static fields inherit with the trap type, including overrides such as Tengu's dart.
	private static boolean generationFlag(Class<? extends Trap> type, String name) {
		try {
			return type.getField(name).getBoolean(null);
		} catch (ReflectiveOperationException error) {
			throw new IllegalStateException("Cannot read trap generation flag " + name, error);
		}
	}

	//trap colors
	public static final int RED     = 0;
	public static final int ORANGE  = 1;
	public static final int YELLOW  = 2;
	public static final int GREEN   = 3;
	public static final int TEAL    = 4;
	public static final int VIOLET  = 5;
	public static final int WHITE   = 6;
	public static final int GREY    = 7;
	public static final int BLACK   = 8;

	//trap shapes
	public static final int DOTS        = 0;
	public static final int WAVES       = 1;
	public static final int GRILL       = 2;
	public static final int STARS       = 3;
	public static final int DIAMOND     = 4;
	public static final int CROSSHAIR   = 5;
	public static final int LARGE_DOT   = 6;

	public int color;
	public int shape;

	public int pos;
	public boolean reclaimed = false; //if this trap was spawned by reclaim trap

	public boolean visible;
	public boolean active = true;
	public boolean disarmedByActivation = true;
	
	public boolean canBeHidden = GENERATION_CAN_BE_HIDDEN;
	public boolean canBeSearched = true;

	//Whether this trap should avoid enclosed areas such as hallways.
	public boolean avoidsClosedSpaces = GENERATION_AVOIDS_CLOSED_SPACES;

	public Trap set(int pos){
		this.pos = pos;
		return this;
	}

	public boolean preservesTerrain() {
		return false;
	}

	/** Returns whether this trap may be placed on the supplied terrain. */
	public boolean canPlaceOnTerrain(int terrain) {
		return terrain == Terrain.EMPTY
				|| terrain == Terrain.GRASS
				|| terrain == Terrain.DOOR
				|| terrain == Terrain.OPEN_DOOR
				|| terrain == Terrain.EMBERS
				|| terrain == Terrain.PEDESTAL
				|| terrain == Terrain.EMPTY_SP
				|| terrain == Terrain.HIGH_GRASS
				|| terrain == Terrain.FURROWED_GRASS
				|| terrain == Terrain.TRAP
				|| terrain == Terrain.INACTIVE_TRAP
				|| terrain == Terrain.EMPTY_DECO
				|| terrain == Terrain.WATER;
	}

	public boolean triggersOnEntry() {
		return false;
	}

	public boolean avoids(Char ch) {
		return false;
	}

	public Trap reveal() {
		visible = true;
		GameScene.updateMap(pos);
		return this;
	}

	public Trap hide() {
		if (canBeHidden) {
			visible = false;
			GameScene.updateMap(pos);
			return this;
		} else {
			return reveal();
		}
	}

	public void trigger() {
		if (active) {
			if (Dungeon.level.heroFOV[pos]) {
				Sample.INSTANCE.play(Assets.Sounds.TRAP);
			}
			if (disarmedByActivation) disarm();
			Dungeon.level.discover(pos);
			Bestiary.setSeen(getClass());
			Bestiary.countEncounter(getClass());
            Char c= Actor.findChar(pos);
            if(c!=null && c==hero && hero.buff(Reason.class)!=null){
                Reason.loseReason(hero,10);
            }
			activate();
		}
	}

	public abstract void activate();

	public void disarm(){
		active = false;
		Dungeon.level.disarmTrap(pos);
	}

	//returns the depth value the trap should use for determining its power
	//Level traps normally use true depth; tower and reclaimed traps use scaling depth.
	protected int scalingDepth(){
		return (Dungeon.branch == TowerLevel.BRANCH
				|| reclaimed
				|| Dungeon.level.traps.get(pos) != this) ? Dungeon.scalingDepth() : Dungeon.depth;
	}

	public String name(){
		return Messages.get(this, "name");
	}

	public String desc() {
		return Messages.get(this, "desc");
	}

	private static final String POS	= "pos";
	private static final String VISIBLE	= "visible";
	private static final String ACTIVE = "active";

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		pos = bundle.getInt( POS );
		visible = bundle.getBoolean( VISIBLE );
		if (bundle.contains(ACTIVE)){
			active = bundle.getBoolean(ACTIVE);
		}
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		bundle.put( POS, pos );
		bundle.put( VISIBLE, visible );
		bundle.put( ACTIVE, active );
	}

	//this buff is used to keep track of hazards recently affecting a character
	public static class HazardAssistTracker extends FlavourBuff{
		public static final float DURATION = 50f;
	}
}
