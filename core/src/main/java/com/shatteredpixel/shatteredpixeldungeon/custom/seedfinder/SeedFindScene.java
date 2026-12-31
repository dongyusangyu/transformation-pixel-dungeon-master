package com.shatteredpixel.shatteredpixeldungeon.custom.seedfinder;

import com.badlogic.gdx.Gdx;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroRandomizer;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.TitleScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.CheckBox;
import com.shatteredpixel.shatteredpixeldungeon.ui.ExitButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.OptionSlider;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.TitleBackground;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTextInput;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.PlatformSupport;
import com.watabou.utils.RectF;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SeedFindScene extends PixelScene {

    public ScrollPane list;
    public static Thread thread;

    private SeedFinder activeFinder;
    private SeedQuery query;
    private String itemInput = "";
    private RedButton baseClassButton;
    private RedButton subclassButton;
    private RedButton armorAbilityButton;
    private RedButton queryButton;
    private RedButton itemButton;
    private RedButton negativeButton;
    private RedButton challengesButton;
    private WndSeedSearch searchWindow;
    private OptionSlider floorSlider, thresholdSlider, timeSlider;
    private ExitButton btnExit;
    private CheckBox randomMode;
    private static final int[] TIME_LIMITS = {60, 300, 600, 1800, 3600};

    private static String text(String key, Object... args) {
        return Messages.get(SeedFindScene.class, key, args);
    }

    @Override
    public void create() {
        super.create();
        final int w = Camera.main.width;
        final int h = Camera.main.height;
        final boolean landscape = PixelScene.landscape();
        query = new SeedQuery();
        query.randomMode(SPDSettings.randomMode());

        add(new TitleBackground(w, h));
        add(new ColorBlock(w, h, 0x88000000));


        btnExit = new ExitButton() {
            @Override protected void onClick() { onBackPressed(); }
        };
        btnExit.setPos(w - btnExit.width(), 0);
        add(btnExit);
        Component form = new Component();
        list = new ScrollPane(form);
        add(list);
        list.setRect(4, btnExit.bottom() + 3, w - 8, h - btnExit.bottom() - 31);
        float width = list.width();
        float half = (width - 2) / 2;
        randomMode = new CheckBox(text("random_mode")) {
            { hotArea.blockLevel = PointerArea.NEVER_BLOCK; }
            @Override protected void onClick() {
                super.onClick();
                query.randomMode(checked());
            }
        };
        randomMode.checked(query.randomMode());
        form.add(randomMode);
        randomMode.setRect(0, 0, width, 17);
        baseClassButton = new ScrollableButton(text("base_class", baseClassLabel())) {
            @Override protected void onClick() { showBaseClassSelector(); }
        };
        form.add(baseClassButton);
        baseClassButton.setRect(0, randomMode.bottom() + 2, width, 17);
        floorSlider = new OptionSlider(text("floor_limit", 25), "0", "25", 0, 25) {
            @Override protected void onChange() {
                query.floorLimit(getSelectedValue());
                title(text("floor_limit", getSelectedValue()));
            }
        };
        floorSlider.setSelectedValue(query.floorLimit());
        form.add(floorSlider);
        floorSlider.setRect(0, baseClassButton.bottom() + 2, width, 29);
        subclassButton = new ScrollableButton(text("select_subclass")) {
            @Override protected void onClick() {
                showIconSelector(SeedFindScene.text("select_subclass"), WndSeedIconSelection.subclasses(), query.randomSubclassConditions(), value -> {
                    query.setRandomSubclassConditions(value.isEmpty() ? Collections.emptyList() : Collections.singletonList(value));
                    updateConditionLabels();
                });
            }
        };
        armorAbilityButton = new ScrollableButton(text("select_ability")) {
            @Override protected void onClick() {
                showIconSelector(SeedFindScene.text("select_ability"), WndSeedIconSelection.armorAbilities(), query.randomArmorAbilityConditions(), value -> {
                    query.setRandomArmorAbilityConditions(value.isEmpty() ? Collections.emptyList() : Collections.singletonList(value));
                    updateConditionLabels();
                });
            }
        };
        form.add(subclassButton);
        form.add(armorAbilityButton);
        subclassButton.setRect(0, floorSlider.bottom() + 2, landscape ? half : width, 17);
        armorAbilityButton.setRect(landscape ? half + 2 : 0,
                landscape ? subclassButton.top() : subclassButton.bottom() + 2, landscape ? half : width, 17);
        itemButton = new ScrollableButton(text("item_or_seed_query")) {
            @Override protected void onClick() {
                showTextInput(SeedFindScene.text("item_input"),
                        itemInput.isEmpty() ? SeedFindScene.text("item_input_default") : itemInput,
                        SeedFindScene.text("confirm"), value -> {
                    itemInput = value;
                    updateConditionLabels();
                });
            }
        };
        negativeButton = new ScrollableButton(text("negative_talent_unset")) {
            @Override protected void onClick() {
                SeedFindScene.this.addToFront(new WndSeedNegativeTalents(query.negativeTalentConditions(), values -> {
                    query.setNegativeTalentSlots(values);
                    updateConditionLabels();
                }));
            }
        };
        form.add(itemButton);
        form.add(negativeButton);
        itemButton.setRect(0, armorAbilityButton.bottom() + 2, width, 17);
        negativeButton.setRect(0, itemButton.bottom() + 2, width, 17);
        challengesButton = new ScrollableButton("") {
            @Override protected void onClick() { showChallenges(); }
        };
        form.add(challengesButton);
        challengesButton.setRect(0, negativeButton.bottom() + 2, width, 17);
        thresholdSlider = new OptionSlider(text("threshold", SPDSettings.seedFinderThreshold()),
                text("threshold_min"), text("threshold_max"), 1, 10) {
            @Override protected void onChange() {
                SPDSettings.seedFinderThreshold(getSelectedValue() * 10);
                title(text("threshold", getSelectedValue() * 10));
            }
        };
        thresholdSlider.setSelectedValue(Math.max(1, SPDSettings.seedFinderThreshold() / 10));
        int index = 0;
        while (index < TIME_LIMITS.length - 1 && TIME_LIMITS[index] < SPDSettings.seedFinderTimeLimit()) index++;
        timeSlider = new OptionSlider(text("time", TIME_LIMITS[index] / 60),
                text("time_min"), text("time_max"), 0, TIME_LIMITS.length - 1) {
            @Override protected void onChange() {
                SPDSettings.seedFinderTimeLimit(TIME_LIMITS[getSelectedValue()]);
                title(text("time", TIME_LIMITS[getSelectedValue()] / 60));
            }
        };
        timeSlider.setSelectedValue(index);
        form.add(thresholdSlider);
        form.add(timeSlider);
        thresholdSlider.setRect(0, challengesButton.bottom() + 2, half, 29);
        timeSlider.setRect(half + 2, thresholdSlider.top(), half, 29);
        queryButton = new RedButton(text("search"), 7) {
            @Override protected void onClick() { startSearch(); }
        };
        add(queryButton);
        queryButton.setRect(4, h - 23, width, 20);
        form.setSize(width, timeSlider.bottom() + 3);
        list.setSize(list.width(), list.height());

        onSafeInsetsChanged();
    }

    @Override
    public void onSafeInsetsChanged() {
        if (list == null || queryButton == null) return;
        RectF insets = getCommonInsets();
        float width = Camera.main.width - insets.left - insets.right - 8;
        float half = (width - 2) / 2;
        boolean landscape = PixelScene.landscape();
        btnExit.setPos(Camera.main.width - insets.right - btnExit.width(), insets.top);
        queryButton.setRect(insets.left + 4, Camera.main.height - insets.bottom - 23, width, 20);
        list.setRect(insets.left + 4, btnExit.bottom() + 3, width,
                Math.max(1, queryButton.top() - btnExit.bottom() - 8));
        randomMode.setRect(0, 0, width, 17);
        baseClassButton.setRect(0, randomMode.bottom() + 2, width, 17);
        floorSlider.setRect(0, baseClassButton.bottom() + 2, width, 29);
        subclassButton.setRect(0, floorSlider.bottom() + 2, landscape ? half : width, 17);
        armorAbilityButton.setRect(landscape ? half + 2 : 0,
                landscape ? subclassButton.top() : subclassButton.bottom() + 2, landscape ? half : width, 17);
        itemButton.setRect(0, armorAbilityButton.bottom() + 2, width, 17);
        negativeButton.setRect(0, itemButton.bottom() + 2, width, 17);
        challengesButton.setRect(0, negativeButton.bottom() + 2, width, 17);
        thresholdSlider.setRect(0, challengesButton.bottom() + 2, half, 29);
        timeSlider.setRect(half + 2, thresholdSlider.top(), half, 29);
        list.content().setSize(width, timeSlider.bottom() + 3);
        list.setSize(width, list.height());
        list.scrollTo(list.content().camera.scroll.x, list.content().camera.scroll.y);
        updateConditionLabels();
        relayoutOpenWindows(Game.platform.getSafeInsets(PlatformSupport.INSET_BLK));
    }

    private interface TextInputListener {
        void onText(String text);
    }

    private static class ScrollableButton extends RedButton {
        ScrollableButton(String label) {
            super(label, 6);
            hotArea.blockLevel = PointerArea.NEVER_BLOCK;
        }
    }

    private void showChallenges() {
        List<String> names = new ArrayList<>(), selected = new ArrayList<>();
        for (int i = 0; i < Challenges.MASKS.length; i++) {
            String name = Messages.get(Challenges.class, Challenges.NAME_IDS[i]);
            names.add(name);
            if ((query.challenges() & Challenges.MASKS[i]) != 0) selected.add(name);
        }
        addToFront(new WndSeedSelection(text("choose_challenges"), names, selected, values -> {
            int mask = 0;
            for (int i = 0; i < names.size(); i++) if (values.contains(names.get(i))) mask |= Challenges.MASKS[i];
            if ((mask & Challenges.EXTREME_ENVIRONMENT) != 0) mask |= Challenges.HARSH_ENVIRONMENT;
            query.challenges(mask);
            updateConditionLabels();
        }));
    }

    private void updateConditionLabels() {
        challengesButton.text(text("challenges", Integer.bitCount(query.challenges())));
        baseClassButton.text(text("base_class", baseClassLabel()));
        subclassButton.text(text("select_subclass") + emphasizeSelection(summarizeSelection(query.randomSubclassConditions())));
        armorAbilityButton.text(text("select_ability") + emphasizeSelection(summarizeSelection(query.randomArmorAbilityConditions())));
        boolean seedInput = usesSeedInput();
        itemButton.text(itemInput.trim().isEmpty() ? text("item_or_seed_query")
                : seedInput ? text("seed_query", itemInput.trim()) : text("item_query", summarizeInput(itemInput)));
        if (seedInput && itemButton.reqWidth() > itemButton.width()) {
            String shortened = itemInput.trim();
            while (itemButton.reqWidth() > itemButton.width() && shortened.length() > 1) {
                shortened = shortened.substring(0, shortened.length() - 1);
                itemButton.text(text("seed_query", shortened + text("ellipsis")));
            }
        }
        queryButton.text(seedInput ? text("view_seed") : text("search"));
        int count = SeedQueryMatcher.negativeConditionWeight(query.negativeTalentConditions());
        negativeButton.text(count == 0 ? text("negative_talent_unset") : text("negative_talent_selected", count));
    }

    private boolean usesSeedInput() {
        String input = itemInput.trim();
        return input.matches("\\d+") || input.matches("(?i)[a-z]{3}-[a-z]{3}-[a-z]{3}");
    }

    private String baseClassLabel() {
        switch (query.baseClassMode()) {
            case ANY:
                return text("any_class");
            case ALL:
                return text("all_class");
            case SPECIFIC:
            default:
                return query.specificClass().title();
        }
    }

    private String summarize(List<String> values) {
        if (values == null || values.isEmpty()) {
            return text("not_selected");
        }
        if (values.size() == 1) {
            return abbreviate(values.get(0));
        }
        return text("selection_summary", abbreviate(values.get(0)), values.size());
    }

    private String summarizeSelection(List<String> values) {
        return values == null || values.isEmpty() ? "" : abbreviate(values.get(0));
    }

    private String emphasizeSelection(String value) {
        return value.isEmpty() ? value : "_" + value + "_";
    }

    private String abbreviate(String value) {
        return value.length() > 8 ? value.substring(0, 8) + "..." : value;
    }

    private String summarizeInput(String input) {
        List<String> values = splitConditions(input);
        return values.isEmpty() ? text("not_set") : summarize(values);
    }


    private ArrayList<String> splitConditions(String input) {
        ArrayList<String> values = new ArrayList<>();
        if (input == null || input.trim().isEmpty()) {
            return values;
        }
        for (String value : input.split("[\\r\\n,，、]")) {
            String trimmed = value.trim();
            if (!trimmed.isEmpty()) {
                values.add(trimmed);
            }
        }
        return values;
    }

    private void showBaseClassSelector() {
        ArrayList<String> options = new ArrayList<>();
        options.add(text("any_class"));
        options.add(text("all_class"));
        for (HeroClass heroClass : HeroRandomizer.randomModeClasses()) {
            options.add(heroClass.title());
        }
        String selected;
        switch (query.baseClassMode()) {
            case ANY:
                selected = text("any_class");
                break;
            case ALL:
                selected = text("all_class");
                break;
            case SPECIFIC:
            default:
                selected = query.specificClass().title();
                break;
        }
        addToFront(new WndSeedSelection(
                text("base_class_title"), options, java.util.Collections.singletonList(selected), true, values -> {
            if (!values.isEmpty()) {
                int index = options.indexOf(values.get(0));
                if (index == 0) {
                    query.baseClassMode(SeedQuery.BaseClassMode.ANY);
                } else if (index == 1) {
                    query.baseClassMode(SeedQuery.BaseClassMode.ALL);
                } else if (index >= 2 && index - 2 < HeroRandomizer.randomModeClasses().size()) {
                    query.baseClassMode(SeedQuery.BaseClassMode.SPECIFIC);
                    query.specificClass(HeroRandomizer.randomModeClasses().get(index - 2));
                }
                updateConditionLabels();
            }
        }));
    }

    private void showIconSelector(String title, List<WndSeedIconSelection.Entry> options, List<String> selected,
                                   java.util.function.Consumer<String> listener) {
        addToFront(new WndSeedIconSelection(title, options, selected.isEmpty() ? "" : selected.get(0), listener));
    }

    private void showTextInput(String title, String initialValue, String positiveText, TextInputListener listener) {
        WndTextInput window = new WndTextInput(
                title, text("item_input_help"), initialValue, 1000, true, positiveText, text("cancel")) {
            @Override
            public void onSelect(boolean positive, String text) {
                if (positive) {
                    listener.onText(text == null ? "" : text.trim());
                }
            }
        };
        window.boundOffsetWithMargin(2);
        addToFront(window);
    }

    private SeedQuery buildQuery() {
        SeedQuery request = query.copy();
        request.setItemConditions(usesSeedInput() ? Collections.emptyList() : splitConditions(itemInput));
        request.seedText(itemInput);
        return request;
    }


    private String validateSearchRequest(SeedQuery request) {
        return SeedFinder.validateQuery(request);
    }

    private void showFailure(String text) {
        searchWindow = new WndSeedSearch(text, () -> {});
        addToFront(searchWindow);
        searchWindow.finish(text);
    }

    private void startSearch() {
        if (thread != null && thread.isAlive()) return;
        if (usesSeedInput()) { startView(); return; }
        SeedQuery request = buildQuery();
        String error = validateSearchRequest(request);
        if (error != null) { showFailure(error); return; }
        runQuery(request, false);
    }

    private void startView() {
        if (thread != null && thread.isAlive()) return;
        SeedQuery request = buildQuery();
        request.setItemConditions(Collections.emptyList());
        if (SeedFinder.parseSeedText(request.seedText()) == null) {
            showFailure(text("invalid_seed"));
            return;
        }
        runQuery(request, true);
    }

    private void runQuery(SeedQuery request, boolean view) {
        final SeedFinder finder = new SeedFinder();
        finder.details = new SeedResult();
        activeFinder = finder;
        searchWindow = new WndSeedSearch(view ? text("viewing_seed") : text("searching_seed"),
                finder::cancel);
        addToFront(searchWindow);
        final WndSeedSearch window = searchWindow;
        thread = new Thread(() -> {
            String result;
            try {
                result = view ? finder.viewSeed(request) : finder.findSeed(request,
                        state -> Gdx.app.postRunnable(() -> window.progress(state)));
            } catch (Exception failure) {
                ShatteredPixelDungeon.reportException(failure);
                result = text("query_failed");
            }
            final String output = result;
            Gdx.app.postRunnable(() -> {
                if (window.parent != this || activeFinder != finder || !exists) return;
                if (finder.details.profiles.isEmpty() || WndSeedSearch.extractSeedCode(output) == null) {
                    window.finish(output);
                    return;
                }
                window.complete();
                addToFront(new WndSeedResult(request, finder.details, output, window.lastState, this::startSearch));
            });
        }, "seed-query-controller");
        thread.start();
    }

    @Override protected void onBackPressed() {
        if (thread != null && thread.isAlive()) return;
        ShatteredPixelDungeon.switchNoFade(TitleScene.class);
    }

    @Override public void destroy() {
        if (activeFinder != null) activeFinder.cancel();
        activeFinder = null;
        SeedFinder.findingStatus = SeedFinder.FINDING.STOP;
        super.destroy();
    }
}
