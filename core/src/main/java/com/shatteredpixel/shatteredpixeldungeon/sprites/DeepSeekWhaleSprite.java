package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleCombat.Cast;
import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleCombat.Skill;
import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleGeometry.Direction;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.CharHealthIndicator;
import com.watabou.gltextures.TextureCache;
import com.watabou.glwrap.Matrix;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;
import com.watabou.utils.RectF;

/** Reviewed 32px body cels, with a separate sheet for the legacy whole-body turn. */
public final class DeepSeekWhaleSprite extends CharSprite {
    private static final int SIZE = 32, ANCHOR_X = 17, ANCHOR_Y = 31;
    private static final int TAIL_ANCHOR_X = 20, TAIL_ANCHOR_Y = 30;

    // Source order in pixel-art/deepseek-whale/source-turn-v11/clips.json.
    private enum Cel {
        FRONT, BREATHE, BLINK, READY, JAB_DRAW, JAB_HIT, JAB_RETURN, GUARD, LOAD, DRIVE, RECOIL,
        DIP, COIL, LIFT, APEX, LAND, SHIELD_UP, SHIELD_SET, SERVE, LIFT_BOWL, EAT, HURT, PLANT,
        BOW_START, BOW_LOW, BOW_HOLD, WALK_0, WALK_1, WALK_2, WALK_3, WALK_4, WALK_5, INHALE, SETTLE
    }

    private final TextureFilm body, tail, bladeFilm;
    private final Image blade;
    private final Animation punchHold, tailCoil, predictHold, leapHold, shieldHold, riceEat, riceHold;
    private final Animation punchRelease, leapRelease, stagger, bow;
    private Animation held, stance;
    private Animation still, stillSource;
    private Cast windup;
    private Direction shieldFacing;
    private float spinMs = -1;
    private int spinFrame = -1;
    private Cast spin;
    private int[] sweepCells;
    private boolean onTailSheet;
    private boolean ricePlayed;
    private boolean mirage;
    private boolean overclock;
    private OverclockEmitter overclockParticles;
    private float stopWalkTime;

    public DeepSeekWhaleSprite() {
        texture(Assets.Sprites.DEEPSEEK_WHALE);
        body = new TextureFilm(texture, SIZE, SIZE);
        tail = new TextureFilm(TextureCache.get(Assets.Sprites.DEEPSEEK_WHALE_TAIL_SPIN), SIZE, SIZE);
        blade = new Image(Assets.Effects.DEEPSEEK_WHALE_ARENA);
        bladeFilm = new TextureFilm(TextureCache.get(Assets.Effects.DEEPSEEK_WHALE_ARENA), 16, 16);
        blade.frame(bladeFilm.get(0));
        blade.originToCenter();

        idle = timed(true, new Cel[]{Cel.FRONT, Cel.INHALE, Cel.BREATHE, Cel.SETTLE, Cel.FRONT, Cel.BLINK, Cel.FRONT},
                650, 160, 300, 200, 360, 90, 500);
        run = new Animation(10, true).frames(body, Cel.WALK_0.ordinal(), Cel.WALK_1.ordinal(),
                Cel.WALK_2.ordinal(), Cel.WALK_3.ordinal(), Cel.WALK_4.ordinal(), Cel.WALK_5.ordinal());
        // The native melee callback still resolves after 490 ms.
        attack = timed(false, new Cel[]{Cel.READY, Cel.JAB_DRAW, Cel.JAB_HIT, Cel.JAB_RETURN}, 140, 80, 110, 160);
        operate = timed(false, new Cel[]{Cel.FRONT, Cel.GUARD, Cel.FRONT}, 180, 420, 180);
        zap = attack;
        die = timed(false, new Cel[]{Cel.HURT, Cel.BOW_LOW, Cel.BOW_HOLD}, 220, 500, 450);
        bow = timed(false, new Cel[]{Cel.FRONT, Cel.BOW_START, Cel.BOW_LOW, Cel.BOW_HOLD,
                Cel.BOW_LOW, Cel.BOW_START, Cel.FRONT}, 220, 160, 170, 360, 140, 140, 200);
        punchHold = hold(Cel.GUARD, Cel.LOAD, Cel.GUARD);
        tailCoil = hold(Cel.READY, Cel.JAB_DRAW, Cel.JAB_RETURN);
        predictHold = hold(Cel.LOAD, Cel.GUARD, Cel.FRONT);
        leapHold = hold(Cel.DIP, Cel.COIL, Cel.DIP);
        shieldHold = hold(Cel.SHIELD_UP, Cel.SHIELD_SET, Cel.SHIELD_SET);
        // Lift, eat, and lower the bowl in one gesture; idle hints do not restart it.
        riceEat = timed(false, new Cel[]{Cel.SERVE, Cel.LIFT_BOWL, Cel.EAT, Cel.LIFT_BOWL, Cel.SERVE},
                230, 170, 320, 140, 230);
        riceHold = new Animation(1, true).frames(body, Cel.SERVE.ordinal());
        punchRelease = timed(false, new Cel[]{Cel.DRIVE, Cel.RECOIL, Cel.READY}, 100, 130, 190);
        leapRelease = timed(false, new Cel[]{Cel.LIFT, Cel.APEX, Cel.LAND, Cel.READY}, 90, 150, 140, 150);
        stagger = timed(false, new Cel[]{Cel.HURT, Cel.PLANT}, 160, 450);
        play(idle);
    }

