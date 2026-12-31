package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.CharHealthIndicator;
import com.watabou.noosa.Camera;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PointF;
import com.watabou.utils.RectF;

/** Native-size sprites; salute and release are visual only and own no Actor callback. */
public final class LittleWhaleSprite extends CharSprite {
    private static final int SIZE = 24, ANCHOR_X = 14, ANCHOR_Y = 23;
    private final TextureFilm body;
    private final Animation salute, release, still;

    public LittleWhaleSprite() {
        texture(Assets.Sprites.LITTLE_WHALE);
        body = new TextureFilm(texture, SIZE, SIZE);
        idle = timed(0, true, 60, 27, 10);
        run = timed(3, true, 14, 12, 14, 12);
        salute = timed(7, false, 15, 36, 14);
        release = timed(13, false, 7, 12, 18);
        die = timed(16, false, 15, 22, 64);
        still = timed(0, true, 1);
        play(idle);
    }

    private Animation timed(int first, boolean loop, int... centiseconds) {
        int count = 0;
        for (int delay : centiseconds) count += delay;
        RectF[] cels = new RectF[count];
        for (int frame = 0, at = 0; frame < centiseconds.length; frame++) {
            for (int i = 0; i < centiseconds[frame]; i++) cels[at++] = body.get(first + frame);
        }
        return new Animation(100, loop).frames(cels);
    }

    @Override public void link(Char actor) {
        // Do not choose an initial facing using shared gameplay RNG.
        linkVisuals(actor);
        ch = actor;
        ch.sprite = this;
        place(ch.pos);
        renderShadow = true;
        if (health == null) health = new CharHealthIndicator(ch);
        else health.target(ch);
        ch.updateSpriteState();
    }

    private int anchorX() { return flipHorizontal ? SIZE - ANCHOR_X : ANCHOR_X; }

    @Override public PointF worldToCamera(int cell) {
        int tile = DungeonTilemap.SIZE, width = Dungeon.level.width();
        return new PointF(PixelScene.align(Camera.main, (cell % width + .5f) * tile - anchorX()),
                PixelScene.align(Camera.main, (cell / width + 1f - perspectiveRaise) * tile - ANCHOR_Y));
    }

    @Override public void turnTo(int from, int to) {
        int oldAnchor = anchorX();
        super.turnTo(from, to);
        if (oldAnchor != anchorX()) {
            x += oldAnchor - anchorX();
            updateFrame();
        }
    }

    @Override protected Animation noAnimationAnim() { return still; }

    @Override public synchronized void update() {
        // Resume breathing without replaying a salute or a shot from before the pause.
        if (curAnim == still && SPDSettings.charAnimations()) idle();
        super.update();
    }

    @Override public synchronized void idle() {
        if ((curAnim == release || curAnim == salute) && !finished) return;
        if (curAnim != idle || finished) play(idle);
    }

    public synchronized void showAcknowledge() {
        if (curAnim != release && !isMoving) play(salute);
    }

    public synchronized void showRelease() {
        play(release);
    }

    /** Render thread only, after the actor has committed the shot to precisely this tile. */
    public synchronized void showBubble(int cell) {
        if (parent == null || !visible || curAnim == die) return;
        turnTo(ch.pos, cell);
        showRelease();
        // Don't resolve the actor currently at the destination: it can move or disappear before paint.
        ((MagicMissile)parent.recycle(MagicMissile.class)).reset(MagicMissile.SPECK + Speck.BUBBLE,
                this, cell, null);
        Sample.INSTANCE.play(Assets.Sounds.ZAP);
    }

    @Override public synchronized void onComplete(Animation animation) {
        if (animation == die) {
            killAndErase();
        } else if (animation == release || animation == salute) {
            idle();
        } else if (animation != idle && animation != still && animation != run) {
            super.onComplete(animation);
        }
    }
}
