package com.shatteredpixel.shatteredpixeldungeon.items.wands;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.CursedFlame;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.CursedFlameDamage;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.CursedBurning;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.EXItemSpriteSheet;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

/** A crafted or trap-converted wand that ignites a targeted 3x3 area with cursed flame. */
public class WandOfCursedFlame extends DamageWand {

    private static final float BATTLEMAGE_COOLDOWN = 9f;
    private static final String COOLDOWN_TARGETS = "cursed_flame_cooldown_targets";
    private static final String COOLDOWN_EXPIRES = "cursed_flame_cooldown_expires";
    // High bits identify the floor; low bits are the actor's persistent ID.
    private final HashMap<Long, Float> battlemageCooldowns = new HashMap<>();

    {
        image = EXItemSpriteSheet.WAND_CURSED_FLAME;
        collisionProperties = Ballistica.PROJECTILE;
    }

    @Override public int min(int lvl) { return 2 + lvl; }
    @Override public int max(int lvl) { return 8 + 5 * lvl; }

    public static int flameDuration(int level) {
        return 2 + (Math.max(0, level) + 2) / 3;
    }

    @Override public void onZap(Ballistica bolt) {
        int center = bolt.collisionPos;
        int duration = flameDuration(buffedLvl());
        Char direct = Actor.findChar(center);
        CursedFlame flame = null;
        Set<Char> processed = Collections.newSetFromMap(new IdentityHashMap<Char, Boolean>());

        for (int offset : PathFinder.NEIGHBOURS9) {
            int cell = center + offset;
            if (!CursedFlame.canIgnite(Dungeon.level, cell)) continue;
            flame = Blob.seed(cell, duration, CursedFlame.class);
            Char target = Actor.findChar(cell);
            if (target != null && processed.add(target) && !target.rejectsAttackDelivery(caster()))
                wandProc(target, chargesPerCast());
        }
        if (flame != null) GameScene.add(flame);

        if (direct != null) {
            if (!direct.rejectsAttackDelivery(caster())) {
                applyDirectHit(direct, damageRoll(direct));
                Sample.INSTANCE.play(Assets.Sounds.HIT_MAGIC);
            }
        } else {
            Dungeon.level.pressCell(center);
        }
        Sample.INSTANCE.play(Assets.Sounds.BURNING);
    }

    void applyDirectHit(Char target, int damage) {
        if (target != null) target.damage(damage, this, DamageTag.MAGICAL);
    }

    @Override public void fx(Ballistica bolt, Callback callback) {
        if (!hasCastVisuals()) { callback.call(); return; }
        MagicMissile.boltFromChar(caster().sprite.parent, MagicMissile.CURSED_FLAME,
                caster().sprite, bolt.collisionPos, callback);
        Sample.INSTANCE.play(Assets.Sounds.ZAP);
    }

    @Override public void onHit(MagesStaff staff, Char attacker, Char defender, int damage) {
        CursedBurning burning = defender.buff(CursedBurning.class);
        if (burning == null || !defender.isAlive() || !defender.isActive()) return;

        float now = Actor.absoluteTime();
        for (Iterator<Map.Entry<Long, Float>> it = battlemageCooldowns.entrySet().iterator(); it.hasNext();) {
            if (it.next().getValue() <= now) it.remove();
        }
        long targetKey = ((long) Dungeon.depth << 32) | (defender.id() & 0xffffffffL);
        Float expires = battlemageCooldowns.get(targetKey);
        if (expires != null && expires > now) return;

        float remaining = burning.remaining();
        burning.detach();
        int level = Math.max(0, buffedLvl());
        int extra = Math.round((1f + remaining) * Hero.heroDamageUniformIntRange(1 + level/3, 5 + level/3)
                * procChanceMultiplier(attacker));
        CursedFlameDamage.apply(defender, extra, this);
        CursedBurning.apply(defender, CursedBurning.DURATION);
        battlemageCooldowns.put(targetKey, now + BATTLEMAGE_COOLDOWN);
    }

    @Override public void staffFx(MagesStaff.StaffParticle particle) {
        particle.color(0x60F802);
        particle.am = 0.6f;
        particle.setLifespan(0.6f);
        particle.acc.set(0, -40);
        particle.setSize(0f, 3f);
        particle.shuffleXY(1.5f);
    }

    @Override public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        long[] targets = new long[battlemageCooldowns.size()];
        float[] expires = new float[targets.length];
        int i = 0;
        for (Map.Entry<Long, Float> entry : battlemageCooldowns.entrySet()) {
            targets[i] = entry.getKey();
            expires[i++] = entry.getValue();
        }
        bundle.put(COOLDOWN_TARGETS, targets);
        bundle.put(COOLDOWN_EXPIRES, expires);
    }

    @Override public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        battlemageCooldowns.clear();
        if (!bundle.contains(COOLDOWN_TARGETS) || !bundle.contains(COOLDOWN_EXPIRES)) return;
        long[] targets = bundle.getLongArray(COOLDOWN_TARGETS);
        float[] expires = bundle.getFloatArray(COOLDOWN_EXPIRES);
        for (int i = 0; i < Math.min(targets.length, expires.length); i++) {
            battlemageCooldowns.put(targets[i], expires[i]);
        }
    }

    @Override public String statsDesc() {
        int level = levelKnown ? buffedLvl() : 0;
        return Messages.get(this, "stats_desc", min(level), max(level), flameDuration(level));
    }

    @Override public String upgradeStat2(int level) {
        return Integer.toString(flameDuration(level));
    }

    public static class Recipe extends CraftedWandRecipe {
        public Recipe() {
            super(WandOfMagicMissile.class, WandOfFireblast.class, WandOfCursedFlame.class);
        }
    }
}
