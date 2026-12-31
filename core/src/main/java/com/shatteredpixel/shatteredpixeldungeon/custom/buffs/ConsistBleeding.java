package com.shatteredpixel.shatteredpixeldungeon.custom.buffs;

import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.custom.messages.M;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.effects.Wound;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.Arrays;

public class ConsistBleeding extends Buff{
    private static final int LEGACY_LAYERS = 5;
    protected float[] lasting;
    protected float[] dmg;
    protected float percentDamage=0;
    // Slots after the five legacy slots belong to individual radiation encounters.
    private long[] radiationSources;
    private float[] radiationUpdated;
    private float[] restoredRadiationOffsets;

    {
        type = buffType.NEGATIVE;
    }

    public ConsistBleeding(){
        lasting = new float[LEGACY_LAYERS];
        dmg = new float[LEGACY_LAYERS];
        radiationSources = new long[LEGACY_LAYERS];
        radiationUpdated = new float[LEGACY_LAYERS];
    }

    public boolean newLayer(float time, float damagePerAct){
        for(int i=0;i<5;++i){
            if(lasting[i]<=0f){
                lasting[i]=time;
                dmg[i]=damagePerAct;
                return true;
            }
        }
        return false;
    }

    /** Refreshes only this encounter's layer; duration modifiers are applied by the caller. */
    public ConsistBleeding refreshRadiation(long encounterId, float duration, int damagePerTurn) {
        if (duration <= 0 || damagePerTurn <= 0) return this;
        int slot = -1;
        for (int i = LEGACY_LAYERS; i < lasting.length; i++) {
            accrueRadiation(i);
            if (radiationSources[i] == encounterId) slot = i;
        }
        if (slot == -1) {
            for (int i = LEGACY_LAYERS; i < lasting.length; i++) {
                if (lasting[i] <= 0) {
                    slot = i;
                    break;
                }
            }
        }
        if (slot == -1) {
            slot = lasting.length;
            lasting = Arrays.copyOf(lasting, slot + 1);
            dmg = Arrays.copyOf(dmg, slot + 1);
            radiationSources = Arrays.copyOf(radiationSources, slot + 1);
            radiationUpdated = Arrays.copyOf(radiationUpdated, slot + 1);
        }
        radiationSources[slot] = encounterId;
        lasting[slot] = Math.max(lasting[slot], duration);
        dmg[slot] = damagePerTurn;
        radiationUpdated[slot] = Actor.absoluteTime();
        return this;
    }

    private void accrueRadiation(int slot) {
        if (restoredRadiationOffsets != null) {
            // The next actor action rebases with clearTime/fixTime and native save loading.
            float nextAction = Actor.absoluteTime() + cooldown();
            for (int i = LEGACY_LAYERS; i < lasting.length; i++) {
                radiationUpdated[i] = nextAction + restoredRadiationOffsets[i];
            }
            restoredRadiationOffsets = null;
        }
        float now = Actor.absoluteTime();
        float elapsed = Math.min(Math.max(0, lasting[slot]),
                Math.max(0, now - radiationUpdated[slot]));
        percentDamage += Math.max(0, dmg[slot]) * elapsed;
        lasting[slot] = Math.max(0, lasting[slot] - elapsed);
        radiationUpdated[slot] = now;
        if (lasting[slot] <= 0) dmg[slot] = 0;
    }

    private void settleRadiation() {
        for (int i = LEGACY_LAYERS; i < lasting.length; i++) accrueRadiation(i);
    }

    public void burst(){
        settleRadiation();
        float damage = 0;
        for(int i = 0; i<lasting.length; ++i){
            damage += Math.max(0, dmg[i])*Math.max(0, lasting[i]);
        }
        if (target.sprite != null) {
            target.sprite.showStatus(CharSprite.NEGATIVE, "!!!");
            if (target.sprite.visible) {
                Splash.at( target.sprite.center(), -PointF.PI / 2, PointF.PI / 6,
                        target.sprite.blood(), 30 );
            }
            Wound.hit(target);
        }

        damage *= Random.Float(1.7f, 2.1f);
        // Already elapsed damage is due normally, not part of the remaining-time burst.
        target.damage((int)(damage + percentDamage), this, DamageTag.PHYSICAL, DamageTag.BLEEDING);
        if(target == Dungeon.hero && !target.isAlive()){
            Dungeon.fail(getClass());
            GLog.n(M.L(this, "burst_die"));
        }
        detach();
    }

