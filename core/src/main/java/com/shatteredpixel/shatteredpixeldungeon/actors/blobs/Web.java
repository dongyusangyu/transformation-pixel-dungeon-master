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

package com.shatteredpixel.shatteredpixeldungeon.actors.blobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.WebParticle;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Bundle;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class Web extends Blob {
	private static final String MEDITATION_OWNERS = "meditation_owners";
	// Only wholly owned cells are safe to remove early.
	private final Map<Integer, Integer> meditationOwners = new HashMap<>();

	{
		//acts before the hero, to ensure terrain is adjusted correctly
		actPriority = HERO_PRIO+1;
	}
	
	@Override
	protected void evolve() {

		int cell;

		Level l = Dungeon.level;
		for (int i = area.left; i < area.right; i++){
			for (int j = area.top; j < area.bottom; j++){
				cell = i + j*l.width();
				off[cell] = cur[cell] > 0 ? cur[cell] - 1 : 0;
				if (cur[cell] == 1) meditationOwners.remove(cell);

				volume += off[cell];

				l.solid[cell] = off[cell] > 0 || (Terrain.flags[l.map[cell]] & Terrain.SOLID) != 0;
				l.flamable[cell] = off[cell] > 0 || BlacksmithWebAnchor.existsAt(cell)
						|| (Terrain.flags[l.map[cell]] & Terrain.FLAMABLE) != 0;
			}
		}
	}

	@Override
	public void seed(Level level, int cell, int amount) {
		if (amount > 0) meditationOwners.remove(cell);
		seedNative(level, cell, amount);
	}

	public void seedMeditation(Level level, int cell, int amount, int owner) {
		if (amount <= 0) return;
		if (cur == null || cur[cell] == 0) {
			meditationOwners.put(cell, owner);
		} else if (!Integer.valueOf(owner).equals(meditationOwners.get(cell))) {
			meditationOwners.remove(cell);
		}
		seedNative(level, cell, amount);
	}

	private void seedNative(Level level, int cell, int amount) {
		super.seed(level, cell, amount);
		level.solid[cell] = cur[cell] > 0 || (Terrain.flags[level.map[cell]] & Terrain.SOLID) != 0;
		level.flamable[cell] = cur[cell] > 0 || BlacksmithWebAnchor.existsAt(cell)
				|| (Terrain.flags[level.map[cell]] & Terrain.FLAMABLE) != 0;
	}

	//affects characters as they step on it. See Level.OccupyCell and Level.PressCell
	public static void affectChar( Char ch ){
		BlacksmithWebAnchor.trample(ch);
		Buff.prolong( ch, Roots.class, Roots.DURATION );
	}
	
	@Override
	public void use( BlobEmitter emitter ) {
		super.use( emitter );
		
		emitter.pour( WebParticle.FACTORY, 0.25f );
	}

	@Override
	public void clear(int cell) {
		meditationOwners.remove(cell);
		BlacksmithWebAnchor.clearAt(cell);
		super.clear(cell);
		if (cur == null) return;
		Level l = Dungeon.level;
		l.solid[cell] = cur[cell] > 0 || (Terrain.flags[l.map[cell]] & Terrain.SOLID) != 0;
		l.flamable[cell] = cur[cell] > 0 || (Terrain.flags[l.map[cell]] & Terrain.FLAMABLE) != 0;
	}

	@Override
	public void fullyClear() {
		meditationOwners.clear();
		super.fullyClear();
		Dungeon.level.buildFlagMaps();
	}

	public void clearMeditationWebs(int ownerId) {
		Level level = Dungeon.level;
		if (level == null || level.blobs.get(Web.class) != this) return;
		Iterator<Map.Entry<Integer, Integer>> entries = meditationOwners.entrySet().iterator();
		while (entries.hasNext()) {
			Map.Entry<Integer, Integer> entry = entries.next();
			if (entry.getValue() != ownerId) continue;
			int cell = entry.getKey();
			entries.remove();
			super.clear(cell);
			int flags = Terrain.flags[level.map[cell]];
			level.solid[cell] = (flags & Terrain.SOLID) != 0;
			level.flamable[cell] = BlacksmithWebAnchor.existsAt(cell) || (flags & Terrain.FLAMABLE) != 0;
		}
	}

	@Override public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		int[] ownership = new int[meditationOwners.size() * 2];
		int index = 0;
		for (Map.Entry<Integer, Integer> entry : meditationOwners.entrySet()) {
			ownership[index++] = entry.getKey();
			ownership[index++] = entry.getValue();
		}
		bundle.put(MEDITATION_OWNERS, ownership);
	}

	@Override public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		meditationOwners.clear();
		if (cur == null || !bundle.contains(MEDITATION_OWNERS)) return;
		int[] ownership = bundle.getIntArray(MEDITATION_OWNERS);
		for (int index = 0; index + 1 < ownership.length; index += 2) {
			int cell = ownership[index];
			if (cell >= 0 && cell < cur.length && cur[cell] > 0 && ownership[index + 1] >= 0) {
				meditationOwners.put(cell, ownership[index + 1]);
			}
		}
	}

	@Override
	public void onBuildFlagMaps(Level l) {
		if (volume > 0) onBuildFlagMaps(volume, l.length(), cur, l.solid, l.flamable);
	}

	public static void onBuildFlagMaps(int volume, int length, int[] cur, boolean[] solid, boolean[] flamable) {
		if (volume > 0){
			for (int i=0; i < length; i++) {
				solid[i] = solid[i] || cur[i] > 0;
				flamable[i] = flamable[i] || cur[i] > 0;
			}
		}
	}

	@Override
	public String tileDesc() {
		return Messages.get(this, "desc");
	}
}
