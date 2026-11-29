package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.war;

import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.WarBattleRules.Phase;
import com.watabou.utils.Bundle;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Reflection;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/** Supplies explicit class-owned inputs; all targeting, costs and effects stay in the native Wand. */
final class WarSpellAdapter {
    private WarSpellAdapter() { }

    static Wand create(Class<? extends Wand> type) { return Reflection.newInstance(type); }

    static Wand.CastContext context(PrimordialMage mage, CastSpec spec, Wand.EffectState state,
                                    BooleanSupplier valid, Consumer<Wand.CastOutcome> completion) {
        return new Wand.CastContext(mage, spec.level, spec.aimCell, spec.charges, spec.growth,
                spec.wardCapacity, state, valid, completion);
    }

    static Wand.CastPreview preview(PrimordialMage mage, Wand wand, CastSpec spec, Wand.EffectState state) {
        return wand.preview(context(mage, spec, state, () -> true, null));
    }

    static Wand.CastHandle cast(PrimordialMage mage, Wand wand, CastSpec spec, Wand.EffectState state,
                                BooleanSupplier valid, Consumer<Wand.CastOutcome> completion) {
        return wand.cast(context(mage, spec, state, valid, completion));
    }

    /** Data only: never an execution Item, authorization closure or second equipment record. */
    static final class CastSpec implements Bundlable {
        enum Stage { PENDING, COMPLETED, CANCELLED }
        enum Intent { ENEMY, WARD, ALLY }
        Class<? extends Wand> type;
        int level, charges, chargeCost, growth, wardCapacity, targetId, aimCell, landingCell;
        int origin;
        int ownerId, casterId, wave;
        long actionId, loanId;
        String token;
        Phase phase;
        Stage stage = Stage.PENDING;
        Intent intent = Intent.ENEMY;
        boolean spent;

        boolean active() { return stage == Stage.PENDING; }

        @Override public void storeInBundle(Bundle b) {
            b.put("type", type); b.put("level", level); b.put("charges", charges);
            b.put("charge_cost", chargeCost); b.put("growth", growth); b.put("ward_capacity", wardCapacity);
            b.put("target_id", targetId); b.put("aim_cell", aimCell); b.put("landing_cell", landingCell);
            b.put("intent", intent); b.put("origin", origin);
            b.put("owner_id", ownerId); b.put("caster_id", casterId); b.put("wave", wave);
            b.put("action_id", actionId); b.put("loan_id", loanId); b.put("token", token);
            b.put("phase", phase); b.put("stage", stage); b.put("spent", spent);
        }
        @Override @SuppressWarnings("unchecked") public void restoreFromBundle(Bundle b) {
            Class<?> savedType = b.getClass("type");
            type = savedType != null && Wand.class.isAssignableFrom(savedType) ? (Class<? extends Wand>) savedType : null;
            level = b.getInt("level"); charges = b.getInt("charges"); chargeCost = b.getInt("charge_cost");
            growth = b.getInt("growth"); wardCapacity = b.getInt("ward_capacity");
            targetId = b.getInt("target_id"); aimCell = b.getInt("aim_cell"); landingCell = b.getInt("landing_cell");
            intent = b.contains("intent") ? b.getEnum("intent", Intent.class) : Intent.ENEMY;
            origin = b.contains("origin") ? b.getInt("origin") : -1;
            ownerId = b.getInt("owner_id"); casterId = b.getInt("caster_id"); wave = b.getInt("wave");
            actionId = b.getLong("action_id"); loanId = b.getLong("loan_id"); token = b.getString("token");
            phase = b.getEnum("phase", Phase.class); stage = b.getEnum("stage", Stage.class); spent = b.getBoolean("spent");
            if (stage == null || phase == null || type == null || intent == null) stage = Stage.CANCELLED;
        }
    }
}
