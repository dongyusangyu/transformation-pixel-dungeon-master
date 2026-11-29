package com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.EternalDebuffSnapshot;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.EternalReproduction;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfStamina;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Kinetic;
import com.shatteredpixel.shatteredpixeldungeon.sprites.EXItemSpriteSheet;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.IdentityHashMap;

/** A tier-six missile that carries a captured debuff into its next kill. */
public class EternalPower extends MissileWeapon {

	public static final int TIER = 6;

	private ArrayList<EternalDebuffSnapshot> pendingKillSnapshot;
	private int pendingTargetId;
	private boolean pendingHostileHit;

	{
		image = EXItemSpriteSheet.ETERNAL_POWER;
		hitSound = Assets.Sounds.HIT_MAGIC;
		tier = TIER;
		baseUses = 15;
		sticky = false;
	}

	@Override
	public int min(int lvl) {
		return 12 + 2 * lvl;
	}

	@Override
	public int max(int lvl) {
		return 30 + 6 * lvl;
	}

	@Override
	public float pickupDelay() {
		return 0;
	}

	@Override
	protected void onThrow(int cell) {
		try {
			super.onThrow(cell);
		} finally {
			if (isContextualExecution()) clearPendingSnapshot();
		}
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		clearPendingSnapshot();
		if (isDirectHostileHit(attacker, defender)) {
			pendingKillSnapshot = EternalReproduction.capture(defender);
			pendingTargetId = defender.id();
			pendingHostileHit = true;
			EternalReproduction stored = attacker.buff(EternalReproduction.class);
			if (stored != null) {
				stored.applyTo(defender, attacker);
			}
		}
		return super.proc(attacker, defender, damage);
	}

	@Override
	protected void onSuccessfulThrow(final Char enemy) {
		Char caster = executionCaster();
		if (isPrimaryUse() && pendingHostileHit && enemy != null
				&& pendingTargetId == enemy.id() && !enemy.isAlive()
				&& caster != null) {
			if (pendingKillSnapshot == null || pendingKillSnapshot.isEmpty()) {
				EternalReproduction stored = caster.buff(EternalReproduction.class);
				if (stored != null) stored.detach();
			} else {
				EternalReproduction stored = Buff.affect(caster, EternalReproduction.class);
				stored.replace(pendingKillSnapshot);
			}
		}
		clearPendingSnapshot();
		super.onSuccessfulThrow(enemy);
	}

	@Override
	protected void rangedMiss(int cell) {
		clearPendingSnapshot();
		super.rangedMiss(cell);
	}

	private boolean isDirectHostileHit(Char attacker, Char defender) {
		return isPrimaryUse() && attacker != null && defender != null
				&& attacker != defender && attacker.alignment != defender.alignment;
	}

	private boolean isPrimaryUse() {
		return isContextualExecution() || (!spawnedForEffect && !phantomProjectile);
	}

	private void clearPendingSnapshot() {
		pendingKillSnapshot = null;
		pendingTargetId = 0;
		pendingHostileHit = false;
	}

	/** Dynamic recipe because the Kinetic weapon ingredient is a predicate. */
	public static class Recipe extends com.shatteredpixel.shatteredpixeldungeon.items.Recipe {
		public static final int THROWING_HAMMER_QUANTITY = 3;
		public static final int STAMINA_POTION_QUANTITY = 3;

		@Override
		public boolean testIngredients(ArrayList<Item> ingredients) {
			if (ingredients == null || ingredients.isEmpty()) return false;
			if (containsEquippedWeapon(ingredients)) return false;

			int stamina = 0;
			IdentityHashMap<Item, Boolean> seen = new IdentityHashMap<>();
			for (Item ingredient : ingredients) {
				if (ingredient == null || !ingredient.isIdentified() || ingredient.cursed) return false;
				if (seen.put(ingredient, Boolean.TRUE) != null) return false;
				if (ingredient instanceof Weapon && ((Weapon) ingredient).hasCurseEnchant()) return false;
				if (ingredient instanceof PotionOfStamina) {
					stamina += ingredient.quantity();
				}
			}
			return weaponPair(ingredients) != null && stamina >= STAMINA_POTION_QUANTITY;
		}

		@Override
		public int cost(ArrayList<Item> ingredients) {
			return 5;
		}

		@Override
		public Item brew(ArrayList<Item> ingredients) {
			if (!testIngredients(ingredients)) return null;
			Item[] pair = weaponPair(ingredients);
			Item hammer = pair[0];
			Item kinetic = pair[1];
			int staminaLeft = STAMINA_POTION_QUANTITY;
			Weapon result = output(hammer, kinetic, true);
			if (result == null) return null;
			if (hammer != null) {
				invalidateConsumedSet(hammer);
				hammer.quantity(hammer.quantity() - THROWING_HAMMER_QUANTITY);
			}
			if (kinetic != null) {
				invalidateConsumedSet(kinetic);
				kinetic.quantity(kinetic.quantity() - kineticMaterialQuantity(kinetic));
			}
			for (Item ingredient : ingredients) {
				if (staminaLeft <= 0) break;
				if (ingredient instanceof PotionOfStamina) {
					int used = Math.min(staminaLeft, ingredient.quantity());
					ingredient.quantity(ingredient.quantity() - used);
					staminaLeft -= used;
				}
			}
			result.identify();
			return result;
		}

