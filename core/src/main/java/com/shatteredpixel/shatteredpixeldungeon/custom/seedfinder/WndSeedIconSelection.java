package com.shatteredpixel.shatteredpixeldungeon.custom.seedfinder;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroRandomizer;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.TalentIcon;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoSubclass;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Image;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.ui.Component;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** A single-choice grid that keeps the draft selection local until confirmation. */
public class WndSeedIconSelection extends Window {
    private static String text(String key, Object... args) {
        return Messages.get(WndSeedIconSelection.class, key, args);
    }
    public static final class Entry {
        public final String name;
        final Supplier<Image> icon;
        final Supplier<Window> details;

        Entry(String name, Supplier<Image> icon, Supplier<Window> details) {
            this.name = name;
            this.icon = icon;
            this.details = details;
        }
    }

    private final List<Entry> entries;
    private final String title;
    private final ArrayList<ChoiceButton> buttons = new ArrayList<>();
    private final ScrollPane pane;
    private final RenderedTextBlock selectedName;
    private final IconButton info;
    private int selectedIndex = -1;

    public WndSeedIconSelection(String title, List<Entry> entries, String selected, Consumer<String> listener) {
        this.title = title;
        this.entries = new ArrayList<>(entries);
        int w = Math.min(180, Camera.main.width - 16);
        int h = Math.min(180, Camera.main.height - 18);
        resize(w, h);
        selectedName = PixelScene.renderTextBlock(9);
        selectedName.setPos(3, 3);
        add(selectedName);
        info = new IconButton(Icons.INFO.get()) {
            @Override protected void onClick() {
                if (selectedIndex >= 0 && WndSeedIconSelection.this.parent != null) {
                    WndSeedIconSelection.this.parent.addToFront(WndSeedIconSelection.this.entries.get(selectedIndex).details.get());
                }
            }
            @Override protected String hoverText() { return text("info"); }
        };
        info.setRect(w - 23, 2, 20, 20);
        add(info);
        Component content = new Component();
        pane = new ScrollPane(content);
        add(pane);
        pane.setRect(3, 24, w - 6, h - 47);
        int columns = Math.max(1, (int) (pane.width() - 2) / 26);
        for (int i = 0; i < this.entries.size(); i++) {
            final int index = i;
            Entry entry = this.entries.get(i);
            ChoiceButton button = new ChoiceButton(entry) {
                @Override protected void onClick() { select(selectedIndex == index ? -1 : index); }
            };
            content.add(button);
            button.setRect(i % columns * 26, i / columns * 26, 24, 24);
            buttons.add(button);
            if (entry.name.equals(selected)) selectedIndex = i;
        }
        content.setSize(pane.width(), Math.max(1, (int) Math.ceil(this.entries.size() / (float) columns) * 26));
        pane.setSize(pane.width(), pane.height());
        IconButton clear = new IconButton(Icons.CLOSE.get()) {
            @Override protected void onClick() { select(-1); }
            @Override protected String hoverText() { return text("clear"); }
        };
        clear.setRect(3, h - 20, 18, 17);
        add(clear);
        RedButton confirm = new RedButton(text("confirm"), 7) {
            @Override protected void onClick() {
                String value = selectedIndex < 0 ? "" : WndSeedIconSelection.this.entries.get(selectedIndex).name;
                hide();
                listener.accept(value);
            }
        };
        confirm.setRect(23, h - 20, (w - 28) / 2f, 17);
        add(confirm);
        RedButton cancel = new RedButton(text("cancel"), 7) {
            @Override protected void onClick() { hide(); }
        };
        cancel.setRect(confirm.right() + 2, h - 20, (w - 28) / 2f, 17);
        add(cancel);
        select(selectedIndex);
    }

    @Override
    public boolean inheritsPreviousOffset() {
        return false;
    }

    @Override
    public void offset(int xOffset, int yOffset) {
        super.offset(xOffset, yOffset);
        pane.setPos(pane.left(), pane.top());
    }

    private void select(int index) {
        selectedIndex = index;
        for (int i = 0; i < buttons.size(); i++) buttons.get(i).selected(i == index);
        selectedName.text(index < 0 ? headerTitle() : headerTitle() + "_" + entries.get(index).name + "_");
        /*
        selectedName.zoom(1f);
        float zoom = 1f;
        while (selectedName.width() > info.left() - 5 && zoom > 0.55f) {
            zoom -= 0.05f;
            selectedName.zoom(zoom);
        }

         */
        selectedName.setPos(3, Math.max(2, (20 - selectedName.height()) / 2f));
        info.active = index >= 0;
        info.icon().alpha(index >= 0 ? 1f : 0.3f);
    }

    private String headerTitle() {
        return title;
    }

    private static class ChoiceButton extends RedButton {
        ChoiceButton(Entry entry) {
            super("", 7);
            icon(entry.icon.get());
            hotArea.blockLevel = PointerArea.NEVER_BLOCK;
            name = entry.name;
        }
        private final String name;
        private boolean chosen;
        @Override protected String hoverText() { return name; }
        @Override protected void onPointerUp() {
            super.onPointerUp();
            selected(chosen);
        }
        void selected(boolean value) {
            chosen = value;
            if (value) { bg.hardlight(TITLE_COLOR); icon.hardlight(TITLE_COLOR); }
            else { bg.resetColor(); icon.resetColor(); }
        }
    }

    public static List<Entry> subclasses() {
        List<Entry> entries = new ArrayList<>();
        for (HeroSubClass subClass : HeroRandomizer.randomModeSubClasses()) {
            HeroClass source = HeroClass.WARRIOR;
            for (HeroClass heroClass : HeroRandomizer.randomModeClasses()) {
                for (HeroSubClass candidate : heroClass.subClasses()) if (candidate == subClass) source = heroClass;
            }
            HeroClass owner = source;
            entries.add(new Entry(subClass.title(), () -> new HeroIcon(subClass), () -> new WndInfoSubclass(owner, subClass)));
        }
        return entries;
    }

    public static List<Entry> armorAbilities() {
        List<Entry> entries = new ArrayList<>();
        for (ArmorAbility ability : HeroRandomizer.randomModeArmorAbilities()) {
            HeroClass source = HeroClass.WARRIOR;
            for (HeroClass heroClass : HeroRandomizer.randomModeClasses()) {
                for (ArmorAbility candidate : heroClass.armorAbilities()) if (candidate.getClass() == ability.getClass()) source = heroClass;
            }
            HeroClass owner = source;
            entries.add(new Entry(ability.name(), () -> new HeroIcon(ability), () -> new WndInfoArmorAbility(owner, ability)));
        }
        return entries;
    }

    public static List<Entry> negativeTalents() {
        List<Entry> entries = new ArrayList<>();
        for (Talent talent : Talent.currentNegativeTalentPool()) {
            entries.add(new Entry(talent.title(), () -> new TalentIcon(talent),
                    () -> new WndTitledMessage(new TalentIcon(talent), talent.title(), talent.desc(false))));
        }
        return entries;
    }
}
