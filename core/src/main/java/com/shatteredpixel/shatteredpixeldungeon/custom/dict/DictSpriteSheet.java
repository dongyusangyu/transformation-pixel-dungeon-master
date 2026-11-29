package com.shatteredpixel.shatteredpixeldungeon.custom.dict;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.sprites.EXItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.sprites.PrimordialHeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.tmobs.FrostSoulAugmenterSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIcon;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.watabou.noosa.Image;

public class DictSpriteSheet {
    public static Image createImage(int sheet){
        if (sheet == RANDOM_MODE) {
            return Icons.get(Icons.SHUFFLE_SLIVER);
        }
        if(isItemSprite(sheet)) {
            return new ItemSprite(sheet);
        }
        return miscImages(sheet);
    }

    static boolean isItemSprite(int sheet) {
        return sheet >= 0 && (sheet < 10000 || EXItemSpriteSheet.isEX(sheet));
    }
    
    public static Image miscImages(int sheet){
        switch (sheet){
            case VAULT_RAT: return new Image(Assets.Sprites.RAT, 0, 0, 16, 15);
            case VAULT_SKELETON: return new Image(Assets.Sprites.VAULT_SKELETON, 0, 16, 12, 16);
            case VAULT_DM100: return new Image(Assets.Sprites.VAULT_DM100, 0, 14, 16, 14);
            case VAULT_SHAMAN: return new Image(Assets.Sprites.VAULT_SHAMAN, 0, 45, 12, 15);
            case VAULT_DM200: return new Image(Assets.Sprites.VAULT_DM200, 0, 36, 21, 18);
            case VAULT_GHOUL: return new Image(Assets.Sprites.GHOUL, 0, 0, 12, 14);
            case VAULT_GOLEM: return new Image(Assets.Sprites.GOLEM, 0, 0, 16, 16);
            case VAULT_FIRE: return new Image(new com.shatteredpixel.shatteredpixeldungeon.sprites.ElementalSprite.Fire());
            case VAULT_FROST: return new Image(new com.shatteredpixel.shatteredpixeldungeon.sprites.ElementalSprite.Frost());
            case VAULT_SHOCK: return new Image(new com.shatteredpixel.shatteredpixeldungeon.sprites.ElementalSprite.Shock());
            case VAULT_BOSS: return new Image(Assets.Sprites.VAULT_BOSS_ELEMENTAL, 0, 0, 31, 30);
            case VAULT_SENTRY: return new Image(Assets.Sprites.SENTRY, 8, 0, 8, 15);
            case VAULT_LASER: return new Image(Assets.Sprites.SENTRY, 16, 0, 8, 15);
            case VAULT_MIRROR: return new Image(Assets.Sprites.VAULT_MIRROR, 0, 0, 16, 23);

            case AREA_SEWER:
                return new Image(Assets.Environment.TILES_SEWERS, 16, 48, 16, 16);
            case AREA_PRISON:
                return new Image(Assets.Environment.TILES_PRISON, 16, 48, 16, 16);
            case AREA_CAVE:
                return new Image(Assets.Environment.TILES_CAVES, 16, 48, 16, 16);
            case AREA_CITY:
                return new Image(Assets.Environment.TILES_CITY, 16, 48, 16, 16);
            case AREA_HALL:
                return new Image(Assets.Environment.TILES_HALLS, 16, 48, 16, 16);
            case AREA_SURFACE:
                return new Image(Assets.Environment.TILES_SURFACE_LUSH, 16, 48, 16, 16);
            case AREA_TOWER:
                return new Image(Assets.Environment.TILES_CHINESE_HALL, 16, 48, 16, 16);

            case BOSS_CHAPTER1:
                return new Image(Assets.Sprites.GOO, 60, 0, 20, 14);
            case BOSS_CHAPTER2:
                return new Image(Assets.Sprites.TENGU, 0, 0, 14, 16);
            case BOSS_CHAPTER3:
                return new Image(Assets.Sprites.DM300, 0, 0, 25, 22);
            case BOSS_CHAPTER4:
                return new Image(Assets.Sprites.KING, 0, 0, 16, 16);
            case BOSS_CHAPTER5:
                return new Image(Assets.Sprites.YOG, 0, 0, 20, 19);
            case BOSS_WARRIOR:
                return new Image(Assets.Sprites.WARRIORBOSS, 0, 0, 12, 15);
            case BOSS_ROGUE:
                return new Image(Assets.Sprites.ROGUEBOSS, 0, 0, 12, 15);
            case BOSS_HUNTRESS:
                return new Image(Assets.Sprites.HUNTRESSBOSS, 0, 0, 12, 15);

            case RAT:
                return new Image(Assets.Sprites.RAT, 0, 0, 16, 15);
            case GNOLL:
                return new Image(Assets.Sprites.GNOLL, 0, 0, 12, 15);
            case GNOLL_EXILE:
                return new Image(Assets.Sprites.GNOLL, 0, 15, 12, 15);
            case SNAKE:
                return new Image(Assets.Sprites.SNAKE, 0, 0, 12, 11);
            case ALBINO:
                return new Image(Assets.Sprites.RAT, 0, 15, 16, 15);
            case CRAB:
                return new Image(Assets.Sprites.CRAB, 0, 0, 16, 16);
            case HERMIT_CRAB:
                return new Image(Assets.Sprites.CRAB, 0, 16, 16, 16);
            case SWARM:
                return new Image(Assets.Sprites.SWARM, 0, 0, 16, 16);
            case SLIME:
                return new Image(Assets.Sprites.SLIME, 14, 0, 14, 12);
            case F_RAT:
                return new Image(Assets.Sprites.RAT, 0, 30, 16, 15);
            case GNOLL_DARTER:
                return new Image(Assets.Sprites.GNOLL, 0, 30, 12, 15);
            case CAUSTIC_SLIME:
                return new Image(Assets.Sprites.SLIME, 14, 12, 14, 12);
            case GREAT_CRAB:
                return new Image(Assets.Sprites.CRAB, 0, 32, 16, 16);

            case THIEF:
                return new Image(Assets.Sprites.THIEF, 0, 0, 12, 13);
            case BANDIT:
                return new Image(Assets.Sprites.THIEF, 0, 13, 12, 13);
            case SKELETON:
                return new Image(Assets.Sprites.SKELETON, 0, 0, 12, 15);
            case DM100:
                return new Image(Assets.Sprites.DM100, 0, 0, 16, 14);
            case GUARD:
                return new Image(Assets.Sprites.GUARD, 0, 0, 12, 16);
            case NECROMANCER:
                return new Image(Assets.Sprites.NECRO, 0, 0, 16, 16);
            case ROT_HEART:
                return new Image(Assets.Sprites.ROT_HEART, 0, 0, 16, 16);
            case ROT_LASHER:
                return new Image(Assets.Sprites.ROT_LASH, 0, 0, 12, 16);
            case NEW_FIRE_ELE:
                return new Image(Assets.Sprites.ELEMENTAL, 168, 0, 12, 14);
            case SPECTRAL_NECROMANCER:
                return new Image(Assets.Sprites.NECRO, 0, 16, 16, 16);

            case BAT:
                return new Image(Assets.Sprites.BAT, 0, 0, 15, 15);
            case BRUTE:
                return new Image(Assets.Sprites.BRUTE, 0, 0, 12, 16);
            case ARMORED_BRUTE:
                return new Image(Assets.Sprites.BRUTE, 0, 16, 12, 16);
            case SHAMAN:
                return new Image(Assets.Sprites.SHAMAN, 0, 0, 12, 15);
            case SPINNER:
                return new Image(Assets.Sprites.SPINNER, 0, 0, 16, 16);
            case DM200:
                return new Image(Assets.Sprites.DM200, 0, 0, 21, 18);
            case DM201:
                return new Image(Assets.Sprites.DM200, 0, 18, 21, 18);
            case PYLON:
                return new Image(Assets.Sprites.PYLON, 10, 0, 10, 20);

            case GHOUL:
                return new Image(Assets.Sprites.GHOUL, 0, 0, 12, 14);
            case WARLOCK:
                return new Image(Assets.Sprites.WARLOCK, 0, 0, 12, 15);
            case MONK:
                return new Image(Assets.Sprites.MONK, 0, 0, 15, 14);
            case SENIOR:
                return new Image(Assets.Sprites.MONK, 0, 14, 15, 14);
            case GOLEM:
                return new Image(Assets.Sprites.GOLEM, 0, 0, 17, 19);
            case ELEMENTAL_FIRE:
                return new Image(Assets.Sprites.ELEMENTAL, 0, 0, 12, 14);
            case ELEMENTAL_FROST:
                return new Image(Assets.Sprites.ELEMENTAL, 336, 0, 12, 14);
            case ELEMENTAL_SHOCK:
                return new Image(Assets.Sprites.ELEMENTAL, 0, 14, 12, 14);
            case ELEMENTAL_CHAOS:
                return new Image(Assets.Sprites.ELEMENTAL, 168, 14, 12, 14);

            case RIPPER:
                return new Image(Assets.Sprites.RIPPER, 0, 0, 15, 14);
            case SPAWNER:
                return new Image(Assets.Sprites.SPAWNER, 0, 0, 16, 16);
            case SUCCUBUS:
                return new Image(Assets.Sprites.SUCCUBUS, 0, 0, 12, 15);
            case EYE:
                return new Image(Assets.Sprites.EYE, 0, 0, 16, 18);
            case SCORPIO:
                return new Image(Assets.Sprites.SCORPIO, 0, 0, 17, 17);
            case AICDIC:
                return new Image(Assets.Sprites.SCORPIO, 0, 17, 17, 17);
            case LARVA:
                return new Image(Assets.Sprites.LARVA, 36, 0, 12, 8);
            case FIST_1:
                return new Image(Assets.Sprites.FISTS, 0, 0, 24, 17);
            case FIST_2:
                return new Image(Assets.Sprites.FISTS, 0, 34, 24, 17);
            case FIST_3:
                return new Image(Assets.Sprites.FISTS, 0, 68, 24, 17);

            case FISH:
                return new Image(Assets.Sprites.PIRANHA, 0, 0, 12, 16);
            case STATUE:
                return new Image(Assets.Sprites.STATUE, 0, 0, 12, 15);
            case ARMORED_STATUE:
                return new Image(Assets.Sprites.STATUE, 24, 45, 12, 15);
            case MIMIC:
                return new Image(Assets.Sprites.MIMIC, 0, 0, 16, 16);
            case MIMIC_GOLDEN:
                return new Image(Assets.Sprites.MIMIC, 0, 16, 16, 16);
            case MIMIC_CRYSTAL:
                return new Image(Assets.Sprites.MIMIC, 0, 32, 16, 16);
            case MIMIC_EBONY:
                return new Image(Assets.Sprites.MIMIC, 0, 48, 16, 16);
            case WRAITH:
                return new Image(Assets.Sprites.WRAITH, 0, 0, 14, 16);
            case BEE:
                return new Image(Assets.Sprites.BEE, 0, 0, 16, 16);
            case TORMENTED_SPIRIT:
                return new Image(Assets.Sprites.WRAITH, 0, 16, 14, 16);
            case PHANTOM_PIRANHA:
                return new Image(Assets.Sprites.PIRANHA, 0, 16, 12, 16);

            case SAD_GHOST:
                return new Image(Assets.Sprites.GHOST, 0, 0, 14, 15);
            case WAND_MAKER:
                return new Image(Assets.Sprites.MAKER, 0, 0, 12, 14);
            case BLACKSMITH:
                return new Image(Assets.Sprites.TROLL, 0, 0, 13, 16);
            case IMP:
                return new Image(Assets.Sprites.IMP, 0, 0, 12, 14);
            case IMAGE:
                return new Image(Assets.Sprites.WARRIOR, 0, 15, 12, 15);
            case PRISMATIC_IMAGE:
                return new Image(Assets.Sprites.WARRIOR, 0, 15, 12, 15);
            case RAT_KING:
                return new Image(Assets.Sprites.RATKING, 0, 17, 16, 17);
            case SHEEP:
                return new Image(Assets.Sprites.SHEEP, 0, 0, 16, 15);
            case RED_SENTRY:
                return new Image(Assets.Sprites.RED_SENTRY, 0, 0, 8, 15);

            case CRYSTAL_SPIRE:
                Image i1 = new  Image(Assets.Sprites.CRYSTAL_SPIRE, 0, 0, 24, 41);
                i1.scale.set(0.4f);
                return i1;
            case CRYSTAL_GUARDIAN:
                return new Image(Assets.Sprites.CRYSTAL_GUARDIAN, 0, 0, 12, 15);
            case CRYSTAL_WISP:
                return new Image(Assets.Sprites.CRYSTAL_WISP, 0, 0, 12, 14);

            case GNOLL_GEOMANCER:
                return new Image(Assets.Sprites.GNOLL_GEOMANCER, 0, 0, 12, 16);
            case GNOLL_GUARD:
                return new Image(Assets.Sprites.GNOLL_GUARD, 0, 0, 12, 16);
            case GNOLL_SAPPER:
                return new Image(Assets.Sprites.GNOLL_SAPPER, 0, 0, 12, 15);

            case TOWER_CAMOUFLAGE_GNOLL:
                return new Image(Assets.Sprites.CAMOUFLAGE_GNOLL, 0, 0, 12, 16);
            case TOWER_CORROSIVE_SWARM:
                return new Image(Assets.Sprites.CORROSIVE_SWARM, 0, 0, 16, 16);
            case TOWER_CORPSE:
                return new Image(Assets.Sprites.CORPSE, 0, 0, 12, 15);
            case TOWER_EARTHLY_SERPENT:
                return new Image(Assets.Sprites.EARTHLY_SERPENT, 0, 0, 12, 11);
            case TOWER_ROAST_LAMB_WARLOCK:
                return new Image(Assets.Sprites.ROAST_LAMB_WARLOCK, 0, 0, 12, 15);
            case TOWER_MECHANICAL_FIST:
                return new Image(Assets.Sprites.MECHANICAL_FIST, 0, 0, 24, 17);
            case TOWER_MIMIC_CROCODILE:
                return new Image(Assets.Sprites.MIMIC_CROCODILE, 0, 0, 16, 16);
            case TOWER_OBSCURA:
                return new Image(Assets.Sprites.OBSCURA, 0, 0, 16, 16);
            case TOWER_WILD_DREAD:
                return new Image(Assets.Sprites.WILD_DREAD, 0, 0, 16, 16);
            case TOWER_ALIENATED_PRISMATIC_GUARD:
            case TOWER_TWISTED_MIRROR:
                return new Image(Assets.Sprites.WARRIOR, 0, 15, 12, 15);
            case TOWER_SOUL_COLLECTOR:
                return new Image(Assets.Sprites.SOUL_COLLECTOR, 0, 0, 16, 16);
            case TOWER_POWERFUL_WRAITH:
                return new Image(Assets.Sprites.POWERFUL_WRAITH, 0, 0, 14, 15);
            case TOWER_FROST_SOUL_AUGMENTER:
                return new Image(Assets.Sprites.SOUL_COLLECTOR, FrostSoulAugmenterSprite.FIRST_FRAME_X, 0, 16, 16);
            case TOWER_FROST_SOUL:
                return new Image(Assets.Sprites.FROST_SOUL, 0, 0, 14, 15);
            case TOWER_EVIL_EARTHSHAKER:
                return new Image(Assets.Sprites.EVIL_EARTHSHAKER, 0, 0, 15, 14);
            case TOWER_HEAVY_CRABIFICATION:
                return new Image(Assets.Sprites.HEAVY_CRABIFICATION, 0, 0, 16, 16);
            case TOWER_MARSH_SLIME:
                return new Image(Assets.Sprites.MARSH_SLIME, 0, 0, 14, 12);
            case TOWER_RUNE_SPINNER:
                return new Image(Assets.Sprites.RUNE_SPINNER, 0, 0, 16, 16);
            case TOWER_CHAIN_SHADOW_THIEF:
                return new Image(Assets.Sprites.CHAIN_SHADOW_THIEF, 0, 0, 12, 13);
            case TOWER_DEATH_BUTTERFLY:
                return new Image(Assets.Sprites.DEATH_BUTTERFLY, 0, 0, 16, 16);
            case TOWER_DARK_MECHANICAL_FIST:
                return new Image(Assets.Sprites.DARK_MECHANICAL_FIST, 0, 0, 24, 17);
            case TOWER_MYRIAD_BLACK_SHADOW:
                return new Image(Assets.Sprites.MYRIAD_BLACK_SHADOW_OVERLAY, 0, 0, 16, 16);
            case TOWER_SWEEPER:
                return new Image(Assets.Sprites.SWEEPER, 0, 0, 16, 16);
            case TOWER_SWEEPER_TYRANT:
                return new Image(Assets.Sprites.SWEEPER_TYRANT, 0, 0, 16, 16);
            case TOWER_TAPIR_CROCODILE:
                return new Image(Assets.Sprites.TAPIR_CROCODILE, 0, 0, 16, 16);
            case TOWER_PESTILENCE_KNIGHT:
                return new Image(Assets.Sprites.PESTILENCE_KNIGHT, 0, 0, 32, 32);
            case TOWER_DEATH_KNIGHT:
                return new Image(Assets.Sprites.DEATH_KNIGHT, 0, 0, 32, 32);
            case TOWER_GENTLEMAN_ELF:
                return new Image(Assets.Sprites.GENTLEMAN_ELF, 0, 0, 32, 32);
            case TOWER_ELF_WINECUP:
                return new Image(Assets.Sprites.ELF_WINE_CUP, 0, 0, 16, 16);
            case TOWER_HUNGER_KNIGHT:
                return new Image(Assets.Sprites.HUNGER_KNIGHT, 0, 0, 32, 32);
            case TOWER_WAR_KNIGHT:
                return new Image(Assets.Sprites.WAR_KNIGHT, 0, 0, 32, 32);
            case TOWER_WAR_EYE:
                return new Image(Assets.Sprites.WAR_EYE, 0, 0, 16, 16);
            case TOWER_MEDITATION_BOSS:
                return new Image(Assets.Sprites.MEDITATION_BOSS, 0, 0, 32, 32);
            case TOWER_PRIMORDIAL_WARRIOR:
                return PrimordialHeroSprite.portrait(HeroClass.WARRIOR);
            case TOWER_PRIMORDIAL_MAGE:
                return PrimordialHeroSprite.portrait(HeroClass.MAGE);
            case TOWER_PRIMORDIAL_ROGUE:
                return PrimordialHeroSprite.portrait(HeroClass.ROGUE);
            case TOWER_PRIMORDIAL_HUNTRESS:
                return PrimordialHeroSprite.portrait(HeroClass.HUNTRESS);

            case HERO:
                return new Image(Assets.Sprites.ROGUE, 0, 15, 12, 15);
            case TRAP_GREEN_RECT:
                return new Image(Assets.Environment.TERRAIN_FEATURES, 48, 64, 16, 16);
            case LOCKED_FLOOR:
                return new Image(Assets.Environment.TILES_CAVES, 16, 64, 16, 16);
            case CHASM:
                return new Image(Assets.Environment.TILES_CAVES, 176, 16, 16, 16);
            case BUFF_POSITIVE:
                return new Image(Assets.Interfaces.BUFFS_LARGE, 48 ,16, 16, 16);
            case BUFF_NEUTRAL:
                return new Image(Assets.Interfaces.BUFFS_LARGE, 112 ,32, 16, 16);
            case BUFF_NEGATIVE:
                return new Image(Assets.Interfaces.BUFFS_LARGE, 224 ,0, 16, 16);
            case BUFF_AMULET_CURSE:
                return new Image(Assets.Interfaces.BUFFS_LARGE, 176, 48, 16, 16);
            case BUFF_SAC_FIRE:
                return new Image(Assets.Interfaces.BUFFS_LARGE, 112, 32, 16, 16);
            case BUFF_GLYPH_5:
                return new Image(Assets.Interfaces.BUFFS_LARGE, 160, 64,16,16);
            case BUFF_ENCH_5:
                return new Image(Assets.Interfaces.BUFFS_LARGE, 144, 64,16,16);
            case BUFF_REASON:
                return new BuffIcon(BuffIndicator.REASON, true);
            case LOCK:
                return new BuffIcon(BuffIndicator.LOCKED_FLOOR, true);

        }
        return new ItemSprite(ItemSpriteSheet.SOMETHING);
    }




