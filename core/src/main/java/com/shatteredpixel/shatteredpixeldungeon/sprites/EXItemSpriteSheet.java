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
 */

package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.shatteredpixel.shatteredpixeldungeon.Assets;

public final class EXItemSpriteSheet {

	private static final int INDEX_MASK = 0xFFFF;
	private static final int EX_SHEET_FLAG = 1 << 16;
	private static final int DIMENSION_MASK = 0x1F;
	private static final int WIDTH_SHIFT = 17;
	private static final int HEIGHT_SHIFT = 22;
	private static final int X_OFFSET_SHIFT = 27;
	private static final int SHEET_COLUMNS = 16;

	public static final int MUISCA_GOLDEN_RAFT           = encode(0, 16, 15);
	public static final int IMPERIAL_CROWN               = encode(1, 16, 12);
	public static final int PAKAL_JADE_MASK              = encode(2, 16, 13);
	public static final int SUTTON_HOO_HELMET            = encode(3, 13, 15);
	public static final int BOOK_OF_KELLS                = encode(4, 15, 15);
	public static final int CHOLA_NATARAJA               = encode(5, 15, 16);
	public static final int DOJIGIRI_YASUTSUNA           = encode(6, 12, 14);
	public static final int TURQUOISE_SERPENT            = encode(7, 16, 16);
	public static final int RU_WARE_BOWL                 = encode(8, 16, 16);
	public static final int INCA_GOLDEN_LLAMA            = encode(9, 15, 15);
	public static final int LEWIS_CHESS_QUEEN            = encode(10, 16, 16);
	public static final int HARBAVILLE_TRIPTYCH          = encode(11, 16, 16);
	public static final int AL_MUGHIRA_PYXIS             = encode(12, 16, 15);
	public static final int BLACAS_EWER                   = encode(13, 13, 16);
	public static final int GREAT_KHAN_PAIZA             = encode(14, 15, 15);
	public static final int GORYEO_MAEBYEONG             = encode(15, 15, 16);
	public static final int JAVANESE_GOLD_CUP            = encode(16, 14, 16);
	public static final int ETHIOPIAN_PROCESSIONAL_CROSS = encode(17, 12, 15);
	public static final int GREAT_ZIMBABWE_BIRD          = encode(18, 14, 15);
	public static final int DJENNE_TERRACOTTA_FIGURE     = encode(19, 16, 16);
	// Gentleman elf rewards and scene prop (reserved blank cells after collectibles).
	public static final int ELF_WINE                     = encodeAt(20, 2, 12, 15);
	public static final int GREEN_GLOW_FRUIT              = encode(21, 14, 16);
	public static final int SOUR_WINE_AROMA               = encode(22, 14, 13);
	public static final int SOUL_ROAST_MEAT                 = encode(23, 15, 11);
	public static final int WHALE_BUBBLE_BENTO              = encode(24, 15, 14);

	public static final int SCROLL_EXTRACTION = encode(32, 13, 16);
	public static final int RAID_ACCESS_CARD = encode(33, 16, 11);
	public static final int META_INFUSE = encode(48, 10, 15);

	public static final int SACRED_BLADE_BOOMERANG = encode(96, 14, 14);
	public static final int DEATH_KNIGHT_SLASH_FRAME = 97;
	public static final int DEATH_KNIGHT_SLASH = encode(DEATH_KNIGHT_SLASH_FRAME, 15, 15);
	// Green projectile at (48, 96); cells 97-98 are sword trails, not bullets.
	// Its head and three trail pixels occupy an 8x8 bounding box.
	public static final int ALCHEMY_CARBINE_BULLET = encode(99, 8, 8);
	public static final int RETRIBUTION_VAJRA = encode(100, 16, 16);
	// Row 7: new tier 1-5 melee weapons, after the existing projectiles.
	public static final int CAVALRY_LANCE = encode(101, 16, 16);
	public static final int SHADOW_CAVALRY_LANCE = encode(102, 16, 16);

	// Row 10 (indices 144-159): new tier 6 weapons.
	public static final int GREAT_GREAT_GREATSWORD = encode(144, 16, 16);
	public static final int  BLOOD_SAKURA = encode(145, 16, 16);
	public static final int SAKURA_BLOSSOM = encode(146, 16, 16);
	public static final int CHAIN_MACE = encode(147, 16, 16);
	public static final int TWO_HANDED_GREATSWORD = encode(148, 16, 16);
	public static final int PALERMO_SWORD = encode(149, 16, 16);
	public static final int MERCURY_BLADE = encode(150, 13, 16);
	public static final int AUXILIARY_CORE = encode(151, 12, 13);
	public static final int HUNDRED_TON_HAMMER = encode(152, 16, 16);
	public static final int ORACLE_TERMINAL = encode(153, 15, 14);
	public static final int DEMON_TAIL_WHIP = encode(154, 16, 16);
	public static final int VENOMOUS_SICKLE = encode(155, 15, 15);
	public static final int RADIANT_GOLD_HALBERD = encode(156, 16, 16);
	public static final int SOUL_BLADE = encode(157, 16, 16);
	public static final int LAKE_SWORD = encode(158, 16, 16);
	public static final int LAKE_SWORD_SHEATHED = encode(159, 16, 16);

