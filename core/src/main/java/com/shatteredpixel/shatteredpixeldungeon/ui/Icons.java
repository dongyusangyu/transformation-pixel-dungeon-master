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

package com.shatteredpixel.shatteredpixeldungeon.ui;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.Image;
import com.watabou.utils.RectF;

public enum Icons {

	//slightly larger title screen icons, spacing for 17x16
	ENTER,
	GOLD,
	DISCUSSION,
	RANKINGS,
	BADGES,
	NEWS,
	CHANGES,
	PREFS,
	SHPX,
	JOURNAL,

	//grey icons, mainly used for buttons, spacing for 16x16
	EXIT,
	DISPLAY, //2 separate images, changes based on orientation
	DISPLAY_LAND,
	DISPLAY_PORT,
	DATA,
	AUDIO,
	LANGS,
	CONTROLLER,
	KEYBOARD,
	STATS,
	CHALLENGE_GREY,
	SCROLL_GREY,
	SEED,
	LEFTARROW,
	RIGHTARROW,
	CALENDAR,
	CHEVRON,
    SHUFFLE_SLIVER,
	SHUFFLE,
    SHUFFLE_LITTLE,

	//misc larger icons, mainly used for buttons, tabs, and journal, spacing for 16x16
	TARGET,
	INFO,
	WARNING,
	UNCHECKED,
	CHECKED,
	CLOSE,
	PLUS,
	REPEAT,
	ARROW,
	CHALLENGE_COLOR,
	SCROLL_COLOR,
	COPY,
	PASTE,

	BACKPACK_LRG,
	TALENT,
	MAGNIFY,
	SNAKE,
	BUFFS,
	CATALOG,
	ALCHEMY,
	GRASS,

	STAIRS,
	STAIRS_CHASM,
	STAIRS_WATER,
	STAIRS_GRASS,
	STAIRS_DARK,
	STAIRS_LARGE,
	STAIRS_TRAPS,
	STAIRS_SECRETS,
	STAIRS_SKY_ISLAND,
	STAIRS_BARREN,
	STAIRS_CHAOS,
	STAIRS_RESTAURANT,
	STAIRS_GREAT_LAKE,
	STAIRS_TREASURE,
	STAIRS_THORNS,
	STAIRS_STATUES,
	STAIRS_ALCHEMY,
	STAIRS_CONSTRUCTION,
	STAIRS_SWAMP,
	WELL_HEALTH,
	WELL_AWARENESS,
	SACRIFICE_ALTAR,
	DISTANT_WELL,

	//smaller icons, variable spacing
	SKULL,
	BUSY,
	COMPASS,
	SLEEP,
	ALERT,
	LOST,
	INVESTIGATE,
	DEPTH,      //original dungeon variants stay above; tower variants use four lower rows
	DEPTH_CHASM,
	DEPTH_WATER,
	DEPTH_GRASS,
	DEPTH_DARK,
	DEPTH_LARGE,
	DEPTH_TRAPS,
	DEPTH_SECRETS,
	DEPTH_SKY_ISLAND,
	DEPTH_BARREN,
	DEPTH_CHAOS,
	DEPTH_RESTAURANT,
	DEPTH_GREAT_LAKE,
	DEPTH_TREASURE,
	DEPTH_THORNS,
	DEPTH_STATUES,
	DEPTH_ALCHEMY,
	DEPTH_CONSTRUCTION,
	DEPTH_SWAMP,
	CHAL_COUNT,
	REDCHAL_COUNT,
	COIN_SML,
	ENERGY_SML,
	BACKPACK,
	SEED_POUCH,
	SCROLL_HOLDER,
	WAND_HOLSTER,
	POTION_BANDOLIER,
	HIKING_BACKPACK,
	TEST_BAG_1,
	TEST_BAG_2,

	//icons that appear in the about screen, variable spacing
	LIBGDX,
	ALEKS,
	WATA,
	CELESTI,
	KRISTJAN,
	CUBE_CODE,
	PURIGRO,
	ARCNOR,
	TPX,
	RED_ENVELOPE,
	TEST_MODE,
    SKIN_GREY,
    SKIN_COLOR;

	public Image get() {
		return get( this );
	}
	