    private Animation hold(Cel start, Cel middle, Cel end) {
        return timed(true, new Cel[]{start, middle, end, middle}, 280, 170, 220, 130);
    }

    private Animation timed(boolean loop, Cel[] sequence, int... milliseconds) {
        int count = 0;
        for (int duration : milliseconds) count += duration / 10;
        RectF[] cels = new RectF[count];
        int frame = 0;
        for (int i = 0; i < milliseconds.length; i++) {
            RectF cel = body.get(sequence[i].ordinal());
            for (int j = 0; j < milliseconds[i] / 10; j++) cels[frame++] = cel;
        }
        return new Animation(100, loop).frames(cels);
    }

    @Override public void link(Char actor) {
        // Rendering the arena must not draw the native CharSprite random initial facing.
        linkVisuals(actor);
        ch = actor;
        ch.sprite = this;
        place(ch.pos);
        renderShadow = true;
        if (health == null) health = new CharHealthIndicator(ch);
        else health.target(ch);
        ch.updateSpriteState();
    }

    @Override public PointF worldToCamera(int cell) {
        int tile = DungeonTilemap.SIZE, width = Dungeon.level.width();
        return new PointF(
                PixelScene.align(Camera.main, (cell % width + 0.5f) * tile - ANCHOR_X),
                PixelScene.align(Camera.main, (cell / width + 1f - perspectiveRaise) * tile - ANCHOR_Y));
    }

    @Override public void turnTo(int from, int to) {
        boolean previous = flipHorizontal;
        super.turnTo(from, to);
        if (previous != flipHorizontal) updateFrame();
    }

    private void face(Direction direction) {
        if (direction != null && direction.dx != 0) {
            boolean left = direction.dx < 0;
            if (flipHorizontal != left) {
                flipHorizontal = left;
                updateFrame();
            }
        }
    }

    @Override public synchronized void play(Animation animation) {
        if (animation == idle) {
            if (spin != null || nativeActionPlaying()) return;
            animation = restingPose();
            if (animation == riceHold && SPDSettings.charAnimations()) {
                if (curAnim == riceEat && !finished) return;
                if (!ricePlayed) {
                    ricePlayed = true;
                    animation = riceEat;
                }
            }
            if (held != null && windup != null) {
                if (windup.skill() == Skill.LEAP && windup.landing() >= 0) turnTo(windup.origin(), windup.landing());
                else face(windup.direction());
            } else if (stance == shieldHold) face(shieldFacing);
        } else {
            // An actual native action can preempt cosmetic playback.
            clearSpin();
        }
        useBodySheet();
        super.play(animation);
    }

    private boolean nativeActionPlaying() {
        return curAnim != null && (curAnim == die || (!finished && (curAnim == attack || curAnim == operate)));
    }

    private Animation restingPose() {
        return held != null ? held : stance != null ? stance : idle;
    }

    @Override protected Animation noAnimationAnim() {
        Animation source = restingPose();
        if (source != stillSource) {
            stillSource = source;
            still = new Animation(1, true).frames(source.frames[0]);
        }
        return still;
    }

    public synchronized void showWindup(Cast cast) {
        clearSpin();
        windup = cast;
        switch (cast.skill()) {
            case PUNCH: held = punchHold; break;
            case TAIL_SWEEP: held = tailCoil; break;
            case PREDICT_PUNCH: held = predictHold; break;
            case LEAP: held = leapHold; break;
            default: held = null; break;
        }
        idle();
    }

