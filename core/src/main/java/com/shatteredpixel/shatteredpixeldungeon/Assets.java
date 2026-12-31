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

package com.shatteredpixel.shatteredpixeldungeon;

public class Assets {

	public static class Effects {
		public static final String EFFECTS      = "effects/effects.png";
		public static final String FIREBALL     = "effects/fireball.png";
		public static final String FIREBALL_TALL     = "effects/fireball-tall.png";
		public static final String FIREBALL_SHORT    = "effects/fireball-short.png";
		public static final String SPECKS       = "effects/specks.png";
		public static final String SPELL_ICONS  = "effects/spell_icons.png";
		public static final String TEXT_ICONS   = "effects/text_icons.png";
		public static final String DEATH_KNIGHT_SLASH = "effects/death_knight_slash.png";
		public static final String DEEPSEEK_WHALE_ACTION = "effects/deepseek_whale_action.png";
		public static final String DEEPSEEK_WHALE_ARENA = "effects/deepseek_whale_arena.png";
	}

	public static class Environment {
		public static final String TERRAIN_FEATURES = "environment/terrain_features.png";
		public static final String TERRAIN_FEATURES_LEGACY = "environment/terrain_features_legacy.png";
		public static final String RAISED_TERRAIN = "environment/raised_terrain.png";

		public static final String VISUAL_GRID  = "environment/visual_grid.png";
		public static final String WALL_BLOCKING= "environment/wall_blocking.png";
		public static final String OCCLUSION_SHADOWS = "environment/occlusion_shadows.png";

		public static final String TILES_SEWERS = "environment/tiles_sewers.png";
		public static final String TILES_PRISON = "environment/tiles_prison.png";
		public static final String TILES_CAVES  = "environment/tiles_caves.png";
		public static final String TILES_CITY   = "environment/tiles_city.png";
		public static final String TILES_HALLS  = "environment/tiles_halls.png";
		public static final String TILES_UES    = "environment/tiles_UES.png";
		public static final String TILES_SURFACE_LUSH   = "environment/tiles_surface_lush.png";
		public static final String TILES_SURFACE_WINTER = "environment/tiles_surface_winter.png";
		public static final String TILES_CHINESE_HALL  = "environment/tiles_chinese_hall.png";
		public static final String TILES_GOTHIC_CASTLE = "environment/tiles_gothic_castle.png";
		public static final String TILES_ASTRAL_LIBRARY = "environment/tiles_astral_library.png";
		public static final String TILES_TOWER_CORE_GEARWORKS = "environment/tiles_tower_core_gearworks.png";
		public static final String TILES_SKY_ALCHEMY_GREENHOUSE = "environment/tiles_sky_alchemy_greenhouse.png";
		public static final String TILES_FROST_ARCHIVE = "environment/tiles_frost_archive.png";

		public static final String TILES_CAVES_CRYSTAL  = "environment/tiles_caves_crystal.png";
		public static final String TILES_CAVES_GNOLL    = "environment/tiles_caves_gnoll.png";

		public static final String WATER_SEWERS = "environment/water0.png";
		public static final String WATER_PRISON = "environment/water1.png";
		public static final String WATER_CAVES  = "environment/water2.png";
		public static final String WATER_CITY   = "environment/water3.png";
		public static final String WATER_HALLS  = "environment/water4.png";
		public static final String WATER_UES    = "environment/water_UES.png";
		public static final String WATER_SURFACE_LUSH   = "environment/water_surface_lush.png";
		public static final String WATER_SURFACE_WINTER = "environment/water_surface_winter.png";
		public static final String WATER_CHINESE_HALL  = "environment/water_chinese_hall.png";
		public static final String WATER_GOTHIC_CASTLE = "environment/water_gothic_castle.png";
		public static final String WATER_ASTRAL_LIBRARY = "environment/water_astral_library.png";
		public static final String WATER_TOWER_CORE_GEARWORKS = "environment/water_tower_core_gearworks.png";
		public static final String WATER_SKY_ALCHEMY_GREENHOUSE = "environment/water_sky_alchemy_greenhouse.png";
		public static final String WATER_FROST_ARCHIVE = "environment/water_frost_archive.png";