	public static Image get( Icons type ) {
		Image icon = new Image( textureFor(type) );
		switch (type) {

			case ENTER:
				icon.frame( icon.texture.uvRectBySize( 0, 0, 16, 16 ) );
				break;
			case GOLD:
				icon.frame( icon.texture.uvRectBySize( 17, 0, 17, 16 ) );
				break;
			case DISCUSSION:
				icon.scale.set(16f / icon.width());
				break;
			case RANKINGS:
				icon.frame( icon.texture.uvRectBySize( 34, 0, 17, 16 ) );
				break;
			case BADGES:
				icon.frame( icon.texture.uvRectBySize( 51, 0, 16, 16 ) );
				break;
			case NEWS:
				icon.frame( icon.texture.uvRectBySize( 68, 0, 16, 15 ) );
				break;
			case CHANGES:
				icon.frame( icon.texture.uvRectBySize( 85, 0, 15, 15 ) );
				break;
			case PREFS:
				icon.frame( icon.texture.uvRectBySize( 102, 0, 14, 14 ) );
				break;
			case SHPX:
				icon.frame( icon.texture.uvRectBySize( 119, 0, 16, 16 ) );
				break;
			case JOURNAL:
				icon.frame( icon.texture.uvRectBySize( 136, 0, 17, 15 ) );
				break;

			case EXIT:
				icon.frame( icon.texture.uvRectBySize( 0, 16, 15, 11 ) );
				break;
			case DISPLAY:
				if (!PixelScene.landscape()){
					return get(DISPLAY_PORT);
				} else {
					return get(DISPLAY_LAND);
				}
			case DISPLAY_PORT:
				icon.frame( icon.texture.uvRectBySize( 16, 16, 12, 16 ) );
				break;
			case DISPLAY_LAND:
				icon.frame( icon.texture.uvRectBySize( 32, 16, 16, 12 ) );
				break;
			case DATA:
				icon.frame( icon.texture.uvRectBySize( 48, 16, 14, 15 ) );
				break;
			case AUDIO:
				icon.frame( icon.texture.uvRectBySize( 64, 16, 14, 14 ) );
				break;
			case LANGS:
				icon.frame( icon.texture.uvRectBySize( 80, 16, 14, 11 ) );
				break;
			case CONTROLLER:
				icon.frame( icon.texture.uvRectBySize( 96, 16, 16, 12 ) );
				break;
			case KEYBOARD:
				icon.frame( icon.texture.uvRectBySize( 112, 16, 15, 12 ) );
				break;
			case STATS:
				icon.frame( icon.texture.uvRectBySize( 128, 16, 16, 13 ) );
				break;
			case CHALLENGE_GREY:
				icon.frame( icon.texture.uvRectBySize( 144, 16, 15, 12 ) );
				break;
			case SCROLL_GREY:
				icon.frame( icon.texture.uvRectBySize( 160, 16, 15, 14 ) );
				break;
			case SEED:
				icon.frame( icon.texture.uvRectBySize( 176, 16, 15, 10 ) );
				break;
			case LEFTARROW:
				icon.frame( icon.texture.uvRectBySize( 192, 16, 14, 9 ) );
				break;
			case RIGHTARROW:
				icon.frame( icon.texture.uvRectBySize( 208, 16, 14, 9 ) );
				break;
			case CALENDAR:
				icon.frame( icon.texture.uvRectBySize( 224, 16, 15, 12 ) );
				break;
			case CHEVRON:
				icon.frame( icon.texture.uvRectBySize( 240, 16, 13, 10 ) );
				break;
			case SHUFFLE:
				icon.frame(icon.texture.uvRectBySize( 240, 32, 15, 12 ) );
				break;
            case SHUFFLE_SLIVER:
                icon.frame(icon.texture.uvRectBySize( 223, 32, 15, 12 ) );
                break;

			case TARGET:
				icon.frame( icon.texture.uvRectBySize( 0, 32, 16, 16 ) );
				break;
			case INFO:
				icon.frame( icon.texture.uvRectBySize( 16, 32, 14, 14 ) );
				break;
			case WARNING:
				icon.frame( icon.texture.uvRectBySize( 32, 32, 14, 14 ) );
				break;
			case UNCHECKED:
				icon.frame( icon.texture.uvRectBySize( 48, 32, 12, 12 ) );
				break;
			case CHECKED:
				icon.frame( icon.texture.uvRectBySize( 64, 32, 12, 12 ) );
				break;
			case CLOSE:
				icon.frame( icon.texture.uvRectBySize( 80, 32, 11, 11 ) );
				break;
			case PLUS:
				icon.frame( icon.texture.uvRectBySize( 96, 32, 11, 11 ) );
				break;
			case REPEAT:
				icon.frame( icon.texture.uvRectBySize( 112, 32, 11, 11 ) );
				break;
			case ARROW:
				icon.frame( icon.texture.uvRectBySize( 128, 32, 11, 11 ) );
				break;
			case CHALLENGE_COLOR:
				icon.frame( icon.texture.uvRectBySize( 144, 32, 15, 12 ) );
				break;
			case SCROLL_COLOR:
				icon.frame( icon.texture.uvRectBySize( 160, 32, 15, 14 ) );
				break;
			case COPY:
				icon.frame( icon.texture.uvRectBySize( 176, 32, 13, 13 ) );
				break;
			case PASTE:
				icon.frame( icon.texture.uvRectBySize( 192, 32, 13, 13 ) );
				break;

			case BACKPACK_LRG:
				icon.frame( icon.texture.uvRectBySize( 0, 48, 16, 16 ) );
				break;
			case TALENT:
				icon.frame( icon.texture.uvRectBySize( 16, 48, 13, 13 ) );
				break;
			case MAGNIFY:
				icon.frame( icon.texture.uvRectBySize( 32, 48, 14, 14 ) );
				break;
			case SNAKE:
				icon.frame( icon.texture.uvRectBySize( 48, 48,  9, 13 ) );
				break;
			case BUFFS:
				icon.frame( icon.texture.uvRectBySize( 64, 48, 16, 15 ) );
				break;
			case CATALOG:
				icon.frame( icon.texture.uvRectBySize( 80, 48, 13, 16 ) );
				break;
			case ALCHEMY:
				icon.frame( icon.texture.uvRectBySize( 96, 48, 16, 16 ) );
				break;
			case GRASS:
				icon.frame( icon.texture.uvRectBySize( 112, 48, 16, 16 ) );
				break;

			case STAIRS:
				icon.frame( icon.texture.uvRectBySize( 0, 64, 15, 16 ) );
				break;
			case STAIRS_CHASM:
				icon.frame( icon.texture.uvRectBySize( 16, 64, 15, 16 ) );
				break;
			case STAIRS_WATER:
				icon.frame( icon.texture.uvRectBySize( 32, 64, 15, 16 ) );
				break;
			case STAIRS_GRASS:
				icon.frame( icon.texture.uvRectBySize( 48, 64, 15, 16 ) );
				break;
			case STAIRS_DARK:
				icon.frame( icon.texture.uvRectBySize( 64, 64, 15, 16 ) );
				break;
			case STAIRS_LARGE:
				icon.frame( icon.texture.uvRectBySize( 80, 64, 15, 16 ) );
				break;
			case STAIRS_TRAPS:
				icon.frame( icon.texture.uvRectBySize( 96, 64, 15, 16 ) );
				break;
			case STAIRS_SECRETS:
				icon.frame( icon.texture.uvRectBySize( 112, 64, 15, 16 ) );
				break;
			case STAIRS_SKY_ISLAND:
				icon.frame( icon.texture.uvRectBySize( 0, 128, 15, 16 ) );
				break;
			case STAIRS_BARREN:
				icon.frame( icon.texture.uvRectBySize( 16, 128, 15, 16 ) );
				break;
			case STAIRS_CHAOS:
				icon.frame( icon.texture.uvRectBySize( 32, 128, 15, 16 ) );
				break;
			case STAIRS_RESTAURANT:
				icon.frame( icon.texture.uvRectBySize( 96, 128, 15, 16 ) );
				break;
			case STAIRS_GREAT_LAKE:
				icon.frame( icon.texture.uvRectBySize( 80, 128, 15, 16 ) );
				break;
			case STAIRS_TREASURE:
				icon.frame( icon.texture.uvRectBySize( 48, 128, 15, 16 ) );
				break;
			case STAIRS_THORNS:
				icon.frame( icon.texture.uvRectBySize( 128, 128, 15, 16 ) );
				break;
			case STAIRS_STATUES:
				icon.frame( icon.texture.uvRectBySize( 112, 128, 15, 16 ) );
				break;
			case STAIRS_ALCHEMY:
				icon.frame( icon.texture.uvRectBySize( 64, 128, 15, 16 ) );
				break;
			case STAIRS_CONSTRUCTION:
				icon.frame( icon.texture.uvRectBySize( 144, 128, 15, 16 ) );
				break;
			case STAIRS_SWAMP:
				icon.frame( icon.texture.uvRectBySize( 160, 128, 15, 16 ) );
				break;
			case WELL_HEALTH:
				icon.frame( icon.texture.uvRectBySize( 128, 64, 16, 16 ) );
				break;
			case WELL_AWARENESS:
				icon.frame( icon.texture.uvRectBySize( 144, 64, 16, 16 ) );
				break;
			case SACRIFICE_ALTAR:
				icon.frame( icon.texture.uvRectBySize( 160, 64, 16, 16 ) );
				break;
			case DISTANT_WELL:
				icon.frame( icon.texture.uvRectBySize( 176, 64, 16, 16 ) );
				break;

			case SKULL:
				icon.frame( icon.texture.uvRectBySize( 0, 80, 8, 8 ) );
				break;
			case BUSY:
				icon.frame( icon.texture.uvRectBySize( 8, 80, 8, 8 ) );
				break;
			case COMPASS:
				icon.frame( icon.texture.uvRectBySize( 0, 88, 7, 5 ) );
				break;
			case SLEEP:
				icon.frame( icon.texture.uvRectBySize( 7, 88, 9, 8 ) );
				break;
			case ALERT:
				icon.frame( icon.texture.uvRectBySize( 16, 80, 8, 8 ) );
				break;
			case LOST:
				icon.frame( icon.texture.uvRectBySize( 24, 80, 8, 8 ) );
				break;
			case INVESTIGATE:
				icon.frame( icon.texture.uvRectBySize( 16, 88, 8, 8 ) );
				break;
			case DEPTH:
			case DEPTH_CHASM:
			case DEPTH_WATER:
			case DEPTH_GRASS:
			case DEPTH_DARK:
			case DEPTH_LARGE:
			case DEPTH_TRAPS:
			case DEPTH_SECRETS:
			case DEPTH_SKY_ISLAND:
			case DEPTH_BARREN:
			case DEPTH_CHAOS:
			case DEPTH_RESTAURANT:
			case DEPTH_GREAT_LAKE:
			case DEPTH_TREASURE:
			case DEPTH_THORNS:
			case DEPTH_STATUES:
			case DEPTH_ALCHEMY:
			case DEPTH_CONSTRUCTION:
			case DEPTH_SWAMP:
				int[] frame = smallFeelingFrame(type, Dungeon.daily, Dungeon.dailyReplay, Dungeon.customSeedText);
				icon.frame( icon.texture.uvRectBySize( frame[0], frame[1], frame[2], frame[3] ) );
				break;
			case CHAL_COUNT:
				icon.frame( icon.texture.uvRectBySize( 160, 80, 7, 7 ) );
				break;
			case REDCHAL_COUNT:
				icon.frame( icon.texture.uvRectBySize( 160, 88, 7, 7 ) );
				break;
			case COIN_SML:
				icon.frame( icon.texture.uvRectBySize( 168, 80, 7, 7 ) );
				break;
			case ENERGY_SML:
				icon.frame( icon.texture.uvRectBySize( 168, 88, 8, 7 ) );
				break;
			case BACKPACK:
				icon.frame( icon.texture.uvRectBySize( 176, 80, 10, 10 ) );
				break;
			case SCROLL_HOLDER:
				icon.frame( icon.texture.uvRectBySize( 186, 80, 10, 10 ) );
				break;
			case SEED_POUCH:
				icon.frame( icon.texture.uvRectBySize( 196, 80, 10, 10 ) );
				break;
			case WAND_HOLSTER:
				icon.frame( icon.texture.uvRectBySize( 206, 80, 10, 10 ) );
				break;
			case POTION_BANDOLIER:
				icon.frame( icon.texture.uvRectBySize( 216, 80, 10, 10 ) );
				break;
			case HIKING_BACKPACK:
				icon.frame( icon.texture.uvRectBySize( 226, 80, 10, 10 ) );
				break;
			case TEST_BAG_1:
				icon.frame( icon.texture.uvRectBySize( 236, 80, 10, 10 ) );
				break;
			case TEST_BAG_2:
				icon.frame( icon.texture.uvRectBySize( 246, 80, 10, 10 ) );
				break;
		
			case LIBGDX:
				icon.frame( icon.texture.uvRectBySize( 0, 96, 16, 13 ) );
				break;
			case ALEKS:
				icon.frame( icon.texture.uvRectBySize( 16, 96, 16, 13 ) );
				break;
			case WATA:
				icon.frame( icon.texture.uvRectBySize( 0, 112, 17, 12 ) );
				break;

			//large icons are scaled down to match game's size
			case CELESTI:
				icon.frame( icon.texture.uvRectBySize( 32, 96, 32, 32 ) );
				icon.scale.set(PixelScene.align(0.49f));
				break;
			case KRISTJAN:
				icon.frame( icon.texture.uvRectBySize( 64, 96, 32, 32 ) );
				icon.scale.set(PixelScene.align(0.49f));
				break;
			case ARCNOR:
				icon.frame( icon.texture.uvRectBySize( 96, 96, 32, 32 ) );
				icon.scale.set(PixelScene.align(0.49f));
				break;
			case PURIGRO:
				icon.frame( icon.texture.uvRectBySize( 128, 96, 32, 32 ) );
				icon.scale.set(PixelScene.align(0.49f));
				break;
			case CUBE_CODE:
				icon.frame( icon.texture.uvRectBySize( 160, 96, 27, 30 ) );
				icon.scale.set(PixelScene.align(0.49f));
				break;
			case TPX:
				icon.frame( icon.texture.uvRectBySize( 153, 0, 16, 16 ) );
				break;
			case RED_ENVELOPE:
				// Small challenge badges share 8x8 slots on row 112, starting at x=192.
				// Slots x=208..255 remain free for future badges in both icon atlases.
				icon.frame( icon.texture.uvRectBySize( 200, 112, 7, 7 ) );
				break;
			case TEST_MODE:
				icon.frame( icon.texture.uvRectBySize( 17, 112, 7, 7 ) );
				break;
            case SKIN_GREY:
                icon.frame( icon.texture.uvRectBySize( 169, 0, 14, 12 ) );
                break;
            case SKIN_COLOR:
                icon.frame( icon.texture.uvRectBySize( 183, 0, 14, 12 ) );
                break;
            case SHUFFLE_LITTLE:
                icon.frame( icon.texture.uvRectBySize( 192, 112, 5, 6 ) );
                break;

		}
		return icon;
	}

