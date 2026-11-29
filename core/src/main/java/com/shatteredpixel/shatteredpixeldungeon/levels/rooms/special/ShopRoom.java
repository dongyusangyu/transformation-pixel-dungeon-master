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

package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special;

import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Shopkeeper;
import com.shatteredpixel.shatteredpixeldungeon.items.Ankh;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.GenerationPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Honeypot;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Stylus;
import com.shatteredpixel.shatteredpixeldungeon.items.Torch;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.LeatherArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.MailArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.PlateArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ScaleArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TimekeepersHourglass;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.MagicalHolster;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.PotionBandolier;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.ScrollHolder;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.VelvetPouch;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.food.SmallRation;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Tincture;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfIdentify;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMagicMapping;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRemoveCurse;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.Alchemize;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfAugmentation;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.TippedDart;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Point;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.BiConsumer;
import java.util.function.IntConsumer;
import java.util.function.IntPredicate;
import java.util.function.IntUnaryOperator;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;
import java.util.function.ToIntBiFunction;

public class ShopRoom extends SpecialRoom {

	protected ArrayList<Item> itemsToSpawn;
	protected java.util.Random itemRandom;
	protected boolean plannedStock;

	public ShopRoom() {}

	public ShopRoom(java.util.Random itemRandom) {
		this.itemRandom = itemRandom;
	}

	/** Capacity is decided from the same planned inventory that this build will place. */
	public final void prepareContentItems(List<Item> stock) {
		if (itemsToSpawn != null) throw new IllegalStateException("Shop inventory was already prepared");
		java.util.Objects.requireNonNull(stock, "stock");
		for (Item item : stock) java.util.Objects.requireNonNull(item, "stock item");
		itemsToSpawn = new ArrayList<>(stock);
		itemRandom = null;
		plannedStock = true;
	}
	private static final Map<Class<? extends Bag>, Dungeon.LimitedDrops> BAG_DROPS;
	static {
		Map<Class<? extends Bag>, Dungeon.LimitedDrops> bags = new LinkedHashMap<>();
		bags.put(VelvetPouch.class, Dungeon.LimitedDrops.VELVET_POUCH);
		bags.put(ScrollHolder.class, Dungeon.LimitedDrops.SCROLL_HOLDER);
		bags.put(PotionBandolier.class, Dungeon.LimitedDrops.POTION_BANDOLIER);
		bags.put(MagicalHolster.class, Dungeon.LimitedDrops.MAGICAL_HOLSTER);
		BAG_DROPS = Collections.unmodifiableMap(bags);
	}

	public int spacesNeeded(){
		if (itemsToSpawn == null) itemsToSpawn = generateItems();
		int capacity = spacesNeeded(itemsToSpawn, item -> item == null ? null : item.getClass());
		if (plannedStock) {
			capacity += Math.max(0, Talent.TRANQUIL_TINCTURE.maxPoints() + 1 - tincturesInStock());
			if (itemsToSpawn.stream().noneMatch(item -> item != null && isOrdinaryShopBag(item.getClass()))) capacity++;
		}
		return capacity;
	}

	public static <T> int spacesNeeded(Iterable<T> stock, Function<? super T, Class<?>> type) {
		if (stock == null || type == null) throw new IllegalArgumentException("Stock and a type reader are required");
		//sandbags spawn based on current level of an hourglass the player may be holding
		// so, to avoid rare cases of min sizes differing based on that, we ignore all sandbags
		// and then add 4 items in all cases, which is max number of sandbags that can be in the shop
		int spacesNeeded = 5; // Includes one space for the shopkeeper.
		for (T item : stock) {
			Class<?> itemType = type.apply(item);
			if (itemType == null || !TimekeepersHourglass.sandBag.class.isAssignableFrom(itemType)) {
				spacesNeeded++;
			}
		}
		return spacesNeeded;
	}
	
	public void paint( Level level ) {
		paint(this, null, (margin, terrain) -> Painter.fill(level, this, margin, terrain),
				() -> placeShopkeeper(level), () -> placeItems(level));
	}

	/** Null common retains the room binding and caller RNG stack; callbacks own shop state. */
	public static void paint(Room room, int[] map, int width, java.util.Random common,
			Runnable shopkeeper, Runnable items) {
		paint(room, common, (margin, terrain) -> Painter.fill(map, width,
				room.left + margin, room.top + margin,
				room.width() - margin * 2, room.height() - margin * 2, terrain), shopkeeper, items);
	}

