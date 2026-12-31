package com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HolyTome;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;

public class Revelation  extends ClericSpell {

    public static Revelation INSTANCE = new Revelation();

    @Override
    public int icon() {
        return HeroIcon.REVELATION;
    }

    private int duration(Hero hero) {
        return 5 * hero.pointsInTalent(Talent.REVELATION);
    }

    @Override
    public String desc() {
        return Messages.get(this, "desc", duration(hero)) + "\n\n" + Messages.get(this, "charge_cost", (int)chargeUse(hero));
    }

    @Override
    public float chargeUse(Hero hero) {
        return 1f;
    }

    @Override
    public boolean canCast(Hero hero) {
        return super.canCast(hero) && hero.hasTalent(Talent.REVELATION);
    }

    @Override
    public void onCast(HolyTome tome, Hero hero) {
        int duration = duration(hero);
        // A new FlavourBuff already counts the current turn in its displayed duration.
        int addedTime = hero.buff(RevelationBuff.class) == null ? duration - 1 : duration;
        Buff.affect(hero, RevelationBuff.class, addedTime).setDisplayDuration(duration);


        Sample.INSTANCE.play(Assets.Sounds.READ);

        hero.busy();
        hero.sprite.operate(hero.pos);
        new Flare( 6, 32 ).color(0xFFFF00, true).show( hero.sprite, 2f );
        onSpellCast(tome, hero);

    }
    public static class RevelationBuff extends FlavourBuff {

        public static float DURATION = 5f;

        private float displayDuration = DURATION;

        public void setDisplayDuration(float duration) {
            displayDuration = Math.max(displayDuration, duration);
        }

        @Override
        public void storeInBundle(com.watabou.utils.Bundle bundle) {
            super.storeInBundle(bundle);
            bundle.put("display_duration", displayDuration);
        }

        @Override
        public void restoreFromBundle(com.watabou.utils.Bundle bundle) {
            super.restoreFromBundle(bundle);
            displayDuration = Math.max(DURATION, bundle.getFloat("display_duration"));
        }

        private Emitter particles;

        {
            type = buffType.POSITIVE;
        }

        @Override
        public int icon() {
            return BuffIndicator.REVELATION;
        }
        @Override
        public boolean attachTo( Char target ) {

            boolean a=super.attachTo(target);
            if(target==hero){
                Talent.onTalentUpgraded(hero,null);
            }
            return a;
        }
        @Override
        public void detach(){

            super.detach();
            if(target==hero){
                Talent.onTalentUpgraded(hero,null);
            }
        }


        @Override
        public float iconFadePercent() {
            return Math.max(0, (displayDuration - visualcooldown()) / displayDuration);
        }

    }
}
