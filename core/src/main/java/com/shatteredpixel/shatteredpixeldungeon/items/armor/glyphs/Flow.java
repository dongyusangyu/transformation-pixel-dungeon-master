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

package com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.extraction.Overburden;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;

import java.util.concurrent.ThreadLocalRandom;

public class Flow extends Armor.Glyph {

	private static ItemSprite.Glowing BLUE = new ItemSprite.Glowing( 0x0000FF );

	@Override
	public int proc(Armor armor, Char attacker, Char defender, int damage) {
		//no proc effect, triggers in Char.speed()
		return damage;
	}

	public static float speedBoost( Char owner, int level ){
		if (level < 0 || Dungeon.level == null || owner.pos < 0 || owner.pos >= Dungeon.level.length()) {
			return 1f;
		}
		return active(owner) ? Overburden.attenuateEquipmentSpeed(owner, 2f) : 1f;
	}

	public static void onStep(Char owner) {
		if (!active(owner)) return;
		if (owner == Dungeon.hero) {
			Armor armor = ((Hero) owner).belongings.armor();
			if (armor == null || !armor.appliesMovementGlyphs()) return;
		}
		int level = owner.glyphLevel(Flow.class);
		if (level < 0) return;

		boolean inWater = Dungeon.level.water[owner.pos];
		if (inWater) {
			float multiplier = Dungeon.hero == null ? 1f : genericProcChanceMultiplier(owner);
			float duration = (level + 2) / 4f * multiplier;
			if (duration > 0.5f) {
				// Reserve the time of the current water step before granting the aftereffect.
				Buff.prolong(owner, FlowTracker.class, duration - 0.5f);
			}
		}

		if (owner.sprite != null && owner.sprite.visible) {
			int particles = 2 + (int) (ThreadLocalRandom.current().nextFloat() * (1 + level / 2f));
			owner.sprite.emitter().startDelayed(Speck.factory(Speck.BLUE_LIGHT), 0.02f, particles, 0.05f);
		}
	}

	private static boolean active(Char owner) {
		return Dungeon.level.water[owner.pos] || owner.buff(FlowTracker.class) != null;
	}

	public static class FlowTracker extends FlavourBuff {}

	@Override
	public ItemSprite.Glowing glowing() {
		return BLUE;
	}

}
