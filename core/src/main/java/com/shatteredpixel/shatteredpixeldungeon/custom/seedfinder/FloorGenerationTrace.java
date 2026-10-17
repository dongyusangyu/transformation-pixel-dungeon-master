package com.shatteredpixel.shatteredpixeldungeon.custom.seedfinder;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Blacksmith;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Ghost;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Imp;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Wandmaker;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.CorpseDust;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.Embers;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.plants.Rotberry;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

/** Incremental observations of actual generation, kept only for the current candidate. */
final class FloorGenerationTrace {
    private final List<SeedItemCondition> conditions = new ArrayList<>();
    private final int[] quantities;
    private final Set<Item> observed = Collections.newSetFromMap(new IdentityHashMap<Item, Boolean>());
    private final List<List<int[]>> choices = new ArrayList<>();
    private boolean ghostRecorded, wandmakerRecorded, impRecorded, smithRecorded;
    private int cachedMatches = -1;

    FloorGenerationTrace(List<String> queries) {
        for (String query : queries) conditions.add(new SeedItemCondition(query));
        quantities = new int[queries.size()];
    }

    void recordFloor(List<Heap> heaps) {
        for (Heap heap : heaps) for (Item item : heap.items) recordItem(item);
        if (!ghostRecorded && (Ghost.Quest.armor != null || Ghost.Quest.weapon != null)) {
            recordChoice(Arrays.asList(Ghost.Quest.armor, Ghost.Quest.weapon),
                    Ghost.Quest.enchant, Ghost.Quest.glyph);
            ghostRecorded = true;
        }
        if (!wandmakerRecorded && Wandmaker.Quest.wand1 != null) {
            recordChoice(Arrays.asList(Wandmaker.Quest.wand1, Wandmaker.Quest.wand2));
            switch (Wandmaker.Quest.type()) {
                case 1: recordItem(new CorpseDust()); break;
                case 2: recordItem(new Embers()); break;
                case 3: recordItem(new Rotberry.Seed()); break;
            }
            wandmakerRecorded = true;
        }
        if (!impRecorded) {
            if (Imp.Quest.isOld() && Imp.Quest.reward != null) {
                recordChoice(Collections.singletonList(Imp.Quest.reward));
                impRecorded = true;
            } else if (!Imp.Quest.isOld() && !Imp.Quest.rewardOptions.isEmpty()) {
                recordChoice(Imp.Quest.rewardOptions);
                impRecorded = true;
            }
        }
        if (!smithRecorded && Blacksmith.Quest.smithRewards != null) {
            recordChoice(Blacksmith.Quest.smithRewards, Blacksmith.Quest.smithEnchant, Blacksmith.Quest.smithGlyph);
            // Each batch costs 2000; the ordinary quest's 3000 favor cannot buy both.
            if (Blacksmith.Quest.nextSmithRewards != null && Dungeon.hero != null
                    && Dungeon.hero.pointsInTalent(Talent.MORE_FAVORS) >= 2) {
                recordChoice(Blacksmith.Quest.nextSmithRewards,
                        Blacksmith.Quest.nextSmithEnchant, Blacksmith.Quest.nextSmithGlyph);
            }
            smithRecorded = true;
        }
    }

    private void recordItem(Item item) {
        if (item == null || !observed.add(item)) return;
        SeedItemCondition.Entry entry = new SeedItemCondition.Entry(item);
        for (int i = 0; i < quantities.length; i++) {
            SeedItemCondition condition = conditions.get(i);
            if (quantities[i] < condition.minimumQuantity && condition.matchesIdentity(entry)) {
                quantities[i] = (int) Math.min(condition.minimumQuantity, (long) quantities[i] + entry.quantity);
                cachedMatches = -1;
            }
        }
    }

    private void recordChoice(List<? extends Item> items) {
        recordChoice(items, null, null);
    }

    private void recordChoice(List<? extends Item> items, Weapon.Enchantment enchant, Armor.Glyph glyph) {
        List<int[]> options = new ArrayList<>();
        for (Item item : items) if (item != null) {
            SeedItemCondition.Entry entry = new SeedItemCondition.Entry(item, enchant, glyph);
            int[] contribution = new int[quantities.length];
            for (int i = 0; i < contribution.length; i++) {
                if (conditions.get(i).matchesIdentity(entry)) contribution[i] = entry.quantity;
            }
            options.add(contribution);
        }
        if (!options.isEmpty()) {
            choices.add(options);
            cachedMatches = -1;
        }
    }

    int matchedItems() {
        if (cachedMatches < 0) cachedMatches = bestChoice(quantities, 0);
        return cachedMatches;
    }

    private int bestChoice(int[] matched, int group) {
        int best = 0;
        for (int i = 0; i < matched.length; i++) if (matched[i] >= conditions.get(i).minimumQuantity) best++;
        if (group == choices.size() || best == matched.length) return best;
        for (int[] contribution : choices.get(group)) {
            int[] chosen = matched.clone();
            for (int i = 0; i < chosen.length; i++) {
                chosen[i] = (int) Math.min(conditions.get(i).minimumQuantity, (long) chosen[i] + contribution[i]);
            }
            best = Math.max(best, bestChoice(chosen, group + 1));
            if (best == matched.length) break;
        }
        return best;
    }
}