		public static final String WEAK_FLOOR       = "environment/custom_tiles/weak_floor.png";
		public static final String SEWER_BOSS       = "environment/custom_tiles/sewer_boss.png";
		public static final String PRISON_QUEST     = "environment/custom_tiles/prison_quest.png";
		/** New ritual art, isolated so old grave overlays keep their original atlas. */
		public static final String PRISON_QUEST_SPD40 = "environment/custom_tiles/prison_quest_spd40.png";
		public static final String PRISON_EXIT      = "environment/custom_tiles/prison_exit.png";
		public static final String CAVES_QUEST      = "environment/custom_tiles/caves_quest.png";
		/** SPD 4.0 mine entrance art; kept separate from the project's mining overlays. */
		public static final String CAVES_QUEST_SPD40 = "environment/custom_tiles/caves_quest_spd40.png";
		public static final String CAVES_BOSS       = "environment/custom_tiles/caves_boss.png";
		public static final String CAVES_BOSS_SPD40  = "environment/custom_tiles/caves_boss_spd40.png";
		public static final String VAULT_QUEST = "environment/custom_tiles/vault_quest.png";
		public static final String CITY_QUEST        = "environment/custom_tiles/city_quest.png";
		public static final String CITY_BOSS        = "environment/custom_tiles/city_boss.png";
		public static final String CITY_BOSS_SPD40  = "environment/custom_tiles/city_boss_spd40.png";
		public static final String PRISON_EXIT_SPD40 = "environment/custom_tiles/prison_exit_spd40.png";
		public static final String CARPET           = "environment/custom_tiles/carpet.png";
		public static final String RAT_KING_ROOM    = "environment/custom_tiles/rat_king_room.png";
		public static final String HALLS_SP         = "environment/custom_tiles/halls_special.png";
	}
	
	//TODO include other font assets here? Some are platform specific though...
	public static class Fonts {
		public static final String PIXELFONT= "fonts/pixel_font.png";
	}
	public static class Interfaces {
		public static final String ARCS_BG  = "interfaces/arcs1.png";
		public static final String ARCS_FG  = "interfaces/arcs2.png";

		public static final String BANNERS  = "interfaces/banners.png";
		public static final String BADGES   = "interfaces/badges.png";
		public static final String EX_BADGES = "interfaces/ex_badges.png";
		public static final String LOCKED   = "interfaces/locked_badge.png";

		public static final String SHADOW   = "interfaces/shadow.png";

		public static final String SURFACE  = "interfaces/surface.png";

		public static final String BUFFS_SMALL      = "interfaces/buffs.png";
		public static final String BUFFS_LARGE      = "interfaces/large_buffs.png";

		//public static final String TALENT_ICONS     = "interfaces/talent_icons.png";
		public static final String TALENT_ICONS     = "interfaces/Talent_icon.png";

		public static final String HERO_ICONS       = "interfaces/hero_icons.png";


		private static String themed(String file) {
			return "interfaces/"
					+ (SPDSettings.uiStyle() == SPDSettings.UIStyle.SPD ? "SPD/" : "")
					+ file;
		}

		public static String chrome()       { return themed("chrome.png"); }
		public static String icons()        { return themed("icons.png"); }
		public static final String DISCUSSION = "interfaces/discussion.png";
		public static String status()       { return themed("status_pane.png"); }
		public static String menu()         { return themed("menu_pane.png"); }
		public static String menuButton()   { return themed("menu_button.png"); }
		public static String toolbar()      { return themed("toolbar.png"); }
		public static String bossHP()       { return themed("boss_hp.png"); }
		public static String talentButton() { return themed("talent_button.png"); }
		public static String radialMenu()   { return themed("radial_menu.png"); }

		public static final String HUNGER_BAR      = "interfaces/hunger_bar.png";
		public static final String CHALLENGES_ICONS      = "interfaces/Challenge_icons.png";
		public static final String TOWER_CHALLENGE_ICONS = "interfaces/Tower_Challenge_icons.png";
		public static final String HUNGER_MC      = "interfaces/hunger_MC.png";
		public static final String HUNGER_TPD1      = "interfaces/hunger_tpd1.png";
		public static final String HUNGER_TPD2      = "interfaces/hunger_tpd2.png";
		public static final String HUNGER_ENERGY      = "interfaces/hunger_energy.png";

	}