	static String textureFor(Icons type) {
		if (type == DISCUSSION) return Assets.Interfaces.DISCUSSION;
		return Assets.Interfaces.icons();
	}

	static int[] smallFeelingFrame(Icons type, boolean daily, boolean dailyReplay, String customSeedText) {
		int slot = smallFeelingSlot(type);
		if (slot < 8) {
			boolean alternateRow = daily ? dailyReplay : !customSeedText.isEmpty();
			return new int[]{32 + slot * 8 + (daily ? 64 : 0), alternateRow ? 88 : 80,
					type == DEPTH ? 6 : 7, 7};
		}
		return new int[]{(slot - 8) * 8, smallFeelingRow(daily, dailyReplay, customSeedText), 7, 7};
	}

	private static int smallFeelingRow(boolean daily, boolean dailyReplay, String customSeedText) {
		if (daily) return dailyReplay ? 168 : 160;
		return customSeedText.isEmpty() ? 144 : 152;
	}

	private static int smallFeelingSlot(Icons type) {
		// The first eight glyphs retain their original upper-atlas layout.
		switch (type) {
			case DEPTH: return 0;
			case DEPTH_CHASM: return 1;
			case DEPTH_WATER: return 2;
			case DEPTH_GRASS: return 3;
			case DEPTH_DARK: return 4;
			case DEPTH_LARGE: return 5;
			case DEPTH_TRAPS: return 6;
			case DEPTH_SECRETS: return 7;
			case DEPTH_SKY_ISLAND: return 8;
			case DEPTH_BARREN: return 9;
			case DEPTH_CHAOS: return 10;
			case DEPTH_TREASURE: return 11;
			case DEPTH_ALCHEMY: return 12;
			case DEPTH_GREAT_LAKE: return 13;
			case DEPTH_RESTAURANT: return 14;
			case DEPTH_STATUES: return 15;
			case DEPTH_THORNS: return 16;
			case DEPTH_CONSTRUCTION: return 17;
			case DEPTH_SWAMP: return 18;
			default: throw new IllegalArgumentException("Not a floor icon: " + type);
		}
	}
	
