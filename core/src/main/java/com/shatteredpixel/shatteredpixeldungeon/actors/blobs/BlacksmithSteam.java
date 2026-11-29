package com.shatteredpixel.shatteredpixeldungeon.actors.blobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.returnboss.BSOmega;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.returnboss.BlacksmithEncounter;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Bundle;
import com.watabou.utils.Bundlable;

import java.util.ArrayList;
import java.util.Arrays;

/** Fixed, harmless coverage; independent leases preserve overlapping vents and their clocks. */
public class BlacksmithSteam extends Blob {
    private final ArrayList<Cloud> clouds = new ArrayList<>();
    private float lastTime = Float.NaN;

    public static void place(BSOmega owner, int[] cells, float turns) {
        Level level = Dungeon.level;
        if (owner == null || !owner.isAlive() || level == null || level.blobs == null
                || cells == null || !(turns > 0f) || Float.isInfinite(turns)) return;
        boolean[] included = new boolean[level.length()];
        int count = 0;
        for (int cell : cells) {
            if (cell >= 0 && cell < included.length && level.insideMap(cell)
                    && !level.solid[cell] && !included[cell]) {
                included[cell] = true;
                count++;
            }
        }
        if (count == 0) return;
        int[] coverage = new int[count];
        for (int cell = 0, i = 0; cell < included.length; cell++) {
            if (included[cell]) coverage[i++] = cell;
        }
        BlacksmithSteam steam = get();
        if (steam == null) steam = Blob.seed(coverage[0], 1, BlacksmithSteam.class);
        steam.settle();
        Cloud cloud = new Cloud();
        cloud.owner = owner.id();
        cloud.encounter = owner.encounterId;
        cloud.cells = coverage;
        cloud.remaining = turns;
        steam.clouds.add(cloud);
        steam.rebuild();
        steam.cleanEnvironment();
        GameScene.add(steam);
        steam.schedule();
    }

    public static void clearOwner(BSOmega owner) {
        BlacksmithSteam steam = get();
        if (steam == null || owner == null) return;
        steam.settle();
        steam.clouds.removeIf(cloud -> cloud.owner == owner.id() && cloud.encounter == owner.encounterId);
        steam.rebuild();
        steam.schedule();
    }

    public static void clearEncounter(long encounterId) {
        BlacksmithSteam steam = get();
        if (steam == null) return;
        steam.settle();
        steam.clouds.removeIf(cloud -> cloud.encounter == encounterId);
        steam.rebuild();
        steam.schedule();
    }

    private static BlacksmithSteam get() {
        return Dungeon.level == null || Dungeon.level.blobs == null ? null
                : (BlacksmithSteam)Dungeon.level.blobs.get(BlacksmithSteam.class);
    }

    @Override protected void onAdd() {
        // Actor's local clock is restored after bundles; never persist absolute deadlines.
        if (Float.isNaN(lastTime)) lastTime = Actor.absoluteTime();
        rebuild();
    }

    private void settle() {
        float now = Actor.absoluteTime();
        float elapsed = Float.isNaN(lastTime) ? 0f : Math.max(0f, now - lastTime);
        lastTime = now;
        for (Cloud cloud : clouds) cloud.remaining = Math.max(0f, cloud.remaining - elapsed);
        clouds.removeIf(cloud -> cloud.remaining <= 0f);
    }

    private boolean validOwner(Cloud cloud) {
        Actor actor = Actor.findById(cloud.owner);
        if (!(actor instanceof BSOmega) || !((BSOmega)actor).isAlive()
                || ((BSOmega)actor).encounterId != cloud.encounter) return false;
        BlacksmithEncounter encounter = BlacksmithEncounter.current();
        return cloud.encounter == 0 || encounter != null && encounter.id() == cloud.encounter
                && encounter.active() && !encounter.cleaningUp();
    }