    public synchronized void clearWindup() {
        boolean wasHolding = held != null;
        held = null;
        windup = null;
        if (wasHolding && spin == null && curAnim != punchRelease && curAnim != leapRelease && curAnim != stagger) idle();
    }

    public synchronized void showFinalPunchAim(Cast cast) {
        showWindup(cast);
        face(cast.direction());
    }

    public void showBubbleShield(boolean shielded) {
        if (shielded && !isState(State.SHIELDED)) add(State.SHIELDED);
        if (!shielded && isState(State.SHIELDED) && (ch == null || ch.shielding() <= 0)) remove(State.SHIELDED);
    }

    public synchronized void showMirage(boolean active) {
        if (mirage == active) return;
        mirage = active;
        if (flashTime > 0) return;
        if (mirage) tintMirage();
        else hardlight(1f, 1f, 1f); // Restore RGB without changing native opacity.
    }

    public synchronized void showOverclock(boolean active) {
        overclock = active;
        syncOverclockParticles();
    }

    private void syncOverclockParticles() {
        if (!overclock || !exists || !visible || parent == null || !SPDSettings.charAnimations()) {
            clearOverclockParticles();
        } else if (overclockParticles == null || overclockParticles.parent != parent) {
            clearOverclockParticles();
            overclockParticles = new OverclockEmitter();
            overclockParticles.fillTarget = false;
            overclockParticles.pos(this, ANCHOR_X - 11, ANCHOR_Y - 25, 22, 22);
            parent.addToFront(overclockParticles);
            overclockParticles.startDelayed(Speck.factory(Speck.RED_LIGHT), 0.2f, 0, 0);
        }
    }

    private void clearOverclockParticles() {
        if (overclockParticles == null) return;
        overclockParticles.killAndErase();
        overclockParticles.destroy();
        overclockParticles = null;
    }

    private static final class OverclockEmitter extends Emitter {
        private final java.util.Random sparks = new java.util.Random();

        @Override protected void emit(int index) {
            // Emitter and Speck both sample the native RNG. Keep these draws out of the battle stream.
            synchronized (Random.class) {
                Random.pushGenerator(sparks);
                try {
                    super.emit(index);
                } finally {
                    Random.popGenerator();
                }
            }
        }
    }

    @Override public synchronized void flash() {
        if (mirage) hardlight(1f, 1f, 1f);
        super.flash();
    }

    private void tintMirage() {
        // Same prismatic hue cycle as PrismaticSprite, on the whale's own cels.
        float phase = (Game.timeTotal % 9f) / 3f;
        tint(phase > 2 ? phase - 2 : Math.max(0, 1 - phase),
                phase > 1 ? Math.max(0, 2 - phase) : phase,
                phase > 2 ? Math.max(0, 3 - phase) : phase - 1, 0.5f);
    }

    public synchronized void showStance(Direction shield, boolean dining) {
        Animation next = dining ? riceHold : shield != null ? shieldHold : null;
        if (next == stance && shield == shieldFacing) return;
        Animation previous = stance;
        stance = next;
        shieldFacing = shield;
        if (previous != next && (previous == riceHold || next == riceHold)) ricePlayed = false;
        if (held == null && spin == null
                && (curAnim == previous || curAnim == idle || curAnim == still || curAnim == riceEat)) {
            idle();
        }
    }

    public synchronized void showRelease(Cast cast) {
        clearWindup();
        if (!SPDSettings.charAnimations() || animCallback != null || nativeActionPlaying()) return;
        face(cast.direction());
        if (cast.skill() == Skill.TAIL_SWEEP) {
            spin = cast;
            sweepCells = cast.dangerCells();
            spinMs = 0;
            useTailFrame(0);
        } else if (cast.skill().isPunch()) {
            play(punchRelease);
        } else if (cast.skill() == Skill.LEAP) {
            turnTo(cast.origin(), cast.landing());
            play(leapRelease);
        }
    }

    public synchronized void showStagger() {
        clearWindup();
        if (animCallback == null && !nativeActionPlaying()) play(stagger);
    }

    /** Optional celebration in a still-open arena; never a gate on outcome or saving. */
    public synchronized void showBow() {
        clearWindup();
        if (animCallback == null && !nativeActionPlaying()) play(bow);
    }

    private void useBodySheet() {
        if (onTailSheet) {
            onTailSheet = false;
            texture(Assets.Sprites.DEEPSEEK_WHALE);
            frame(body.get(Cel.FRONT.ordinal()));
        }
    }