	// Rows 11-13 (indices 160-207): tier 6 melee weapon expansion area.
	public static final int MOUNTAIN_GUARD = encode(160, 16, 15);
	// Cell 161 contains existing artwork; preserve it when adding new melee weapons.
	public static final int ALCHEMY_CARBINE = encode(162, 16, 16);
	public static final int DIVINE_WOOD_STAFF = encode(163, 16, 16);
	public static final int HEAVY_BLADE = encode(164, 16, 16);
	public static final int HOLY_CAVALRY_LANCE = encode(165, 16, 16);

	// Row 14 (indices 208-223): new tier 6 missile weapons.
	public static final int GUNGNIR = encode(208, 16, 16);
	public static final int TIER6_MISSILE_WEAPON_PLACEHOLDER = GUNGNIR;
	public static final int PORTABLE_BLACK_HOLE = encode(209, 16, 13);
	public static final int ETERNAL_POWER = encode(210, 14, 14);

	// Rows 15-17 (indices 224-271) remain blank for future tier 6 missile weapons.
	// Row 18 (indices 272-287): artifacts and trinket-related items.
	public static final int PRECOGNITIVE_EYE = encode(272, 11, 16);
	public static final int NECRONOMICON = encode(273, 13, 16);
	public static final int TWIN_DEMON_EYES = encode(274, 15, 15);
	public static final int CATALYTIC_REAGENT = encode(275, 6, 15);
	public static final int MAGIC_DICE = encode(276, 12, 13);
	// Row 19: recovery component for the Lake Sword.
	public static final int LAKE_SWORD_SCABBARD = encode(288, 13, 13);

	// Crafted wands; kept outside the ordinary wand appearance slots.
	public static final int WAND_CURSED_FLAME = encode(336, 14, 14);
	public static final int WAND_FROSTBINDING = encode(337, 14, 14);

	// Row 23: advanced alchemical bombs.
	public static final int RIME_BOMB = encode(352, 13, 12);
	public static final int CURSED_FLAME_BOMB = encode(353, 13, 12);

	// Two rows in seed sprite order, trimmed to the visible outline of each armor.
	public static int slimeArmor(int slot, boolean upgraded) {
		if (!upgraded) return encode(368 + slot, 14, 15);
		boolean wide = slot == 1 || slot == 2 || slot == 6 || slot == 8 || slot == 10;
		return encode(384 + slot, wide ? 13 : 12, 13);
	}

	public static final int RED_ENVELOPE_SHEEP = encode(466, 13, 14);

	// Penultimate row: the purple parcel used by the hiking backpack.
	public static final int HIKING_BACKPACK = encode(480, 13, 15);

	// Final row: catalogue, hero hall and interface styles.
	public static final int TALENT_CATALOG = encode(496, 13, 13);
	public static final int HERO_HALL = encode(497, 14, 14);
	public static final int TRANSFORMATION_CHEST = encode(498, 16, 14);
	public static final int SHATTERED_CHEST = encode(499, 16, 14);

	public static final int SEAL = encode(ItemSpriteSheet.SEAL, 16, 16);

	private EXItemSpriteSheet() {
	}

	private static int encode(int image, int width, int height) {
		return encodeAt(image, 0, width, height);
	}

	private static int encodeAt(int image, int xOffset, int width, int height) {
		if (image < 0 || image > INDEX_MASK
				|| xOffset < 0 || xOffset + width > ItemSpriteSheet.SIZE
				|| width < 1 || width > ItemSpriteSheet.SIZE
				|| height < 1 || height > ItemSpriteSheet.SIZE) {
			throw new IllegalArgumentException("invalid EX item sprite frame");
		}
		return image
				| EX_SHEET_FLAG
				| (width << WIDTH_SHIFT)
				| (height << HEIGHT_SHIFT)
				| (xOffset << X_OFFSET_SHIFT);
	}

	public static boolean isEX(int image) {
		return image >= 0 && (image & EX_SHEET_FLAG) != 0;
	}

	static int frameFor(int image) {
		return isEX(image) ? image & INDEX_MASK : image;
	}

	static String textureFor(int image) {
		return isEX(image) ? Assets.Sprites.EX_ITEMS : Assets.Sprites.ITEMS;
	}

	static int frameX(int image) {
		return frameFor(image) % SHEET_COLUMNS * ItemSpriteSheet.SIZE
				+ (isEX(image) ? image >>> X_OFFSET_SHIFT & 0xF : 0);
	}

	static int frameY(int image) {
		return frameFor(image) / SHEET_COLUMNS * ItemSpriteSheet.SIZE;
	}

	public static int frameWidth(int image) {
		return isEX(image)
				? image >> WIDTH_SHIFT & DIMENSION_MASK
				: (int) ItemSpriteSheet.film.width(image);
	}

	public static int frameHeight(int image) {
		return isEX(image)
				? image >> HEIGHT_SHIFT & DIMENSION_MASK
				: (int) ItemSpriteSheet.film.height(image);
	}

}
