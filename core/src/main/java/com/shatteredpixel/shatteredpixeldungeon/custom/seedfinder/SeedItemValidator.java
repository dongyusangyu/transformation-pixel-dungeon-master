package com.shatteredpixel.shatteredpixeldungeon.custom.seedfinder;

import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Languages;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Validates against localized registries without constructing items or advancing the game RNG. */
final class SeedItemValidator {
    private static final int MAX_LEVEL = 5;
    private static final Pattern LEVEL = Pattern.compile("\\+([0-9]+)");
    private static final Pattern QUANTITY = Pattern.compile("(?:x|×)([0-9]+)$");
    private static SeedItemValidator cached;
    private final Languages language = Messages.lang();
    private final List<Name> names = new ArrayList<>();
    private final Set<String> searchableNames = new LinkedHashSet<>();
    private final Map<Class<?>, Map<Class<?>, String>> equipmentNames = new HashMap<>();

    // Reuse the localized names built for input validation when compiling the JNI query.
    static synchronized SeedItemValidator current() {
        if (cached == null || cached.language != Messages.lang()) cached = new SeedItemValidator();
        return cached;
    }

    private SeedItemValidator() {
        Set<Class<?>> types = new LinkedHashSet<>();
        for (Catalog category : Catalog.values()) types.addAll(category.items());
        for (Generator.Category category : Generator.Category.values()) {
            if (category.classes != null) java.util.Collections.addAll(types, category.classes);
        }
        Set<Class<?>> enchants = new LinkedHashSet<>();
        java.util.Collections.addAll(enchants, Weapon.Enchantment.common);
        java.util.Collections.addAll(enchants, Weapon.Enchantment.uncommon);
        java.util.Collections.addAll(enchants, Weapon.Enchantment.rare);
        java.util.Collections.addAll(enchants, Weapon.Enchantment.curses);
        Set<Class<?>> glyphs = new LinkedHashSet<>();
        java.util.Collections.addAll(glyphs, Armor.Glyph.common);
        java.util.Collections.addAll(glyphs, Armor.Glyph.uncommon);
        java.util.Collections.addAll(glyphs, Armor.Glyph.rare);
        java.util.Collections.addAll(glyphs, Armor.Glyph.curses);
        for (Class<?> type : types) {
            if (!Item.class.isAssignableFrom(type)) continue;
            String displayName = Messages.get(type, "name");
            if (displayName.equals("java.lang.object.name")) continue;
            String name = SeedQueryMatcher.normalize(displayName);
            boolean weapon = Weapon.class.isAssignableFrom(type);
            boolean armor = Armor.class.isAssignableFrom(type);
            names.add(new Name(name, type, weapon || armor));
            searchableNames.add(name);
            if (weapon || armor) {
                Map<Class<?>, String> variants = new HashMap<>();
                variants.put(null, name);
                for (Class<?> modifier : weapon ? enchants : glyphs) {
                    String title = SeedQueryMatcher.normalize(Messages.get(modifier, "name", displayName));
                    searchableNames.add(title);
                    variants.put(modifier, title);
                }
                equipmentNames.put(type, variants);
            }
        }
    }

    String normalizedName(Class<?> type, Class<?> effect) {
        Map<Class<?>, String> variants = equipmentNames.get(type);
        String name = variants == null ? null : variants.get(effect);
        return name != null ? name : SeedQueryMatcher.normalize(SeedItemCondition.Entry.displayName(type, effect));
    }

    static String validate(List<String> conditions) {
        if (conditions.isEmpty()) return null;
        SeedItemValidator validator = current();
        StringBuilder errors = new StringBuilder();
        for (int i = 0; i < conditions.size(); i++) {
            String condition = conditions.get(i);
            String error = validator.error(condition);
            if (error != null) {
                errors.append("\n").append(text("item_condition_error", i + 1, condition, error));
            }
        }
        return errors.length() == 0 ? null : text("item_conditions_invalid") + errors;
    }

    private String error(String condition) {
        String value = SeedQueryMatcher.normalize(condition);
        boolean quoted = value.length() >= 2 && value.startsWith("\"") && value.endsWith("\"");
        if (quoted) value = value.substring(1, value.length() - 1);
        if (value.contains("\"")) return text("item_condition_syntax");
        for (int offset = 0; offset < value.length();) {
            int c = value.codePointAt(offset);
            if (!Character.isLetterOrDigit(c) && !Character.isWhitespace(c)
                    && "+×'’·・()-（）[]".indexOf(c) < 0) {
                return text("item_condition_characters");
            }
            offset += Character.charCount(c);
        }
        Matcher level = LEVEL.matcher(value);
        if (level.find()) {
            if (number(level.group(1)) > MAX_LEVEL) return text("item_condition_level", MAX_LEVEL);
            if (level.find()) return text("item_condition_syntax");
            value = level.replaceAll("");
        }
        if (value.contains("+")) return text("item_condition_syntax");
        Matcher quantity = QUANTITY.matcher(value);
        if (quantity.find()) {
            long count = number(quantity.group(1));
            if (count < 1 || count > Integer.MAX_VALUE) return text("item_condition_quantity");
            value = quantity.replaceAll("");
        }
        if (value.isEmpty() || value.matches(".*-\\d+$") || value.endsWith("×")) {
            return text("item_condition_syntax");
        }
        for (String candidate : searchableNames) {
            // Preserve the matcher's existing partial-name and quoted exact-name semantics.
            if (quoted ? candidate.equals(value) : candidate.contains(value)) return null;
        }
        Name base = null;
        for (Name name : names) {
            if (!quoted && SeedItemCondition.matchesCategory(value, name.type)) return null;
            if (value.contains(name.text) && (base == null || name.text.length() > base.text.length())) base = name;
        }
        if (base != null && base.enchantable) {
            int start = value.indexOf(base.text);
            String modifier = value.substring(0, start) + value.substring(start + base.text.length());
            return text("item_condition_enchantment", base.text, modifier);
        }
        return text("item_condition_name", value);
    }

    private static long number(String value) {
        try { return Long.parseLong(value); }
        catch (NumberFormatException overflow) { return Long.MAX_VALUE; }
    }

    private static String text(String key, Object... args) {
        return Messages.get(SeedFinder.class, key, args);
    }

    private static final class Name {
        final String text;
        final Class<?> type;
        final boolean enchantable;

        Name(String text, Class<?> type, boolean enchantable) {
            this.text = text;
            this.type = type;
            this.enchantable = enchantable;
        }
    }
}