    private void useTailFrame(int index) {
        if (!onTailSheet) {
            onTailSheet = true;
            texture(Assets.Sprites.DEEPSEEK_WHALE_TAIL_SPIN);
        }
        // Disable MovieClip's body cels while using the separate texture.
        curAnim = null;
        spinFrame = index;
        frame(tail.get(index));
    }

    private void clearSpin() {
        spin = null;
        sweepCells = null;
        spinMs = -1;
        spinFrame = -1;
    }

    @Override public synchronized void update() {
        if (!SPDSettings.charAnimations()) {
            if (spin != null) {
                clearSpin();
                idle();
            }
            // Switching the option mid-action must not strand the actor's native callback.
            if (nativeActionPlaying() && curAnim != die && (animCallback != null || ch != null)) {
                finished = true;
                onComplete(curAnim);
            }
        } else if (still != null && curAnim == still) {
            idle();
        }
        super.update();
        if (mirage && flashTime <= 0) tintMirage();
        syncOverclockParticles();
        if (spin != null) {
            spinMs += Game.elapsed * 1000f;
            int next = SPDSettings.charAnimations() ? WhaleTailSweepFrames.bodyFrame((int) spinMs) : -1;
            if (next < 0 || paused) {
                clearSpin();
                idle();
            } else if (next != spinFrame) useTailFrame(next);
        }
        if (curAnim == run && !isMoving) {
            stopWalkTime += Game.elapsed;
            if (stopWalkTime >= 0.16f) idle();
        } else stopWalkTime = 0;
    }

    @Override public void draw() {
        Cast sweeping = spin;
        int frame = WhaleTailSweepFrames.bladeFrame(spinFrame);
        boolean near = sweeping != null && frame >= 0 && bladePlacement(sweeping, frame);
        if (near && blade.y < y + ANCHOR_Y - 16f) blade.draw();
        // Refresh even on a stationary turn: Image's transform cache doesn't track flips.
        updateMatrix();
        super.draw();
        if (near && blade.y >= y + ANCHOR_Y - 16f) blade.draw();
    }

    @Override protected void updateMatrix() {
        super.updateMatrix();
        // Keep the tile pivot fixed when mirroring or using the legacy sheet's different foot anchor.
        int pivotX = onTailSheet ? TAIL_ANCHOR_X : ANCHOR_X;
        int pivotY = onTailSheet ? TAIL_ANCHOR_Y : ANCHOR_Y;
        Matrix.translate(matrix, ANCHOR_X - (flipHorizontal ? SIZE - pivotX : pivotX), ANCHOR_Y - pivotY);
    }

    private boolean bladePlacement(Cast cast, int frameIndex) {
        int[] cells = sweepCells;
        if (Dungeon.level == null || ch == null || ch.pos != cast.origin() || cells == null) return false;
        Direction direction = cast.direction();
        int sweep = frameIndex - 1;
        int width = Dungeon.level.width();
        int dx = direction.dx - direction.dy * sweep, dy = direction.dy + direction.dx * sweep;
        int cell = cast.origin() + dx + dy * width;
        boolean shown = false;
        for (int committed : cells) if (committed == cell) { shown = true; break; }
        if (!shown || !Dungeon.level.heroFOV[cell]) return false;
        blade.frame(bladeFilm.get(frameIndex));
        blade.camera = camera();
        blade.angle = (direction.dx > 0 ? 0 : direction.dy > 0 ? 90 : direction.dx < 0 ? 180 : 270) + 90 * frameIndex;
        // The waist stays on the body. The light moves only between the locked front cells.
        blade.point(DungeonTilemap.tileToWorld(cell));
        return true;
    }

    @Override public synchronized void onComplete(Animation animation) {
        if (animation == die) {
            killAndErase();
        } else if (animation == punchRelease || animation == leapRelease || animation == stagger
                || animation == bow || animation == riceEat) {
            idle();
        } else if (animation == idle || animation == still || animation == punchHold || animation == tailCoil
                || animation == predictHold || animation == leapHold || animation == shieldHold || animation == riceHold) {
            // MovieClip also notifies its listener when a loop wraps. A cosmetic
            // loop never owns an actor callback, even if one has just been queued.
            return;
        } else {
            super.onComplete(animation);
            if ((animation == attack || animation == operate) && curAnim == animation) idle();
        }
    }

    @Override public synchronized void kill() {
        showOverclock(false);
        super.kill();
    }

    @Override public synchronized void destroy() {
        showOverclock(false);
        blade.destroy();
        super.destroy();
    }

}