		@Override
		public Item sampleOutput(ArrayList<Item> ingredients) {
			Item[] pair = ingredients == null ? null : weaponPair(ingredients);
			Weapon result = output(pair == null ? null : pair[0],
					pair == null ? null : pair[1], false);
			if (result != null) result.identify(false);
			return result;
		}

		public ArrayList<Item> getIngredients() {
			ArrayList<Item> result = new ArrayList<>();
			result.add(new ThrowingHammerMaterial().quantity(THROWING_HAMMER_QUANTITY));
			result.add(new KineticWeaponPlaceholder());
			result.add(new PotionOfStamina().quantity(STAMINA_POTION_QUANTITY));
			return result;
		}

		@Override
		public boolean requiresWholeStackInput(Class<? extends Item> itemClass) {
			return itemClass == PotionOfStamina.class
					|| super.requiresWholeStackInput(itemClass);
		}

		public static class ThrowingHammerMaterial extends ThrowingHammer {
			@Override
			public boolean isSimilar(Item item) {
				return item instanceof ThrowingHammer && hasSameExtractionRaidOrigin(item)
						&& item.quantity() >= THROWING_HAMMER_QUANTITY
						&& item.isIdentified() && !item.cursed
						&& !((Weapon) item).hasCurseEnchant()
						&& !com.shatteredpixel.shatteredpixeldungeon.items.Recipe.isEquippedWeapon(item);
			}
		}

		public static class KineticWeaponPlaceholder extends MeleeWeapon {
			{
				image = com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet.WEAPON_HOLDER;
			}

			@Override public int min(int level) { return 0; }
			@Override public int max(int level) { return 0; }
			@Override public int STRReq(int level) { return 0; }

			@Override
			public boolean isSimilar(Item item) {
				return item != null && hasSameExtractionRaidOrigin(item)
						&& isKineticWeapon(item) && item.isIdentified() && !item.cursed
						&& item.quantity() >= kineticMaterialQuantity(item)
						&& !com.shatteredpixel.shatteredpixeldungeon.items.Recipe.isEquippedWeapon(item);
			}

			@Override public String name() {
				return com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get(
						EternalPower.class, "kinetic_weapon_material");
			}

			@Override public String info() {
				return com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get(
						EternalPower.class, "kinetic_weapon_material_desc");
			}
		}

		public static boolean isKineticWeapon(Item item) {
			return item instanceof Weapon
					&& ((Weapon) item).enchantment instanceof Kinetic
					&& !((Weapon) item).enchantment.curse();
		}

		public static int kineticMaterialQuantity(Item item) {
			return item instanceof MissileWeapon ? ((MissileWeapon) item).defaultQuantity() : 1;
		}

		public static boolean sameMissileSet(Item first, Item second) {
			return first instanceof MissileWeapon && second instanceof MissileWeapon
					&& ((MissileWeapon) first).setID != MissileWeapon.UNASSIGNED_SET_ID
					&& ((MissileWeapon) first).setID == ((MissileWeapon) second).setID;
		}

		/** Invalidates a consumed missile's shared extraction/upgrade set. */
		static void invalidateConsumedSet(Item ingredient) {
			if (ingredient instanceof MissileWeapon) {
				MissileWeapon.UpgradedSetTracker.invalidateSet(
						com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero,
						(MissileWeapon) ingredient);
			}
		}

		private static Item[] weaponPair(ArrayList<Item> ingredients) {
			ArrayList<Item> candidates = new ArrayList<>();
			for (Item ingredient : ingredients) {
				if (ingredient == null || ingredient.quantity() <= 0) return null;
				if (ingredient instanceof PotionOfStamina) continue;
				if (!(ingredient instanceof ThrowingHammer) && !isKineticWeapon(ingredient)) {
					return null;
				}
				candidates.add(ingredient);
			}
			if (candidates.size() != 2) return null;
			for (Item hammer : candidates) {
				if (!(hammer instanceof ThrowingHammer)
						|| hammer.quantity() < THROWING_HAMMER_QUANTITY) continue;
				for (Item kinetic : candidates) {
					if (hammer != kinetic && !sameMissileSet(hammer, kinetic) && isKineticWeapon(kinetic)
							&& kinetic.quantity() >= kineticMaterialQuantity(kinetic)) {
						return new Item[]{hammer, kinetic};
					}
				}
			}
			return null;
		}

		private Weapon output(Item hammer, Item kinetic, boolean identified) {
			EternalPower result = Reflection.newInstance(EternalPower.class);
			if (result == null) return null;
			int level = 0;
			if (hammer instanceof Weapon && kinetic instanceof Weapon) {
				level = Math.min(3, (hammer.trueLevel() + kinetic.trueLevel() + 1) / 2);
			}
			result.level(level);
			result.quantity(1);
			result.cursed = false;
			result.enchant(null);
			if (identified) result.identify();
			return result;
		}

		private static boolean containsEquippedWeapon(ArrayList<Item> ingredients) {
			for (Item ingredient : ingredients) {
				if (com.shatteredpixel.shatteredpixeldungeon.items.Recipe.isEquippedWeapon(ingredient)) return true;
			}
			return false;
		}
	}
}