    public static final int AREA_SEWER      = 0 + 10000;
    public static final int AREA_PRISON     = 1 + 10000;
    public static final int AREA_CAVE       = 2 + 10000;
    public static final int AREA_CITY       = 3 + 10000;
    public static final int AREA_HALL       = 4 + 10000;
    public static final int AREA_SURFACE    = 5 + 10000;
    public static final int AREA_TOWER      = 6 + 10000;
    public static final int LOCKED_FLOOR    = 11 + 10000;
    public static final int CHASM           = 12 + 10000;

    public static final int BOSS_CHAPTER1   = 100 + 10000;
    public static final int BOSS_CHAPTER2   = 101 + 10000;
    public static final int BOSS_CHAPTER3   = 102 + 10000;
    public static final int BOSS_CHAPTER4   = 103 + 10000;
    public static final int BOSS_CHAPTER5   = 104 + 10000;
    public static final int BOSS_WARRIOR    = 105 + 10000;
    public static final int BOSS_ROGUE      = 106 + 10000;
    public static final int BOSS_HUNTRESS   = 107 + 10000;

    public static final int RAT             = 200 + 10000;
    public static final int ALBINO          = 201 + 10000;
    public static final int GNOLL           = 202 + 10000;
    public static final int SNAKE           = 203 + 10000;
    public static final int CRAB            = 204 + 10000;
    public static final int SWARM           = 205 + 10000;
    public static final int SLIME           = 206 + 10000;
    public static final int CAUSTIC_SLIME   = 207 + 10000;
    public static final int F_RAT           = 208 + 10000;
    public static final int GNOLL_DARTER    = 209 + 10000;
    public static final int GREAT_CRAB      = 210 + 10000;
    public static final int GNOLL_EXILE     = 211 + 10000;
    public static final int HERMIT_CRAB     = 212 + 10000;


