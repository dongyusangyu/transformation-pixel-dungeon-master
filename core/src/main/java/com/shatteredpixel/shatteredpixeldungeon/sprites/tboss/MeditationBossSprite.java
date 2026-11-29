package com.shatteredpixel.shatteredpixeldungeon.sprites.tboss;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.MeditationBoss;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.Game;
import com.watabou.noosa.TextureFilm;

public class MeditationBossSprite extends MobSprite {
    private static final float REST = 0.720f;
    private static final float PULSE = 0.340f;

    private final Animation intact;
    private final Animation broken;
    private Flare meditationLight;

    public MeditationBossSprite() {
        texture(Assets.Sprites.MEDITATION_BOSS);
        TextureFilm film = new TextureFilm(texture, 32, 32);
        intact = new Animation(1, true).frames(film, 0, 1);
        broken = new Animation(1, true).frames(film, 2, 3);
        idle = intact;
        run = intact;
        attack = new Animation(10, false).frames(film, 0);
        zap = attack.clone();
        operate = attack.clone();
        die = attack.clone();
        play(idle);
    }

    @Override
    public void turnTo(int from, int to) {
        // The asymmetric hand sign and eye always face the same way.
        flipHorizontal = false;
    }

    @Override
    public void update() {
        if (ch instanceof MeditationBoss && ch.isAlive()) {
            MeditationBoss boss = (MeditationBoss) ch;
            if (parent != null) boss.restoreEncounterWarnings();
            Animation appearance = boss.brokenAppearance() ? broken : intact;
            if (idle != appearance) {
                idle = run = appearance;
                attack.frames(idle.frames[0]);
                zap.frames(idle.frames[0]);
                operate.frames(idle.frames[0]);
                play(idle);
            }
            if (boss.meditating() && parent != null) {
                if (meditationLight == null) {
                    meditationLight = new Flare(6, 18);
                    meditationLight.color(0x9ABCD4, true);
                    meditationLight.alpha(0.33f);
                    meditationLight.angularSpeed = 25;
                    meditationLight.show(parent, center(), 0);
                }
                meditationLight.point(center());
                meditationLight.visible = visualEffectsVisible();
            } else {
                clearMeditationLight();
            }
        } else {
            clearMeditationLight();
        }
        super.update();
    }

    @Override
    protected synchronized void updateAnimation() {
        if (curAnim != intact && curAnim != broken) {
            super.updateAnimation();
            return;
        }
        frameTimer = (frameTimer + Game.elapsed) % (REST + PULSE);
        int nextFrame = frameTimer < REST ? 0 : 1;
        if (nextFrame != curFrame) {
            curFrame = nextFrame;
            frame(curAnim.frames[curFrame]);
        }
    }

    @Override
    public void die() {
        clearMeditationLight();
        die.frames(idle.frames[0]);
        super.die();
    }

    @Override
    public void kill() {
        clearMeditationLight();
        super.kill();
    }

    @Override
    public void destroy() {
        clearMeditationLight();
        super.destroy();
    }

    private void clearMeditationLight() {
        if (meditationLight != null) {
            meditationLight.killAndErase();
            meditationLight = null;
        }
    }
}