	public static Image get( HeroClass cl ) {
		switch (cl) {
			case WARRIOR:
				return new ItemSprite(ItemSpriteSheet.SEAL);
			case MAGE:
				//mage's staff normally has 2 pixels extra at the top for particle effects, we chop that off here
				Image result = new ItemSprite(ItemSpriteSheet.MAGES_STAFF);
				RectF frame = result.frame();
				frame.top += frame.height()/8f;
				result.frame(frame);
				return result;
			case ROGUE:
				return new ItemSprite(ItemSpriteSheet.ARTIFACT_CLOAK);
			case HUNTRESS:
				return new ItemSprite(ItemSpriteSheet.SPIRIT_BOW);
			case DUELIST:
				return new ItemSprite(ItemSpriteSheet.RAPIER);
			case FREEMAN:
				return new ItemSprite(ItemSpriteSheet.SPECIAL_PACKAGE);
			case CLERIC:
				return new ItemSprite(ItemSpriteSheet.ARTIFACT_TOME);
			case SLIMEGIRL:
				return new ItemSprite(ItemSpriteSheet.ARMOR_SLIME);
			case NINJA:
				return new ItemSprite(ItemSpriteSheet.ARTIFACT_SHURIKEN);
			case DM400:
				return new ItemSprite(ItemSpriteSheet.ARTIFACT_TOOL);
            case PRINCESS:
                return new ItemSprite(ItemSpriteSheet.RING_KING);
            case FRIAR:
                return new ItemSprite(ItemSpriteSheet.SPRAYGUN_BASE);
			default:
				return new ItemSprite(ItemSpriteSheet.SEAL);
		}
	}

