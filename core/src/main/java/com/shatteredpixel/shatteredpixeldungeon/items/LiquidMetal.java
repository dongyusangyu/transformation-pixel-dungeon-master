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

package com.shatteredpixel.shatteredpixeldungeon.items;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.GreaterHaste;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.MagicalHolster;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.CrystalState;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Crystal;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfKing;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.RuneString;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.Dart;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;
import java.util.concurrent.Callable;

//these aren't considered potions internally as most potion effects shouldn't apply to them
//mainly due to their high quantity
public class LiquidMetal extends Item {

	{
		image = ItemSpriteSheet.LIQUID_METAL;

		stackable = true;

		defaultAction = AC_APPLY;

		bones = true;
	}

	private static final String AC_APPLY = "APPLY";
	private static final String AC_TRANSMUTE = "TRANSMUTE";
	private static final int TRANSMUTE_COST = 20;

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		actions.add( AC_APPLY );
		if (hero.hasTalent(Talent.MIDAS_TOUCH)){
			actions.add( AC_TRANSMUTE );
		}
		return actions;
	}

	@Override
	public void execute(Hero user, String action) {
		super.execute(user, action);
		if (action.equals(AC_APPLY)) {
			GameScene.selectItem(new RepairSelector(user));
		} else if (action.equals(AC_TRANSMUTE)) {
			GameScene.show(transmuteWindow(user, Dungeon.level, quantity()));
		}
	}

	private boolean currentStack(Hero user, Level floor, int count) {
		return count > 0 && quantity() == count && hero == user && user.isAlive() && Dungeon.level == floor
				&& user.belongings.contains(this) && user.belongings.backpack.contains(this);
	}

	private WndOptions transmuteWindow(Hero user, Level floor, int count) {
		return new WndOptions(new ItemSprite(this), Messages.get(this, "transmute_title"),
				Messages.get(this, "transmute_prompt"), Messages.get(this, "transmute_yes"), Messages.get(this, "transmute_no")) {
			@Override protected boolean optionCurrent(int index) {
				return index != 0 || currentStack(user, floor, count) && user.hasTalent(Talent.MIDAS_TOUCH);
			}

			@Override protected void onSelect(int index) {
				if (index == 0 && optionCurrent(index)) transmutePotion(user, floor);
			}

			@Override protected Callable<? extends WndOptions> sceneRestoreFactory() {
				return () -> transmuteWindow(user, floor, count);
			}
		};
	}

	private void transmutePotion(Hero user, Level floor) {
		if (quantity() < TRANSMUTE_COST){
			GLog.w(Messages.get(this, "transmute_not_enough"));
			return;
		}

		Item potion;
		do {
			potion = Generator.randomUsingDefaults(Generator.Category.POTION);
		} while (potion instanceof PotionOfStrength);

		if (!potion.collect(user.belongings.backpack)){
			floor.drop(potion, user.pos).sprite.drop();
		}

		if (quantity() > TRANSMUTE_COST){
			quantity(quantity() - TRANSMUTE_COST);
		} else {
			detachAll(user.belongings.backpack);
		}

		GLog.p(Messages.get(this, "transmute", potion.name()));
		user.sprite.operate(user.pos);
		Sample.INSTANCE.play(Assets.Sounds.DRINK);
		updateQuickslot();
	}

	@Override
	protected void onThrow( int cell ) {
		if (Dungeon.level.map[cell] == Terrain.WELL || Dungeon.level.pit[cell]) {

			super.onThrow( cell );

		} else  {

			Dungeon.level.pressCell( cell );
			if (Dungeon.level.heroFOV[cell]) {
				GLog.i( Messages.get(Potion.class, "shatter") );
				Sample.INSTANCE.play( Assets.Sounds.SHATTER );
				Splash.at( cell, 0xBFBFBF, 5 );
			}

		}
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public int value() {
		return quantity;
	}

	private final class RepairSelector extends WndBag.ItemSelector {
		private final Hero user;
		private final Level floor = Dungeon.level;
		private final int count = quantity();

		private RepairSelector(Hero user) {
			this.user = user;
		}

		@Override
		public String textPrompt() {
			return Messages.get(LiquidMetal.class, "prompt");
		}

		@Override
		public Class<?extends Bag> preferredBag(){
			return MagicalHolster.class;
		}

		@Override
		public boolean itemSelectable(Item item) {
			return item != null && item.quantity() > 0 && currentStack(user, floor, count) && (
					(item instanceof Weapon && ((Weapon) item).hasCrystalEnchantment())
					|| (item instanceof RingOfKing && ((RingOfKing) item).hasCrystalEnchantment())
					|| (item instanceof MissileWeapon && !(item instanceof Dart) && !(item instanceof RuneString)));
		}

		@Override
		public void onSelect( Item item ) {
			if (!itemSelectable(item) || !user.belongings.contains(item)) return;
			Bag backpack = user.belongings.backpack;
			if (item instanceof RingOfKing && ((RingOfKing) item).hasCrystalEnchantment()) {
				int used = repairCrystalRing((RingOfKing) item, quantity());
				if (used <= 0) {
					GLog.w(Messages.get(LiquidMetal.class, "already_fixed"));
					return;
				}
				Catalog.countUses(LiquidMetal.class, used);
				quantity(quantity() - used);
				if (quantity() <= 0) detachAll(backpack);
				GLog.i(Messages.get(LiquidMetal.class, "apply", used));
				finishRepairAnimation(user);
				return;
			}
			if (item instanceof Weapon && ((Weapon) item).hasCrystalEnchantment()) {
				int used = repairCrystalWeapon((Weapon) item, quantity());
				if (used <= 0) {
					if (item instanceof MissileWeapon
							&& item.quantity() < ((MissileWeapon) item).defaultQuantity()) {
						GLog.w(Messages.get(LiquidMetal.class, "already_fixed2"));
					} else {
						GLog.w(Messages.get(LiquidMetal.class, "already_fixed"));
					}
					return;
				}
				Catalog.countUses(LiquidMetal.class, used);
				quantity(quantity() - used);
				if (quantity() <= 0) detachAll(backpack);
				GLog.i(Messages.get(LiquidMetal.class, "apply", used));
				finishRepairAnimation(user);
				return;
			}
			if (item instanceof MissileWeapon) {
				MissileWeapon m = (MissileWeapon)item;

				float maxToUse = 5*(m.tier+1);
				maxToUse *= Math.pow(1.35f, m.level());

				float durabilityPerMetal = 100 / maxToUse;

				//we remove a tiny amount here to account for rounding errors
				float percentDurabilityLost = 0.999f - (m.durabilityLeft()/100f);
				int toUse = (int)Math.ceil(maxToUse*percentDurabilityLost);
				if (toUse == 0 ||
						Math.ceil(m.durabilityLeft()/ m.durabilityPerUse()) >= Math.ceil(m.MAX_DURABILITY/ m.durabilityPerUse()) ){

					if (m.quantity() < m.defaultQuantity()){
						if (quantity()*durabilityPerMetal >= m.durabilityPerUse()){
							m.quantity(m.quantity()+1);
							if (hasMetalLeftAfterReplenishing(maxToUse, quantity())){
								Catalog.countUses(LiquidMetal.class, (int)Math.ceil(maxToUse));
								GLog.i(Messages.get(LiquidMetal.class, "apply", (int)Math.ceil(maxToUse)));
								quantity -= (int)Math.ceil(maxToUse);
							} else {
								Catalog.countUses(LiquidMetal.class, quantity());
								m.damage(100f);
								m.repair(quantity()*durabilityPerMetal-1);
								GLog.i(Messages.get(LiquidMetal.class, "apply", quantity()));
								detachAll(backpack);
							}
						} else {
							GLog.w(Messages.get(LiquidMetal.class, "already_fixed2"));
							return;
						}
					} else {
						GLog.w(Messages.get(LiquidMetal.class, "already_fixed"));
						return;
					}
				} else if (toUse < quantity()) {
					Catalog.countUses(LiquidMetal.class, toUse);
					m.repair(maxToUse*durabilityPerMetal);
					quantity(quantity()-toUse);
					GLog.i(Messages.get(LiquidMetal.class, "apply", toUse));

				} else {
					Catalog.countUses(LiquidMetal.class, quantity());
					m.repair(quantity()*durabilityPerMetal);
					GLog.i(Messages.get(LiquidMetal.class, "apply", quantity()));
					detachAll(backpack);
				}

				finishRepairAnimation(user);
			}
		}
	}

	private void finishRepairAnimation(Hero user) {
		user.sprite.operate(user.pos);
		Sample.INSTANCE.play(Assets.Sounds.DRINK);
		updateQuickslot();
		if (user.hasTalent(Talent.FAST_RELOAD) && user.heroClass != HeroClass.FRIAR) {
			Buff.affect(user, GreaterHaste.class).set(user.pointsInTalent(Talent.FAST_RELOAD));
		}
		user.sprite.emitter().start(Speck.factory(Speck.LIGHT), 0.1f, 10);
	}

	//Each unit of metal adds the same total durability, regardless of stack size.
	static int repairCrystalWeapon(Weapon weapon, int available) {
		if (!weapon.hasCrystalEnchantment() || weapon.quantity() <= 0 || available <= 0) return 0;
		if (weapon instanceof MissileWeapon) {
			return repairCrystalMissile((MissileWeapon) weapon, available);
		}
		int count = weapon instanceof MissileWeapon ? weapon.quantity() : 1;
		int tier = Math.max(1, weapon.weaponTier());
		double fullCost = 5d * (tier + 1)
				* Math.pow(1.35d, Math.min(3, Math.max(0, weapon.normalCrystalLevel()))) * count;
		double missing = 100d - weapon.crystalDurability();
		int needed = (int) Math.ceil(fullCost * missing / 100d);
		int used = Math.min(available, needed);
		if (used > 0) Crystal.showRepairMessage(weapon.repairCrystal((float) (100d * used / fullCost)), false);
		return used;
	}

	private static int repairCrystalMissile(MissileWeapon missile, int available) {
		float capacity = missile.crystalDurabilityCapacity();
		int tier = Math.max(1, missile.weaponTier());
		int level = Math.min(3, Math.max(0, missile.normalCrystalLevel()));
		double costPerMissile = 5d * (tier + 1) * Math.pow(1.35d, level);
		float missing = capacity - missile.crystalDurability();
		int used = 0;
		if (missing > 0f) {
			double fullStackCost = costPerMissile * missile.quantity();
			int needed = (int) Math.ceil(fullStackCost * missing / capacity - 1e-9d);
			used = Math.min(available, needed);
			if (used > 0) {
				CrystalState.Change change = missile.repairCrystal(
						(float) (capacity * used / fullStackCost));
				Crystal.showRepairMessage(missile, change, false);
			}
		}

		if (missile.crystalDurability() >= capacity - 0.0001f) {
			int missingQuantity = Math.max(0, missile.defaultQuantity() - missile.quantity());
			int costPerUnit = (int) Math.ceil(costPerMissile - 1e-9d);
			int replenished = Math.min(missingQuantity, (available - used) / costPerUnit);
			if (replenished > 0) {
				missile.quantity(missile.quantity() + replenished);
				used += replenished * costPerUnit;
			}
		}
		return used;
	}

	static int repairCrystalRing(RingOfKing ring, int available) {
		if (!ring.hasCrystalEnchantment() || available <= 0) return 0;
		double fullCost = 5d * (ring.getWeapon().weaponTier() + 1)
				* Math.pow(1.35d, Math.min(3, Math.max(0, ring.normalCrystalLevel())));
		double missing = 100d - ring.crystalDurability();
		int needed = (int) Math.ceil(fullCost * missing / 100d);
		int used = Math.min(available, needed);
		if (used > 0) ring.repairCrystal((float) (100d * used / fullCost));
		return used;
	}

	static boolean hasMetalLeftAfterReplenishing(float maxToUse, int available) {
		return Math.ceil(maxToUse) < available;
	}

	public static class Recipe extends com.shatteredpixel.shatteredpixeldungeon.items.Recipe {

		@Override
		public boolean testIngredients(ArrayList<Item> ingredients) {
			return ingredients.size() == 1
					&& !Recipe.isEquippedWeapon(ingredients.get(0))
					&& ingredients.get(0) instanceof MissileWeapon
					&& ingredients.get(0).cursedKnown
					&& !ingredients.get(0).cursed;
		}

		@Override
		public int cost(ArrayList<Item> ingredients) {
			return 3;
		}

		@Override
		public Item brew(ArrayList<Item> ingredients) {
			Item result = sampleOutput(ingredients);
			MissileWeapon m = (MissileWeapon) ingredients.get(0);
			if (!m.levelKnown){
				result.quantity(metalQuantity(m));
			}

			m.quantity(0);
			MissileWeapon.UpgradedSetTracker.invalidateSet(hero, m);

			return result;
		}

		@Override
		public Item sampleOutput(ArrayList<Item> ingredients) {
			MissileWeapon m = (MissileWeapon) ingredients.get(0);

			if (m.levelKnown){
				return new LiquidMetal().quantity(metalQuantity(m));
			} else {
				return new LiquidMetal();
			}
		}

		private int metalQuantity(MissileWeapon m){
			float quantityPerWeapon = 5*(m.tier+1);
			if (m.defaultQuantity() != 3){
				quantityPerWeapon = 3f / m.defaultQuantity();
			}
			quantityPerWeapon *= Math.pow(1.33f, Math.min(5, m.level()));

			float quantity = m.quantity()-1;
			quantity += 0.25f + 0.0075f*m.durabilityLeft();

			return Math.round(quantity * quantityPerWeapon);
		}
	}

}
