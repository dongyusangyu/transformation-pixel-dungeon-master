package com.shatteredpixel.shatteredpixeldungeon.actors.blobs.tboss;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.TowerBossLevel;

/** Visual-only opening mist. It is deliberately not recognized as combat miasma. */
public class PestilencePreludeMist extends PlagueMiasma {

    private boolean clearingForEncounter;

    @Override
    protected int particleColor() {
        return 0xC8C3E8;
    }

    @Override
    protected void evolve() {
        beginEvolution();
        for (int cell = 0; cell < cur.length; cell++) {
            if (cur[cell] > 0) keep(cell, cur[cell]);
        }
    }

    @Override
    public void clear(int cell) {
        int removed = cur != null && cell >= 0 && cell < cur.length ? cur[cell] : 0;
        super.clear(cell);
        notifyExternalClear(removed);
    }

    @Override
    public void fullyClear() {
        int removed = volume;
        super.fullyClear();
        notifyExternalClear(removed);
    }

    public void clearForEncounter() {
        clearingForEncounter = true;
        try {
            fullyClear();
        } finally {
            clearingForEncounter = false;
        }
    }

    private void notifyExternalClear(int removed) {
        if (!clearingForEncounter && removed > 0 && Dungeon.level instanceof TowerBossLevel) {
            ((TowerBossLevel) Dungeon.level).onPestilencePreludeMistClearedExternally(removed);
        }
    }
}
