package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.war.PrimordialHero;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;

/** Four class rows of 12x15 primordial hero frames. */
public class PrimordialHeroSprite extends MobSprite {
    private static final int FRAME_WIDTH = 12, FRAME_HEIGHT = 15;
    private HeroClass visualClass;

    public PrimordialHeroSprite() { this(HeroClass.WARRIOR); }
    public PrimordialHeroSprite(HeroClass type) { texture(Assets.Sprites.PRIMORDIAL_HEROES); frames(type); }

    public static Image portrait(HeroClass type) {
        return new Image(Assets.Sprites.PRIMORDIAL_HEROES, 0, rowY(type), FRAME_WIDTH, FRAME_HEIGHT);
    }

    private static int rowY(HeroClass type) {
        int row = type == HeroClass.WARRIOR ? 0 : type == HeroClass.MAGE ? 1 : type == HeroClass.ROGUE ? 2 : 3;
        return row * FRAME_HEIGHT;
    }

    @Override public void linkVisuals(Char character) {
        HeroClass type = ((PrimordialHero) character).heroClass();
        if (visualClass != type) frames(type);
        super.linkVisuals(character);
    }
    private void frames(HeroClass type) {
        visualClass = type;
        // Deriving a row's pixel height back from UVs can round below 15 on a 90px atlas.
        TextureFilm film = new TextureFilm(texture);
        int y = rowY(type);
        for (int column = 0; column < 21; column++) {
            int x = column * FRAME_WIDTH;
            film.add(column, x, y, x + FRAME_WIDTH, y + FRAME_HEIGHT);
        }
        idle = new Animation(1, true); idle.frames(film, 0, 0, 0, 1, 0, 0, 1, 1);
        run = new Animation(20, true); run.frames(film, 2, 3, 4, 5, 6, 7);
        die = new Animation(20, false); die.frames(film, 8, 9, 10, 11, 12, 11);
        attack = new Animation(15, false); attack.frames(film, 13, 14, 15, 0);
        zap = attack.clone();
        operate = new Animation(8, false); operate.frames(film, 16, 17, 16, 17);
        play(idle);
    }
}
