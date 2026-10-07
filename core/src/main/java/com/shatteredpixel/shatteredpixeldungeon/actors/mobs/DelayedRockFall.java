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

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.TargetedCell;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.EarthParticle;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.List;

//used for various enemy attacks to keep track of rocks that will fall after some number of turns
public class DelayedRockFall extends FlavourBuff {

	private int[] rockPositions;
	private ArrayList<Emitter> rockEmitters = new ArrayList<>();
	private transient ArrayList<TargetedCell> rockWarnings = new ArrayList<>();

	public static void restoreWarnings(Char owner) {
		if (owner == null || owner.sprite == null || owner.sprite.parent == null) return;
		for (DelayedRockFall pending : owner.buffs(DelayedRockFall.class)) {
			pending.fx(true);
		}
	}

	public void setRockPositions( List<Integer> rockPositions ) {
		this.rockPositions = new int[rockPositions.size()];
		for (int i = 0; i < rockPositions.size(); i++){
			this.rockPositions[i] = rockPositions.get(i);
		}

		if (target != null && target.sprite != null && target.sprite.parent != null) fx(true);
	}

	@Override
	public boolean act() {
		if (rockPositions == null) {
			detach();
			return true;
		}

		for (int i : rockPositions){
			CellEmitter.get( i ).start( Speck.factory( Speck.ROCK ), 0.07f, 10 );

			Char ch = Actor.findChar(i);
			if (ch != null){
				affectChar(ch);
			} else {
				affectCell(i);
			}
		}

		PixelScene.shake( 3, 0.7f );
		Sample.INSTANCE.play(Assets.Sounds.ROCKS);

		detach();
		return super.act();
	}

	public void affectChar( Char ch ){
		//do nothing by default
	}

	public void affectCell( int cell ){
		//do nothing by default
	}

	protected int warningColor() {
		return 0;
	}

	private void clearWarnings() {
		TargetedCell.clear(this);
		if (rockWarnings == null) rockWarnings = new ArrayList<>();
		for (TargetedCell warning : rockWarnings) {
			if (warning != null) warning.killAndErase();
		}
		rockWarnings.clear();
	}

	private void stopEmitters() {
		if (rockEmitters == null) rockEmitters = new ArrayList<>();
		for (Emitter emitter : rockEmitters) {
			if (emitter != null) emitter.on = false;
		}
		rockEmitters.clear();
	}

	@Override
	public void fx(boolean on) {
		if (!on) {
			clearWarnings();
			stopEmitters();
			return;
		}
		if (rockPositions == null) return;

		clearWarnings();
		stopEmitters();
		int color = warningColor();
		if (color != 0 && target != null && target.sprite != null && target.sprite.parent != null) {
			float warningUntil = Actor.now() + Math.max(TICK, cooldown());
			for (int pos : rockPositions) {
				TargetedCell warning = new TargetedCell(pos, color).ownedBy(this);
				warning.time = warningUntil;
				target.sprite.parent.add(warning);
				rockWarnings.add(warning);
			}
		}

		for (int pos : rockPositions) {
			Emitter emitter = CellEmitter.get(pos);
			if (emitter == null) continue;
			emitter.y -= DungeonTilemap.SIZE * 0.2f;
			emitter.height *= 0.4f;
			emitter.pour(EarthParticle.FALLING, 0.1f);
			rockEmitters.add(emitter);
		}
	}

	private static final String POSITIONS = "positions";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(POSITIONS, rockPositions);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		rockPositions = bundle.getIntArray(POSITIONS);
		rockEmitters = new ArrayList<>();
		rockWarnings = new ArrayList<>();
	}

}
