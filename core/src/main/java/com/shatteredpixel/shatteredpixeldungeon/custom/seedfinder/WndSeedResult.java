package com.shatteredpixel.shatteredpixeldungeon.custom.seedfinder;

import com.badlogic.gdx.Gdx;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.items.ContentContainers;
import com.shatteredpixel.shatteredpixeldungeon.items.GenerationPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.*;
import com.shatteredpixel.shatteredpixeldungeon.utils.DungeonSeed;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.noosa.Image;
import com.watabou.noosa.Game;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.PlatformSupport;
import com.watabou.utils.RectF;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

final class WndSeedResult extends Window {
    private static final int SUMMARY = 0, CHECK = 1, ITEMS = 2, MAP = 3;
    private static final String[] TABS = {"summary", "check", "items", "map"};
    private final SeedQuery query;
    private final SeedResult result;
    private final SeedFinder.SearchState stats;
    private final String report;
    private final Runnable retry;
    private final String code;
    private final List<HeroClass> heroes;
    private final Set<Integer> expanded = new HashSet<>();
    private final float[] scroll = new float[MAP];
    private final boolean[] layers = {true, true, true, false};
    private final Map<Class<?>, int[]> icons = new HashMap<>();
    private final Map<Integer, SeedMap> cache = new LinkedHashMap<Integer, SeedMap>(5, .75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<Integer, SeedMap> entry) { return size() > 4; }
    };
    private Component page;
    private ScrollPane pane;
    private int hero, tab, depth = 1;
    private boolean onlyHits;
    private SeedResult.Reward target;
    private float top;
    private final List<Consumer<Float>> actions = new ArrayList<>();
    private final List<Float> ends = new ArrayList<>();

    static String msg(String key, Object... args) {
        return Messages.get(WndSeedResult.class, key, args);
    }

    WndSeedResult(SeedQuery query, SeedResult result, String report, SeedFinder.SearchState stats, Runnable retry) {
        this.query = query;
        this.result = result;
        this.stats = stats;
        this.report = report;
        this.retry = retry;
        heroes = new ArrayList<>(result.profiles.keySet());
        code = DungeonSeed.convertToCode(result.seed);
        tab = SUMMARY;
        resetProfile();
        onSafeInsetsChanged(Game.platform.getSafeInsets(PlatformSupport.INSET_BLK));
    }

    private SeedResult.Profile profile() { return result.profiles.get(heroes.get(hero)); }

    private void resetProfile() {
        depth = 1;
        target = null;
        expanded.clear();
        onlyHits = false;
        Arrays.fill(scroll, 0);
        int[] hits = profile().hits;
        for (int i = 0; i < hits.length; i++) if (hits[i] > 0) {
            depth = i + 1;
            break;
        }
        expanded.add(depth);
    }

    @Override public boolean inheritsPreviousOffset() { return false; }

    @Override public void onSafeInsetsChanged(RectF insets) {
        super.onSafeInsetsChanged(insets);
        if (heroes == null) return;
        remember();
        resize(Math.min(340, (int)((Game.width - insets.left - insets.right) / camera.zoom) - 16),
                Math.min(360, (int)((Game.height - insets.top - insets.bottom) / camera.zoom) - 18));
        renderPage();
    }

    @Override public void offset(int dx, int dy) {
        super.offset(dx, dy);
        if (pane != null) pane.setPos(pane.left(), pane.top());
    }

    static RedButton button(Component parent, String title, float x, float y, float w, Runnable click) {
        RedButton b = new RedButton(title, 6) {
            @Override protected void onClick() { click.run(); }
        };
        parent.add(b);
        b.setRect(x, y, w, 16);
        return b;
    }

    private void remember() {
        if (tab != MAP && pane != null) scroll[tab] = pane.content().camera.scroll.y;
    }

    private void change(int next) {
        remember();
        tab = next;
        renderPage();
    }

    private void renderPage() {
        if (page != null) {
            erase(page);
            page.destroy();
        }
        page = new Component();
        add(page);
        pane = null;
        float hw = (width - 5) / 2f;
        RedButton copy = new RedButton(code, 7) {
            @Override protected void onClick() {
                Gdx.app.getClipboard().setContents(code);
                text(msg("copied"));
            }
        };
        page.add(copy);
        copy.icon(Icons.COPY.get());
        copy.setRect(2, 1, hw, 17);
        String label = heroes.get(hero).title() + (result.score < 0 ? "" : " " + result.score + "%");
        RedButton select = button(page, label, hw + 3, 1, hw, () -> {
            if (heroes.size() == 1) return;
            List<String> names = new ArrayList<>();
            for (HeroClass type : heroes) names.add(type.title());
            parent.addToFront(new WndSeedSelection(msg("hero"), names,
                    Collections.singletonList(names.get(hero)), true, chosen -> {
                if (chosen.isEmpty()) return;
                hero = names.indexOf(chosen.get(0));
                resetProfile();
                renderPage();
            }));
        });
        select.icon(heroes.size() == 1 ? Icons.get(heroes.get(hero)) : Icons.SHUFFLE.get());
        int last = query.floorLimit() == 0 ? CHECK : MAP;
        boolean check = result.score >= 0 || !profile().matches.isEmpty()
                || SeedQueryMatcher.negativeConditionWeight(query.negativeTalentConditions()) > 0
                || !query.randomSubclassConditions().isEmpty() || !query.randomArmorAbilityConditions().isEmpty();
        float tw = (width - 3f) / (last + (check ? 1 : 0));
        int pos = 0;
        for (int i = SUMMARY; i <= last; i++) {
            if (i == CHECK && !check) continue;
            int next = i;
            RedButton b = button(page, msg(TABS[i]), 2 + pos++ * tw, 20, tw - 1, () -> change(next));
            if (tab == i) b.textColor(TITLE_COLOR);
        }
        float bw = (width - 3f) / (result.score < 0 ? 2 : 3);
        button(page, msg("report"), 2, height - 17, bw - 1, this::showReport);
        button(page, msg("edit"), 2 + bw, height - 17, bw - 1, this::hide);
        if (result.score >= 0) button(page, msg("again"), 2 + bw*2, height - 17, bw - 1, () -> {
            hide();
            retry.run();
        });
        if (tab == MAP) {
            SeedMapPane map = new SeedMapPane(query, result.seed, heroes.get(hero), profile(), depth, target,
                    cache, layers, this::move, this::jump, this::locateList);
            page.add(map);
            map.open(width, height);
            pane = map.pane;
            return;
        }
        int listTop = 38;
        if (tab == ITEMS) {
            button(page, msg("jump", depth), 2, listTop, hw, this::jump);
            button(page, msg(onlyHits ? "all" : "hits"), hw + 3, listTop, hw, () -> {
                onlyHits = !onlyHits;
                scroll[ITEMS] = 0;
                renderPage();
            }).enable(!query.itemConditions().isEmpty());
            listTop += 18;
        }
        top = 0;
        actions.clear();
        ends.clear();
        pane = new ScrollPane(new Component()) {
            @Override public void onClick(float x, float y) {
                for (int i = 0; i < ends.size(); i++) if (y < ends.get(i)) {
                    if (actions.get(i) != null) actions.get(i).accept(x);
                    break;
                }
            }
        };
        page.add(pane);
        if (tab == SUMMARY) summary();
        else if (tab == CHECK) conditions();
        else items();
        pane.content().setSize(width - 4, Math.max(top, height - listTop - 20));
        pane.setRect(2, listTop, width - 4, height - listTop - 20);
        pane.scrollTo(0, scroll[tab]);
    }

    private void row(String text, int color, Image icon, Runnable action) {
        int inset = icon == null ? 3 : 20;
        RenderedTextBlock body = PixelScene.renderTextBlock(text, 6);
        body.maxWidth(width - inset - 12);
        float h = Math.max(icon == null ? 14 : 18, body.height() + 6);
        ColorBlock bg = new ColorBlock(width - 7, h - 1, icon == null ? 0x33201D25 : 0x884E4758);
        bg.y = top;
        pane.content().add(bg);
        body.setPos(inset, top + (h - body.height())/2);
        if (color != WHITE) body.hardlight(color);
        pane.content().add(body);
        if (icon != null) {
            icon.x = 2 + (16-icon.width())/2;
            icon.y = top + (h - icon.height())/2;
            pane.content().add(icon);
        }
        top += h;
        ends.add(top);
        actions.add(action == null ? null : x -> action.run());
    }

    // Draw from the same profile as the text report. Preview constructors must
    // not advance the game's random stream or inherit an unrelated run's colours.
    private int[] itemIcon(Class<?> type) {
        return icons.computeIfAbsent(type, key -> {
            Random.pushGenerator(0L);
            try {
                Item item = (Item) Reflection.newInstance(key);
                if (item == null) return new int[]{ItemSpriteSheet.SOMETHING, -1};
                int image = item.image, badge = item.icon;
                if (item instanceof Wand) {
                    if (query.randomMode()) {
                        image = ItemSpriteSheet.WAND_HOLDER;
                        badge = Wand.randomModeIconForClass(key);
                    } else badge = -1;
                } else if (badge >= 0) {
                    if (item instanceof Ring) image = ItemSpriteSheet.RING_HOLDER;
                    if (item instanceof Potion) image = ItemSpriteSheet.POTION_HOLDER;
                    if (item instanceof Scroll) image = ItemSpriteSheet.SCROLL_HOLDER;
                }
                return new int[]{image, badge};
            } finally {
                Random.popGenerator();
            }
        });
    }

    private void rewardRow(SeedResult.Reward reward, String text) {
        int[] icon = itemIcon(reward.type);
        float y = top;
        row(text, reward.hit ? TITLE_COLOR : reward == target ? 0x70EFFF : WHITE,
                new ItemSprite(icon[0]), () -> locateMap(reward));
        badge(pane.content(), icon, y);
    }

    private static void badge(Component content, int[] icon, float y) {
        if (icon[1] >= 0) {
            Image badge = new Image(Assets.Sprites.ITEM_ICONS);
            badge.frame(ItemSpriteSheet.Icons.film.get(icon[1]));
            badge.x = 18 - badge.width();
            badge.y = y + 1;
            content.add(badge);
        }
    }

    private void showReport() {
        WndSeedSearch text = new WndSeedSearch("", () -> {});
        parent.addToFront(text);
        text.lastState = stats;
        text.finish(report, this);
    }

    float drawReport(Component content, int width, String text) {
        float y = 3;
        for (String line : text.split("\n")) {
            if (line.isEmpty()) {
                y += 5;
                continue;
            }
            Class<?> type = result.reportIcons.get(line);
            RenderedTextBlock label = PixelScene.renderTextBlock(type == null ? line : line.substring(2), 6);
            int inset = type == null ? 3 : 20;
            label.maxWidth(width - inset);
            float h = Math.max(type == null ? 9 : 18, label.height() + 3);
            if (type != null) {
                int[] icon = itemIcon(type);
                Image sprite = new ItemSprite(icon[0]);
                sprite.x = 2 + (16 - sprite.width())/2;
                sprite.y = y + (h - sprite.height())/2;
                content.add(sprite);
                badge(content, icon, y);
            }
            label.setPos(inset, y + (h - label.height())/2);
            content.add(label);
            y += h;
        }
        return y;
    }

    private void summary() {
        SeedResult.Profile p = profile();
        if (stats != null) row(msg("stats", stats.searched, stats.elapsedMillis / 1000f), WHITE, null, null);
        if (report.startsWith(Messages.get(SeedFinder.class, "cancelled_best")))
            row(Messages.get(SeedFinder.class, "cancelled_best"), TITLE_COLOR, null, null);
        if (!p.matches.isEmpty()) {
            Set<String> route = new HashSet<>();
            int found = 0;
            for (Set<String> ids : p.matches) if (!ids.isEmpty()) {
                route.addAll(ids);
                found++;
            }
            row(msg("locations", found, p.matches.size()), TITLE_COLOR, Icons.CHECKED.get(), () -> change(CHECK));
            for (List<SeedResult.Reward> floor : p.rows) {
                for (SeedResult.Reward r : floor) if (route.remove(r.id))
                    rewardRow(r, msg("location", r.depth, r.title, origin(r)));
            }
            for (int i = 0; i < p.matches.size(); i++) if (p.matches.get(i).isEmpty())
                row(query.itemConditions().get(i) + "  " + msg("missing"), 0xBBBBBB, Icons.UNCHECKED.get(), () -> change(CHECK));
        }

        SeedResult.Overview overview = p.overview;
        List<String> requested = query.negativeTalentConditions();
        int n = SeedQueryMatcher.negativeConditionWeight(requested);
        row(n > 0 ? msg("negative", p.negatives, n) : Messages.get(SeedFinder.class, "talent"), TITLE_COLOR, null, null);
        List<WndSeedIconSelection.Entry> negatives = new ArrayList<>();
        BitSet highlighted = new BitSet();
        for (int i = 0; i < overview.negatives.size(); i++) {
            Talent talent = overview.negatives.get(i);
            negatives.add(talentEntry(talent));
            List<String> slot = SeedFinder.negativeSlot(requested, i);
            if (!slot.isEmpty() && SeedQueryMatcher.matchesSelected(Collections.singletonList(talent.title()), slot, false))
                highlighted.set(i);
        }
        grid(negatives, highlighted, false, true);
        if (overview.options.randomMode) {
            Map<String, String> options = new LinkedHashMap<>();
            for (HeroSubClass sub : overview.options.subClasses) options.put(sub.title(), sub.name());
            options("random_subclasses", options, WndSeedIconSelection.subclasses(), query.randomSubclassConditions());
            options.clear();
            for (String name : overview.options.armorAbilities)
                options.put(SeedFinder.randomArmorAbilityName(name), SeedFinder.simpleClassName(name));
            options("random_armor_abilities", options, WndSeedIconSelection.armorAbilities(), query.randomArmorAbilityConditions());
        }
        order("artifact_generation_order", overview.artifacts);
        order("trinket_generation_order", overview.trinkets);
        if (overview.options.randomMode) for (int tier = 1; tier <= Talent.MAX_TALENT_TIERS; tier++) {
            List<WndSeedIconSelection.Entry> talents = new ArrayList<>();
            for (Talent talent : overview.options.classTalents(tier)) talents.add(talentEntry(talent));
            if (talents.isEmpty()) continue;
            row(Messages.get(SeedFinder.class, "random_talent_tier") + tier, TITLE_COLOR, null, null);
            grid(talents, new BitSet(), false, false);
        }
    }

    private WndSeedIconSelection.Entry talentEntry(Talent t) {
        return new WndSeedIconSelection.Entry(t.title(), () -> new TalentIcon(t),
                () -> new WndTitledMessage(new TalentIcon(t), t.title(), t.desc(false)));
    }

    private void options(String key, Map<String, String> names, List<WndSeedIconSelection.Entry> pool, List<String> wanted) {
        if (names.isEmpty()) return;
        List<WndSeedIconSelection.Entry> entries = new ArrayList<>();
        BitSet highlighted = new BitSet();
        for (String name : names.keySet()) for (WndSeedIconSelection.Entry entry : pool) {
            if (!entry.name.equals(name)) continue;
            if (!wanted.isEmpty() && SeedQueryMatcher.matchesSelected(Arrays.asList(name, names.get(name)), wanted, false))
                highlighted.set(entries.size());
            entries.add(entry);
            break;
        }
        row(Messages.get(SeedFinder.class, key), TITLE_COLOR, null, null);
        grid(entries, highlighted, false, false);
    }

    private void order(String key, List<Class<?>> types) {
        row(Messages.get(SeedFinder.class, key), TITLE_COLOR, null, null);
        List<WndSeedIconSelection.Entry> entries = new ArrayList<>();
        for (Class<?> type : types) {
            String name = Messages.get(type, "name");
            int id = itemIcon(type)[0];
            entries.add(new WndSeedIconSelection.Entry(name, () -> new ItemSprite(id),
                    () -> new WndTitledMessage(new ItemSprite(id), name, Messages.get(type, "desc"))));
        }
        grid(entries, new BitSet(), true, false);
    }

    // One hit area per row: scroll gestures stay with the pane, not a grid of buttons.
    private void grid(List<WndSeedIconSelection.Entry> entries, BitSet highlighted, boolean numbered, boolean pairs) {
        int columns = Math.max(2, (width - 7) / (numbered ? 24 : 19));
        if (numbered) columns = Math.min(11, columns);
        if (pairs) columns = Math.min(8, columns - columns % 2);
        int step = Math.min(32, (width - 7) / columns);
        for (int i = 0; i < entries.size(); i += columns) {
            int start = i, count = Math.min(columns, entries.size() - i);
            for (int j = 0; j < count; j++) {
                int index = start + j;
                int x = j * step;
                int gap = pairs && j % 2 == 1 ? 3 : 1;
                ColorBlock tile = new ColorBlock(step-gap, 20, highlighted.get(index) ? 0xFFAB8031
                        : pairs && j % 4 < 2 ? 0xFF534B62 : 0xFF302C36);
                tile.x = x;
                tile.y = top;
                pane.content().add(tile);
                Image image = entries.get(index).icon.get();
                image.x = x + (int)((step - gap - image.width() + (numbered ? 5 : 0))/2);
                image.y = top + (int)((20-image.height())/2);
                pane.content().add(image);
                if (numbered) {
                    RenderedTextBlock number = PixelScene.renderTextBlock(Integer.toString(index+1), 5);
                    number.setPos(x + 1, top + 1);
                    pane.content().add(number);
                }
            }
            top += 21;
            ends.add(top);
            actions.add(x -> {
                int col = (int)(x / step);
                if (x >= 0 && col < count) parent.addToFront(entries.get(start + col).details.get());
            });
        }
    }

    private static String labels(List<String> selected) {
        StringBuilder text = new StringBuilder();
        for (String name : selected) {
            if (name.isEmpty() || "**".equals(name)) continue;
            if (text.length() > 0) text.append(" / ");
            text.append(name);
        }
        return text.toString();
    }

    private void conditions() {
        SeedResult.Profile p = profile();
        if (stats != null) row(msg("stats", stats.searched, stats.elapsedMillis / 1000f), WHITE, null, null);
        if (report.startsWith(Messages.get(SeedFinder.class, "cancelled_best")))
            row(Messages.get(SeedFinder.class, "cancelled_best"), TITLE_COLOR, null, null);
        List<String> challenges = new ArrayList<>();
        for (int i = 0; i < Challenges.MASKS.length; i++) if ((query.challenges() & Challenges.MASKS[i]) != 0)
            challenges.add(Messages.get(Challenges.class, Challenges.NAME_IDS[i]));
        if (!challenges.isEmpty()) row(labels(challenges), WHITE, Icons.CHALLENGE_COLOR.get(), null);
        for (int i = 0; i < p.matches.size(); i++) {
            String name = query.itemConditions().get(i);
            Set<String> sources = p.matches.get(i);
            if (sources.isEmpty()) row(name + "  " + msg("missing"), 0xBBBBBB, Icons.UNCHECKED.get(), null);
            else {
                row(name, TITLE_COLOR, Icons.CHECKED.get(), null);
                for (String id : sources) {
                    SeedResult.Reward reward = p.lookup.get(id);
                    if (reward != null) rewardRow(reward, msg("location", reward.depth, reward.title, origin(reward)));
                }
            }
        }
        int n = SeedQueryMatcher.negativeConditionWeight(query.negativeTalentConditions());
        if (n > 0) row(msg("negative", p.negatives, n) + "  " + labels(query.negativeTalentConditions()),
                WHITE, Icons.TALENT.get(), null);
        int r = SeedQueryMatcher.selectedConditionWeight(query.randomSubclassConditions(), query.requireAllRandomOptions())
                + SeedQueryMatcher.selectedConditionWeight(query.randomArmorAbilityConditions(), query.requireAllRandomOptions());
        if (r > 0) row(msg("random", p.random, r) + "  " + labels(query.randomSubclassConditions())
                + " " + labels(query.randomArmorAbilityConditions()), WHITE, Icons.SHUFFLE.get(), null);
    }

    static String origin(SeedResult.Reward r) {
        String kind = msg(r.source.kind.name().toLowerCase(Locale.ROOT));
        containers: for (ContentContainers.Carrier carrier : r.source.containers) {
            if (carrier.form == ContentContainers.Form.HEAP) continue;
            for (GenerationPlan.Drop drop : carrier.inventory.rewards) {
                if (!r.id.equals(drop.sourceId)) continue;
                kind = carrier.form.mimicType != null ? msg("mimic")
                        : Messages.get(Heap.class, carrier.form.name().toLowerCase(Locale.ROOT));
                break containers;
            }
        }
        return (r.cursed ? Messages.get(SeedFinder.class, "cursed") + " / " : "")
                + kind + (r.conditional ? msg("conditional") : r.option ? msg("option") : "");
    }

    private void items() {
        SeedResult.Profile p = profile();
        for (int i = 0; i < p.rows.size(); i++) {
            if (onlyHits && p.hits[i] == 0) continue;
            int floor = i + 1;
            Level.Feeling feeling = p.floors.get(i).feeling;
            String heading = (expanded.contains(floor) ? "- " : "+ ") + msg("floor", floor, p.rows.get(i).size())
                    + (feeling == Level.Feeling.NONE ? "" : "  " + feeling.title())
                    + (p.hits[i] > 0 ? "  " + msg("found", p.hits[i]) : "");
            if (floor == depth && target == null && expanded.contains(depth) && scroll[ITEMS] < 0) scroll[ITEMS] = top;
            row(heading, p.hits[i] > 0 ? TITLE_COLOR : WHITE, Icons.get(feeling), () -> {
                remember();
                depth = floor;
                target = null;
                if (!expanded.remove(floor)) expanded.add(floor);
                renderPage();
            });
            if (!expanded.contains(floor) && !onlyHits) continue;
            for (SeedResult.Reward r : p.rows.get(i)) {
                if (onlyHits && !r.hit) continue;
                if (r == target && scroll[ITEMS] < 0) scroll[ITEMS] = Math.max(0, top - 18);
                rewardRow(r, (r == target ? "> " : "") + r.title + "   " + origin(r));
            }
        }
        if (ends.isEmpty()) row(msg("missing"), WHITE, null, null);
    }

    private void locateMap(SeedResult.Reward reward) {
        target = reward;
        depth = reward.depth;
        change(MAP);
    }

    private void locateList(SeedResult.Reward reward) {
        target = reward;
        depth = reward.depth;
        expanded.add(depth);
        onlyHits = false;
        scroll[ITEMS] = -1;
        change(ITEMS);
    }

    private void move(int floor) {
        depth = floor;
        target = null;
        if (tab == ITEMS) {
            expanded.add(depth);
            onlyHits = false;
            scroll[ITEMS] = -1;
        }
        renderPage();
    }

    private void jump() {
        parent.addToFront(new Floors(profile(), depth, this::move));
    }

    private static final class Floors extends Window {
        Floors(SeedResult.Profile profile, int current, IntConsumer select) {
            resize(130, 18 * ((profile.rows.size() + 4) / 5) + 5);
            Component grid = new Component();
            add(grid);
            for (int i = 0; i < profile.rows.size(); i++) {
                int f = i + 1;
                RedButton b = button(grid, (current == f ? ">" : "") + f, 1+i%5*26, 3+i/5*18, 24, () -> {
                    hide();
                    select.accept(f);
                });
                if (profile.hits[i] > 0) b.textColor(TITLE_COLOR);
            }
        }
    }
}
