package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.returnboss;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Chasm;
import com.shatteredpixel.shatteredpixeldungeon.sprites.LarvaSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class DeformedFlesh extends ParticipantSupport {
    private static final Set<Class<? extends Buff>> PORTABLE = new HashSet<>(Arrays.asList(
            ChampionEnemy.Blazing.class, ChampionEnemy.Projecting.class,
            ChampionEnemy.AntiMagic.class, ChampionEnemy.Giant.class,
            ChampionEnemy.Blessed.class, ChampionEnemy.Growing.class,
            ChampionEnemy.Corrosion.class, ChampionEnemy.Haste.class,
            ChampionEnemy.Holy.class, ChampionEnemy.Transform.class,
            Bless.class, Adrenaline.class, Stamina.class, Haste.class, GreaterHaste.class,
            Fury.class, Barkskin.class, ArcaneArmor.class, MagicImmune.class,
            BlobImmunity.class, FireImbue.class, FrostImbue.class, Barrier.class));

    {
        role = -1;
        spriteClass = LarvaSprite.class;
        HP = HT = 25;
        damageCap = Integer.MAX_VALUE;
        defenseSkill = 12;
        viewDistance = 8;
        properties.add(Property.BOSS_MINION);
    }

    @Override public int damageRoll() { return Random.NormalIntRange(15, 25); }
    @Override public int attackSkill(Char target) { return 30; }
    @Override public int drRoll() { return Random.NormalIntRange(0, 4); }
    @Override protected int attackRadiation() { return 1; }
    @Override void advanceTimers(float elapsed, boolean blocked) { }

    /** Capture before the source is removed. No live Buff, actor or equipment reference is retained. */
    public static Bundle snapshotBuffs(Char source) {
        Bundle snapshot = new Bundle();
        int count = 0, excluded = 0;
        if (source != null) for (Buff buff : source.buffs()) {
            if (PORTABLE.contains(buff.getClass())) {
                Bundle state = new Bundle();
                buff.storeInBundle(state);
                // Actor.add rebases relative time on attachment; never copy the original actor ID.
                state.put("time", buff.cooldown());
                state.put("id", 0);
                state.put("portable_type", buff.getClass());
                snapshot.put("buff_" + count++, state);
            } else if (buff.type == Buff.buffType.POSITIVE || buff instanceof ChampionEnemy) {
                // Keep unsupported types explicit in the saved death event, rather than dropping silently.
                snapshot.put("excluded_" + excluded++, buff.getClass().getName());
            }
        }
        snapshot.put("count", count);
        snapshot.put("excluded_count", excluded);
        return snapshot;
    }

    public static boolean snapshotNeedsLargeSpace(Bundle snapshot) {
        if (snapshot == null) return false;
        for (int i = 0; i < snapshot.getInt("count"); i++) {
            if (snapshot.getBundle("buff_" + i).getClass("portable_type") == ChampionEnemy.Giant.class) return true;
        }
        return false;
    }

    public void inheritBuffs(Bundle snapshot) {
        if (snapshot == null) return;
        for (int i = 0; i < snapshot.getInt("count"); i++) {
            Bundle state = snapshot.getBundle("buff_" + i);
            Class type = state.getClass("portable_type");
            if (!PORTABLE.contains(type) || buff(type) != null) continue;
            Buff copy = (Buff)Reflection.newInstance(type);
            if (copy == null) continue;
            copy.restoreFromBundle(state);
            copy.attachTo(this);
        }
        alignment = Alignment.ENEMY;
    }

    @Override public void die(Object cause) {
        // The shared base deliberately skips Mob.die's reward/revival hooks. Preserve only
        // the explicitly inherited Holy charge during normal death, never administrative cleanup.
        ChampionEnemy.Holy holy = buff(ChampionEnemy.Holy.class);
        if (holy != null && cause != Chasm.class && (encounter() == null || encounter().active())) {
            HP = Math.max(1, HT / 4);
            holy.detach();
            Buff.affect(this, Invulnerability.class, 5f);
            return;
        }
        super.die(cause);
    }
}
