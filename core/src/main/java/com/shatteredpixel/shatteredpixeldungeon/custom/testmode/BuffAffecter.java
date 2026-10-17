package com.shatteredpixel.shatteredpixeldungeon.custom.testmode;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.custom.messages.M;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.utils.Bundle;
import java.util.ArrayList;

public class BuffAffecter extends TestItem {
    public static final String AC_APPLY = "APPLY", AC_SETTINGS = "SETTINGS", AC_INSPECT = "INSPECT";
    BuffEffectConfig config;
    boolean continuous;
    private int sourceId;
    private Level sourceLevel;
    {
        image = ItemSpriteSheet.STONE_ENCHANT;
        defaultAction = AC_APPLY;
    }
    static String text(String key, Object... args) { return M.L(BuffAffecter.class,key,args); }
    @Override public ArrayList<String> actions(Hero hero) {
        ArrayList<String> actions = super.actions(hero);
        actions.add(AC_APPLY); actions.add(AC_SETTINGS); actions.add(AC_INSPECT);
        return actions;
    }
    @Override public String actionName(String action, Hero hero) {
        if (AC_APPLY.equals(action)) return text("ac_apply");
        if (AC_SETTINGS.equals(action)) return text("ac_settings");
        if (AC_INSPECT.equals(action)) return text("ac_inspect");
        return super.actionName(action,hero);
    }
    @Override public void execute(Hero hero, String action) {
        super.execute(hero,action);
        if (AC_SETTINGS.equals(action)) GameScene.show(new WndBuffAffecter(this));
        else if (AC_INSPECT.equals(action)) selectTarget(true);
        else if (AC_APPLY.equals(action)) {
            if (!BuffEffectSupport.valid(config)) GameScene.show(new WndBuffAffecter(this));
            else selectTarget(false);
        }
    }
    Char source() {
        if (sourceId < 0) return null;
        if (sourceId == 0) return Dungeon.hero;
        Actor actor = Actor.findById(sourceId);
        return sourceLevel == Dungeon.level && actor instanceof Char && current((Char)actor)
                ? (Char)actor : null;
    }
    void source(Char source) {
        sourceId = source == Dungeon.hero ? 0 : source.id();
        sourceLevel = Dungeon.level;
    }
    static boolean current(Char target) {
        return target != null && target.isAlive() && Dungeon.level != null
                && target.pos >= 0 && target.pos < Dungeon.level.length() && Actor.findChar(target.pos) == target;
    }
    static boolean interactive(Level level, Hero hero) {
        return Dungeon.level == level && Dungeon.hero == hero && hero != null && hero.isAlive() && hero.ready;
    }
    void selectTarget(final boolean inspect) {
        final Level level = Dungeon.level;
        final Hero hero = Dungeon.hero;
        final BuffEffectConfig selected = config == null ? null : config.copy();
        GameScene.selectCell(new CellSelector.Listener() {
            @Override public String prompt() { return text(inspect ? "prompt_inspect" : "prompt_target"); }
            @Override public void onSelect(Integer cell) {
                if (cell == null) return;
                if (!interactive(level,hero) || cell < 0 || cell >= level.length()) { GLog.w(text("invalid_target")); return; }
                Char target = Actor.findChar(cell);
                if (!current(target)) { GLog.w(text("invalid_target")); return; }
                if (inspect) { GameScene.show(new WndBuffAffecter.Target(BuffAffecter.this,target)); return; }
                String rejection = BuffEffectSupport.rejection(selected,target,source());
                if (rejection != null) { GLog.w(text(rejection)); return; }
                if (BuffEffectSupport.spec(selected.typeName).risky) {
                    GameScene.show(new WndOptions(text("confirm_title"),text("confirm_risk"),text("apply"),text("cancel")) {
                        @Override protected void onSelect(int index) {
                            if (index == 0) apply(selected,target,level,hero,cell);
                        }
                    });
                } else apply(selected,target,level,hero,cell);
            }
        });
    }
    private void apply(BuffEffectConfig selected, Char target, Level level, Hero hero, int cell) {
        if (!interactive(level,hero) || !current(target) || target.pos != cell) { GLog.w(text("invalid_target")); return; }
        BuffEffectSupport.Result result = BuffEffectSupport.apply(selected,target,source());
        if (!result.success()) { GLog.w(text(result.reason)); return; }
        GLog.p(text("applied",result.buff.name(),target.name()));
        GameScene.show(new WndBuffAffecter.Target(this,target));
    }
    @Override public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        if (config != null) config.storeInBundle(bundle);
        bundle.put("buff_tool_continuous",continuous);
        bundle.put("buff_tool_source_reselect",sourceId != 0);
    }
    @Override public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        config = BuffEffectConfig.restoreFromBundle(bundle);
        continuous = bundle.getBoolean("buff_tool_continuous");
        sourceId = bundle.getBoolean("buff_tool_source_reselect") ? -1 : 0;
        sourceLevel = null;
    }
}
