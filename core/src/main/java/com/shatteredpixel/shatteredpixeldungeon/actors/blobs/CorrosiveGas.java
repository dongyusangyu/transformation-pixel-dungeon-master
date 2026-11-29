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

package com.shatteredpixel.shatteredpixeldungeon.actors.blobs;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corrosion;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Daze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Bundle;

public class CorrosiveGas extends Blob {

	//FIXME should have strength per-cell
	private int strength = 0;

	//used in specific cases where the source of the corrosion is important for death logic
	private Class source;
	private int casterId;
	private boolean nonHeroSource;
	// Strength and talent rules predate provenance; gas can have multiple seeders.
	private int provenCasterId;

	/** Keep attribution only while all current gas is from the same proven caster. */
	public static CorrosiveGas seedFromCast(int cell, int amount, Char caster) {
		Level level = Dungeon.level;
		CorrosiveGas previous = (CorrosiveGas) level.blobs.get(CorrosiveGas.class);
		int casterId = caster == null ? 0 : caster.id();
		boolean unmixed = previous == null || previous.volume == 0 || previous.provenCasterId == casterId;
		CorrosiveGas gas = Blob.seed(cell, amount, CorrosiveGas.class, level);
		if (amount > 0 && unmixed) gas.provenCasterId = casterId;
		return gas;
	}

	@Override
	public void seed(Level level, int cell, int amount) {
		super.seed(level, cell, amount);
		if (amount > 0) provenCasterId = 0; // An ordinary seed supplies no caster.
	}

	@Override
	protected void evolve() {
		super.evolve();

		if (volume == 0){
			strength = 0;
			source = null;
			casterId = 0; nonHeroSource = false;
			provenCasterId = 0;
		} else {
			Char ch;
			int cell;

			for (int i = area.left; i < area.right; i++){
				for (int j = area.top; j < area.bottom; j++){
					cell = i + j*Dungeon.level.width();
					if (cur[cell] > 0 && (ch = Actor.findChar( cell )) != null) {
						if (!ch.isImmune(this.getClass())){
							Buff.affect(ch, Corrosion.class).set(2f, strength, source,
									casterId, nonHeroSource, provenCasterId);
							if(!nonHeroSource && !(ch instanceof Hero) && hero != null && hero.pointsInTalent(Talent.DISABLIITY_POSION)>1){
								Buff.affect(ch, Cripple.class,1);
								if(hero.pointsInTalent(Talent.DISABLIITY_POSION)>2){
									Buff.affect(ch, Weakness.class,1);
									Buff.affect(ch, Daze.class,1);
								}
							}
						}


					}
				}
			}
		}
	}

	public CorrosiveGas setStrength(int str){
		return setStrength(str, null);
	}

	public CorrosiveGas setStrength(int str, Class source){
		return setStrength(str, source, null);
	}

	public CorrosiveGas setStrength(int str, Class source, Char caster){
		if (str > strength) {
			strength = str;
			this.source = source;
			casterId = caster == null ? 0 : caster.id();
			nonHeroSource = caster != null && !(caster instanceof Hero);
		}
		return this;
	}

	private static final String STRENGTH = "strength";
	private static final String SOURCE	= "source";

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		strength = bundle.getInt( STRENGTH );
		source = bundle.getClass( SOURCE );
		casterId = bundle.getInt("caster_id"); nonHeroSource = bundle.getBoolean("non_hero_source");
		provenCasterId = bundle.getInt("proven_caster_id");
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put( STRENGTH, strength );
		bundle.put( SOURCE, source );
		bundle.put("caster_id", casterId); bundle.put("non_hero_source", nonHeroSource);
		bundle.put("proven_caster_id", provenCasterId);
	}

	@Override
	public void use( BlobEmitter emitter ) {
		super.use( emitter );

		emitter.pour( Speck.factory(Speck.CORROSION), 0.4f );
	}

	@Override
	public String tileDesc() {
		return Messages.get(this, "desc");
	}
}