	//these points to resource bundles, not raw asset files
	public static class Messages {
		public static final String ACTORS   = "messages/actors/actors";
		public static final String ITEMS    = "messages/items/items";
		public static final String JOURNAL  = "messages/journal/journal";
		public static final String LEVELS   = "messages/levels/levels";
		public static final String MISC     = "messages/misc/misc";
		public static final String PLANTS   = "messages/plants/plants";
		public static final String SCENES   = "messages/scenes/scenes";
		public static final String UI       = "messages/ui/ui";
		public static final String WINDOWS  = "messages/windows/windows";
		public static final String CUSTOM   = "messages/custom/custom";
	}

	public static class Music {
		public static final String UES                  = "music/UES.ogg";
		public static final String THEME_1              = "music/theme_1.ogg";
		public static final String THEME_2              = "music/theme_2.ogg";
		public static final String THEME_FINALE         = "music/theme_finale.ogg";

		public static final String SEWERS_1             = "music/sewers_1.ogg";
		public static final String SEWERS_2             = "music/sewers_2.ogg";
		public static final String SEWERS_3             = "music/sewers_3.ogg";
		public static final String SEWERS_TENSE         = "music/sewers_tense.ogg";
		public static final String SEWERS_BOSS          = "music/sewers_boss.ogg";

		public static final String PRISON_1             = "music/prison_1.ogg";
		public static final String PRISON_2             = "music/prison_2.ogg";
		public static final String PRISON_3             = "music/prison_3.ogg";
		public static final String PRISON_TENSE         = "music/prison_tense.ogg";
		public static final String PRISON_BOSS          = "music/prison_boss.ogg";

		public static final String CAVES_1              = "music/caves_1.ogg";
		public static final String CAVES_2              = "music/caves_2.ogg";
		public static final String CAVES_3              = "music/caves_3.ogg";
		public static final String CAVES_TENSE          = "music/caves_tense.ogg";
		public static final String CAVES_BOSS           = "music/caves_boss.ogg";
		public static final String CAVES_BOSS_FINALE    = "music/caves_boss_finale.ogg";

		public static final String CITY_1               = "music/city_1.ogg";
		public static final String CITY_2               = "music/city_2.ogg";
		public static final String CITY_3               = "music/city_3.ogg";
		public static final String CITY_TENSE           = "music/city_tense.ogg";
		public static final String CITY_BOSS            = "music/city_boss.ogg";
		public static final String CITY_BOSS_FINALE     = "music/city_boss_finale.ogg";

		public static final String HALLS_1              = "music/halls_1.ogg";
		public static final String HALLS_2              = "music/halls_2.ogg";
		public static final String HALLS_3              = "music/halls_3.ogg";
		public static final String HALLS_TENSE          = "music/halls_tense.ogg";
		public static final String HALLS_BOSS           = "music/halls_boss.ogg";
		public static final String HALLS_BOSS_FINALE    = "music/halls_boss_finale.ogg";
		public static final String PESTILENCE_BOSS      = "music/pestilence_boss.ogg";
		public static final String DEATH_KNIGHT_BOSS    = "music/death_knight_boss.ogg";
		public static final String HUNGER_KNIGHT_BOSS_PHASE1 = "music/hunger_knight_boss_phase1.ogg";
		public static final String HUNGER_KNIGHT_BOSS_PHASE2 = "music/hunger_knight_boss_phase2.ogg";
		public static final String WAR_KNIGHT_BOSS_PHASE1 = "music/war_knight_boss_phase1.ogg";
		public static final String WAR_KNIGHT_BOSS_PHASE2 = "music/war_knight_boss_phase2.ogg";
		public static final String WAR_KNIGHT_BOSS_PHASE2_VICTORY = "music/war_knight_boss_phase2_victory.ogg";
		public static final String WAR_KNIGHT_BOSS_PHASE2_DEFEAT = "music/war_knight_boss_phase2_defeat.ogg";
		public static final String GENTLEMAN_ELF_BOSS   = "music/gentleman_elf_boss.ogg";
		public static final String MEDITATION_BOSS      = "music/meditation_boss.ogg";
		public static final String SURFACE_TOWN          = "music/surface_town.ogg";
		public static final String TOWER                = "music/tower.ogg";
		public static final String TOWER_2              = "music/tower2.ogg";
		public static final String TOWER_3              = "music/tower3.ogg";
		public static final String TOWER_BUSY           = "music/tower_busy.ogg";
		public static final String BACKS1_1    = "music/combat_area.ogg";
		public static final String BACKS1_2    = "music/chuboss.ogg";
		public static final String BACKS2    = "music/Oh-Boss.ogg";
		public static final String RETURN_BLACKSMITH_BOSS = "music/return_blacksmith_boss.ogg";



	}

