package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.badlogic.gdx.Gdx;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BloodParticle;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.EXItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.noosa.Scene;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.tweeners.Delayer;
import com.watabou.noosa.tweeners.PosTweener;
import com.watabou.noosa.tweeners.Tweener;
import com.watabou.utils.PointF;

import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BiFunction;

/** Visual-only shot. Like Holy Lance, the projectile leaves a fading trail behind it. */
public final class RetributionVajra extends Group {
    private static final float FLIGHT_SPEED = 480f;
    private static final float PAST_TARGET = 3f * DungeonTilemap.SIZE;
    private static final float TRAIL_LENGTH = 4f * DungeonTilemap.SIZE;
    private static final int TRAIL_SEGMENTS = 8;
    private static final float SEGMENT_LENGTH = TRAIL_LENGTH / TRAIL_SEGMENTS;
    private static final float START_ANGLE = -45f; // The atlas frame points from lower left to upper right.

    private final PointF origin;
    private final float dx;
    private final float dy;
    private final float targetDistance;
    private final float flightLength;
    private final ItemSprite vajra;
    private final ColorBlock[] sparks = new ColorBlock[TRAIL_SEGMENTS];
    private float travelled;
    private Char pendingHit;

    private RetributionVajra(PointF from, PointF target, Char hitTarget) {
        origin = from;
        PointF direction = PointF.diff(target, from);
        targetDistance = direction.length();
        dx = direction.x / targetDistance;
        dy = direction.y / targetDistance;
        flightLength = targetDistance + PAST_TARGET;
        pendingHit = hitTarget;
        float angle = (float) Math.toDegrees(Math.atan2(dy, dx));

        // Sample the full path analytically, so even a slow frame produces an unbroken streak.
        for (int i = 0; i < sparks.length; i++) {
            ColorBlock spark = new ColorBlock(1, 1, i == 0 ? 0xFFFF4057 : 0xFFDB1238);
            spark.angle = angle;
            spark.alpha(1f - (i + 0.15f) / sparks.length);
            spark.visible = false;
            sparks[i] = spark;
            add(spark);
        }

        vajra = new ItemSprite(EXItemSpriteSheet.RETRIBUTION_VAJRA);
        vajra.originToCenter();
        vajra.center(from);
        vajra.angle = angle - START_ANGLE;
        add(vajra);
    }

    public static void show(int from, int target, Char hitTarget) {
        show(from, target, (start, end) -> new RetributionVajra(start, end, hitTarget));
    }

    public static void showDirect(int from, int target, boolean hit) {
        show(from, target, (start, end) -> new DirectFlight(start, end, hit));
    }

    private static void show(int from, int target, BiFunction<PointF, PointF, Gizmo> effect) {
        Level level = Dungeon.level;
        if (level == null || from == target || from < 0 || from >= level.length()
                || target < 0 || target >= level.length() || !SPDSettings.charAnimations()
                || Gdx.app == null || Game.instance == null) return;
        Scene scene = Game.scene();
        if (!(scene instanceof GameScene)) return;
        PointF start = DungeonTilemap.raisedTileCenterToWorld(from);
        PointF end = DungeonTilemap.raisedTileCenterToWorld(target);
        Game.runOnRenderThread(() -> {
            if (Dungeon.level == level && Game.scene() == scene && !Game.switchingScene()) {
                GameScene.effect(effect.apply(start, end));
            }
        });
    }

    private static final class DirectFlight extends ItemSprite {
        private static final float FIRST_LEG_FRACTION = 0.3f;
        private static final float HOVER_SECONDS = 0.5f;
        private static final float TURN_SECONDS = 0.08f;
        private Tweener motion;

        DirectFlight(PointF start, PointF end, boolean hit) {
            super(EXItemSpriteSheet.RETRIBUTION_VAJRA);
            originToCenter();
            center(start);

            // Use render-only randomness so the VFX cannot change combat outcomes.
            float turn = ThreadLocalRandom.current().nextBoolean() ? 45f : -45f;
            float heading = PointF.angle(start, end) + turn * PointF.G2R;
            angle = (float) Math.toDegrees(heading) - START_ANGLE;
            PointF pivot = new PointF().polar(heading, FIRST_LEG_FRACTION * PointF.distance(start, end))
                    .offset(start);

            flyTo(pivot, () -> {
                motion = new Delayer(HOVER_SECONDS);
                motion.listener = pause -> turnToward(end, () -> flyTo(end, () -> {
                    if (hit) Sample.INSTANCE.play(Assets.Sounds.HIT_CRUSH);
                    motion = null;
                    killAndErase();
                    destroy();
                }));
            });
        }

        private void turnToward(PointF destination, Runnable turned) {
            float initialAngle = angle;
            float targetAngle = (float) Math.toDegrees(PointF.angle(center(), destination)) - START_ANGLE;
            float rotation = (targetAngle - initialAngle + 540f) % 360f - 180f;
            motion = new Tweener(this, TURN_SECONDS) {
                @Override
                protected void updateValues(float progress) {
                    angle = initialAngle + rotation * progress;
                }
            };
            motion.listener = turn -> turned.run();
        }

        private void flyTo(PointF destination, Runnable arrived) {
            Sample.INSTANCE.play(Assets.Sounds.ZAP);
            float duration = PointF.distance(center(), destination) / MissileSprite.DEFAULT_THROW_SPEED;
            motion = new PosTweener(this,
                    new PointF(destination.x - width() / 2f, destination.y - height() / 2f), duration);
            motion.listener = flight -> arrived.run();
        }

        @Override
        public synchronized void update() {
            // Keep exactly one phase updating per frame, even when its callback starts the next.
            if (motion != null) motion.update();
        }
    }

    @Override
    public void update() {
        travelled += Game.elapsed * FLIGHT_SPEED;
        if (pendingHit != null && travelled >= targetDistance) {
            Char hit = pendingHit;
            pendingHit = null;
            Sample.INSTANCE.play(Assets.Sounds.HIT_CRUSH, 1.5f);
            burstBlood(hit);
        }
        if (travelled >= flightLength + TRAIL_LENGTH) {
            killAndErase();
            destroy();
            return;
        }

        vajra.visible = travelled < flightLength;
        if (vajra.visible) {
            vajra.x = origin.x + dx * travelled - vajra.width() / 2f;
            vajra.y = origin.y + dy * travelled - vajra.height() / 2f;
        }
        for (int i = 0; i < sparks.length; i++) {
            ColorBlock spark = sparks[i];
            float head = Math.min(flightLength, travelled - i * SEGMENT_LENGTH);
            float tail = Math.max(0f, travelled - (i + 1) * SEGMENT_LENGTH);
            spark.visible = head > tail;
            if (spark.visible) {
                float thickness = 1.5f - i * (1f / sparks.length);
                spark.size(head - tail, thickness);
                spark.x = origin.x + dx * tail + dy * thickness / 2f;
                spark.y = origin.y + dy * tail - dx * thickness / 2f;
            }
        }
    }

    private void burstBlood(Char hit) {
        Emitter emitter = GameScene.emitter();
        if (emitter == null) return;
        CharSprite sprite = hit.sprite;
        if (sprite != null && sprite.ch == hit && sprite.exists && sprite.visible && sprite.parent != null) {
            emitter.pos(sprite.center());
        } else {
            // A lethal hit can remove the sprite before the visual projectile reaches the cell.
            emitter.pos(origin.x + dx * targetDistance, origin.y + dy * targetDistance);
        }
        emitter.burst(BloodParticle.BURST, 8);
    }
}
