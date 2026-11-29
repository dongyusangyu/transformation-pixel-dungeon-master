package com.shatteredpixel.shatteredpixeldungeon.sprites.returnboss;

import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.returnboss.BSOmega;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.returnboss.DarkGoldTurret;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.returnboss.GnollChieftain;
import com.shatteredpixel.shatteredpixeldungeon.effects.ShieldHalo;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.tmobs.SweeperSprite;
import com.watabou.noosa.TextureFilm;

/** All participant attacks are settled by actors, never by these cosmetic callbacks. */
public class ReturnBlacksmithSprite extends MobSprite {
    private TextureFilm film;
    private Animation cosmetic;
    private final int strikeFrame;
    private volatile boolean forceFieldActive;
    private ShieldHalo forceField;

    protected ReturnBlacksmithSprite(String sheet, int walk, int strike, int cast, int death) {
        strikeFrame = strike;
        configure(sheet, walk, strike, cast, death);
    }

    protected final void configure(String sheet, int walk, int strike, int cast, int death) {
        texture("sprites/returnboss/" + sheet + ".png");
        film = new TextureFilm(texture, 16, 16);
        idle = animation(0, 4, true);
        run = animation(walk, 8, true);
        attack = animation(strike, 10, false);
        zap = animation(cast, 8, false);
        die = animation(death, 6, false);
        cosmetic = null;
        play(idle);
    }

    protected final Animation animation(int start, int fps, boolean loop) {
        return new Animation(fps, loop).frames(film, start, start + 1, start + 2, start + 3);
    }

    public void strike(int target) { effect(strikeFrame, target); }

    public final void showForceField(boolean active) { forceFieldActive = active; }

    protected int forceFieldColor() { return 0xFFFFFF; }

    @Override public void update() {
        super.update();
        if (!forceFieldActive || ch == null || !ch.isAlive() || !alive || parent == null) {
            clearForceField();
        } else if (forceField == null && areVisualEffectsVisible()) {
            forceField = new ShieldHalo(this, forceFieldColor());
            GameScene.effect(forceField);
        }
    }

    private void clearForceField() {
        if (forceField != null) {
            forceField.killAndErase();
            forceField = null;
        }
    }

    @Override public void destroy() {
        clearForceField();
        super.destroy();
    }

    public void effect(int firstFrame, int target) {
        if (ch != null) turnTo(ch.pos, target);
        cosmetic = animation(firstFrame, 8, false);
        play(cosmetic);
    }

    @Override public void onComplete(Animation animation) {
        if (animation == cosmetic || animation == attack || animation == zap) {
            cosmetic = null;
            idle();
        } else {
            super.onComplete(animation);
        }
    }

    public static class Chieftain extends ReturnBlacksmithSprite {
        private boolean raging;
        public Chieftain() { super("gnoll_chief", 4, 8, 12, 20); }
        @Override public void linkVisuals(Char ch) {
            super.linkVisuals(ch);
            setRaging(ch instanceof GnollChieftain && ((GnollChieftain)ch).isEnraged());
        }
        public void setRaging(boolean value) {
            if (value == raging) return;
            raging = value;
            idle = animation(raging ? 16 : 0, 5, true);
            play(idle);
        }
    }

    public static class Spider extends ReturnBlacksmithSprite {
        public Spider() { super("jumping_spider", 4, 8, 12, 20); }
    }

    public static class Bat extends ReturnBlacksmithSprite {
        public Bat() { super("sonic_bat", 4, 8, 12, 16); }
    }

    public static class Turret extends ReturnBlacksmithSprite {
        public Turret() { super("field_turret", 0, 4, 4, 12); }
        @Override public void linkVisuals(Char ch) {
            super.linkVisuals(ch);
            showForceField(ch instanceof DarkGoldTurret && ((DarkGoldTurret) ch).hasActiveForceField());
        }
        @Override protected int forceFieldColor() { return 0xFFE29A; }

        public void shoot(int target) {
            strike(target);
            if (parent != null && visible && SPDSettings.charAnimations()) {
                ((MissileSprite) parent.recycle(MissileSprite.class))
                        .reset(this, target, new SweeperSprite.SweeperBullet(), null);
            }
        }
    }

    public static class Mech extends ReturnBlacksmithSprite {
        private boolean overloaded;
        public Mech() { super("bs_omega", 4, 8, 12, 20); }
        @Override public void linkVisuals(Char ch) {
            super.linkVisuals(ch);
            setOverloaded(ch instanceof BSOmega && ((BSOmega)ch).overloaded());
            showForceField(ch instanceof BSOmega && ((BSOmega) ch).hasActiveForceField());
        }
        @Override protected int forceFieldColor() { return 0xFFAAAA; }
        public void setOverloaded(boolean value) {
            if (overloaded == value) return;
            overloaded = value;
            configure(overloaded ? "bs_omega_overload" : "bs_omega", 4, 8, 12, overloaded ? 24 : 20);
        }
    }
}
