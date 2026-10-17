package com.shatteredpixel.shatteredpixeldungeon.custom.seedfinder;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Pure matching rules shared by the structured query UI and legacy parsing. */
public final class SeedQueryMatcher {

    private static final int NEGATIVE_TALENT_LIMIT = 8;

    private SeedQueryMatcher() {
    }

    public static boolean matchesNegativeTalents(List<String> actual, List<String> wanted) {
        if (wanted != null && wanted.size() == 4) {
            return matchedNegativeConditionScore(actual, wanted) == negativeConditionWeight(wanted);
        }
        List<String> requested = normalizedNonEmpty(wanted);
        if (requested.isEmpty()) {
            return true;
        }

        int available = Math.min(NEGATIVE_TALENT_LIMIT, actual == null ? 0 : actual.size());
        if (requested.size() == 1) {
            return matchesSlotGroup(actual, requested.get(0), 0, Math.min(2, available));
        }
        if (requested.size() == 4) {
            for (int i = 0; i < requested.size(); i++) {
                int start = i * 2;
                if (!matchesSlotGroup(actual, requested.get(i), start, Math.min(start + 2, available))) {
                    return false;
                }
            }
            return true;
        }

        Set<String> availableNames = new HashSet<>();
        for (int i = 0; i < available; i++) {
            availableNames.add(normalize(actual.get(i)));
        }
        for (String target : requested) {
            if ("**".equals(target)) {
                continue;
            }
            boolean found = false;
            for (String candidate : availableNames) {
                if (nameMatches(candidate, target)) {
                    found = true;
                    break;
                }
            }
            if (!found) {
                return false;
            }
        }
        return true;
    }

    static int negativeConditionWeight(List<String> wanted) {
        if (wanted == null) return 0;
        if (wanted.size() != 4) return normalizedNonEmpty(wanted).size();
        int weight = 0;
        for (String value : wanted) if (!normalize(value).isEmpty() && !"**".equals(normalize(value))) weight++;
        return weight;
    }

    static int matchedNegativeConditionScore(List<String> actual, List<String> wanted) {
        if (wanted == null || wanted.size() != 4) {
            return matchesNegativeTalents(actual, wanted) ? negativeConditionWeight(wanted) : 0;
        }
        int matched = 0;
        for (int i = 0; i < 4; i++) {
            String target = normalize(wanted.get(i));
            if (!target.isEmpty() && !"**".equals(target)
                    && matchesSlotGroup(actual, target, i * 2, i * 2 + 2)) matched++;
        }
        return matched;
    }

    public static boolean matchesSelected(List<String> actual, List<String> wanted, boolean requireAll) {
        List<String> requested = normalizedNonEmpty(wanted);
        if (requested.isEmpty()) {
            return true;
        }
        List<String> candidates = normalizedNonEmpty(actual);
        if (requireAll) {
            for (String target : requested) {
                if (!containsMatchingName(candidates, target)) {
                    return false;
                }
            }
            return true;
        }
        for (String target : requested) {
            if (containsMatchingName(candidates, target)) {
                return true;
            }
        }
        return false;
    }

    static int selectedConditionWeight(List<String> wanted, boolean requireAll) {
        List<String> requested = normalizedNonEmpty(wanted);
        if (requested.isEmpty()) {
            return 0;
        }
        return requireAll ? requested.size() : 1;
    }

    static int matchedSelectedConditionScore(List<String> actual, List<String> wanted, boolean requireAll) {
        int weight = selectedConditionWeight(wanted, requireAll);
        if (weight == 0 || !matchesSelected(actual, wanted, requireAll)) {
            return 0;
        }
        return weight;
    }

    public static String normalize(String value) {
        if (value == null) {
            return "";
        }
        return value.toLowerCase(Locale.ROOT).replace(" ", "").trim();
    }

    private static boolean matchesSlotGroup(List<String> actual, String target, int start, int end) {
        if ("**".equals(target)) {
            return true;
        }
        if (actual == null) {
            return false;
        }
        for (int i = start; i < end && i < actual.size(); i++) {
            if (nameMatches(normalize(actual.get(i)), target)) {
                return true;
            }
        }
        return false;
    }

    private static boolean containsMatchingName(List<String> candidates, String target) {
        for (String candidate : candidates) {
            if (nameMatches(candidate, target)) {
                return true;
            }
        }
        return false;
    }

    private static boolean nameMatches(String candidate, String target) {
        return candidate.contains(target) || target.contains(candidate);
    }

    private static List<String> normalizedNonEmpty(List<String> values) {
        java.util.ArrayList<String> result = new java.util.ArrayList<>();
        if (values == null) {
            return result;
        }
        for (String value : values) {
            String normalized = normalize(value);
            if (!normalized.isEmpty()) {
                result.add(normalized);
            }
        }
        return result;
    }
}
