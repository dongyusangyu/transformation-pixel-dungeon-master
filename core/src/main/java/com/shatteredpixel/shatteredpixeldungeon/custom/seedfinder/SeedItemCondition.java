package com.shatteredpixel.shatteredpixeldungeon.custom.seedfinder;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.GenerationPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.Collections;
import java.util.List;

/** An unquoted upgrade requirement is a minimum, not a substring of the displayed level. */
final class SeedItemCondition {
    private static final Pattern LEVEL = Pattern.compile("\\+(\\d+)");
    private static final Pattern QUANTITY = Pattern.compile("(?:x|×)(\\d+)$");
    final String name;
    final int minimumLevel;
    final int minimumQuantity;
    final boolean quoted;

    SeedItemCondition(String text) {
        String value = SeedQueryMatcher.normalize(text);
        quoted = value.length() >= 2 && value.startsWith("\"") && value.endsWith("\"");
        if (quoted) value = value.substring(1, value.length() - 1);
        Matcher level = LEVEL.matcher(value);
        minimumLevel = level.find() ? number(level.group(1)) : Integer.MIN_VALUE;
        if (!quoted) value = level.replaceAll("");
        Matcher quantity = QUANTITY.matcher(value);
        minimumQuantity = !quoted && quantity.find() ? number(quantity.group(1)) : 1;
        name = !quoted ? quantity.replaceAll("") : value;
    }

    boolean requiresPreciseGeneration() {
        return minimumLevel > 2;
    }

    int titleQuantity() {
        Matcher quantity = QUANTITY.matcher(name);
        return quoted && quantity.find() ? number(quantity.group(1)) : minimumQuantity;
    }

    boolean matches(Entry item) {
        return matchesIdentity(item) && item.quantity >= minimumQuantity;
    }

    boolean matchesIdentity(Entry item) {
        if (quoted) return item.title.equals(name);
        return item.level >= minimumLevel && matchesName(item.name, item.type);
    }

    boolean matchesName(String normalized, Class<?> type) {
        return normalized.contains(name) || matchesCategory(name, type);
    }

    static boolean matchesCategory(String name, Class<?> type) {
        return name.equals("戒指") && Ring.class.isAssignableFrom(type)
                || name.equals("法杖") && Wand.class.isAssignableFrom(type)
                || name.equals("药剂") && Potion.class.isAssignableFrom(type)
                || name.equals("卷轴") && Scroll.class.isAssignableFrom(type);
    }

    private static int number(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException overflow) {
            return Integer.MAX_VALUE;
        }
    }

    /** Immutable observations avoid identifying items or reading stale global state later. */
    static final class Entry {
        final String name;
        final String title;
        final int level;
        final int quantity;
        final Class<? extends Item> type;
        final List<Item.GenerationSource> sources;

        Entry(Class<? extends Item> type, String displayName, int level, int quantity) {
            this(type, displayName, level, quantity, Collections.emptyList());
        }

        private Entry(Class<? extends Item> type, String displayName, int level, int quantity,
                      List<Item.GenerationSource> sources) {
            this.type = type;
            name = SeedQueryMatcher.normalize(displayName);
            this.level = level;
            this.quantity = quantity;
            this.sources = sources;
            title = name + (level == 0 ? "" : (level > 0 ? "+" : "") + level)
                    + (quantity <= 1 ? "" : "x" + quantity);
        }

        Entry(Item item) {
            this(item, null, null);
        }

        Entry(GenerationPlan.Drop drop) {
            this(drop.type, displayName(drop), drop.level(), drop.quantity, drop.generationSources());
        }

        private static String displayName(GenerationPlan.Drop drop) {
            GenerationPlan.Equipment attributes = drop.attributes;
            Class<?> effect = attributes == null ? null : Weapon.class.isAssignableFrom(drop.type)
                    ? attributes.enchantment : Armor.class.isAssignableFrom(drop.type) ? attributes.glyph : null;
            return displayName(drop.type, effect);
        }

        static String displayName(Class<?> nameType, Class<?> effect) {
            Class<?> plant = nameType.getEnclosingClass();
            // Garden-only seeds describe planted resources and have no collectible item name.
            if (Plant.Seed.class.isAssignableFrom(nameType)
                    && !Messages.canget(nameType, "name") && plant != null
                    && Plant.class.isAssignableFrom(plant)) {
                nameType = plant;
            }
            String name = Messages.get(nameType, "name");
            return effect == null ? name : Messages.get(effect, "name", name);
        }

        Entry(Item item, Weapon.Enchantment rewardEnchant, Armor.Glyph rewardGlyph) {
            this(item.getClass(), displayName(item, rewardEnchant, rewardGlyph), item.level(), item.quantity(),
                    item.generationSources());
        }

        private static String displayName(Item item, Weapon.Enchantment rewardEnchant, Armor.Glyph rewardGlyph) {
            String displayName = item.trueName();
            if (item instanceof Weapon) {
                Weapon weapon = (Weapon) item;
                Weapon.Enchantment enchantment = rewardEnchant == null ? weapon.enchantment : rewardEnchant;
                if (enchantment != null) displayName = enchantment.name(displayName);
            } else if (item instanceof Armor) {
                Armor armor = (Armor) item;
                Armor.Glyph glyph = rewardGlyph == null ? armor.glyph : rewardGlyph;
                if (glyph != null) displayName = glyph.name(displayName);
            }
            return displayName;
        }
    }
}