    public static final int THIEF           = 300 + 10000;
    public static final int BANDIT          = 301 + 10000;
    public static final int SKELETON        = 302 + 10000;
    public static final int GUARD           = 303 + 10000;
    public static final int DM100           = 304 + 10000;
    public static final int NECROMANCER     = 305 + 10000;
    public static final int ROT_HEART       = 306 + 10000;
    public static final int ROT_LASHER      = 307 + 10000;
    public static final int NEW_FIRE_ELE    = 308 + 10000;
    public static final int SPECTRAL_NECROMANCER = 309 + 10000;

    public static final int BAT             = 400 + 10000;
    public static final int BRUTE           = 401 + 10000;
    public static final int ARMORED_BRUTE   = 402 + 10000;
    public static final int SHAMAN          = 403 + 10000;
    public static final int SPINNER         = 404 + 10000;
    public static final int DM200           = 405 + 10000;
    public static final int DM201           = 406 + 10000;
    public static final int PYLON           = 407 + 10000;

    public static final int GHOUL           = 500 + 10000;
    public static final int ELEMENTAL_FIRE  = 501 + 10000;
    public static final int ELEMENTAL_FROST = 502 + 10000;
    public static final int ELEMENTAL_SHOCK = 503 + 10000;
    public static final int ELEMENTAL_CHAOS = 504 + 10000;
    public static final int WARLOCK         = 505 + 10000;
    public static final int MONK            = 506 + 10000;
    public static final int SENIOR          = 507 + 10000;
    public static final int GOLEM           = 508 + 10000;