	public static Image get(Level.Feeling feeling){
		return get(smallFeelingIcon(feeling));
	}

	static Icons smallFeelingIcon(Level.Feeling feeling) {
		switch (feeling){
			case NONE: default:
				return DEPTH;
			case CHASM:
				return DEPTH_CHASM;
			case SKY_ISLAND:
				return DEPTH_SKY_ISLAND;
			case WATER:
				return DEPTH_WATER;
			case GRASS:
				return DEPTH_GRASS;
			case DARK:
				return DEPTH_DARK;
			case LARGE:
				return DEPTH_LARGE;
			case TRAPS:
				return DEPTH_TRAPS;
			case SECRETS:
				return DEPTH_SECRETS;
			case BARREN:
				return DEPTH_BARREN;
			case CHAOS:
				return DEPTH_CHAOS;
			case RESTAURANT:
				return DEPTH_RESTAURANT;
			case GREAT_LAKE:
				return DEPTH_GREAT_LAKE;
			case TREASURE:
				return DEPTH_TREASURE;
			case THORNS:
				return DEPTH_THORNS;
			case STATUES:
				return DEPTH_STATUES;
			case ALCHEMY:
				return DEPTH_ALCHEMY;
			case CONSTRUCTION:
				return DEPTH_CONSTRUCTION;
			case SWAMP:
				return DEPTH_SWAMP;
		}
	}

