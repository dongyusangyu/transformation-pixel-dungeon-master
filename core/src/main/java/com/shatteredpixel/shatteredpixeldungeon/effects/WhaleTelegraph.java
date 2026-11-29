package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.badlogic.gdx.Gdx;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.DeepSeekWhale;
import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleCombat;
import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleCombat.Cast;
import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleCombat.Result;
import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleCombat.Skill;
import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleCombat.Windup;
import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleFoamTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleGeometry.Direction;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.DeepSeekWhaleSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.LittleWhaleSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.Visual;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntSupplier;

/** Immutable cast previews and shorter-lived FX. Does not choose targets, deal damage, or advance world time. */
public final class WhaleTelegraph {
    private static final int BOMBARDMENT_RED = 0xD34B3F;
    private static final int PREDICTION = 0xFFEEBAFF, LANDING = 0xFF7BE9F5;

    /** Can be invoked from the actor thread. The optional callback acknowledges an actual visible draw. */
    public static void change(DeepSeekWhale boss, Windup previous, Windup current, Runnable painted) {
        if (boss == null) return;
        Level level = Dungeon.level;
        long session = boss.sessionId();
        Preview preview = current == null ? null : new Preview(boss, level, session, current, painted);
        onRender(() -> {
            if (Dungeon.level != level || boss.sessionId() != session || boss.combat().windup() != current) return;
            DeepSeekWhaleSprite sprite = sprite(boss);
            if (sprite == null) return;
            if (preview == null) {
                sprite.clearWindup();
            } else if (preview.live()) {
                sprite.showWindup(current.cast());
                preview.attach();
            }
        });
    }

    public static void release(DeepSeekWhale boss, WhaleCombat.Resolution resolution) {
        if (resolution == null || resolution.result() != Result.RELEASE) return;
        Cast cast = resolution.releasedCast();
        Level level = Dungeon.level;
        long session = boss.sessionId();
        onRender(() -> {
            DeepSeekWhaleSprite sprite = sprite(boss);
            if (sprite == null || Dungeon.level != level || boss.sessionId() != session || !boss.activeEncounter()) return;
            sprite.showRelease(cast);
            BooleanSupplier live = () -> Dungeon.level == level && boss.sessionId() == session && boss.activeEncounter();
            if (cast.skill().isPunch()) {
                punchImpact(boss);
            } else if (cast.skill() == Skill.LEAP) {
                fx(level, cast.landing(), Assets.Effects.DEEPSEEK_WHALE_ARENA, 6, 0.34f, false, live);
            }
        });
    }

    public static boolean canShowFinalPunch(DeepSeekWhale boss) {
        return Gdx.app != null && Game.instance != null && Game.scene() instanceof GameScene
                && !Game.switchingScene() && sprite(boss) != null;
    }

    /** Replaces the old preview with the locked line, without opening another reaction window. */
    public static void finalPunch(DeepSeekWhale boss, Windup ticket, Cast cast, Consumer<Boolean> complete) {
        Level level = Dungeon.level;
        long session = boss.sessionId();
        GameScene scene = (GameScene) Game.scene();
        BooleanSupplier live = () -> Game.scene() == scene && !Game.switchingScene() && Dungeon.level == level
                && boss.sessionId() == session && boss.activeEncounter() && boss.combat().windup() == ticket;
        onRender(() -> {
            if (!live.getAsBoolean()) {
                complete.accept(false);
                return;
            }
            DeepSeekWhaleSprite sprite = sprite(boss);
            if (sprite != null) sprite.showFinalPunchAim(cast);
            FinalPunchCue cue = new FinalPunchCue(live, complete);
            GameScene.effectOverFog(cue);
            if (cue.parent == null) {
                complete.accept(true);
                return;
            }
            for (int cell : cast.dangerCells()) {
                cue.addMarker(level, cell);
            }
        });
    }