    public static final int RIPPER          = 600 + 10000;
    public static final int SPAWNER         = 601 + 10000;
    public static final int SUCCUBUS        = 602 + 10000;
    public static final int EYE             = 603 + 10000;
    public static final int SCORPIO         = 604 + 10000;
    public static final int AICDIC          = 605 + 10000;
    public static final int LARVA           = 606 + 10000;
    public static final int FIST_1          = 607 + 10000;
    public static final int FIST_2          = 608 + 10000;
    public static final int FIST_3          = 609 + 10000;

    public static final int STATUE          = 700 + 10000;
    public static final int ARMORED_STATUE  = 701 + 10000;
    public static final int FISH            = 702 + 10000;
    public static final int MIMIC           = 703 + 10000;
    public static final int MIMIC_GOLDEN    = 704 + 10000;
    public static final int MIMIC_CRYSTAL   = 705 + 10000;
    public static final int MIMIC_EBONY   = 716 + 10000;
    public static final int WRAITH = 706 + 10000;
    public static final int BEE             = 707 + 10000;
    public static final int TORMENTED_SPIRIT = 708 + 10000;
    public static final int PHANTOM_PIRANHA = 709 + 10000;
    public static final int CRYSTAL_SPIRE = 710 + 10000;
    public static final int CRYSTAL_GUARDIAN = 711 + 10000;
    public static final int CRYSTAL_WISP = 712 + 10000;
    public static final int GNOLL_GEOMANCER = 713 + 10000;
    public static final int GNOLL_GUARD = 714 + 10000;
    public static final int GNOLL_SAPPER = 715 + 10000;