	public static class Sounds {
		public static final String CLICK    = "sounds/click.mp3";
		public static final String BADGE    = "sounds/badge.mp3";
		public static final String GOLD     = "sounds/gold.mp3";

		public static final String OPEN     = "sounds/door_open.mp3";
		public static final String UNLOCK   = "sounds/unlock.mp3";
		public static final String ITEM     = "sounds/item.mp3";
		public static final String DEWDROP  = "sounds/dewdrop.mp3";
		public static final String STEP     = "sounds/step.mp3";
		public static final String WATER    = "sounds/water.mp3";
		public static final String GRASS    = "sounds/grass.mp3";
		public static final String TRAMPLE  = "sounds/trample.mp3";
		public static final String STURDY   = "sounds/sturdy.mp3";

		public static final String HIT              = "sounds/hit.mp3";
		public static final String MISS             = "sounds/miss.mp3";
		public static final String HIT_SLASH        = "sounds/hit_slash.mp3";
		public static final String HIT_STAB         = "sounds/hit_stab.mp3";
		public static final String HIT_CRUSH        = "sounds/hit_crush.mp3";
		public static final String HIT_MAGIC        = "sounds/hit_magic.mp3";
		public static final String HIT_STRONG       = "sounds/hit_strong.mp3";
		public static final String HIT_PARRY        = "sounds/hit_parry.mp3";
		public static final String HIT_ARROW        = "sounds/hit_arrow.mp3";
		public static final String ATK_BULLET        = "sounds/atk_bullet.ogg";
		public static final String ATK_SPIRITBOW    = "sounds/atk_spiritbow.mp3";
		public static final String ATK_CROSSBOW     = "sounds/atk_crossbow.mp3";
		public static final String HEALTH_WARN      = "sounds/health_warn.mp3";
		public static final String HEALTH_CRITICAL  = "sounds/health_critical.mp3";

