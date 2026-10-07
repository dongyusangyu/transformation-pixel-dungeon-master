package com.shatteredpixel.shatteredpixeldungeon.sprites.tmobs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tmobs.SweeperTyrant;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.sprites.DronesSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.Callback;

/** Same single-row timing as SweeperSprite, with the red Tyrant palette and projectile trail. */
public class SweeperTyrantSprite extends SweeperSprite {

    public SweeperTyrantSprite() {
        super(Assets.Sprites.SWEEPER_TYRANT);
    }

    @Override protected Item createBullet() {
        return new RedBullet();
    }

    @Override protected void cancelOwnerShot() {
        if (ch instanceof SweeperTyrant) ((SweeperTyrant) ch).cancelShot();
        else super.cancelOwnerShot();
    }

    @Override public int blood() {
        return 0xFFB7434D;
    }

    public static class RedBullet extends DronesSprite.Bullet {
        @Override public ItemSprite.Glowing glowing() {
            return new ItemSprite.Glowing(0xFFFF4D55, .25f);
        }

        @Override public Emitter emitter() {
            Emitter emitter = new Emitter();
            emitter.pos(5, 5, 0, 0);
            emitter.fillTarget = false;
            emitter.pour(RedTrail.FACTORY, .03f);
            return emitter;
        }
    }

    public static class RedTrail extends PixelParticle {
        static final Emitter.Factory FACTORY = new Emitter.Factory() {
            @Override public void emit(Emitter emitter, int index, float x, float y) {
                ((RedTrail) emitter.recycle(RedTrail.class)).reset(x, y);
            }
            @Override public boolean lightMode() { return true; }
        };

        void reset(float x, float y) {
            revive();
            this.x = x;
            this.y = y;
            color(0xFFFF4D55);
            size(2);
            left = lifespan = .18f;
            speed.set(0);
            acc.set(0);
        }

        @Override public void update() {
            super.update();
            am = left / lifespan;
        }
    }
}
