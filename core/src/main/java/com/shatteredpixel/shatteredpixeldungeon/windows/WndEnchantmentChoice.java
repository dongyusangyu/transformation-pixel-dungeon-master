package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.Enchanting;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfKing;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfEnchantment;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfEnchantment;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

import java.util.Arrays;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class WndEnchantmentChoice extends WndOptions {
    private final Choice choice;

    public static WndEnchantmentChoice weapon(Hero user, Item target, ScrollOfEnchantment scroll,
                                               Weapon.Enchantment[] effects, Consumer<Weapon.Enchantment> apply) {
        Candidate[] candidates = Arrays.stream(effects).map(effect ->
                new Candidate(effect::name, effect::desc, () -> apply.accept(effect))).toArray(Candidate[]::new);
        return new WndEnchantmentChoice(new Choice(user, target, scroll, true, candidates));
    }

    public static WndEnchantmentChoice glyph(Hero user, Item target, ScrollOfEnchantment scroll,
                                              Armor.Glyph[] effects, Consumer<Armor.Glyph> apply) {
        Candidate[] candidates = Arrays.stream(effects).map(effect ->
                new Candidate(effect::name, effect::desc, () -> apply.accept(effect))).toArray(Candidate[]::new);
        return new WndEnchantmentChoice(new Choice(user, target, scroll, false, candidates));
    }

    private WndEnchantmentChoice(Choice choice) {
        super(new ItemSprite(choice.display), Messages.titleCase(choice.display.name()),
                Messages.get(ScrollOfEnchantment.class, choice.promptKey), choice.labels());
        this.choice = choice;
        shareSceneRestoreIdentity(choice);
        for (int i = 0; i < choice.candidates.length; i++) setOptionEnabled(i, choice.allowed(i));
    }

    @Override
    public Callable<? extends Window> sceneRestoreFactory() {
        Choice pending = choice;
        return () -> pending.current() ? new WndEnchantmentChoice(pending) : null;
    }

    @Override
    protected boolean optionCurrent(int index) {
        if (!choice.current()) return false;
        return index == choice.candidates.length && choice.scroll != null
                || choice.targetCurrent() && choice.allowed(index);
    }

    @Override
    protected boolean hasInfo(int index) {
        // All native sources supply three candidates, followed by an optional abandon button.
        return index < 3;
    }

    @Override
    protected String optionInfoControlId(int index) {
        return "selection.enchant.info." + index;
    }

    @Override
    protected boolean infoCurrent(int index) {
        return choice.targetCurrent();
    }

    @Override
    protected void onInfo(int index) {
        GameScene.show(new Detail(choice, index));
    }

    @Override
    protected void onSelect(int index) {
        if (index == choice.candidates.length) {
            GameScene.show(new ConfirmAbandon(choice));
        } else {
            choice.apply(index);
        }
    }

    @Override
    public boolean agentMinCliCanCancel() {
        return !choice.targetCurrent();
    }

    @Override
    public void onBackPressed() {
        if (agentMinCliCanCancel()) hide();
    }

    private static final class ConfirmAbandon extends WndOptions {
        private final Choice choice;

        ConfirmAbandon(Choice choice) {
            super(new ItemSprite(choice.display), Messages.titleCase(choice.display.name()),
                    Messages.get(ScrollOfEnchantment.class, "cancel_warn"),
                    Messages.get(ScrollOfEnchantment.class, "cancel_warn_yes"),
                    Messages.get(ScrollOfEnchantment.class, "cancel_warn_no"));
            this.choice = choice;
            shareSceneRestoreIdentity(choice);
        }

        @Override
        protected boolean optionCurrent(int index) {
            return index == 0 || choice.targetCurrent();
        }

        @Override
        protected void onSelect(int index) {
            if (index == 1) GameScene.show(new WndEnchantmentChoice(choice));
        }

        @Override
        public void onBackPressed() {}

        @Override
        public Callable<? extends Window> sceneRestoreFactory() {
            Choice pending = choice;
            return () -> pending.current() ? new ConfirmAbandon(pending) : null;
        }
    }

    public static final class Detail extends WndTitledMessage {
        private final Choice choice;
        private final int index;

        private Detail(Choice choice, int index) {
            super(Icons.get(Icons.INFO), Messages.titleCase(choice.candidates[index].name.get()),
                    choice.candidates[index].description.get());
            this.choice = choice;
            this.index = index;
            shareSceneRestoreIdentity(choice);
        }

        public ScrollPane agentMinCliScrollPane() {
            return sp;
        }

        @Override
        public Callable<? extends Window> sceneRestoreFactory() {
            Choice pending = choice;
            int candidate = index;
            return () -> pending.targetCurrent() ? new Detail(pending, candidate) : null;
        }
    }

    private static final class Choice {
        final Hero user;
        final Level level = Dungeon.level;
        final Item target;
        final Item display;
        final ScrollOfEnchantment scroll;
        final String promptKey;
        final String resultKey;
        final Candidate[] candidates;

        Choice(Hero user, Item target, ScrollOfEnchantment scroll, boolean weapon, Candidate[] candidates) {
            this.user = user;
            this.target = target;
            this.scroll = scroll;
            this.display = scroll != null ? new ScrollOfEnchantment() : new StoneOfEnchantment();
            this.resultKey = target instanceof RingOfKing ? "ring" : weapon ? "weapon" : "armor";
            this.promptKey = target instanceof RingOfKing ? (weapon ? "ring1" : "ring2") : resultKey;
            this.candidates = candidates;
        }

        String[] labels() {
            String[] options = new String[candidates.length + (scroll == null ? 0 : 1)];
            for (int i = 0; i < candidates.length; i++) options[i] = candidates[i].name.get();
            if (scroll != null) options[candidates.length] = Messages.get(ScrollOfEnchantment.class, "cancel");
            return options;
        }

        boolean current() {
            return Dungeon.level == level && Dungeon.hero == user && user.isAlive();
        }

        boolean targetCurrent() {
            return current() && user.belongings.contains(target);
        }

        boolean allowed(int index) {
            if (index < 0 || index >= candidates.length) return false;
            if (scroll != null || index == 0) return true;
            int points = user.pointsInTalent(Talent.STR_RUNE);
            return points > 2 || points == index;
        }

        void apply(int index) {
            candidates[index].apply.run();
            GLog.p(Messages.get(StoneOfEnchantment.class, resultKey));
            if (scroll != null) {
                scroll.readAnimation(user);
                Sample.INSTANCE.play(Assets.Sounds.READ);
                Enchanting.show(user, target);
                if (target instanceof RingOfKing) spark();
            } else {
                spark();
                Enchanting.show(user, target);
            }
        }

        private void spark() {
            user.sprite.emitter().start(Speck.factory(Speck.LIGHT), 0.1f, 5);
        }
    }

    private static final class Candidate {
        final Supplier<String> name;
        final Supplier<String> description;
        final Runnable apply;

        Candidate(Supplier<String> name, Supplier<String> description, Runnable apply) {
            this.name = name;
            this.description = description;
            this.apply = apply;
        }
    }
}
