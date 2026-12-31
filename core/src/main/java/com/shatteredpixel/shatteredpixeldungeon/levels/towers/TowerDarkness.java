package com.shatteredpixel.shatteredpixeldungeon.levels.towers;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.LostBackpack;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.UpgradeExtraction;
import com.watabou.utils.Bundle;
import com.watabou.utils.SparseArray;

import java.util.IdentityHashMap;
import java.util.LinkedList;
import java.util.Map;

public final class TowerDarkness {

	private TowerDarkness() {
	}

	/** Serializes the departing floor with its retained items and their original heap metadata. */
	public static Bundle sourceSnapshot(TowerLevel source, Hero hero) {
		SparseArray<Heap> originalHeaps = source.heaps;
		SparseArray<Heap> retainedHeaps = new SparseArray<>();
		IdentityHashMap<Heap, LinkedList<Item>> originalItems = new IdentityHashMap<>();
		try {
			for (Heap heap : originalHeaps.valueList()) {
				LinkedList<Item> retained = new LinkedList<>();
				for (Item item : heap.items) {
					if (item instanceof LostBackpack || UpgradeExtraction.canExtract(item, hero)) {
						retained.add(item);
					}
				}
				if (retained.isEmpty()) continue;
				if (retained.size() != heap.items.size()) {
					originalItems.put(heap, heap.items);
					heap.items = retained;
				}
				retainedHeaps.put(heap.pos, heap);
			}
			// Let other floor serializers, including pending seeds, see these same heaps.
			source.heaps = retainedHeaps;
			Bundle snapshot = new Bundle();
			snapshot.put("level", source);
			return snapshot;
		} finally {
			source.heaps = originalHeaps;
			for (Map.Entry<Heap, LinkedList<Item>> entry : originalItems.entrySet()) {
				entry.getKey().items = entry.getValue();
			}
		}
	}
}
