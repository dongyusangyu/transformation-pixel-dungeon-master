package com.shatteredpixel.shatteredpixeldungeon.custom.testmode;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfCleansing;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;

import java.util.ArrayList;

public class ImmortalShieldAffecter extends TestItem {
    {
        image = ItemSpriteSheet.ROUND_SHIELD;
        defaultAction = AC_SWITCH;
    }
    private static final String AC_SWITCH = "switch";
    private static final String AC_PURIFY = "purify";

    @Override
    public ArrayList<String> actions(Hero hero ) {
        ArrayList<String> actions = super.actions(hero);
        actions.add(AC_SWITCH);
        actions.add(AC_PURIFY);
        return actions;
    }

    @Override
    public void execute(Hero hero, String action ) {
        super.execute(hero, action);
        if(action.equals(AC_SWITCH)){
            if(isImmortal(hero)){
                Buff.detach(hero, ImmortalShield.class);
            }else{
                Buff.affect(hero, ImmortalShield.class);
            }
        } else if (AC_PURIFY.equals(action)) {
            // Retire an old saved blocker before using the standard cleanse toggle.
            Buff.detach(hero, Purification.class);
            if (hero.buff(PotionOfCleansing.Cleanse.class) != null) {
                Buff.detach(hero, PotionOfCleansing.Cleanse.class);
            } else {
                PotionOfCleansing.cleanse(hero, 114514f, false);
            }
        }
    }

    static void purify(Hero hero) {
        for (Buff buff : hero.buffs()) {
            if (buff.type == Buff.buffType.NEGATIVE) buff.detach();
        }
        Buff.affect(hero, Purification.class);
    }

    private boolean isImmortal(Char target){
        return target.buff(ImmortalShield.class)!=null;
    }

    public static class ImmortalShield extends Buff {
        {
            type = buffType.NEUTRAL;
            announced = false;
            revivePersists = true;
        }

        @Override
        public boolean act(){
            spend(TICK);
            return true;
        }

        @Override
        public void fx(boolean on) {
            if (on) target.sprite.add(CharSprite.State.SHIELDED);
            else target.sprite.remove(CharSprite.State.SHIELDED);
        }
    }

    public static class Purification extends Buff {
        {
            type = buffType.POSITIVE;
            revivePersists = true;
        }

        @Override
        public boolean act() {
            spend(TICK);
            return true;
        }

        @Override
        public int icon() {
            return BuffIndicator.IMMUNITY;
        }

        @Override
        public void fx(boolean on) {
            if (on) target.sprite.aura(0x00FF00, 4);
            else target.sprite.clearAura();
        }
    }
}