		public static final String DESCEND  = "sounds/descend.mp3";
		public static final String EAT      = "sounds/eat.mp3";
		public static final String READ     = "sounds/read.mp3";
		public static final String LULLABY  = "sounds/lullaby.mp3";
		public static final String DRINK    = "sounds/drink.mp3";
		public static final String SHATTER  = "sounds/shatter.mp3";
		public static final String ZAP      = "sounds/zap.mp3";
		public static final String LIGHTNING= "sounds/lightning.mp3";
		public static final String LEVELUP  = "sounds/levelup.mp3";
		public static final String DEATH    = "sounds/death.mp3";
		public static final String CHALLENGE= "sounds/challenge.mp3";
		public static final String CURSED   = "sounds/cursed.mp3";
		public static final String TRAP     = "sounds/trap.mp3";
		public static final String EVOKE    = "sounds/evoke.mp3";
		public static final String TOMB     = "sounds/tomb.mp3";
		public static final String ALERT    = "sounds/alert.mp3";
		public static final String MELD     = "sounds/meld.mp3";
		public static final String BOSS     = "sounds/boss.mp3";
		public static final String BLAST    = "sounds/blast.mp3";
		public static final String PLANT    = "sounds/plant.mp3";
		public static final String RAY      = "sounds/ray.mp3";
		public static final String BEACON   = "sounds/beacon.mp3";
		public static final String TELEPORT = "sounds/teleport.mp3";
		public static final String CHARMS   = "sounds/charms.mp3";
		public static final String MASTERY  = "sounds/mastery.mp3";
		public static final String PUFF     = "sounds/puff.mp3";
		public static final String ROCKS    = "sounds/rocks.mp3";
		public static final String BURNING  = "sounds/burning.mp3";
		public static final String FALLING  = "sounds/falling.mp3";
		public static final String GHOST    = "sounds/ghost.mp3";
		public static final String SECRET   = "sounds/secret.mp3";
		public static final String BONES    = "sounds/bones.mp3";
		public static final String BEE      = "sounds/bee.mp3";
		public static final String DEGRADE  = "sounds/degrade.mp3";
		public static final String MIMIC    = "sounds/mimic.mp3";
		public static final String DEBUFF   = "sounds/debuff.mp3";
		public static final String CHARGEUP = "sounds/chargeup.mp3";
		public static final String GAS      = "sounds/gas.mp3";
		public static final String CHAINS   = "sounds/chains.mp3";
		public static final String SCAN     = "sounds/scan.mp3";
		public static final String SHEEP    = "sounds/sheep.mp3";
		public static final String MINE    = "sounds/mine.mp3";
		public static final String HOLY_HAND    = "sounds/HolyHandHal.ogg";
		public static final String CONTROLM    = "sounds/controlM.ogg";
		public static final String CONTROLU    = "sounds/controlU.ogg";
		public static final String CONTROLA    = "sounds/controlA.ogg";
		public static final String CONTROL    = "sounds/control.ogg";
		public static final String RECYCLE    = "sounds/recycle.ogg";
		public static final String INTERCOM    = "sounds/intercom.ogg";
		public static final String DRONEDIED    = "sounds/died.ogg";
		public static final String ENTRY    = "sounds/entry.ogg";
		public static final String HIVE_CLUSTER    = "sounds/hive_cluster.ogg";
        public static final String HIVE_CLUSTER_DIED    = "sounds/hive_cluster_died.ogg";
        public static final String MANUFACTURING    = "sounds/manufacturing.ogg";
        public static final String BLOWPIPE    = "sounds/atk_blowpipe.ogg";
        public static final String PANIC    = "sounds/panic.mp3";
        public static final String SUFFER    = "sounds/suffer.mp3";
        public static final String VIRTUE    = "sounds/virtue.mp3";
        public static final String SQUIRT    = "sounds/squirt.mp3";
        public static final String DEATHSDOOR    = "sounds/deathsdoor.mp3";
        public static final String SONIC_BAT_SCREAM = "sounds/sonic_bat_scream.mp3";


		public static final String[] all = new String[]{
				CLICK, BADGE, GOLD,

				OPEN, UNLOCK, ITEM, DEWDROP, STEP, WATER, GRASS, TRAMPLE, STURDY,

				HIT, MISS, HIT_SLASH, HIT_STAB, HIT_CRUSH, HIT_MAGIC, HIT_STRONG, HIT_PARRY,
				HIT_ARROW, ATK_BULLET, ATK_SPIRITBOW, ATK_CROSSBOW, HEALTH_WARN, HEALTH_CRITICAL,

				DESCEND, EAT, READ, LULLABY, DRINK, SHATTER, ZAP, LIGHTNING, LEVELUP, DEATH,
				CHALLENGE, CURSED, TRAP, EVOKE, TOMB, ALERT, MELD, BOSS, BLAST, PLANT, RAY, BEACON,
				TELEPORT, CHARMS, MASTERY, PUFF, ROCKS, BURNING, FALLING, GHOST, SECRET, BONES,
				BEE, DEGRADE, MIMIC, DEBUFF, CHARGEUP, GAS, CHAINS, SCAN, SHEEP, MINE,HOLY_HAND,
				CONTROLM,CONTROLU,CONTROLA,CONTROL,RECYCLE,INTERCOM,DRONEDIED,ENTRY,MANUFACTURING,
                HIVE_CLUSTER,HIVE_CLUSTER_DIED,BLOWPIPE,PANIC,SUFFER,VIRTUE,SQUIRT,DEATHSDOOR,
                SONIC_BAT_SCREAM
		};
	}

