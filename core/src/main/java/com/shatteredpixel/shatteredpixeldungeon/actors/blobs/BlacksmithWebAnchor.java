package com.shatteredpixel.shatteredpixeldungeon.actors.blobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.returnboss.ExperimentalJumpingSpider;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.WebParticle;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.returnboss.BlacksmithEncounter;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/** Persistent web visuals, deliberately separate from Web's blocking terrain. */
public class BlacksmithWebAnchor extends Blob {
    private final HashMap<Integer, Integer> owners = new HashMap<>();
    private final HashMap<Integer, Long> encounters = new HashMap<>();

    { actPriority = HERO_PRIO + 1; }

    public static boolean place(ExperimentalJumpingSpider owner, int cell) {
        Level level = Dungeon.level;
        if (level == null || level.blobs == null || !level.insideMap(cell) || level.solid[cell]) return false;
        BlacksmithWebAnchor anchors = get(level);
        if (anchors != null && anchors.owners.containsKey(cell)) return contains(owner, cell);
        anchors = Blob.seed(cell, 1, BlacksmithWebAnchor.class, level);
        anchors.owners.put(cell, owner.id());
        anchors.encounters.put(cell, owner.encounterId);
        level.flamable[cell] = true;
        GameScene.add(anchors);
        return true;
    }

    public static boolean contains(ExperimentalJumpingSpider owner, int cell) {
        BlacksmithWebAnchor anchors = get(Dungeon.level);
        return anchors != null && owner != null && Integer.valueOf(owner.id()).equals(anchors.owners.get(cell))
                && Long.valueOf(owner.encounterId).equals(anchors.encounters.get(cell))
                && anchors.cur != null && cell >= 0 && cell < anchors.cur.length && anchors.cur[cell] > 0;
    }

    public static boolean existsAt(int cell) {
        BlacksmithWebAnchor anchors = get(Dungeon.level);
        return anchors != null && anchors.cur != null && cell >= 0 && cell < anchors.cur.length
                && anchors.cur[cell] > 0;
    }

    /** Instant fire, freezing and disintegration entry points call this at the affected cell. */
    public static void clearAt(int cell) {
        BlacksmithWebAnchor anchors = get(Dungeon.level);
        if (anchors != null) anchors.clear(cell);
    }

    public static void trample(Char ch) {
        if (ch == null) return;
        BlacksmithWebAnchor anchors = get(Dungeon.level);
        if (anchors != null && anchors.owners.containsKey(ch.pos)
                && !Integer.valueOf(ch.id()).equals(anchors.owners.get(ch.pos))) {
            if (ch instanceof Hero) {
                if (ch.flying) return;
                Buff.prolong(ch, Roots.class, Roots.DURATION);
            }
            anchors.clear(ch.pos);
        }
    }

    public static void clearOwner(ExperimentalJumpingSpider owner) {
        BlacksmithWebAnchor anchors = get(Dungeon.level);
        if (anchors == null) return;
        for (int cell : new ArrayList<>(anchors.owners.keySet())) {
            if (contains(owner, cell)) anchors.clear(cell);
        }
    }

    private static BlacksmithWebAnchor get(Level level) {
        return level == null || level.blobs == null ? null
                : (BlacksmithWebAnchor)level.blobs.get(BlacksmithWebAnchor.class);
    }

    @Override public boolean act() {
        spendConstant(TICK);
        Level level = Dungeon.level;
        for (int cell : new ArrayList<>(owners.keySet())) {
            Actor actor = Actor.findById(owners.get(cell));
            long encounterId = encounters.get(cell);
            BlacksmithEncounter encounter = BlacksmithEncounter.current();
            boolean invalid = !(actor instanceof ExperimentalJumpingSpider)
                    || !((ExperimentalJumpingSpider)actor).isAlive()
                    || ((ExperimentalJumpingSpider)actor).encounterId != encounterId
                    || encounterId != 0 && (encounter == null || encounter.id() != encounterId
                    || !encounter.active() || encounter.phase() != BlacksmithEncounter.PHASE_ONE);
            if (invalid || volumeAt(cell, Fire.class) > 0 || volumeAt(cell, Freezing.class) > 0
                    || volumeAt(cell, CursedFlame.class) > 0) {
                clear(cell);
            } else {
                Char occupant = Actor.findChar(cell);
                if (occupant != null) trample(occupant);
                if (existsAt(cell)) level.flamable[cell] = true;
            }
        }
        return true;
    }

    @Override public void clear(int cell) {
        Integer owner = owners.remove(cell);
        encounters.remove(cell);
        if (cur == null || cell < 0 || cell >= cur.length) return;
        super.clear(cell);
        if (off != null) off[cell] = 0;
        Level level = Dungeon.level;
        if (level != null) {
            Blob web = level.blobs.get(Web.class);
            level.flamable[cell] = (Terrain.flags[level.map[cell]] & Terrain.FLAMABLE) != 0
                    || web != null && web.cur != null && web.cur[cell] > 0;
        }
        Actor actor = owner == null ? null : Actor.findById(owner);
        if (actor instanceof ExperimentalJumpingSpider) ((ExperimentalJumpingSpider)actor).removeAnchor(cell);
    }

    @Override public void fullyClear() {
        for (int cell : new ArrayList<>(owners.keySet())) clear(cell);
        super.fullyClear();
    }

    @Override public void onBuildFlagMaps(Level level) {
        if (cur == null) return;
        for (int cell : owners.keySet()) if (cur[cell] > 0) level.flamable[cell] = true;
    }

    @Override public void use(BlobEmitter emitter) {
        super.use(emitter);
        emitter.pour(WebParticle.FACTORY, .25f);
    }

    @Override public String name() { return Messages.get(this, "name"); }
    @Override public String tileDesc() { return Messages.get(this, "desc"); }

    @Override public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        int[] cells = new int[owners.size()];
        int[] ids = new int[cells.length];
        long[] battles = new long[cells.length];
        int i = 0;
        for (Map.Entry<Integer, Integer> entry : owners.entrySet()) {
            cells[i] = entry.getKey();
            ids[i] = entry.getValue();
            battles[i++] = encounters.get(entry.getKey());
        }
        bundle.put("anchor_cells", cells);
        bundle.put("anchor_owners", ids);
        bundle.put("anchor_encounters", battles);
    }

    @Override public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        owners.clear();
        encounters.clear();
        int[] cells = bundle.getIntArray("anchor_cells");
        int[] ids = bundle.getIntArray("anchor_owners");
        long[] battles = bundle.getLongArray("anchor_encounters");
        for (int i = 0; i < cells.length && i < ids.length && i < battles.length; i++) {
            int cell = cells[i];
            if (cur != null && cell >= 0 && cell < cur.length && cur[cell] > 0) {
                owners.put(cell, ids[i]);
                encounters.put(cell, battles[i]);
            }
        }
    }
}
