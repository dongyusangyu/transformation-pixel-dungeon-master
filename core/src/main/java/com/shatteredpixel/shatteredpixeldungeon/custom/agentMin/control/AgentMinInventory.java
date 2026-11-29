package com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control;

import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.JsonWriter;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/** Render-thread inventory registry. Only the serialized player projection leaves this thread. */
public final class AgentMinInventory {
    private final Map<Item, String> handles = new IdentityHashMap<>();
    private final Map<String, Item> current = new LinkedHashMap<>();
    private long serial;

    public Item resolve(String handle) { return current.get(handle); }
    public void clear() { handles.clear(); current.clear(); }

    public String capture(Hero hero) {
        current.clear();
        Set<Item> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        JsonValue items = new JsonValue(JsonValue.ValueType.array);
        Belongings belongings = hero.belongings;
        append(items, seen, hero, belongings.backpack, "root", null);
        append(items, seen, hero, belongings.weapon, "weapon", null);
        append(items, seen, hero, belongings.armor, "armor", null);
        append(items, seen, hero, belongings.artifact, "artifact", null);
        append(items, seen, hero, belongings.misc, "misc", null);
        append(items, seen, hero, belongings.ring, "ring", null);
        append(items, seen, hero, belongings.secondWep, "secondWeapon", null);
        for (Item child : belongings.backpack.items) append(items, seen, hero, child, "bag", handles.get(belongings.backpack));
        handles.keySet().retainAll(seen);
        JsonValue result = new JsonValue(JsonValue.ValueType.object);
        result.addChild("root", new JsonValue(handles.get(belongings.backpack)));
        result.addChild("items", items);
        return result.toJson(JsonWriter.OutputType.json);
    }

    private void append(JsonValue items, Set<Item> seen, Hero hero, Item item, String slot, String container) {
        if (item == null || !seen.add(item)) return;
        String handle = handles.get(item);
        if (handle == null) { handle = "item-" + ++serial; handles.put(item, handle); }
        boolean root = slot.equals("root");
        boolean available = !hero.belongings.lostInventory() || item.keptThroughLostInventory();
        if (!root && available) current.put(handle, item);
        JsonValue row = new JsonValue(JsonValue.ValueType.object);
        row.addChild("handle", new JsonValue(handle));
        row.addChild("name", new JsonValue(item.name()));
        row.addChild("quantity", new JsonValue(item.quantity()));
        row.addChild("identified", new JsonValue(item.isIdentified()));
        row.addChild("level", item.levelKnown ? new JsonValue(item.visiblyUpgraded()) : new JsonValue(JsonValue.ValueType.nullValue));
        row.addChild("cursed", item.cursedKnown ? new JsonValue(item.cursed) : new JsonValue(JsonValue.ValueType.nullValue));
        if (item instanceof Weapon || item instanceof Armor) {
            // Match ItemSlot: unknown gear shows its +0 requirement, never its hidden level.
            int strength;
            if (item instanceof Weapon) {
                Weapon weapon = (Weapon) item;
                strength = item.levelKnown ? weapon.STRReq() : weapon.STRReq(0);
            } else {
                Armor armor = (Armor) item;
                strength = item.levelKnown ? armor.STRReq() : armor.STRReq(0);
            }
            row.addChild("strengthRequirement", new JsonValue(strength));
            row.addChild("strengthRequirementExact", new JsonValue(item.levelKnown));
        }
        row.addChild("status", new JsonValue(item.statusForObservation()));
        row.addChild("slot", new JsonValue(slot));
        row.addChild("container", new JsonValue(container));
        row.addChild("available", new JsonValue(!root && available));
        if (available) appendEquipmentStats(row, item);
        if (available && item instanceof MissileWeapon) row.addChild("thrownWeapon", new JsonValue(true));
        JsonValue actions = new JsonValue(JsonValue.ValueType.array);
        if (!root && available) {
            String nativeDefault = item instanceof Potion && item.isIdentified() ? item.defaultAction() : null;
            for (String action : item.actions(hero)) {
                JsonValue entry = new JsonValue(JsonValue.ValueType.object);
                entry.addChild("id", new JsonValue(action));
                entry.addChild("name", new JsonValue(item.actionName(action, hero)));
                actions.addChild(entry);
                if (action.equals(nativeDefault)) row.addChild("nativeDefaultAction", new JsonValue(action));
            }
        }
        row.addChild("actions", actions);
        items.addChild(row);
        if (!root && item instanceof Bag) for (Item child : ((Bag) item).items) append(items, seen, hero, child, "bag", handle);
    }

    private static void appendEquipmentStats(JsonValue row, Item item) {
        String kind;
        int tier, min, max;
        boolean known = item.levelKnown;
        // Match the damage and absorption ranges in the normal item information window.
        if (item instanceof MeleeWeapon) {
            MeleeWeapon weapon = (MeleeWeapon) item;
            kind = "meleeDamage";
            tier = weapon.tier;
            min = known ? weapon.augment.damageFactor(weapon.min()) : weapon.min(0);
            max = known ? weapon.augment.damageFactor(weapon.max()) : weapon.max(0);
        } else if (item instanceof Armor) {
            Armor armor = (Armor) item;
            kind = "armorBlock";
            tier = armor.tier;
            min = known ? armor.DRMin() : armor.DRMin(0);
            max = known ? armor.DRMax() : armor.DRMax(0);
        } else {
            return;
        }
        JsonValue stats = new JsonValue(JsonValue.ValueType.object);
        stats.addChild("kind", new JsonValue(kind));
        stats.addChild("basis", new JsonValue(known ? "current" : "plusZero"));
        stats.addChild("tier", new JsonValue(tier));
        stats.addChild("min", new JsonValue(min));
        stats.addChild("max", new JsonValue(max));
        row.addChild("equipmentStats", stats);
    }
}