    public static final int TOWER_CAMOUFLAGE_GNOLL          = 900 + 10000;
    public static final int TOWER_CORROSIVE_SWARM           = 901 + 10000;
    public static final int TOWER_CORPSE                    = 902 + 10000;
    public static final int TOWER_EARTHLY_SERPENT           = 903 + 10000;
    public static final int TOWER_ROAST_LAMB_WARLOCK        = 904 + 10000;
    public static final int TOWER_MECHANICAL_FIST           = 905 + 10000;
    public static final int TOWER_MIMIC_CROCODILE           = 906 + 10000;
    public static final int TOWER_OBSCURA                   = 907 + 10000;
    public static final int TOWER_WILD_DREAD                = 908 + 10000;
    public static final int TOWER_ALIENATED_PRISMATIC_GUARD = 909 + 10000;
    public static final int TOWER_TWISTED_MIRROR            = 910 + 10000;
    public static final int TOWER_SOUL_COLLECTOR            = 911 + 10000;
    public static final int TOWER_POWERFUL_WRAITH           = 912 + 10000;
    public static final int TOWER_HEAVY_CRABIFICATION       = 913 + 10000;
    public static final int TOWER_MARSH_SLIME               = 914 + 10000;
    public static final int TOWER_RUNE_SPINNER              = 915 + 10000;
    public static final int TOWER_CHAIN_SHADOW_THIEF        = 918 + 10000;
    public static final int TOWER_PESTILENCE_KNIGHT         = 916 + 10000;
    public static final int TOWER_DEATH_KNIGHT              = 917 + 10000;
    public static final int TOWER_GENTLEMAN_ELF             = 919 + 10000;
    public static final int TOWER_DEATH_BUTTERFLY           = 920 + 10000;
    public static final int TOWER_DARK_MECHANICAL_FIST      = 921 + 10000;
    public static final int TOWER_MYRIAD_BLACK_SHADOW       = 922 + 10000;
    public static final int TOWER_TAPIR_CROCODILE           = 923 + 10000;
    public static final int TOWER_HUNGER_KNIGHT             = 924 + 10000;
    public static final int TOWER_SWEEPER                   = 925 + 10000;
    public static final int TOWER_SWEEPER_TYRANT            = 926 + 10000;
    public static final int TOWER_ELF_WINECUP             = 927 + 10000;
    public static final int TOWER_WAR_KNIGHT              = 928 + 10000;
    public static final int TOWER_WAR_EYE                  = 929 + 10000;
    public static final int TOWER_PRIMORDIAL_WARRIOR       = 930 + 10000;
    public static final int TOWER_PRIMORDIAL_MAGE          = 931 + 10000;
    public static final int TOWER_PRIMORDIAL_ROGUE         = 932 + 10000;
    public static final int TOWER_PRIMORDIAL_HUNTRESS      = 933 + 10000;
    public static final int TOWER_MEDITATION_BOSS          = 934 + 10000;
    public static final int TOWER_FROST_SOUL_AUGMENTER     = 935 + 10000;
    public static final int TOWER_FROST_SOUL               = 936 + 10000;
    public static final int TOWER_EVIL_EARTHSHAKER         = 937 + 10000;

