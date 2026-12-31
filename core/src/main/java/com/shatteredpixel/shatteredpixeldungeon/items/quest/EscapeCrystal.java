/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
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

package com.shatteredpixel.shatteredpixeldungeon.items.quest;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Imp;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.VaultTokenDoor;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.quest.vault.VaultBossElemental;
import com.shatteredpixel.shatteredpixeldungeon.items.BrokenSeal;
import com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TwinDemonEyes;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.VaultLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.vault.spd40.VaultFinalRoom;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ImpSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndEscapeCrystalError;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

public class EscapeCrystal extends Item {

	{
		image = ItemSpriteSheet.ESCAPE;

		unique = true;

		defaultAction = AC_USE;
	}

	public static final String AC_USE = "USE";
	private static final int MIN_EXIT_SCORE = 50;
	private static final int CONSUMABLE_SCORE = 250;
	private static final int EQUIPMENT_SCORE = 500;
	private static final int PLUS_TWO_SCORE = 2000;
	private static final int FULL_SCORE = 4000;

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = new ArrayList<>(); //no drop or throw
		actions.add(AC_USE);
		return actions;
	}

	@Override
	public void execute( final Hero hero, String action ) {

		super.execute(hero, action);

		if (action.equals( AC_USE )) {

			if (Dungeon.level instanceof VaultLevel){

				//pre-v4.0.0 saves still in the vault tester area
				if (Imp.Quest.isOld()){
					leaveVault(null, 0);
					return;
				}

				int score = 0;

				//firstly, score is always a full 4k if the hero had the statue
				if (hero.belongings.getItem(ImpStatue.class) != null){
					score = FULL_SCORE;
				} else {
					//otherwise there is partial score, to a max of 3k:

					//1,000 for exploring up to 80% of the level
					score += (int) (1000 * Dungeon.level.levelExplorePercent(Dungeon.depth));

					//1,000 for collecting tokens (100 each), plus a 250 bonus for opening the door
					boolean doorOpened = true;
					for (Char ch : Dungeon.level.mobs){
						if (ch instanceof VaultTokenDoor){
							doorOpened = false;
							break;
						}
					}
					if (doorOpened){
						score += 1250; //1000 for tokens, 250 for door
					} else {
						Item tokens = hero.belongings.getItem(DwarfToken.class);
						if (tokens != null){
							score += Math.min(1000, 100*tokens.quantity());
						}
					}

					//up to 750 for damaging/killing the boss elemental
					VaultFinalRoom r = (VaultFinalRoom) ((VaultLevel) Dungeon.level).room(VaultFinalRoom.class);
					if (r != null && r.elementalWasSummoned()){
						boolean elementalFound = false;
						for (Char ch : Dungeon.level.mobs){
							if (ch instanceof VaultBossElemental){
								elementalFound = true;
								score += bossDamageScore(ch.HP, ch.HT);
								break;
							}
						}
						if (!elementalFound){
							//some poor sucker is absolutely going to kill the boss, not take the statue,
							// and then be forced to leave by a golem or something
							score += 750;
						}
					}

					//finally, score is rounded down to the nearest 50 points
					score = (score/50)*50;

				}

				if (score < MIN_EXIT_SCORE){
					GameScene.show(new WndTitledMessage(new ImpSprite(),
							Messages.titleCase(Messages.get(Imp.class, "name")),
							Messages.get(EscapeCrystal.class, "leaving_start")));
				} else {
					String messageKey;
					if (score < CONSUMABLE_SCORE) messageKey = "leaving_early";
					else if (score < EQUIPMENT_SCORE) messageKey = "leaving_partly_explored";
					else if (score < Imp.Quest.VAULT_SHOP_SCORE) messageKey = "leaving_fully_explored";
					else if (score < PLUS_TWO_SCORE) messageKey = "leaving_mostly_explored";
					else if (score < FULL_SCORE) messageKey = "leaving_partial_victory";
					else messageKey = "leaving_victory";
					String message = Messages.get(EscapeCrystal.class, messageKey);
					boolean canKeepItem = score >= CONSUMABLE_SCORE && hasPreservableItem(hero, score);
					if (score >= CONSUMABLE_SCORE && !canKeepItem){
						message += "\n\n" + Messages.get(EscapeCrystal.class, "leaving_empty");
					}

					int finalScore = score;
					GameScene.show(new WndOptions(new ImpSprite(),
							Messages.titleCase(Messages.get(Imp.class, "name")),
							message,
							Messages.get(EscapeCrystal.class, "leaving_yes"),
							Messages.get(EscapeCrystal.class, "leaving_no")) {
						@Override
						protected void onSelect(int index) {
							if (index == 0) {
								if (canKeepItem) {
									GameScene.selectItem(new WndBag.ItemSelector(){

										@Override
										public String textPrompt() {
											return Messages.get(EscapeCrystal.class, "prompt");
										}

										@Override
										public boolean itemSelectable(Item item) {
											return canPreserve(item, finalScore);
										}

										@Override
										public void onSelect(Item item) {
											if (item != null){

												String desc = Messages.get(EscapeCrystal.class, "leaving_item");

												if (item instanceof Armor && ((Armor) item).checkSeal() != null){
													desc += "\n\n" + Messages.get(EscapeCrystal.class, "leaving_seal");
												} else if (item instanceof MagesStaff){
													desc += "\n\n" + Messages.get(EscapeCrystal.class, "leaving_staff");
												//can only take 1 of a consumable item
												} if (item.quantity() > 0 && !(item instanceof EquipableItem)){
													item = item.duplicate().quantity(1);
												}

												Item finalItem = item;
												GameScene.show(new WndOptions(
														new ItemSprite(finalItem),
														Messages.titleCase(finalItem.title()),
														desc,
														Messages.get(EscapeCrystal.class, "leaving_yes"),
														Messages.get(EscapeCrystal.class, "leaving_no")){
													@Override
													protected void onSelect(int index) {
														if (index == 0){
															leaveVault(finalItem, finalScore);
														}
														super.onSelect(index);
													}
												});

											}
										}
									});
								} else {
									leaveVault(null, finalScore);
								}
							}
						}
					});
				}

			} else {
				if (storedItems == null || !storedItems.contains(BELONGINGS)){
					GameScene.show(new WndEscapeCrystalError(Messages.get(EscapeCrystal.class, "error_start") + "\n\n" +
							Messages.get(EscapeCrystal.class, "error_no_items")));
					detachAll(hero.belongings.backpack);
				} else {
					GameScene.show(new WndEscapeCrystalError(Messages.get(EscapeCrystal.class, "error_start") + "\n\n" +
							Messages.get(EscapeCrystal.class, "error_with_items")));
				}

			}

		}

	}

	private void leaveVault( Item preserve, int score ){
		Sample.INSTANCE.play(Assets.Sounds.TELEPORT);

		resetHeroForVault(Dungeon.hero);
		//Heal after restoring equipment and recalculating HT.

		//logic for removing Warrior's Seal or Mage's staff
		if (preserve instanceof Armor && ((Armor) preserve).checkSeal() != null){
			BrokenSeal seal = ((Armor) preserve).checkSeal();
			Armor.Glyph attached = seal.getGlyph();
			((Armor) preserve).detachSeal();
			//glyph always gets preserved
			if (((Armor) preserve).glyph == null && attached != null){
				((Armor) preserve).inscribe(attached);
			}
		} else if (preserve instanceof MagesStaff){
			Wand w = Reflection.newInstance(((MagesStaff) preserve).wandClass());
			w.identify(false);
			w.upgrade(preserve.level()-1);
			preserve = w;
		}

		restoreHeroBelongings(Dungeon.hero, preserve);
		Dungeon.hero.updateHT(false);
		Dungeon.hero.HP = Dungeon.hero.HT;
		detachAll(Dungeon.hero.belongings.backpack);
		if (!Imp.Quest.isOld()) Imp.Quest.complete(score);

		Level.beforeTransition();
		InterlevelScene.curTransition = new LevelTransition(Dungeon.level,
				Dungeon.hero.pos,
				LevelTransition.Type.BRANCH_ENTRANCE,
				Dungeon.depth,
				0,
				LevelTransition.Type.BRANCH_EXIT);
		InterlevelScene.mode = InterlevelScene.Mode.ASCEND;
		Game.switchScene(InterlevelScene.class);
	}

	/** Release a held companion before Hero.live clears temporary spell buffs. */
	public static void resetHeroForVault(Hero hero) {
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.Stasis.releaseHeldAllyForVault(hero);
		hero.live(); //clears normal temporary buffs, resets hunger/regen
	}

	public static String BELONGINGS = "belongings";
	public static String QUICKSLOTS = "quickslots";
	public static String GOLD       = "gold";
	public static String ENERGY     = "energy";

	public static int bossDamageScore(int hp, int maximumHp) {
		if (maximumHp <= 0) return 0;
		return (int)(750 * (1 - Math.max(0, Math.min(hp, maximumHp))/(float)maximumHp));
	}

	private static boolean hasPreservableItem(Hero hero, int score) {
		for (Item item : hero.belongings) {
			if (canPreserve(item, score)) return true;
		}
		return false;
	}

	public static boolean canPreserve(Item item, int score) {
		if (item == null || score < CONSUMABLE_SCORE || item instanceof EscapeCrystal) return false;
		if (score < EQUIPMENT_SCORE) return !item.unique && !(item instanceof EquipableItem || item instanceof Wand);
		int maxLevel = score >= PLUS_TWO_SCORE ? 2 : score >= Imp.Quest.VAULT_SHOP_SCORE ? 1 : 0;
		if (item instanceof MagesStaff) return ((MagesStaff)item).wandClass() != null
				&& (score >= FULL_SCORE || item.level() <= maxLevel + 1);
		//Exclude unique class equipment before checking a transferable seal.
		if (item.unique) return false;
		if (score >= FULL_SCORE) return true;
		if (item instanceof Armor){
			BrokenSeal seal = ((Armor)item).checkSeal();
			if (seal != null && seal.level() > 0) maxLevel++;
		}
		return item.level() <= maxLevel;
	}

	public void storeHeroBelongings(Hero hero) {
		if (storedItems != null && storedItems.contains(BELONGINGS)) return;
		TwinDemonEyes.cancelLockForTransition(hero);
		Bundle snapshot = new Bundle();
		Bundle belongings = new Bundle();
		hero.belongings.storeInBundle(belongings);
		DriedRose rose = hero.belongings.getItem(DriedRose.class);
		snapshot.put(BELONGINGS, belongings);
		Bundle quickslots = new Bundle();
		Dungeon.quickslot.storePlaceholders(quickslots);
		Dungeon.quickslot.storeRankingSnapshot(quickslots);
		snapshot.put(QUICKSLOTS, quickslots);
		snapshot.put(GOLD, Dungeon.gold);
		snapshot.put(ENERGY, Dungeon.energy);
		snapshot.put("hero_level", hero.lvl);
		ArrayList<com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff> resources = new ArrayList<>();
		for (com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff buff : hero.buffs()) {
			if (buff instanceof com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ninja_Energy
					|| buff instanceof com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Reason) resources.add(buff);
		}
		snapshot.put("class_resources", resources);
		storedItems = snapshot;
		try {
			if (rose != null && rose.isEquipped(hero)) rose.suspendGhostForVault();
			boolean preserveTestTools = Dungeon.isChallenged(Challenges.TEST_MODE);
			Item[] testToolQuickslots = new Item[com.shatteredpixel.shatteredpixeldungeon.QuickSlot.SIZE];
			if (preserveTestTools) {
				for (int slot = 0; slot < testToolQuickslots.length; slot++) {
					Item item = Dungeon.quickslot.getItem(slot);
					if (Belongings.isVaultTestTool(item) || Belongings.containsVaultTestTools(item)) {
						testToolQuickslots[slot] = item;
					}
				}
			}
			hero.belongings.clearForVault(preserveTestTools);
			Dungeon.quickslot.reset();
			for (int slot = 0; slot < testToolQuickslots.length; slot++) {
				Item item = testToolQuickslots[slot];
				if (item != null && hero.belongings.contains(item)) Dungeon.quickslot.setSlot(slot, item);
			}
			updateQuickslot();
			Dungeon.gold = Dungeon.energy = 0;
		} catch (RuntimeException exception) {
			restoreHeroBelongings(hero, null);
			throw exception;
		}
	}


	public void restoreHeroBelongings(Hero hero, Item preserve) {
		if (storedItems == null || !storedItems.contains(BELONGINGS)) return;
		Bundle snapshot = storedItems;
		hero.belongings.clearForVault(false);
		Dungeon.quickslot.reset();
		hero.belongings.restoreFromBundle(snapshot.getBundle(BELONGINGS));
		TwinDemonEyes.cancelLockForTransition(hero);
		DriedRose restoredRose = hero.belongings.getItem(DriedRose.class);
		if (restoredRose != null) restoredRose.reconnectGhostAfterVault();
		Bundle quickslots = snapshot.getBundle(QUICKSLOTS);
		Dungeon.quickslot.restoreRankingSnapshot(quickslots, hero.belongings);
		Dungeon.quickslot.restorePlaceholders(quickslots);
		updateQuickslot();
		Dungeon.gold = snapshot.getInt(GOLD);
		Dungeon.energy = snapshot.getInt(ENERGY);
		for (com.watabou.utils.Bundlable value : snapshot.getCollection("class_resources")) {
			if (value instanceof com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff) {
				com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff restored = (com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff)value;
				com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff current = hero.buff(restored.getClass());
				if (current != null) current.detach();
				restored.attachTo(hero);
			}
		}
		if (hero.lvl > snapshot.getInt("hero_level") && hero.belongings.armor != null
				&& (hero.belongings.armor instanceof com.shatteredpixel.shatteredpixeldungeon.items.armor.SlimeArmor
				|| hero.belongings.armor instanceof com.shatteredpixel.shatteredpixeldungeon.items.armor.SlimeGirlArmor)) {
			hero.belongings.armor.tier = Math.max(hero.belongings.armor.tier, Math.min(1 + hero.lvl/6, 5));
		}
		hero.updateHT(false);
		if (preserve != null && !preserve.collect(hero.belongings.backpack)) Imp.Quest.pendingReward = preserve;
		if (Dungeon.level instanceof VaultLevel) {
			for (DriedRose rose : hero.belongings.getAllItems(DriedRose.class)) rose.fillBattleCharge();
		}
		storedItems = null;
	}


	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	public Bundle storedItems;

	public static String STORED_ITEMS = "stored_items";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		// Bundle.put(String, Bundle) dereferences the nested bundle directly.
		// The crystal is also saved before a vault run, when there is no snapshot yet.
		if (storedItems != null && !storedItems.isNull()) {
			bundle.put(STORED_ITEMS, storedItems);
		}
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		storedItems = bundle.contains(STORED_ITEMS) ? bundle.getBundle(STORED_ITEMS) : null;
		if (storedItems != null && storedItems.isNull()) storedItems = null;
	}
}
