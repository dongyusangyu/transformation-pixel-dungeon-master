package com.shatteredpixel.shatteredpixeldungeon.journal;

import com.shatteredpixel.shatteredpixeldungeon.items.SpecialPackageChoice;
import com.watabou.utils.Bundle;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

/** Lifetime counts for each choice offered by SpecialPackage. */
public class SpecialPackageStats {

    public static final String SCHEMA_KEY = "special_package_choice_schema";
    public static final String CODES_KEY = "special_package_choice_codes";
    public static final String COUNTS_KEY = "special_package_choice_counts";
    public static final int SCHEMA_VERSION = 1;

    private final LinkedHashMap<Integer, Integer> counts = new LinkedHashMap<>();

    public void recordChoice(int code) {
        if (SpecialPackageChoice.fromCode(code) == SpecialPackageChoice.NONE) return;
        int previous = count(code);
        if (previous == Integer.MAX_VALUE) return;
        counts.put(code, previous + 1);
        Journal.saveNeeded = true;
    }

    public int count(int code) {
        Integer value = counts.get(code);
        return value == null ? 0 : value;
    }

    public int totalChoices() {
        long total = 0;
        for (int count : counts.values()) total += Math.max(0, count);
        return (int) Math.min(Integer.MAX_VALUE, total);
    }

    public void store(Bundle bundle) {
        TreeMap<Integer, Integer> ordered = new TreeMap<>();
        for (Map.Entry<Integer, Integer> entry : counts.entrySet()) {
            if (entry.getKey() > 0 && entry.getValue() > 0) {
                ordered.put(entry.getKey(), entry.getValue());
            }
        }
        int[] codes = new int[ordered.size()];
        int[] values = new int[ordered.size()];
        int index = 0;
        for (Map.Entry<Integer, Integer> entry : ordered.entrySet()) {
            codes[index] = entry.getKey();
            values[index] = entry.getValue();
            index++;
        }
        bundle.put(SCHEMA_KEY, SCHEMA_VERSION);
        bundle.put(CODES_KEY, codes);
        bundle.put(COUNTS_KEY, values);
    }

    public void restore(Bundle bundle) {
        counts.clear();
        boolean hasCodes = bundle.contains(CODES_KEY);
        boolean hasCounts = bundle.contains(COUNTS_KEY);
        if (!hasCodes || !hasCounts || !bundle.contains(SCHEMA_KEY)) {
            // Older journals do not have this section. Persist the empty,
            // versioned section on the next normal journal save.
            Journal.saveNeeded = true;
        }
        if (!hasCodes || !hasCounts) return;
        int[] codes = bundle.getIntArray(CODES_KEY);
        int[] values = bundle.getIntArray(COUNTS_KEY);
        if (codes.length != values.length) Journal.saveNeeded = true;
        for (int i = 0; i < Math.min(codes.length, values.length); i++) {
            int code = codes[i];
            int value = Math.max(0, values[i]);
            if (code > 0 && value > 0) {
                counts.put(code, Math.max(count(code), value));
            }
        }
    }

    public int[] choiceCounts() {
        int[] result = new int[SpecialPackageChoice.values().length - 1];
        for (SpecialPackageChoice choice : SpecialPackageChoice.values()) {
            if (choice != SpecialPackageChoice.NONE) {
                result[choice.code() - 1] = count(choice.code());
            }
        }
        return result;
    }
}
