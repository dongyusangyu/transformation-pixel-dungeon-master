package com.shatteredpixel.shatteredpixeldungeon.custom.dict;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

/** Separate searchable dictionary tool. DictBook remains the legacy fallback. */
public class IndexedDictBook extends DictBook {

    public static final String AC_READ = "read";
    public static final DictionaryIndex.History HISTORY = new DictionaryIndex.History();

    {
        image = ItemSpriteSheet.GUIDE_PAGE;
        defaultAction = AC_READ;
        unique = true;
    }

    @Override
    public String name() {
        return Messages.get(IndexedDictBook.class, "name");
    }

    @Override
    public String desc() {
        return Messages.get(IndexedDictBook.class, "desc");
    }

    @Override
    public ArrayList<String> actions(Hero hero) {
        ArrayList<String> result = super.actions(hero);
        if (!result.contains(AC_READ)) {
            result.add(AC_READ);
        }
        return result;
    }

    @Override
    public void execute(Hero hero, String action) {
        if (AC_READ.equals(action)) {
            GameScene.show(new WndDictionaryIndex());
        } else {
            super.execute(hero, action);
        }
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        HISTORY.store(bundle);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        HISTORY.restore(bundle);
    }
}