    /** The final cue calls these on the render thread, on either side of the native punch effects. */
    public static void beginPunchRelease(DeepSeekWhale boss, Cast cast) {
        DeepSeekWhaleSprite sprite = sprite(boss);
        if (sprite != null) sprite.showRelease(cast);
    }

    public static void punchImpact(DeepSeekWhale boss) {
        Level level = Dungeon.level;
        long session = boss.sessionId();
        fx(level, boss.pos, Assets.Effects.DEEPSEEK_WHALE_ACTION, 0, 0.34f, false,
                () -> Dungeon.level == level && boss.sessionId() == session && boss.activeEncounter());
    }

    public static void bubbleShot(Level level, Mob fish, int cell) {
        onRender(() -> {
            if (Dungeon.level != level || !fish.isAlive()) return;
            if (fish.sprite instanceof LittleWhaleSprite && fish.sprite.parent != null) {
                ((LittleWhaleSprite) fish.sprite).showBubble(cell);
            }
        });
    }

    public static void fishAcknowledges(Level level, Mob fish) {
        onRender(() -> {
            if (Dungeon.level == level && fish.isAlive() && fish.sprite instanceof LittleWhaleSprite
                    && fish.sprite.parent != null && fish.sprite.visible) {
                ((LittleWhaleSprite) fish.sprite).showAcknowledge();
            }
        });
    }

    public static void schoolOrder(Level level, Mob fish, boolean focus, IntSupplier destination, BooleanSupplier live) {
        onRender(() -> {
            if (Dungeon.level == level && live.getAsBoolean()) {
                GameScene.effectOverFog(new OrderMarker(level, fish, focus, destination, live));
            }
        });
    }

    public static void syncStance(DeepSeekWhale boss) {
        Level level = Dungeon.level;
        long session = boss.sessionId();
        Direction shield = boss.combat().shieldDirection();
        boolean dining = boss.combat().dining();
        onRender(() -> {
            DeepSeekWhaleSprite sprite = sprite(boss);
            if (Dungeon.level != level || boss.sessionId() != session || sprite == null) return;
            boolean active = boss.activeEncounter();
            sprite.showMirage(active && boss.mirageActive());
            sprite.showOverclock(active && boss.overclocked());
            if (!active) return;
            sprite.showBubbleShield(shield != null);
            sprite.showStance(shield, dining);
        });
    }

    public static void riceStart(DeepSeekWhale boss) {
        Level level = Dungeon.level;
        onRender(() -> {
            DeepSeekWhaleSprite sprite = sprite(boss);
            if (!(Game.scene() instanceof GameScene) || Dungeon.level != level || sprite == null || !sprite.visible
                    || !boss.activeEncounter() || !boss.combat().dining()) return;
            SpellSprite.show(boss, SpellSprite.FOOD);
            Sample.INSTANCE.play(Assets.Sounds.EAT);
        });
    }

    public static void reefImpact(DeepSeekWhale boss) {
        Level level = Dungeon.level;
        int cell = boss.pos;
        onRender(() -> {
            DeepSeekWhaleSprite sprite = sprite(boss);
            if (Dungeon.level != level || sprite == null || !boss.activeEncounter()) return;
            sprite.showStagger();
            fx(level, cell, Assets.Effects.DEEPSEEK_WHALE_ARENA, 9, 0.40f, false,
                    () -> Dungeon.level == level && boss.activeEncounter());
        });
    }

    /** May be used while a victory result is shown before return. No completion callback. */
    public static void bow(DeepSeekWhale boss) {
        Level level = Dungeon.level;
        long session = boss.sessionId();
        onRender(() -> {
            DeepSeekWhaleSprite sprite = sprite(boss);
            if (Dungeon.level == level && boss.sessionId() == session && sprite != null) sprite.showBow();
        });
    }

    public static void trapSplash(Level level, int cell) {
        onRender(() -> {
            if (Dungeon.level == level) fx(level, cell, Assets.Effects.DEEPSEEK_WHALE_ARENA, 6, 0.34f, false,
                    () -> Dungeon.level == level);
        });
    }

