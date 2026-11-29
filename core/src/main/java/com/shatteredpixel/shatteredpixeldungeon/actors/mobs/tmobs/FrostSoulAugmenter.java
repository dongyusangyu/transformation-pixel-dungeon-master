/*
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2025 Evan Debenham
 */

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tmobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Freezing;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.sprites.tmobs.FrostSoulAugmenterSprite;

public class FrostSoulAugmenter extends SoulCollector {

	{
		spriteClass = FrostSoulAugmenterSprite.class;
		loot = WandOfFrost.class;
		lootChance = 1f;
		properties.add(Property.ICY);
		immunities.add(Freezing.class);
	}

	@Override
	public float lootChance() {
		// Loot eligibility still applies, but modifiers cannot reduce the guaranteed chance.
		return lootChance;
	}

	@Override
	protected void onHealthLost(Level hitLevel, int hitCell, int amount, Object source) {
		if (hitLevel != null && hitLevel == Dungeon.level && hitLevel.mobs.contains(this)) {
			Freezing.seedBurst(hitLevel, hitCell);
		}
	}

	@Override
	protected PowerfulWraith createPowerfulWraith() {
		return new FrostSoul();
	}

	@Override
	protected void addPowerfulWraithToLevel(PowerfulWraith wraith) {
		Level level = Dungeon.level;
		super.addPowerfulWraithToLevel(wraith);
		if (level == Dungeon.level && level.mobs.contains(wraith)) {
			Freezing.seedBurst(level, wraith.pos);
		}
	}
}