	public static Image getLarge(Level.Feeling feeling){
		return get(largeFeelingIcon(feeling));
	}

	static Icons largeFeelingIcon(Level.Feeling feeling) {
		switch (feeling){
			case NONE: default:
				return STAIRS;
			case CHASM:
				return STAIRS_CHASM;
			case SKY_ISLAND:
				return STAIRS_SKY_ISLAND;
			case WATER:
				return STAIRS_WATER;
			case GRASS:
				return STAIRS_GRASS;
			case DARK:
				return STAIRS_DARK;
			case LARGE:
				return STAIRS_LARGE;
			case TRAPS:
				return STAIRS_TRAPS;
			case SECRETS:
				return STAIRS_SECRETS;
			case BARREN:
				return STAIRS_BARREN;
			case CHAOS:
				return STAIRS_CHAOS;
			case RESTAURANT:
				return STAIRS_RESTAURANT;
			case GREAT_LAKE:
				return STAIRS_GREAT_LAKE;
			case TREASURE:
				return STAIRS_TREASURE;
			case THORNS:
				return STAIRS_THORNS;
			case STATUES:
				return STAIRS_STATUES;
			case ALCHEMY:
				return STAIRS_ALCHEMY;
			case CONSTRUCTION:
				return STAIRS_CONSTRUCTION;
			case SWAMP:
				return STAIRS_SWAMP;
		}
	}
}
