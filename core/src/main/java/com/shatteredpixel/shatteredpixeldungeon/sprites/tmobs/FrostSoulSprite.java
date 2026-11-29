/*
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2025 Evan Debenham
 */

package com.shatteredpixel.shatteredpixeldungeon.sprites.tmobs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;

public class FrostSoulSprite extends PowerfulWraithSprite {

	public FrostSoulSprite() {
		super(Assets.Sprites.FROST_SOUL);
	}

	@Override
	public int blood() {
		return 0x8886CEFF;
	}
}