	public static class Splashes {
		public static final String WARRIOR  = "splashes/warrior.jpg";
		public static final String MAGE     = "splashes/mage.jpg";
		public static final String ROGUE    = "splashes/rogue.jpg";
		public static final String HUNTRESS = "splashes/huntress.jpg";
		public static final String DUELIST  = "splashes/duelist.jpg";
		public static final String FREEMAN  = "splashes/freeman.png";
		public static final String CLERIC   = "splashes/cleric.jpg";
		public static final String SLIMEGIRL   = "splashes/slime.png";
		public static final String NINJA   = "splashes/ninja.png";
		public static final String DM400 = "splashes/dm400.png";
        public static final String PRINCESS = "splashes/princess.png";
        public static final String FRIAR = "splashes/friar.png";
		public static final String RATKING_HERO = "splashes/ratking_hero.jpg";

		public static final String SEWERS   = "splashes/sewers.jpg";
		public static final String PRISON   = "splashes/prison.jpg";
		public static final String CAVES    = "splashes/caves.jpg";
		public static final String CITY     = "splashes/city.jpg";
		public static final String HALLS    = "splashes/halls.jpg";

		public static class Title {
			public static final String ARCHS         = "splashes/title/archs.png";
			public static final String BACK_CLUSTERS = "splashes/title/back_clusters.png";
			public static final String MID_MIXED     = "splashes/title/mid_mixed.png";
			public static final String FRONT_SMALL   = "splashes/title/front_small.png";
		}
	}

	public static class Sprites {
		public static final String SENTRY = "sprites/sentry.png";
		public static final String VAULT_BOSS_ELEMENTAL = "sprites/vault_boss_elemental.png";
		public static final String VAULT_MIRROR = "sprites/vault_mirror.png";
		public static final String VAULT_TOKENS_DOOR = "sprites/vault_tokens_door.png";
		public static final String VAULT_SKELETON = "sprites/quest/vault/skeleton.png";
		public static final String VAULT_DM100 = "sprites/quest/vault/dm100.png";
		public static final String VAULT_DM200 = "sprites/quest/vault/dm200.png";
		public static final String VAULT_SHAMAN = "sprites/quest/vault/shaman.png";
		public static final String ITEMS        = "sprites/items.png";
		public static final String EX_ITEMS     = "sprites/ex_items.png";
		public static final String ITEM_ICONS   = "sprites/item_icons.png";

		public static final String WARRIOR      = "sprites/warrior.png";
		public static final String MAGE         = "sprites/mage.png";
		public static final String ROGUE        = "sprites/rogue.png";
		public static final String HUNTRESS     = "sprites/huntress.png";
		public static final String DUELIST      = "sprites/duelist.png";
		public static final String CLERIC       = "sprites/cleric.png";
		public static final String FREEMAN      = "sprites/freeman.png";
		public static final String MAGICGIRL    = "sprites/magic_girl.png";
		public static final String SLIMEGIRL    = "sprites/slimegirl.png";
		public static final String NINJA        = "sprites/ninja.png";
		public static final String DM400        = "sprites/dm400.png";
        public static final String PRINCESS     = "sprites/princess.png";
        public static final String FRIAR     = "sprites/friar.png";
		public static final String RATKING_HERO = "sprites/ratking_hero.png";
		public static final String AVATARS  = "sprites/avatars.png";
		public static final String PET      = "sprites/pet.png";
		public static final String AMULET   = "sprites/amulet.png";

