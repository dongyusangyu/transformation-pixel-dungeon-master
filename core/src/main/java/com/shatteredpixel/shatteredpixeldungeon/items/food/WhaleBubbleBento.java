package com.shatteredpixel.shatteredpixeldungeon.items.food;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.sprites.EXItemSpriteSheet;

public class WhaleBubbleBento extends Food {

    {
        image = EXItemSpriteSheet.WHALE_BUBBLE_BENTO;
    }

    @Override
    protected void spendEatingTime(Hero hero) {
        hero.spendFixedActionTime(eatingTime());
        Buff.append(hero, FinishMeal.class).completeAt(hero.cooldown());
    }

    // The actor's scheduled time is saved with the hero. The visual animation does not settle the meal.
    public static class FinishMeal extends Buff {

        {
            actPriority = HERO_PRIO + 1;
        }

        void completeAt(float delay) {
            postpone(delay);
        }

        @Override
        public boolean act() {
            if (target.isAlive()) {
                int amount = target.HT / 5;
                if (amount > 0) {
                    target.heal(amount);
                    Buff.affect(target, Barrier.class).incShield(amount);
                }
            }
            detach();
            return true;
        }
    }
}
