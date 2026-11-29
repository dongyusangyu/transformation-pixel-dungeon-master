package com.shatteredpixel.shatteredpixeldungeon.sprites.tboss;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;

/** Existing right-facing, thirty-frame 32px standard-bearer artwork. */
public class WarKnightSprite extends MobSprite {
    private final Animation command, charge;
    public WarKnightSprite() {
        texture(Assets.Sprites.WAR_KNIGHT);
        TextureFilm film = new TextureFilm(texture, 32, 32);
        idle = new Animation(5, true); idle.frames(film, 0, 1, 2, 3);
        run = new Animation(11, true); run.frames(film, 4, 5, 6, 7, 8, 9);
        attack = new Animation(10, false); attack.frames(film, 10, 11, 12, 13, 14);
        zap = attack.clone();
        command = new Animation(8, false); command.frames(film, 15, 16, 17, 18);
        operate = command.clone();
        charge = new Animation(12, false); charge.frames(film, 19, 20, 21, 22, 23);
        die = new Animation(8, false); die.frames(film, 24, 25, 26, 27, 28, 29);
        play(idle);
    }
    public void command() { play(command); }
    public void charge() { play(charge); }
    @Override public void onComplete(Animation animation) {
        super.onComplete(animation);
        if (animation == command || animation == charge) idle();
    }
}
