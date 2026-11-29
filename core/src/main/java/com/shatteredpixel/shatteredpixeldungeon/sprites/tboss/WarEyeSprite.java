package com.shatteredpixel.shatteredpixeldungeon.sprites.tboss;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;

/** Latest 16px core sheet; not the superseded 32px eye. */
public class WarEyeSprite extends MobSprite {
    public WarEyeSprite() {
        texture(Assets.Sprites.WAR_EYE);
        TextureFilm film = new TextureFilm(texture, 16, 16);
        idle = new Animation(4, true); idle.frames(film, 0, 1, 2);
        run = idle.clone();
        attack = new Animation(5, false); attack.frames(film, 3, 4);
        zap = attack.clone(); operate = attack.clone();
        die = new Animation(5, false); die.frames(film, 7, 8, 9);
        play(idle);
    }
}