    /** Scene-local armed cues. The native static trap tile stays visible if animation is disabled. */
    public static void showArmedFoam(Level level) {
        for (Trap trap : level.traps.valueList()) {
            if (trap instanceof WhaleFoamTrap && trap.active) {
                fx(level, trap.pos, Assets.Effects.DEEPSEEK_WHALE_ARENA, 3, 1.2f, true,
                        () -> Dungeon.level == level && level.traps.get(trap.pos) == trap && trap.active);
            }
        }
    }

    private static void fx(Level level, int cell, String texture, int first, float duration, boolean loop, BooleanSupplier live) {
        if (level == null || cell < 0 || cell >= level.length() || !SPDSettings.charAnimations()) return;
        Strip clip = new Strip(level, cell, texture, first, duration, loop, live);
        if (loop) GameScene.effectOnFloor(clip);
        else GameScene.effect(clip);
    }

    private static DeepSeekWhaleSprite sprite(DeepSeekWhale boss) {
        return boss.sprite instanceof DeepSeekWhaleSprite && boss.sprite.parent != null
                ? (DeepSeekWhaleSprite) boss.sprite : null;
    }

    private static void onRender(Callback action) {
        if (Gdx.app != null) Game.runOnRenderThread(action);
    }

    private static boolean visible(Level level, int cell) {
        return level == Dungeon.level && level.heroFOV != null && cell >= 0 && cell < level.heroFOV.length && level.heroFOV[cell];
    }

    private static final class Preview {
        final DeepSeekWhale boss;
        final Level level;
        final long session;
        final Windup ticket;
        final Runnable onPainted;
        final int[] cells;
        boolean painted;

        Preview(DeepSeekWhale boss, Level level, long session, Windup ticket, Runnable onPainted) {
            this.boss = boss;
            this.level = level;
            this.session = session;
            this.ticket = ticket;
            this.onPainted = onPainted;
            cells = ticket.cast().dangerCells();
        }

        boolean live() {
            return Dungeon.level == level && boss.sessionId() == session && boss.activeEncounter()
                    && boss.combat().windup() == ticket && !boss.isShowingFinalPunch(ticket);
        }

        void attach() {
            Cast cast = ticket.cast();
            if (cast.skill() == Skill.LEAP) {
                int landing = cast.landing();
                if (validCell(landing)) {
                    GameScene.effectOnFloor(new DashedMarker(this, landing, LANDING, true, false));
                    GameScene.effectOverFog(new DashedMarker(this, landing, LANDING, false, false));
                }
                fx(level, landing, Assets.Effects.DEEPSEEK_WHALE_ACTION, 6, 0.65f, true, this::live);
            } else {
                for (int cell : cells) {
                    if (!validCell(cell)) continue;
                    // Show the initial danger corridor even though tracking may redirect the
                    // actual punch. Only the aim marker can fall back to the hero as a brace cue.
                    boolean trackingAim = cast.isTrackingPunch() && cell == cast.trackingCell();
                    GameScene.effectOverFog(new DamageMarker(level, cell, this::live, this::confirmPaint, trackingAim));
                    if (cell == cast.predictedCell()) {
                        GameScene.effectOverFog(new DashedMarker(this, cell, PREDICTION, false, true));
                    }
                }
            }
        }

        private boolean validCell(int cell) {
            return cell >= 0 && cell < level.length();
        }

        void confirmPaint() {
            if (painted) return;
            painted = true;
            String cue;
            switch (ticket.cast().skill()) {
                case PUNCH: cue = ticket.cast().isTrackingPunch() ? "windup_tracking" : "windup_punch"; break;
                case PREDICT_PUNCH: cue = "windup_predict"; break;
                case LEAP: cue = "windup_leap"; break;
                default: cue = null; break;
            }
            if (cue != null) {
                if (boss.sprite != null && boss.sprite.visible) {
                    boss.yellAtCue(cue.equals("windup_tracking") ? "windup_punch" : cue, ticket);
                }
                GLog.w(Messages.get(DeepSeekWhale.class, cue));
            }
            if (onPainted != null) onPainted.run();
        }
    }