	// Each live fill must retain its own late geometry, map and width reads.
	private static void paint(Room room, java.util.Random common, BiConsumer<Integer, Integer> fill,
			Runnable shopkeeper, Runnable items) {
		java.util.Random previous = common == null ? null : room.swapLayoutRandom(common);
		try {
			fill.accept(0, Terrain.WALL);
			fill.accept(1, Terrain.EMPTY_SP);
			shopkeeper.run();
			items.run();
			for (Door door : room.connected.values()) {
				door.set(Door.Type.REGULAR);
			}
		} finally {
			if (common != null) room.swapLayoutRandom(previous);
		}
	}

	@Override
	public boolean canPlaceCharacter(Point p, Level l) {
		return false;
	}

	protected void placeShopkeeper( Level level ) {

		int pos = level.pointToCell(center());

		Mob shopkeeper = new Shopkeeper();
		shopkeeper.pos = pos;
		level.mobs.add( shopkeeper );

	}

	protected void placeItems( Level level ){

		if (itemsToSpawn == null){
			itemRandom = level.itemGenerationRandom();
			itemsToSpawn = generateItems();
		}

		// Append after the seeded stock so extras neither draw items nor move existing offers.
		Hero hero = plannedStock ? Dungeon.hero : null;
		TimekeepersHourglass hourglass = hero == null ? null : hero.belongings.getItem(TimekeepersHourglass.class);
		int extraSand = 0;
		Bag extraBag = null;
		if (plannedStock) {
			// A city shop saved before opening can still contain a bag from the old seeded stock.
			itemsToSpawn.removeIf(item -> item != null && isOrdinaryShopBag(item.getClass()));
		}
		if (hero != null) {
			int extraTinctures = tincturesToSpawn(hero) - tincturesInStock();
			for (int i = 0; i < extraTinctures; i++) itemsToSpawn.add(new Tincture());
			if (hourglass != null && itemsToSpawn.stream().noneMatch(TimekeepersHourglass.sandBag.class::isInstance)) {
				extraSand = sandBagsToSpawn(hourglass, generationDepth());
				for (int i = 0; i < extraSand; i++) itemsToSpawn.add(new TimekeepersHourglass.sandBag());
			}
			Class<? extends Bag> bagType = availableBag(hero.belongings);
			if (bagType != null) {
				extraBag = Reflection.newInstance(bagType);
				itemsToSpawn.add(extraBag);
			}
		}

		placeItems(this, () -> itemsToSpawn, point -> level.pointToCell(point),
				(point, checkedCell) -> level.pointToCell(point), cell -> level.map[cell],
				cell -> level.heaps.get(cell) != null || level.findMob(cell) != null,
				(item, cell) -> placeForSale(level, item, cell),
				cell -> {
					Level.set(cell, Terrain.GRASS, level);
					GameScene.updateMap(cell);
				});
		if (extraSand > 0) {
			int unplaced = (int) itemsToSpawn.stream().filter(TimekeepersHourglass.sandBag.class::isInstance).count();
			hourglass.sandBags += extraSand - unplaced;
		}
		if (extraBag != null && !itemsToSpawn.contains(extraBag)) BAG_DROPS.get(extraBag.getClass()).drop();
		if (!itemsToSpawn.isEmpty()){
			ShatteredPixelDungeon.reportException(new RuntimeException("failed to place all items in a shop!"));
		}
	}

	/** Mutates the caller's stock; callbacks retain the live placement and removal order. */
	public static <T> void placeItems(Room room, int[] map, int width, List<T> stock,
			IntPredicate occupied, BiConsumer<? super T, Integer> drop, IntConsumer grass) {
		placeItems(room, () -> stock, point -> point.x + point.y * width,
				(point, checkedCell) -> checkedCell, cell -> map[cell], occupied, drop, grass);
	}