		public static final String RAT      = "sprites/rat.png";
		public static final String DEEPSEEK_WHALE = "sprites/deepseek_whale_v11.png";
		public static final String DEEPSEEK_WHALE_TAIL_SPIN = "sprites/deepseek_whale_tail_spin.png";
		public static final String LITTLE_WHALE = "sprites/little_whale.png";
		public static final String BRUTE    = "sprites/brute.png";
		public static final String SPINNER  = "sprites/spinner.png";
		public static final String DM300    = "sprites/dm300.png";
		public static final String WRAITH   = "sprites/wraith.png";
		public static final String POWERFUL_WRAITH = "sprites/powerful_wraith.png";
		public static final String FROST_SOUL = "sprites/frost_soul.png";
		public static final String UNDEAD   = "sprites/undead.png";
		public static final String KING     = "sprites/king.png";
		public static final String PIRANHA  = "sprites/piranha.png";
		public static final String EYE      = "sprites/eye.png";
		public static final String GNOLL    = "sprites/gnoll.png";
		public static final String CAMOUFLAGE_GNOLL = "sprites/camouflage_gnoll.png";
		public static final String CRAB     = "sprites/crab.png";
		public static final String GOO      = "sprites/goo.png";
		public static final String SWARM    = "sprites/swarm.png";
		public static final String CORROSIVE_SWARM = "sprites/corrosive_swarm.png";
		public static final String CORPSE   = "sprites/corpse.png";
		public static final String SKELETON = "sprites/skeleton.png";
		public static final String SHAMAN   = "sprites/shaman.png";
		public static final String THIEF    = "sprites/thief.png";
		public static final String TENGU    = "sprites/tengu.png";
		public static final String SHEEP    = "sprites/sheep.png";
		public static final String KEEPER   = "sprites/shopkeeper.png";
		public static final String BAT      = "sprites/bat.png";
		public static final String ELEMENTAL= "sprites/elemental.png";
		public static final String MONK     = "sprites/monk.png";
		public static final String WARLOCK  = "sprites/warlock.png";
		public static final String ROAST_LAMB_WARLOCK = "sprites/roast_lamb_warlock.png";
		public static final String MECHANICAL_FIST     = "sprites/mechanical_fist.png";
		public static final String DARK_MECHANICAL_FIST = "sprites/dark_mechanical_fist.png";
		public static final String GOLEM    = "sprites/golem.png";
		public static final String STATUE   = "sprites/statue.png";
		public static final String SUCCUBUS = "sprites/succubus.png";

		public static final String SCORPIO  = "sprites/scorpio.png";
		public static final String FISTS    = "sprites/yog_fists.png";
		public static final String YOG      = "sprites/yog.png";
		public static final String LARVA    = "sprites/larva.png";
		public static final String GHOST    = "sprites/ghost.png";
		public static final String MAKER    = "sprites/wandmaker.png";
		public static final String TROLL    = "sprites/blacksmith.png";
		public static final String IMP      = "sprites/demon.png";
		public static final String RATKING  = "sprites/ratking.png";
		public static final String DONGYUSANGYU = "sprites/dongyusangyu.png";
		public static final String QIUYE    = "sprites/qiuye.png";
		public static final String BEE      = "sprites/bee.png";
		public static final String MIMIC    = "sprites/mimic.png";
		public static final String ROT_LASH = "sprites/rot_lasher.png";
		public static final String ROT_HEART= "sprites/rot_heart.png";
		public static final String GUARD    = "sprites/guard.png";
		public static final String WARDS    = "sprites/wards.png";
		public static final String GUARDIAN = "sprites/guardian.png";
		public static final String FROZEN_GUARDIAN = "sprites/frozen_guardian.png";
		public static final String SLIME    = "sprites/slime.png";
		public static final String SNAKE    = "sprites/snake.png";
		public static final String MIMIC_CROCODILE = "sprites/mimic_crocodile.png";
		public static final String TAPIR_CROCODILE = "sprites/tapir_crocodile.png";
		public static final String HEAVY_CRABIFICATION = "sprites/heavy_crabification.png";
		public static final String MARSH_SLIME = "sprites/marsh_slime.png";
		public static final String RUNE_SPINNER = "sprites/rune_spinner.png";
		public static final String CHAIN_SHADOW_THIEF = "sprites/chain_shadow_thief.png";
		public static final String DEATH_BUTTERFLY = "sprites/death_butterfly.png";
		public static final String MYRIAD_BLACK_SHADOW_OVERLAY = "sprites/myriad_black_shadow_overlay.png";
		public static final String EARTHLY_SERPENT = "sprites/earthly_serpent.png";
		public static final String OBSCURA = "sprites/obscura.png";
		public static final String WILD_DREAD = "sprites/wild_dread.png";
		public static final String NECRO    = "sprites/necromancer.png";
		public static final String SOUL_COLLECTOR = "sprites/soul_collector.png";
		public static final String PESTILENCE_KNIGHT = "sprites/pestilence_knight.png";
		public static final String DEATH_KNIGHT = "sprites/death_knight.png";
		public static final String WAR_KNIGHT = "sprites/war_knight.png";
		public static final String WAR_EYE = "sprites/war_eye.png";
		public static final String MEDITATION_BOSS = "sprites/my_form_empties.png";
		public static final String PRIMORDIAL_HEROES = "sprites/primordial_heroes.png";
		public static final String GENTLEMAN_ELF = "sprites/gentleman_elf.png";
		public static final String HUNGER_KNIGHT = "sprites/hunger_knight.png";
		public static final String ELF_WINE_CUP = "sprites/elf_wine_cup.png";
		public static final String GHOUL    = "sprites/ghoul.png";
		public static final String RIPPER   = "sprites/ripper.png";
		public static final String EVIL_EARTHSHAKER = "sprites/evil_earthshaker.png";
		public static final String SPAWNER  = "sprites/spawner.png";
		public static final String DM100    = "sprites/dm100.png";
		public static final String PYLON    = "sprites/pylon.png";
		public static final String DM200    = "sprites/dm200.png";
		public static final String LOTUS    = "sprites/lotus.png";
		public static final String NINJA_LOG        = "sprites/ninja_log.png";
		public static final String SPIRIT_HAWK      = "sprites/spirit_hawk.png";
		public static final String RED_SENTRY       = "sprites/red_sentry.png";
		public static final String CRYSTAL_WISP     = "sprites/crystal_wisp.png";
		public static final String CRYSTAL_GUARDIAN = "sprites/crystal_guardian.png";
		public static final String CRYSTAL_SPIRE    = "sprites/crystal_spire.png";
		public static final String GNOLL_GUARD      = "sprites/gnoll_guard.png";
		public static final String GNOLL_SAPPER     = "sprites/gnoll_sapper.png";
		public static final String GNOLL_GEOMANCER  = "sprites/gnoll_geomancer.png";
		public static final String FUNGAL_SPINNER   = "sprites/fungal_spinner.png";
		public static final String FUNGAL_SENTRY    = "sprites/fungal_sentry.png";
		public static final String FUNGAL_CORE      = "sprites/fungal_core.png";

