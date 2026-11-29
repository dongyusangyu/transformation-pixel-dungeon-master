package com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.GreaterHaste;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.noosa.particles.Emitter;

/** The boss's Greater Haste, with a curse aura for its full duration. */
public class MeditationHaste extends GreaterHaste {
    private transient CharSprite auraSprite;
    private transient Emitter aura;

    @Override
    public void fx(boolean on) {
        CharSprite sprite = on && target != null ? target.sprite : null;
        if (sprite == auraSprite && aura != null && aura.exists && aura.parent != null) return;
        stopAura();
        if (sprite != null) {
            aura = sprite.emitter();
            if (aura != null) {
                auraSprite = sprite;
                aura.startDelayed(ShadowParticle.CURSE, 0.14f, 0, 0);
            }
        }
    }

    @Override
    public void detach() {
        // Buff.detach skips fx(false) if the character no longer has a sprite.
        stopAura();
        super.detach();
    }

    private void stopAura() {
        if (aura != null && aura.parent != null) {
            aura.on = false;
            aura.kill();
        }
        aura = null;
        auraSprite = null;
    }
}