    public static final int SAD_GHOST       = 800 + 10000;
    public static final int WAND_MAKER      = 801 + 10000;
    public static final int BLACKSMITH      = 802 + 10000;
    public static final int IMP             = 803 + 10000;
    public static final int IMAGE           = 804 + 10000;
    public static final int PRISMATIC_IMAGE = 805 + 10000;
    public static final int RAT_KING        = 806 + 10000;
    public static final int SHEEP           = 807 + 10000;
    public static final int RED_SENTRY      = 808 + 10000;

    public static final int HERO            = 2000 + 10000;


    public static final int TRAP_GREEN_RECT = 3000 + 10000;


    public static final int BUFF_POSITIVE   = 4000 + 10000;
    public static final int BUFF_NEUTRAL    = 4001 + 10000;
    public static final int BUFF_NEGATIVE   = 4002 + 10000;
    public static final int BUFF_AMULET_CURSE   = 4003 + 10000;
    public static final int BUFF_SAC_FIRE   = 4004 + 10000;
    public static final int BUFF_GLYPH_5   = 4005 + 10000;
    public static final int BUFF_ENCH_5   = 4006 + 10000;
    public static final int BUFF_REASON   = 4007 + 10000;
    public static final int VAULT_RAT = 16000;
    public static final int VAULT_SKELETON = 16001;
    public static final int VAULT_DM100 = 16002;
    public static final int VAULT_SHAMAN = 16003;
    public static final int VAULT_DM200 = 16004;
    public static final int VAULT_GHOUL = 16005;
    public static final int VAULT_GOLEM = 16006;
    public static final int VAULT_FIRE = 16007;
    public static final int VAULT_FROST = 16008;
    public static final int VAULT_SHOCK = 16009;
    public static final int VAULT_BOSS = 16010;
    public static final int VAULT_SENTRY = 16011;
    public static final int VAULT_LASER = 16012;
    public static final int VAULT_MIRROR = 16013;
    public static final int LOCK = 16014;

    public static final int RANDOM_MODE   = -1;
}
