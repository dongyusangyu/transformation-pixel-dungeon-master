package com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale;

import com.shatteredpixel.shatteredpixeldungeon.custom.whale.ai.WhaleObservationBuilder;
import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleGeometry.Direction;
import com.watabou.utils.Bundle;

import java.util.ArrayDeque;

/** Settled results from this encounter, without coordinates, actor IDs or display text. */
final class WhaleTacticalHistory {
    private static final int LIMIT = 8;

    enum Action {
        RICE, SHIELD, PUNCH, PREDICT_PUNCH, TAIL_SWEEP, LEAP, BUBBLE, ATTACK;

        boolean permits(Result result) {
            switch (this) {
                case RICE: return result == Result.COMPLETED || result == Result.INTERRUPTED;
                case SHIELD: return result == Result.BROKEN || result == Result.INTACT;
                case PUNCH:
                case PREDICT_PUNCH: return result == Result.REEF || BUBBLE.permits(result);
                case TAIL_SWEEP: return result == Result.HIT || result == Result.MISSED;
                case LEAP: return result == Result.LANDED || result == Result.FAILED;
                case BUBBLE: return result == Result.HIT || result == Result.DODGED || result == Result.MISSED;
                case ATTACK: return result == Result.DAMAGED || result == Result.NO_DAMAGE;
                default: return false;
            }
        }
    }

    enum Result { COMPLETED, INTERRUPTED, BROKEN, INTACT, HIT, DODGED, MISSED, REEF, LANDED, FAILED, DAMAGED, NO_DAMAGE }

    private static final class Fact {
        final Action action;
        final Result result;
        final long slot;
        final Direction detail;

        Fact(Action action, Result result, long slot, Direction detail) {
            this.action = action;
            this.result = result;
            this.slot = slot;
            this.detail = result == Result.DODGED ? detail : null;
        }
    }

    private final ArrayDeque<Fact> facts = new ArrayDeque<>(LIMIT);
    private long encounterId;

    void bind(long encounterId) {
        if (this.encounterId != encounterId) facts.clear();
        this.encounterId = encounterId;
    }

    void record(Action action, Result result, long slot, Direction detail) {
        if (encounterId == 0 || slot < 0 || !action.permits(result)) return;
        Fact newest = facts.peekFirst();
        // Consecutive identical basic hits shouldn't crowd all skill outcomes out of the snapshot.
        if (action == Action.ATTACK && newest != null && newest.action == action && newest.result == result
                && slot >= newest.slot && slot - newest.slot <= 1) facts.removeFirst();
        if (facts.size() == LIMIT) facts.removeLast();
        facts.addFirst(new Fact(action, result, slot, detail));
    }

    void appendTo(WhaleObservationBuilder output, long slot) {
        for (Fact fact : facts) {
            if (fact.slot <= slot) {
                output.recentFact(fact.action.name(), fact.result.name(), (int) Math.min(Integer.MAX_VALUE,
                        slot - fact.slot), fact.detail == null ? null : fact.detail.name());
            }
        }
    }

    void storeInBundle(Bundle data) {
        data.put("encounter", encounterId);
        data.put("count", facts.size());
        int i = 0;
        for (Fact fact : facts) {
            Bundle row = new Bundle();
            row.put("action", fact.action);
            row.put("result", fact.result);
            row.put("slot", fact.slot);
            if (fact.detail != null) row.put("detail", fact.detail);
            data.put("fact_" + i++, row);
        }
    }

    void restoreFromBundle(Bundle data, long currentSlot) {
        facts.clear();
        encounterId = data.isNull() ? 0 : data.getLong("encounter");
        if (encounterId == 0) return;
        long newestAcceptedSlot = currentSlot;
        int count = Math.min(LIMIT, data.getInt("count"));
        for (int i = 0; i < count; i++) {
            Bundle row = data.getBundle("fact_" + i);
            if (!row.contains("action") || !row.contains("result") || !row.contains("slot")) continue;
            try {
                Action action = Action.valueOf(row.getString("action"));
                Result result = Result.valueOf(row.getString("result"));
                long slot = row.getLong("slot");
                if (slot < 0 || slot > newestAcceptedSlot || !action.permits(result)) continue;
                Direction detail = row.contains("detail") ? Direction.valueOf(row.getString("detail")) : null;
                facts.addLast(new Fact(action, result, slot, detail));
                newestAcceptedSlot = slot;
            } catch (IllegalArgumentException ignored) {
                // A save from a newer version may have results we don't recognize.
            }
        }
    }
}