	// Live coordinates, terrain and stock remain late reads, including after callbacks.
	private static <T> void placeItems(Room room, Supplier<? extends List<T>> stock,
			ToIntFunction<Point> pointToCell, ToIntBiFunction<Point, Integer> overflowCell, IntUnaryOperator terrain,
			IntPredicate occupied, BiConsumer<? super T, Integer> drop, IntConsumer grass) {
		Point entrance = room instanceof SpecialRoom ? ((SpecialRoom) room).entrance()
				: room.connected.values().iterator().next();
		Point entryInset = new Point(entrance);
		if (entryInset.y == room.top){
			entryInset.y++;
		} else if (entryInset.y == room.bottom) {
			entryInset.y--;
		} else if (entryInset.x == room.left){
			entryInset.x++;
		} else {
			entryInset.x--;
		}

		Point curItemPlace = entryInset.clone();

		int inset = 1;

		for (T item : new ArrayList<>(stock.get())) {

			//place items in a clockwise pattern
			if (curItemPlace.x == room.left+inset && curItemPlace.y != room.top+inset){
				curItemPlace.y--;
			} else if (curItemPlace.y == room.top+inset && curItemPlace.x != room.right-inset){
				curItemPlace.x++;
			} else if (curItemPlace.x == room.right-inset && curItemPlace.y != room.bottom-inset){
				curItemPlace.y++;
			} else {
				curItemPlace.x--;
			}

			//once we get to the inset from the entrance again, move another cell inward and loop
			if (curItemPlace.equals(entryInset)){

				if (entryInset.y == room.top+inset){
					entryInset.y++;
				} else if (entryInset.y == room.bottom-inset){
					entryInset.y--;
				}
				if (entryInset.x == room.left+inset){
					entryInset.x++;
				} else if (entryInset.x == room.right-inset){
					entryInset.x--;
				}
				inset++;

				if (inset > (Math.min(room.width(), room.height())-3)/2){
					break; //out of space!
				}

				curItemPlace = entryInset.clone();

				//make sure to step forward again
				if (curItemPlace.x == room.left+inset && curItemPlace.y != room.top+inset){
					curItemPlace.y--;
				} else if (curItemPlace.y == room.top+inset && curItemPlace.x != room.right-inset){
					curItemPlace.x++;
				} else if (curItemPlace.x == room.right-inset && curItemPlace.y != room.bottom-inset){
					curItemPlace.y++;
				} else {
					curItemPlace.x--;
				}
			}

			int cell = pointToCell.applyAsInt(curItemPlace);
			//prevents high grass from being trampled, potentially dropping dew/seeds onto shop items
			if (terrain.applyAsInt(cell) == Terrain.HIGH_GRASS){
				grass.accept(cell);
			}
			drop.accept(item, cell);
			stock.get().remove(item);
		}

		//we didn't have enough space to place everything neatly, so now just fill in anything left
		if (!stock.get().isEmpty()){
			for (Point p : room.getPoints()){
				int cell = pointToCell.applyAsInt(p);
				if ((terrain.applyAsInt(cell) == Terrain.EMPTY_SP || terrain.applyAsInt(cell) == Terrain.EMPTY)
						&& !occupied.test(cell)){
					// The second live conversion occurs after removal, even if it throws.
					drop.accept(stock.get().remove(0), overflowCell.applyAsInt(p, cell));
				}
				if (stock.get().isEmpty()){
					break;
				}
			}
		}

	}

	private void placeForSale(Level level, Item item, int cell) {
		Heap heap = level.drop(item, cell);
		heap.type = Heap.Type.FOR_SALE;
		if (saleDepth() >= 0) {
			heap.saleDepth(saleDepth());
		}
	}

	protected int generationDepth() {
		return Dungeon.depth;
	}

	protected int saleDepth() {
		return -1;
	}
	
