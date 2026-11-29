/*
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2025 Evan Debenham
 */

package com.shatteredpixel.shatteredpixeldungeon.sprites.tmobs;

public class FrostSoulAugmenterSprite extends SoulCollectorSprite {

	private static final int FIRST_FRAME = 13;
	public static final int FIRST_FRAME_X = FIRST_FRAME * 16;

	public FrostSoulAugmenterSprite() {
		super(FIRST_FRAME);
	}

	@Override
	public int blood() {
		return 0xFFA6E4FF;
	}
}
