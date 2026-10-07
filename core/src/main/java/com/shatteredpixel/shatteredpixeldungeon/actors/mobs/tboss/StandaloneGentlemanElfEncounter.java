package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.Drunkenness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.Exhilaration;
import com.shatteredpixel.shatteredpixeldungeon.effects.TargetedCell;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.GentlemanElfArena;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

import java.util.ArrayList;

/** Ordinary-floor host for the same cup, illusion and banquet controller used in the tower. */
final class StandaloneGentlemanElfEncounter {

    private static final int ENCOUNTER_RADIUS = 8;

    private StandaloneGentlemanElfEncounter() { }

    static GentlemanElfArena bind(GentlemanElf boss, GentlemanElfArena existing) {
        final GentlemanElfArena[] holder = {existing};
        GentlemanElfArena.Host host = new GentlemanElfArena.Host() {
            @Override public GentlemanElf boss() { return boss; }
            @Override public Iterable<Char> characters() {
                ArrayList<Char> nearby = new ArrayList<>();
                if (Dungeon.level != null) {
                    for (Char character : Actor.chars()) {
                        if (character != null && Dungeon.level.distance(boss.pos, character.pos)
                                <= ENCOUNTER_RADIUS) nearby.add(character);
                    }
                }
                return nearby;
            }
            @Override public void warnBanquet(int turns) {
                if (Dungeon.level == null || boss.sprite == null || boss.sprite.parent == null) return;
                TargetedCell.clear(holder[0]);
                for (int cell = 0; cell < Dungeon.level.length(); cell++) {
                    if (Dungeon.level.passable[cell] && !Dungeon.level.solid[cell]
                            && Dungeon.level.distance(boss.pos, cell) <= ENCOUNTER_RADIUS) {
                        boss.sprite.parent.addToBack(new TargetedCell(cell, 0x7560C9,
                                Math.max(1, turns) * Actor.TICK).ownedBy(holder[0]));
                    }
                }
            }
            @Override public void resolveBanquet(Iterable<Char> targets) {
                TargetedCell.clear(holder[0]);
                for (Char target : targets) boss.markBanquetHit(target);
            }
            @Override public boolean respawnCup() {
                if (Dungeon.level == null || holder[0].cupId() >= 0) return false;
                int cell = freeCell(boss.pos, 3, new ArrayList<>());
                if (cell < 0) return false;
                for (Char character : characters()) {
                    if (character != boss && !(character instanceof GentlemanElfIllusion)
                            && !(character instanceof ElfWineCup)
                            && character.buff(Exhilaration.class) != null) {
                        Drunkenness.affect(character);
                    }
                }
                ElfWineCup cup = new ElfWineCup();
                cup.listener(holder[0]);
                cup.pos = cell;
                GameScene.add(cup, 1f);
                holder[0].cupId(cup.id());
                GLog.n(Messages.get(boss, "cup_spawn"));
                Splash.at(cell, 0x55CC66, 12);
                return true;
            }
            @Override public void onCupDestroyed(Char lastHit) {
                boss.onArenaCupDestroyed(lastHit);
            }
            @Override public void spawnIllusions() {
                if (Dungeon.level == null) return;
                ArrayList<Integer> positions = new ArrayList<>();
                positions.add(boss.pos);
                for (int i = 0; i < 2; i++) {
                    int cell = freeCell(boss.pos, 1, positions);
                    if (cell < 0) break;
                    positions.add(cell);
                }
                Random.shuffle(positions);
                int bossCell = positions.remove(0);
                if (bossCell != boss.pos) {
                    if (boss.sprite != null) ScrollOfTeleportation.appear(boss, bossCell);
                    else {
                        boss.pos = bossCell;
                        Dungeon.level.occupyCell(boss);
                    }
                }
                ArrayList<Integer> ids = new ArrayList<>();
                for (int cell : positions) {
                    GentlemanElfIllusion illusion = new GentlemanElfIllusion(boss);
                    illusion.pos = cell;
                    GameScene.add(illusion, 1f);
                    ids.add(illusion.id());
                }
                int[] values = new int[ids.size()];
                for (int i = 0; i < values.length; i++) values[i] = ids.get(i);
                holder[0].illusionIds(values);
                boss.syncActiveIllusions(values.length);
            }
            @Override public boolean spawnIllusion() {
                if (Dungeon.level == null) return true;
                int cell = freeCell(boss.pos, 1, new ArrayList<>());
                if (cell < 0) return true;
                GentlemanElfIllusion illusion = new GentlemanElfIllusion(boss);
                illusion.pos = cell;
                GameScene.add(illusion, 1f);
                int[] previous = holder[0].illusionIds();
                int[] next = java.util.Arrays.copyOf(previous, previous.length + 1);
                next[next.length - 1] = illusion.id();
                holder[0].illusionIds(next);
                boss.syncActiveIllusions(next.length);
                return true;
            }
            @Override public void showTrueBodyHint() {
                if (Dungeon.hero != null && Dungeon.hero.buff(Drunkenness.class) != null) {
                    Splash.at(boss.pos, 0x4B8C50, 1);
                }
            }
        };
        if (existing == null) holder[0] = new GentlemanElfArena(host);
        else existing.bind(host);
        return holder[0];
    }

    private static int freeCell(int center, int minDistance, ArrayList<Integer> used) {
        ArrayList<Integer> candidates = new ArrayList<>();
        for (int cell = 0; cell < Dungeon.level.length(); cell++) {
            if (Dungeon.level.passable[cell] && !Dungeon.level.solid[cell]
                    && !Dungeon.level.pit[cell] && Dungeon.level.getTransition(cell) == null
                    && Actor.findChar(cell) == null && !used.contains(cell)
                    && Dungeon.level.distance(center, cell) >= minDistance
                    && Dungeon.level.distance(center, cell) <= ENCOUNTER_RADIUS) {
                candidates.add(cell);
            }
        }
        return candidates.isEmpty() ? -1 : Random.element(candidates);
    }
}