	protected ArrayList<Item> generateItems() {

		ArrayList<Item> itemsToSpawn = new ArrayList<>();
		int generationDepth = generationDepth();
		if (Dungeon.generationVersion >= 4) {
			TimekeepersHourglass hourglass = Dungeon.hero.belongings.getItem(TimekeepersHourglass.class);
			int sandBags = sandBagsToSpawn(hourglass, generationDepth);
			Bag bag = ChooseBag(Dungeon.hero.belongings);
			int tinctures = tincturesToSpawn(Dungeon.hero);
			Generator.State state = itemRandom == null ? null : Generator.snapshot();
			java.util.List<GenerationPlan.Drop> stock = GenerationPlan.shop(GenerationPlan.Context.capture(), generationDepth,
					Dungeon.challenges, bag == null ? null : bag.getClass(), tinctures, sandBags, state, itemRandom, null);
			if (state != null) Generator.restore(state);
			for (GenerationPlan.Drop drop : stock) {
				itemsToSpawn.add(drop.create());
			}
			if (hourglass != null) hourglass.sandBags += sandBags;
			return itemsToSpawn;
		}

		MeleeWeapon w;
		MissileWeapon m;
		switch (generationDepth) {
		case 6: default:
			w = (MeleeWeapon) Generator.random(Generator.wepTiers[1]);
			m = (MissileWeapon) Generator.random(Generator.misTiers[1]);
			itemsToSpawn.add( new LeatherArmor().identify(false) );
			break;
			
		case 11:
			w = (MeleeWeapon) Generator.random(Generator.wepTiers[2]);
			m = (MissileWeapon) Generator.random(Generator.misTiers[2]);
			itemsToSpawn.add( new MailArmor().identify(false) );
			break;
			
		case 16:
			w = (MeleeWeapon) Generator.random(Generator.wepTiers[3]);
			m = (MissileWeapon) Generator.random(Generator.misTiers[3]);
			itemsToSpawn.add( new ScaleArmor().identify(false) );
			break;

		case 20: case 21:
			w = (MeleeWeapon) Generator.random(Generator.wepTiers[4]);
			m = (MissileWeapon) Generator.random(Generator.misTiers[4]);
			itemsToSpawn.add( new PlateArmor().identify(false) );
			itemsToSpawn.add( new Torch() );
			itemsToSpawn.add( new Torch() );
			itemsToSpawn.add( new Torch() );
			break;
		}
		w.enchant(null);
		w.cursed = false;
		w.level(0);
		w.identify(false);
		itemsToSpawn.add(w);

		m.enchant(null);
		m.cursed = false;
		m.level(0);
		m.identify(false);
		itemsToSpawn.add(m);

		itemsToSpawn.add( TippedDart.randomTipped(2) );

		itemsToSpawn.add( new Alchemize().quantity(Random.IntRange(2, 3)));

		Bag bag = ChooseBag(Dungeon.hero.belongings);
		if (bag != null) {
			itemsToSpawn.add(bag);
		}

		itemsToSpawn.add( new PotionOfHealing() );
		itemsToSpawn.add( Generator.randomUsingDefaults( Generator.Category.POTION ) );
		itemsToSpawn.add( Generator.randomUsingDefaults( Generator.Category.POTION ) );
		if(Dungeon.isChallenged(Challenges.NO_SCROLLS) && Dungeon.isChallenged(Challenges.EXTREME_ENVIRONMENT)){

		}else{
			itemsToSpawn.add( new ScrollOfIdentify() );
			itemsToSpawn.add( new ScrollOfRemoveCurse() );
			itemsToSpawn.add( new ScrollOfMagicMapping() );
		}


		for (int i=0; i < 2; i++)
			itemsToSpawn.add( Random.Int(2) == 0 ?
					Generator.randomUsingDefaults( Generator.Category.POTION ) :
					Generator.randomUsingDefaults( Generator.Category.SCROLL ) );


		itemsToSpawn.add( new SmallRation() );
		itemsToSpawn.add( new SmallRation() );
		for (int i = 0, tinctures = tincturesToSpawn(Dungeon.hero); i < tinctures; i++){
			itemsToSpawn.add( new Tincture() );
		}
		
		switch (Random.Int(4)){
			case 0:
				itemsToSpawn.add( new Bomb() );
				break;
			case 1:
			case 2:
				itemsToSpawn.add( new Bomb.DoubleBomb() );
				break;
			case 3:
				itemsToSpawn.add( new Honeypot() );
				break;
		}

		itemsToSpawn.add( new Ankh() );
		itemsToSpawn.add( new StoneOfAugmentation() );

		TimekeepersHourglass hourglass = Dungeon.hero.belongings.getItem(TimekeepersHourglass.class);
		if (hourglass != null && hourglass.isIdentified() && !hourglass.cursed){
			int bags = sandBagsToSpawn(hourglass, generationDepth);

			for(int i = 1; i <= bags; i++){
				itemsToSpawn.add( new TimekeepersHourglass.sandBag());
				hourglass.sandBags ++;
			}
		}

		Item rare;
		switch (Random.Int(10)){
			case 0:
				rare = Generator.random( Generator.Category.WAND );
				rare.level( 0 );
				break;
			case 1:
				rare = Generator.random(Generator.Category.RING);
				rare.level( 0 );
				break;
			case 2:
				rare = Generator.random( Generator.Category.ARTIFACT );
				break;
			default:
				rare = new Stylus();
		}
		rare.cursed = false;
		rare.cursedKnown = true;
		itemsToSpawn.add( rare );

		//use a new generator here to prevent items in shop stock affecting levelgen RNG (e.g. sandbags)
		//we can use a random long for the seed as it will be the same long every time
		Random.pushGenerator(Random.Long());
			Random.shuffle(itemsToSpawn);
		Random.popGenerator();

		return itemsToSpawn;
	}

