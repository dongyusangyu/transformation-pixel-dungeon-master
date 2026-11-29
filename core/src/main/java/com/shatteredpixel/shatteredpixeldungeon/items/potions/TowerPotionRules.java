package com.shatteredpixel.shatteredpixeldungeon.items.potions;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.TowerLevel;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

import java.util.ArrayList;

public final class TowerPotionRules {

	public static final int HEALING_LIMIT = 13;

	private TowerPotionRules() {
	}

	public static int countHealing(Bag bag) {
		int count = 0;
		for (Item item : bag) {
			if (item.getClass() == PotionOfHealing.class) {
				count += item.quantity();
			}
		}
		return count;
	}

	public static int remainingCapacity(Bag bag) {
		return Math.max(0, HEALING_LIMIT - countHealing(bag));
	}

	private static boolean active() {
		return Dungeon.branch == TowerLevel.BRANCH && Dungeon.depth >= 1;
	}

	private static boolean isHeroStorage(Bag container, Bag backpack) {
		return backpack != null && (container == backpack || backpack.contains(container));
	}

	public static int bagPickupExcess(Hero hero, Bag incoming) {
		if (!active() || hero == null || hero.belongings == null) return 0;
		Bag backpack = hero.belongings.backpack;
		if (backpack == null || isHeroStorage(incoming, backpack)) return 0;
		int incomingCount = countHealing(incoming);
		return incomingCount > 0 ? Math.max(0, countHealing(backpack) + incomingCount - HEALING_LIMIT) : 0;
	}

	public static boolean canCollectBag(Bag incoming, Bag container) {
		if (!active() || container == null || container.isLoading()
				|| Dungeon.hero == null || Dungeon.hero.belongings == null) {
			return true;
		}
		return !isHeroStorage(container, Dungeon.hero.belongings.backpack)
				|| bagPickupExcess(Dungeon.hero, incoming) == 0;
	}

	public static boolean canCollect(Item item, Bag container) {
		if (item == null || container == null || item.getClass() != PotionOfHealing.class
				|| !active()
				|| Dungeon.hero == null || Dungeon.hero.belongings == null
				|| container.isLoading()) {
			return true;
		}
		Hero hero = Dungeon.hero;
		Bag backpack = hero.belongings.backpack;
		if (!isHeroStorage(container, backpack)
				|| backpack.contains(item)) {
			return true;
		}
		return item.quantity() <= remainingCapacity(backpack);
	}

	public static int pickupAmount(Item item, Bag container) {
		if (item == null) return 0;
		if (canCollect(item, container)) return item.quantity();
		if (item.getClass() != PotionOfHealing.class || Dungeon.hero == null
				|| Dungeon.hero.belongings == null) return 0;
		return Math.min(item.quantity(), remainingCapacity(Dungeon.hero.belongings.backpack));
	}

	public static int moveExcessToGround(Hero hero) {
		return moveExcessToGround(hero, null);
	}

	public static int moveExcessToGround(Hero hero, Bag preferred) {
		if (hero == null || hero.belongings == null || hero.belongings.backpack == null
				|| Dungeon.level == null || !active()) {
			return 0;
		}
		Bag backpack = hero.belongings.backpack;
		int extra = Math.max(0, countHealing(backpack) - HEALING_LIMIT);
		ArrayList<Item> excess = new ArrayList<>();
		int moved = preferred != null && backpack.contains(preferred) ? takeExcess(preferred, extra, excess) : 0;
		moved += takeExcess(backpack, extra - moved, excess);
		for (Item item : excess) Dungeon.level.drop(item, hero.pos);
		if (moved > 0) GLog.w(Messages.get(TowerPotionRules.class, "excess", moved));
		return moved;
	}

	static int takeExcess(Bag bag, int extra, ArrayList<Item> dropped) {
		int moved = 0;
		for (Item item : new ArrayList<>(bag.items)) {
			if (moved >= extra) break;
			if (item instanceof Bag) {
				moved += takeExcess((Bag) item, extra - moved, dropped);
			} else if (item.getClass() == PotionOfHealing.class) {
				int quantity = Math.min(item.quantity(), extra - moved);
				Item excess;
				if (quantity == item.quantity()) {
					bag.items.remove(item);
					if (Dungeon.quickslot != null) Dungeon.quickslot.clearItem(item);
					excess = item;
				} else {
					excess = item.split(quantity);
					if (excess == null) continue;
				}
				dropped.add(excess);
				moved += quantity;
			}
		}
		if (moved > 0) Item.updateQuickslot();
		return moved;
	}
}