    /** A scene-owned animation clock: works even if the entire punch line is off camera. */
    private static final class FinalPunchCue extends Visual {
        private final BooleanSupplier live;
        private final Consumer<Boolean> complete;
        private final List<DamageMarker> markers = new ArrayList<>();
        private float remaining = 0.5f;
        private boolean firstUpdate = true, finished;

        FinalPunchCue(BooleanSupplier live, Consumer<Boolean> complete) {
            super(0, 0, 0, 0);
            this.live = live;
            this.complete = complete;
            visible = false;
        }

        void addMarker(Level level, int cell) {
            DamageMarker marker = new DamageMarker(level, cell, () -> !finished && live.getAsBoolean(),
                    null, false);
            markers.add(marker);
            GameScene.effectOverFog(marker);
        }

        @Override public void update() {
            boolean stillLive = live.getAsBoolean();
            if (stillLive && firstUpdate) {
                // Do not count the frame that attached the warning, which has not been painted yet.
                firstUpdate = false;
                return;
            }
            if (stillLive && (remaining -= Game.elapsed) > 0f) return;
            finished = true;
            for (DamageMarker marker : markers) {
                if (marker.parent == null) continue;
                marker.killAndErase();
                marker.destroy();
            }
            killAndErase();
            destroy();
            complete.accept(stillLive);
        }

        @Override public void destroy() {
            super.destroy();
            if (!finished) {
                finished = true;
                // Scene teardown must release the parked actor without applying a stale hit.
                complete.accept(false);
            }
        }
    }

    /** Same atlas glyph as TargetedCell bombardments, scoped to this cast instead of the warning registry. */
    private static final class DamageMarker extends Image {
        private final Level level;
        private final int cell;
        private final BooleanSupplier live;
        private final Runnable onPainted;
        private final boolean tracking;
        private boolean painted;

        DamageMarker(Level level, int cell, BooleanSupplier live, Runnable onPainted, boolean tracking) {
            this.level = level;
            this.cell = cell;
            this.live = live;
            this.onPainted = onPainted;
            this.tracking = tracking;
            copy(Icons.get(Icons.TARGET));
            hardlight(BOMBARDMENT_RED);
            point(DungeonTilemap.tileToWorld(cell));
        }

        @Override public void update() {
            if (!live.getAsBoolean()) {
                killAndErase();
                destroy();
            }
        }

        @Override public void draw() {
            if (!live.getAsBoolean()) return;
            int shownAt = cell;
            if (tracking && !visible(level, shownAt) && Dungeon.hero != null) shownAt = Dungeon.hero.pos;
            if (!visible(level, shownAt)) return;
            if (tracking) point(DungeonTilemap.tileToWorld(shownAt));
            super.draw();
            if (!painted) {
                painted = true;
                if (onPainted != null) onPainted.run();
            }
        }
    }

    /** Four small corner strokes are a non-danger cue, intentionally not a targeting icon. */
    private static final class OrderMarker extends Visual {
        private final Level level;
        private final Mob fish;
        private final IntSupplier cell;
        private final BooleanSupplier live;
        private final ColorBlock[] ticks = new ColorBlock[4];

        OrderMarker(Level level, Mob fish, boolean focus, IntSupplier cell, BooleanSupplier live) {
            super(0, 0, DungeonTilemap.SIZE, DungeonTilemap.SIZE);
            this.level = level;
            this.fish = fish;
            this.cell = cell;
            this.live = live;
            int color = focus ? 0xFFE6BD70 : 0xFF7BE9F5;
            for (int i = 0; i < ticks.length; i++) ticks[i] = new ColorBlock(3, 1, color);
        }