	private int tincturesInStock() {
		return (int) itemsToSpawn.stream().filter(Tincture.class::isInstance).count();
	}

	private static int tincturesToSpawn(Hero hero) {
		int points = hero == null ? 0 : hero.pointsInTalent(Talent.TRANQUIL_TINCTURE);
		return points > 0 ? points + 1 : 0;
	}

	private static int sandBagsToSpawn(TimekeepersHourglass hourglass, int depth) {
		return sandBagsToSpawn(hourglass != null && hourglass.isIdentified() && !hourglass.cursed,
				hourglass == null ? 0 : hourglass.sandBags, depth);
	}

	public static int sandBagsToSpawn(boolean eligible, int collected, int depth) {
		if (!eligible) return 0;
		float fraction = depth == 6 ? 0.20f : depth == 11 ? 0.25f : depth == 16 ? 0.50f
				: depth == 20 || depth == 21 ? 0.80f : 0;
		return Math.max(0, (int) Math.ceil((5 - collected) * fraction));
	}

	protected static Bag ChooseBag(Belongings pack){
		Class<? extends Bag> chosen = availableBag(pack);
		if (chosen == null) return null;
		Bag result = Reflection.newInstance(chosen);
		BAG_DROPS.get(chosen).drop();
		return result;
	}

	public static boolean isOrdinaryShopBag(Class<?> type) {
		return BAG_DROPS.containsKey(type);
	}

	private static Class<? extends Bag> availableBag(Belongings pack) {
		Bag backpack = pack == null ? null : pack.backpack;
		if (backpack == null) return null;
		Set<Class<? extends Bag>> unavailable = new HashSet<>();
		for (Map.Entry<Class<? extends Bag>, Dungeon.LimitedDrops> bag : BAG_DROPS.entrySet()) {
			if (!shouldOfferBag(backpack, bag.getKey(), bag.getValue())) {
				unavailable.add(bag.getKey());
			}
		}
		if (unavailable.size() == BAG_DROPS.size()) return null;
		List<Class<?>> inventory = new ArrayList<>();
		for (Item item : backpack.items) inventory.add(item.getClass());
		return ChooseBag(inventory, unavailable);
	}

	/** Main-bag item entries and unavailable types are explicit; this does not claim a live quota. */
	public static Class<? extends Bag> ChooseBag(List<Class<?>> inventory, Set<Class<? extends Bag>> unavailable) {
		if (inventory == null || unavailable == null) throw new IllegalArgumentException("A complete bag scenario is required");
		for (Class<?> item : inventory) {
			if (item == null || !Item.class.isAssignableFrom(item)) throw new IllegalArgumentException("An item type is required");
		}
		for (Class<?> bag : unavailable) {
			if (!BAG_DROPS.containsKey(bag)) throw new IllegalArgumentException("An ordinary shop bag type is required");
		}
		Class<? extends Bag> best = null;
		int bestScore = -1;
		for (Class<? extends Bag> bag : BAG_DROPS.keySet()) {
			if (unavailable.contains(bag)) continue;
			int score = bag == VelvetPouch.class ? 1 : 0;
			for (Class<?> item : inventory) if (Bag.canHold(bag, item)) score++;
			if (score > bestScore) { best = bag; bestScore = score; }
		}
		return best;
	}

	/** Ownership includes subclasses and non-shop bags; only the ordinary bag quotas affect selection. */
	public static Class<? extends Bag> ChooseBag(List<Class<?>> inventory, Set<Class<? extends Bag>> generated,
			Set<Class<? extends Bag>> owned) {
		if (generated == null || owned == null) throw new IllegalArgumentException("Bag state is required");
		Set<Class<? extends Bag>> types = new HashSet<>(generated);
		types.addAll(owned);
		Set<Class<? extends Bag>> unavailable = new HashSet<>();
		for (Class<? extends Bag> type : types) {
			if (type == null || !Bag.class.isAssignableFrom(type)) throw new IllegalArgumentException("A bag type is required");
			for (Class<? extends Bag> bag : BAG_DROPS.keySet()) {
				if (bag.isAssignableFrom(type)) unavailable.add(bag);
			}
		}
		return ChooseBag(inventory, unavailable);
	}

	protected static boolean shouldOfferBag(Bag backpack, Class<? extends Bag> bagClass,
			Dungeon.LimitedDrops limitedDrop) {
		if (limitedDrop.dropped()) return false;
		if (backpack != null) {
			for (Item item : backpack) {
				if (bagClass.isInstance(item)) return false;
			}
		}
		return true;
	}

}