    @Override public boolean act() {
        settle();
        clouds.removeIf(cloud -> !validOwner(cloud));
        rebuild();
        cleanEnvironment();
        schedule();
        return true;
    }

    private void schedule() {
        float delay = TICK;
        for (Cloud cloud : clouds) delay = Math.min(delay, cloud.remaining);
        timeToNow();
        spendConstant(delay);
    }

    private void rebuild() {
        if (cur == null) cur = new int[Dungeon.level.length()];
        if (off == null) off = new int[cur.length];
        Arrays.fill(cur, 0);
        Arrays.fill(off, 0);
        area.setEmpty();
        volume = 0;
        for (Cloud cloud : clouds) for (int cell : cloud.cells) {
            if (cell >= 0 && cell < cur.length && cur[cell] == 0) {
                cur[cell] = 1;
                volume++;
                area.union(cell % Dungeon.level.width(), cell / Dungeon.level.width());
            }
        }
        if (emitter != null) {
            if (volume == 0) {
                emitter.on = false;
                emitter.kill();
            } else if (!emitter.alive) {
                emitter.revive();
                use(emitter);
            }
        }
    }

    private void cleanEnvironment() {
        if (volume == 0) return;
        // clear() owns each Blob's caches/volume; off must also be erased before its next swap.
        for (Blob blob : new ArrayList<>(Dungeon.level.blobs.values())) {
            if (blob instanceof SacrificialFire || !(blob instanceof Fire || blob instanceof Inferno
                    || blob instanceof CursedFlame || blob instanceof Freezing || blob instanceof Blizzard)) continue;
            for (int cell = 0; cell < cur.length; cell++) if (cur[cell] > 0) {
                if (blob.cur != null && cell < blob.cur.length) blob.clear(cell);
                if (blob.off != null && cell < blob.off.length) blob.off[cell] = 0;
            }
        }
    }

    @Override public void clear(int cell) {
        settle();
        for (Cloud cloud : clouds) {
            cloud.cells = Arrays.stream(cloud.cells).filter(covered -> covered != cell).toArray();
        }
        clouds.removeIf(cloud -> cloud.cells.length == 0);
        rebuild();
    }

    @Override public void fullyClear() {
        clouds.clear();
        rebuild();
    }

    @Override public void use(BlobEmitter emitter) {
        super.use(emitter);
        // PaleMiasma's particle recipe only; none of its plague or terrain behavior.
        emitter.pour(new Emitter.Factory() {
            @Override public void emit(Emitter source, int index, float x, float y) {
                Speck particle = (Speck)source.recycle(Speck.class);
                particle.reset(index, x, y, Speck.TOXIC);
                particle.hardlight(0xC8C3E8);
            }
        }, .25f);
    }

    @Override public String name() { return Messages.get(this, "name"); }

    @Override public String tileDesc() { return Messages.get(this, "desc"); }

    @Override public void storeInBundle(Bundle bundle) {
        settle();
        rebuild();
        super.storeInBundle(bundle);
        bundle.put("steam_clouds", clouds);
    }

    @Override public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        clouds.clear();
        for (Bundlable saved : bundle.getCollection("steam_clouds")) {
            if (saved instanceof Cloud && ((Cloud)saved).remaining > 0f) clouds.add((Cloud)saved);
        }
        lastTime = Float.NaN;
        // Dungeon.level is not bound until the entire floor bundle has been restored.
    }

    public static class Cloud implements Bundlable {
        private int owner;
        private long encounter;
        private int[] cells = new int[0];
        private float remaining;

        @Override public void storeInBundle(Bundle bundle) {
            bundle.put("owner", owner);
            bundle.put("encounter", encounter);
            bundle.put("cells", cells);
            bundle.put("remaining", remaining);
        }

        @Override public void restoreFromBundle(Bundle bundle) {
            owner = bundle.getInt("owner");
            encounter = bundle.getLong("encounter");
            cells = bundle.getIntArray("cells");
            remaining = bundle.getFloat("remaining");
        }
    }
}