        @Override public void update() {
            if (!live.getAsBoolean() || !fish.isAlive() || Dungeon.level != level) {
                killAndErase();
                destroy();
            }
        }

        @Override public void draw() {
            if (!live.getAsBoolean() || !fish.isAlive() || !visible(level, fish.pos) || fish.invisible > 0) return;
            int at = cell.getAsInt();
            if (!visible(level, at)) return;
            PointF tile = DungeonTilemap.tileToWorld(at);
            for (int i = 0; i < ticks.length; i++) {
                ticks[i].x = tile.x + ((i & 1) == 0 ? 1 : 12);
                ticks[i].y = tile.y + (i < 2 ? 2 : 13);
                ticks[i].draw();
            }
        }

        @Override public void destroy() {
            for (ColorBlock tick : ticks) tick.destroy();
            super.destroy();
        }
    }

    /** Cyan landing indicator or purple prediction overlay; neither is a damage marker. */
    private static final class DashedMarker extends Visual {
        private final Preview preview;
        private final int cell;
        private final boolean floor;
        private final List<ColorBlock> marks = new ArrayList<>(8);

        DashedMarker(Preview preview, int cell, int color, boolean floor, boolean inner) {
            super(0, 0, DungeonTilemap.SIZE, DungeonTilemap.SIZE);
            point(DungeonTilemap.tileToWorld(cell));
            this.preview = preview;
            this.cell = cell;
            this.floor = floor;
            if (floor) {
                block(1, 1, 14, 14, color, 0.28f);
            } else {
                int edge = inner ? 3 : 1, opposite = 15 - edge;
                for (int i = 4; i <= 10; i += 6) {
                    block(i, edge, 2, 1, color, 1);
                    block(i, opposite, 2, 1, color, 1);
                    block(edge, i, 1, 2, color, 1);
                    block(opposite, i, 1, 2, color, 1);
                }
            }
        }

        private void block(int dx, int dy, int w, int h, int color, float alpha) {
            ColorBlock block = new ColorBlock(w, h, color);
            block.point(new PointF(x + dx, y + dy));
            block.alpha(alpha);
            marks.add(block);
        }

        @Override public void update() {
            if (!preview.live()) {
                killAndErase();
                destroy();
            }
        }

        @Override public void draw() {
            if (!preview.live() || !visible(preview.level, cell)) return;
            for (ColorBlock mark : marks) {
                mark.camera = camera();
                mark.draw();
            }
            if (!floor && preview.ticket.cast().skill() == Skill.LEAP) preview.confirmPaint();
        }

        @Override public void destroy() {
            for (ColorBlock mark : marks) mark.destroy();
            marks.clear();
            super.destroy();
        }
    }

    /** Optional 16px atlas decor. World timing cannot be affected even when the clip is skipped. */
    private static final class Strip extends Image {
        private final Level level;
        private final int cell, first;
        private final TextureFilm film;
        private final float duration;
        private final boolean loop;
        private final BooleanSupplier live;
        private float elapsed;

        Strip(Level level, int cell, String texture, int first, float duration, boolean loop, BooleanSupplier live) {
            super(texture);
            this.level = level;
            this.cell = cell;
            this.first = first;
            this.duration = duration;
            this.loop = loop;
            this.live = live;
            film = new TextureFilm(TextureCache.get(texture), DungeonTilemap.SIZE, DungeonTilemap.SIZE);
            frame(film.get(first));
            point(DungeonTilemap.tileToWorld(cell));
        }

        @Override public void update() {
            elapsed += Game.elapsed;
            if (!live.getAsBoolean() || !loop && elapsed >= duration) {
                killAndErase();
                destroy();
            } else {
                if (loop) elapsed %= duration;
                frame(film.get(first + Math.min(2, (int) (3f * elapsed / duration))));
            }
        }

        @Override public void draw() {
            if (SPDSettings.charAnimations() && live.getAsBoolean() && visible(level, cell)) super.draw();
        }
    }

    private WhaleTelegraph() { }
}
