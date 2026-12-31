package com.shatteredpixel.shatteredpixeldungeon.custom.seedfinder;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Structured state shared by the seed finder UI and its execution layer. */
public final class SeedQuery {

    public enum BaseClassMode {
        SPECIFIC,
        ANY,
        ALL
    }

    private boolean randomMode;
    private int challenges;

    public int challenges() { return challenges; }
    public void challenges(int value) {
        if ((value & ~0xffff) != 0) throw new IllegalArgumentException("challenge mask");
        challenges = value;
    }
    private int floorLimit = 25;
    private BaseClassMode baseClassMode = BaseClassMode.SPECIFIC;
    private HeroClass specificClass = HeroClass.WARRIOR;
    private boolean requireAllRandomOptions;
    private String seedText = "";
    private final ArrayList<String> itemConditions = new ArrayList<>();
    private final ArrayList<String> negativeTalentConditions = new ArrayList<>();
    private final ArrayList<String> randomSubclassConditions = new ArrayList<>();
    private final ArrayList<String> randomArmorAbilityConditions = new ArrayList<>();

    public boolean randomMode() {
        return randomMode;
    }

    public void randomMode(boolean randomMode) {
        this.randomMode = randomMode;
    }

    public int floorLimit() {
        return floorLimit;
    }

    public void floorLimit(int floorLimit) {
        this.floorLimit = Math.max(0, Math.min(25, floorLimit));
    }

    public BaseClassMode baseClassMode() {
        return baseClassMode;
    }

    public void baseClassMode(BaseClassMode baseClassMode) {
        this.baseClassMode = baseClassMode == null ? BaseClassMode.SPECIFIC : baseClassMode;
    }

    public HeroClass specificClass() {
        return specificClass;
    }

    public void specificClass(HeroClass specificClass) {
        this.specificClass = specificClass == null ? HeroClass.WARRIOR : specificClass;
    }

    public boolean requireAllRandomOptions() {
        return requireAllRandomOptions;
    }

    public void requireAllRandomOptions(boolean requireAllRandomOptions) {
        this.requireAllRandomOptions = requireAllRandomOptions;
    }

    public String seedText() {
        return seedText;
    }

    public void seedText(String seedText) {
        this.seedText = seedText == null ? "" : seedText.trim();
    }

    public List<String> itemConditions() {
        return Collections.unmodifiableList(itemConditions);
    }

    public List<String> negativeTalentConditions() {
        return Collections.unmodifiableList(negativeTalentConditions);
    }

    public List<String> randomSubclassConditions() {
        return Collections.unmodifiableList(randomSubclassConditions);
    }

    public List<String> randomArmorAbilityConditions() {
        return Collections.unmodifiableList(randomArmorAbilityConditions);
    }

    public void setItemConditions(List<String> values) {
        replace(itemConditions, values);
    }

    public void setNegativeTalentConditions(List<String> values) {
        replace(negativeTalentConditions, values);
    }

    public void setNegativeTalentSlots(List<String> values) {
        negativeTalentConditions.clear();
        boolean constrained = false;
        for (int i = 0; i < 4; i++) {
            String value = values != null && i < values.size() && values.get(i) != null ? values.get(i).trim() : "";
            if (!value.isEmpty() && !"**".equals(value)) constrained = true;
            negativeTalentConditions.add(value.isEmpty() ? "**" : value);
        }
        if (!constrained) negativeTalentConditions.clear();
    }

    public void setRandomSubclassConditions(List<String> values) {
        replace(randomSubclassConditions, values);
    }

    public void setRandomArmorAbilityConditions(List<String> values) {
        replace(randomArmorAbilityConditions, values);
    }

    public SeedQuery copy() {
        SeedQuery copy = new SeedQuery();
        copy.challenges(challenges);
        copy.randomMode(randomMode);
        copy.floorLimit(floorLimit);
        copy.baseClassMode(baseClassMode);
        copy.specificClass(specificClass);
        copy.requireAllRandomOptions(requireAllRandomOptions);
        copy.seedText(seedText);
        copy.setItemConditions(itemConditions);
        copy.setNegativeTalentConditions(negativeTalentConditions);
        copy.setRandomSubclassConditions(randomSubclassConditions);
        copy.setRandomArmorAbilityConditions(randomArmorAbilityConditions);
        return copy;
    }

    private static void replace(ArrayList<String> target, List<String> values) {
        target.clear();
        if (values != null) {
            for (String value : values) {
                if (value != null && !value.trim().isEmpty()) {
                    target.add(value.trim());
                }
            }
        }
    }
}
