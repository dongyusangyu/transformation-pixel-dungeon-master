package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.noosa.particles.Emitter;

/** Shows the direction of a karma transfer until the hero takes another action. */
public final class MeditationGatherCue extends Emitter {
    private final Level level = Dungeon.level;
    private final Hero hero;
    private final long actionAtCast;
    private final Char owner;
    private final Char participant;
    private final CharSprite sprite;

    private MeditationGatherCue(Hero hero, Char owner, Char participant, boolean recipient) {
        this.hero = hero;
        this.owner = owner;
        this.participant = participant;
        sprite = participant.sprite;
        actionAtCast = hero.actionSpendCount();
        pos(sprite);
        visible = sprite.visible;
        autoKill = false;
        startDelayed(recipient ? ShadowParticle.RED_CURSE : ShadowParticle.CURSE, 0.12f, 0, 0f);
    }

    public static void show(Char owner, Char participant, boolean recipient) {
        Hero hero = Dungeon.hero;
        if (hero != null && participant.sprite != null) {
            GameScene.effect(new MeditationGatherCue(hero, owner, participant, recipient));
        }
    }

    @Override
    public void update() {
        if (Dungeon.level != level || Dungeon.hero != hero || hero.actionSpendCount() != actionAtCast
                || !hero.isAlive() || !owner.isAlive() || !participant.isAlive()
                || participant.sprite != sprite || !sprite.exists) {
            killAndErase();
            destroy();
            return;
        }
        visible = sprite.visible;
        on = visible;
        super.update();
    }
}
