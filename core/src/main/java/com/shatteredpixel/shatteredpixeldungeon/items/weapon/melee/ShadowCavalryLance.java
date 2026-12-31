package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee;

import com.shatteredpixel.shatteredpixeldungeon.sprites.EXItemSpriteSheet;

public class ShadowCavalryLance extends CavalryLance {

	{
		tier = 4;
		image = EXItemSpriteSheet.SHADOW_CAVALRY_LANCE;
	}

	@Override
	public int max(int level) {
		return 22 + 4 * level;
	}

	@Override
	protected float damagePerExcessSpeed() {
		return 0.5f;
	}

	@Override
	protected int pierceReach(int level) {
		return 2 + Math.floorDiv(level, 5);
	}

	@Override
	protected int pierceLevel() {
		return level();
	}
}
