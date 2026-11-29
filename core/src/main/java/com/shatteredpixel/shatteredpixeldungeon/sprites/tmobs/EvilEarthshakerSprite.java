package com.shatteredpixel.shatteredpixeldungeon.sprites.tmobs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tmobs.EvilEarthshaker;
import com.shatteredpixel.shatteredpixeldungeon.sprites.RipperSprite;

public class EvilEarthshakerSprite extends RipperSprite {

    public EvilEarthshakerSprite() {
        super(Assets.Sprites.EVIL_EARTHSHAKER);
    }

    @Override public void link(Char ch) {
        super.link(ch);
        if (ch instanceof EvilEarthshaker) {
            ((EvilEarthshaker) ch).restoreLeapPreparation();
        }
    }
}
