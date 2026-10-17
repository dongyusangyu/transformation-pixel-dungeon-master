package com.shatteredpixel.shatteredpixeldungeon.custom.seedfinder;

/** Describes which part of a structured seed query can be evaluated before floors are generated. */
public final class SeedQueryPlan {

    private final boolean hasFastConditions;
    private final boolean hasItemConditions;

    private SeedQueryPlan(boolean hasFastConditions, boolean hasItemConditions) {
        this.hasFastConditions = hasFastConditions;
        this.hasItemConditions = hasItemConditions;
    }

    public static SeedQueryPlan from(SeedQuery query) {
        if (query == null) {
            return new SeedQueryPlan(false, false);
        }
        boolean fast = !query.negativeTalentConditions().isEmpty()
                || !query.randomSubclassConditions().isEmpty()
                || !query.randomArmorAbilityConditions().isEmpty()
                || !query.itemConditions().isEmpty();
        return new SeedQueryPlan(fast, !query.itemConditions().isEmpty());
    }

    public boolean hasFastConditions() {
        return hasFastConditions;
    }

    public boolean requiresDungeonGeneration() {
        return hasItemConditions;
    }

    public boolean canRejectBeforeFloorGeneration(boolean fastConditionsMatched, int threshold) {
        return hasItemConditions && hasFastConditions && threshold >= 100 && !fastConditionsMatched;
    }
}
