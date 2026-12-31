package com.shatteredpixel.shatteredpixeldungeon.items.wands;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Recipe;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.MetalShard;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

/** Two distinct identified, uncursed wands and one shard, in any order. */
abstract class CraftedWandRecipe extends Recipe {
    private final Class<? extends Wand> first, second, output;

    CraftedWandRecipe(Class<? extends Wand> first, Class<? extends Wand> second, Class<? extends Wand> output) {
        this.first = first;
        this.second = second;
        this.output = output;
    }

    @Override public boolean testIngredients(ArrayList<Item> ingredients) {
        if (ingredients == null || ingredients.size() != 3) return false;
        boolean hasFirst = false, hasSecond = false, shard = false;
        for (Item item : ingredients) {
            if (item == null || item.quantity() < 1) return false;
            if (item.getClass() == first && !hasFirst
                    && validWand((Wand) item)) {
                hasFirst = true;
            } else if (item.getClass() == second && !hasSecond
                    && validWand((Wand) item)) {
                hasSecond = true;
            } else if (item.getClass() == MetalShard.class && !shard) {
                shard = true;
            } else {
                return false;
            }
        }
        return hasFirst && hasSecond && shard;
    }

    private static boolean validWand(Wand wand) {
        if (!wand.isIdentified() || wand.cursed || !wand.cursedKnown
                || wand.isEquipped(Dungeon.hero)) return false;
        if (Dungeon.hero != null) {
            if (Dungeon.hero.belongings.weapon instanceof MagesStaff
                    && ((MagesStaff) Dungeon.hero.belongings.weapon).wand() == wand) return false;
            if (Dungeon.hero.belongings.secondWep instanceof MagesStaff
                    && ((MagesStaff) Dungeon.hero.belongings.secondWep).wand() == wand) return false;
        }
        return true;
    }

    @Override public int cost(ArrayList<Item> ingredients) { return 5; }

    @Override public Item brew(ArrayList<Item> ingredients) {
        if (!testIngredients(ingredients)) return null;
        Item result = sampleOutput(ingredients);
        for (Item item : ingredients) item.quantity(item.quantity() - 1);
        return result.identify(false);
    }

    @Override public Item sampleOutput(ArrayList<Item> ingredients) {
        int sum = 0;
        if (ingredients != null) {
            for (Item item : ingredients) {
                if (item != null && (item.getClass() == first || item.getClass() == second)) {
                    sum += item.trueLevel();
                }
            }
        }
        int level = Math.min(3, Math.max(0, (sum + 1) / 2));
        Wand result = Reflection.newInstance(output);
        result.level(level);
        result.curCharges = result.maxCharges;
        result.cursed = false;
        // A preview must show full stats without recording a discovery via Wand.setKnown().
        result.levelKnown = result.cursedKnown = result.curChargeKnown = true;
        return result;
    }
}