    public void resetList(){
        percentDamage = 0;
        for(int i=0; i<lasting.length; ++i){
            lasting[i]=0;
            dmg[i]=0;
        }
    }

    public void decreaseTime(){
        for(int i=0; i<LEGACY_LAYERS; ++i){
            lasting[i] = Math.max(0, lasting[i] - TICK);
            if (lasting[i] <= 0) dmg[i] = 0;
        }
    }

    public float oneDamage(){
        settleRadiation();
        float damage = 0;
        for(int i=0; i<lasting.length; ++i){
            if (lasting[i] > 0) damage += Math.max(0, dmg[i]);
        }
        return damage;
    }

    public int getLayer(){
        settleRadiation();
        int layer = 0;
        for(int i=0;i<lasting.length;++i){
            layer += lasting[i]>0f?1:0;
        }
        return layer;
    }

    @Override
    public boolean act(){
        settleRadiation();
        spend(TICK);
        for (int i = 0; i < LEGACY_LAYERS; i++) {
            if (lasting[i] > 0) percentDamage += Math.max(0, dmg[i]);
        }
        target.damageFromDebuff((int)percentDamage, this, DamageTag.PHYSICAL, DamageTag.BLEEDING);

        if (target.sprite != null && target.sprite.visible && target.HT > 0) {
            Splash.at( target.sprite.center(), -PointF.PI / 2, PointF.PI / 6,
                    target.sprite.blood(), Math.min( 10 *(int)percentDamage / target.HT, 10 ) );
        }
        if(target == Dungeon.hero && !target.isAlive()){
            Dungeon.fail(getClass());
            GLog.n(M.L(this, "bleed_die"));
        }

        percentDamage -= (int)percentDamage;

        decreaseTime();

        if(getLayer()==0) detach();

        return true;
    }

    @Override
    public void storeInBundle(Bundle b){
        settleRadiation();
        super.storeInBundle(b);
        b.put("leftTime", lasting);
        b.put("damageLeft", dmg);
        b.put("percentDamage", percentDamage);
        b.put("radiationSources", radiationSources);
        float[] offsets = new float[lasting.length];
        float nextAction = Actor.absoluteTime() + cooldown();
        for (int i = LEGACY_LAYERS; i < lasting.length; i++) {
            offsets[i] = radiationUpdated[i] - nextAction;
        }
        b.put("radiationUpdateOffsets", offsets);
    }

    @Override
    public void restoreFromBundle(Bundle b){
        super.restoreFromBundle(b);
        lasting = b.getFloatArray("leftTime");
        dmg = b.getFloatArray("damageLeft");
        percentDamage = b.getFloat("percentDamage");
        int size = Math.max(LEGACY_LAYERS, lasting.length);
        lasting = Arrays.copyOf(lasting, size);
        dmg = Arrays.copyOf(dmg, size);
        radiationSources = b.contains("radiationSources")
                ? Arrays.copyOf(b.getLongArray("radiationSources"), size) : new long[size];
        radiationUpdated = b.contains("radiationUpdated")
                ? Arrays.copyOf(b.getFloatArray("radiationUpdated"), size) : new float[size];
        restoredRadiationOffsets = b.contains("radiationUpdateOffsets")
                ? Arrays.copyOf(b.getFloatArray("radiationUpdateOffsets"), size) : null;
        for (int i = 0; i < size; i++) {
            if (lasting[i] <= 0) dmg[i] = 0;
        }
    }

    @Override
    public int icon(){
        return BuffIndicator.BLEEDING;
    }

    @Override
    public String desc() {
        return M.L(this, "desc", getLayer(), oneDamage());
    }

    @Override
    public String toString() {
        return M.L(this, "name");
    }

    @Override
    public String heroMessage() {
        return M.L(this, "heromsg");
    }

    @Override
    public float iconFadePercent() {
        return Math.max(0, (5 - getLayer()) / 5f);
    }

}
