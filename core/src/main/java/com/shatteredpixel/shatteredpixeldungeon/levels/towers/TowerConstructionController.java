package com.shatteredpixel.shatteredpixeldungeon.levels.towers;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.TargetedCell;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.RockfallTrap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;

/** A floor-owned countdown; elapsed fractions are persisted relative to the floor. */
public class TowerConstructionController extends Actor {
    private float remaining = 15, scheduledStep;
    private int lastBroadcast = 15;
    private boolean started;
    private int[] rockCells;

    { actPriority = BUFF_PRIO - 1; }

    public static TowerConstructionController active() {
        if (Dungeon.hero == null || !Dungeon.hero.isAlive()
                || !(Dungeon.level instanceof TowerLevel)
                || Dungeon.level instanceof TowerBossLevel
                || Dungeon.level.feeling != Level.Feeling.CONSTRUCTION) return null;
        return ((TowerLevel) Dungeon.level).constructionController();
    }

    public float remaining() {
        return Math.max(0, remaining - (Actor.all().contains(this)
                ? Math.max(0, scheduledStep - cooldown()) : 0));
    }

    void start() {
        // Older saves have no marked cells; allow a full warning before their next impact.
        if (started && remaining <= 2 && rockCells == null) {
            remaining = scheduledStep = 2;
            spend(2 - cooldown());
        }
        // Saved hero time retains a fractional turn after Actor.fixTime().
        if (Dungeon.hero != null && Actor.all().contains(Dungeon.hero)) {
            spend(Math.max(0, Dungeon.hero.cooldown()));
        }
        if (!started) {
            started = true;
            schedule();
        }
        if (remaining <= 2 && rockCells == null) prepareRocks();
        else restoreWarnings();
    }

    @Override protected boolean act() {
        if (active() != this) {
            Actor.remove(this);
            return true;
        }
        remaining = Math.max(0, remaining - scheduledStep);
        if (remaining <= 0) {
            int[] falling = rockCells == null ? new int[0] : rockCells;
            rockCells = null;
            TargetedCell.clear(this);
            // Advance before damage: a death/save during the strike cannot replay it.
            remaining = 15;
            lastBroadcast = 15;
            schedule();
            dropRocks(falling);
        } else {
            if (remaining <= 5 && lastBroadcast > remaining) {
                if (lastBroadcast > 5) GLog.w(Messages.get(this, "warning"));
                lastBroadcast = (int) remaining;
            }
            schedule();
            if (remaining <= 2 && rockCells == null) {
                prepareRocks();
                Dungeon.hero.interrupt();
            }
        }
        return true;
    }

    private void schedule() {
        scheduledStep = remaining > 5 ? remaining - 5
                : remaining > 2 ? remaining - 2 : remaining;
        spend(scheduledStep);
    }

    private void prepareRocks() {
        Level level = Dungeon.level;
        ArrayList<Integer> openCells = new ArrayList<>();
        for (int cell = 0; cell < level.length(); cell++) {
            if (level.insideMap(cell) && !level.solid[cell]) openCells.add(cell);
        }
        // Uniform gaps across the floor, independent of every character's position.
        Random.shuffle(openCells);
        rockCells = new int[Math.round(openCells.size() * .4f)];
        for (int i = 0; i < rockCells.length; i++) rockCells[i] = openCells.get(i);
        Arrays.sort(rockCells);
        restoreWarnings();
    }

    /** Rebuilds visible warnings after scene creation or a field-of-view change. */
    public void restoreWarnings() {
        if (active() != this || rockCells == null) return;
        TargetedCell.clear(this);
        boolean[] visible = Dungeon.level.heroFOV;
        if (visible == null) return;
        for (int cell : rockCells) {
            if (cell < 0 || cell >= visible.length || !visible[cell]) continue;
            TargetedCell warning = GameScene.targetedCell(this, cell, 0xFF0000, remaining());
            if (warning != null) warning.time = Actor.now() + remaining();
        }
    }

    private void dropRocks(int[] falling) {
        Level level = Dungeon.level;
        boolean seen = false;
        for (int cell : falling) {
            if (Game.scene() instanceof GameScene && level.heroFOV != null
                    && level.heroFOV[cell]) {
                CellEmitter.get(cell).start(Speck.factory(Speck.ROCK), .07f, 10);
                seen = true;
            }
        }
        if (seen) {
            if (Camera.main != null) PixelScene.shake(3, .7f);
            Sample.INSTANCE.play(Assets.Sounds.ROCKS);
        }
        RockfallTrap rockfall = new RockfallTrap();
        LinkedHashSet<Char> creatures = new LinkedHashSet<>(Actor.chars());
        creatures.addAll(level.mobs);
        // Resolve the hero last, as lethal damage can start a scene transition.
        creatures.remove(Dungeon.hero);
        creatures.add(Dungeon.hero);
        for (Char creature : creatures) {
            if (creature != null && Arrays.binarySearch(falling, creature.pos) >= 0) {
                rockfall.affectChar(creature, 3);
            }
        }
    }

    @Override public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        boolean activeClock = Actor.all().contains(this);
        float pendingStep = activeClock
                ? Math.min(scheduledStep, Math.max(0, cooldown())) : scheduledStep;
        // Do not persist the hero's not-yet-elapsed arrival offset a second time.
        if (activeClock) bundle.put("time", pendingStep);
        bundle.put("remaining", remaining());
        bundle.put("scheduled_step", pendingStep);
        bundle.put("last_broadcast", lastBroadcast);
        bundle.put("started", started);
        if (rockCells != null) bundle.put("rock_cells", rockCells);
    }

    @Override public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        remaining = bundle.contains("remaining") ? bundle.getFloat("remaining") : 15;
        scheduledStep = bundle.getFloat("scheduled_step");
        lastBroadcast = bundle.contains("last_broadcast") ? bundle.getInt("last_broadcast") : 15;
        started = bundle.getBoolean("started");
        rockCells = bundle.contains("rock_cells") ? bundle.getIntArray("rock_cells") : null;
    }
}