		public static final String RIPPERBOSS   = "sprites/ripperboss.png";
		public static final String SUCCBOSS = "sprites/succboss.png";
		public static final String SCORPIOBOSS  = "sprites/scorpioboss.png";
		public static final String EYEBOSS  = "sprites/eyeboss.png";
		public static final String GREATDEMON  = "sprites/greatdemon.png";
		public static final String LANDPIRANHA  = "sprites/landpiranha.png";

		public static final String GOLDELEMETAL  = "sprites/goldelemental.png";
		public static final String GOLDGOLEM  = "sprites/goldgolem.png";
		public static final String MONKMASTER  = "sprites/monkmaster.png";
		public static final String THYMOR = "sprites/thymor.png";
		public static final String GREATSHOPER = "sprites/greatshoper.png";
		public static final String WARRIORBOSS = "sprites/warriorboss.png";
		//rogueboss
		public static final String ROGUEBOSS = "sprites/rogueboss.png";
        public static final String HUNTRESSBOSS = "sprites/huntressboss.png";

		public static final String SLIMEMUCUS    = "sprites/slimemucus.png";
		public static final String SLIMEMUCUS1    = "sprites/slimemucus1.png";
		public static final String SLIMEMUCUS2    = "sprites/slimemucus2.png";
        public static final String SLIMEMUCUS3    = "sprites/slimemucus3.png";
        public static final String SLIMEMUCUS4    = "sprites/slimemucus4.png";
		public static final String DECOY    = "sprites/decoy.png";
		public static final String DECOY4   = "sprites/decoy4.png";
		public static final String DRONES    = "sprites/drones.png";
		public static final String SWEEPER = "sprites/sweeper.png";
		public static final String SWEEPER_TYRANT = "sprites/sweeper_tyrant.png";
		public static final String UES_DRONES = "sprites/UES_drones.png";
        public static final String DRONES1    = "sprites/drones1.png";
        public static final String DRONES2    = "sprites/drones2.png";

		public static final String DIEDTENGU = "sprites/diedtengu.png";
	}
}
