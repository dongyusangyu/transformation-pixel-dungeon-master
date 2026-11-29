package com.shatteredpixel.shatteredpixeldungeon.custom.seedfinder;


import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Immutable compiled item conditions shared by candidate matching and reports. */
public final class SeedQueryPlan {

    final List<String> itemQueries;
    final List<SeedItemCondition> itemConditions;

    SeedQueryPlan(List<String> queries) {
        itemQueries = Collections.unmodifiableList(new ArrayList<>(queries));
        List<SeedItemCondition> compiled = new ArrayList<>(queries.size());
        for (String query : itemQueries) compiled.add(new SeedItemCondition(query));
        itemConditions = Collections.unmodifiableList(compiled);
    }

    public static SeedQueryPlan from(SeedQuery query) {
        return new SeedQueryPlan(query == null ? Collections.emptyList() : query.itemConditions());
    }

}
