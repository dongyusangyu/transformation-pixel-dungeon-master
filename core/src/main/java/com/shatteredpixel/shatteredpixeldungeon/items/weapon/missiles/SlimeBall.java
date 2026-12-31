package com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;

public class SlimeBall extends MissileWeapon{
    {
        image = ItemSpriteSheet.SLIMEBALL;
        hitSound = Assets.Sounds.HIT;
        hitSoundPitch = 1.1f;

        bones = false;

        tier = 1;
        baseUses = 5;
    }


    @Override
    public int max(int lvl) {
        return  3 + 2*lvl;
    }

    @Override
    public int min(int lvl) {
        return  2 + lvl;
    }

    @Override
    public int proc(Char attacker, Char defender, int damage ) {
        Buff.affect( defender, SlimeOoze.class,3);
        return super.proc( attacker, defender, damage );
    }

    public static class SlimeOoze extends FlavourBuff {
        {
            type = buffType.NEGATIVE;
            announced = true;
        }
        public int icon() { return BuffIndicator.OOZE; }
        public void tintIcon(Image icon) { icon.hardlight(0f, 1f, 0.5f); }
        public static int stagnation(Char ch) {
            return ch.buff(SlimeOoze.class) != null && Actor.isHostile(Dungeon.hero, ch)
                    ? Dungeon.hero.pointsInTalent(Talent.WATER_STAGNATION) : 0;
        }

        public static float accuracyFactor(Char ch) {
            return stagnation(ch) >= 2 ? 0.75f : 1f;
        }

        public static float evasionFactor(Char ch) {
            return stagnation(ch) >= 3 ? 0.75f : 1f;
        }
    }
}
