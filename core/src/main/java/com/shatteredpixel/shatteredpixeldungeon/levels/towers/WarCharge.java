package com.shatteredpixel.shatteredpixeldungeon.levels.towers;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Adrenaline;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.WarKnight;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.TargetedCell;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.tboss.WarKnightSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.watabou.noosa.audio.Sample;

import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.IntConsumer;

/** Locked Ballistica route, warned fallbacks, and source-owned charge resolution. */
final class WarCharge {
    static final int ROUTE_COLOR = 0xFF9B43, IMPACT_COLOR = 0xF54B57;
    static final String GROUP = "war_last_stand_charge";
    private static final int IMPACT_DAMAGE = 30, IMPACT_RADIUS = 3;

    private WarCharge() {}

    static int[] plan(TowerBossLevel level, WarKnight owner, int target) {
        Ballistica line = new Ballistica(owner.pos, target, Ballistica.STOP_TARGET);
        int[] route = new int[line.dist + 1];
        route[0] = owner.pos;
        int size = 1;
        for (int i = 1; i <= line.dist; i++) {
            int cell = line.path.get(i);
            if (!canCross(level, owner, cell)) break;
            route[size++] = cell;
        }
        return Arrays.copyOf(route, size);
    }

    static void refreshWarnings(TowerBossLevel level, WarKnight owner, int[] route, float delay) {
        boolean[] shown = new boolean[level.length()];
        for (TargetedCell mark : TargetedCell.all())
            if (mark.belongsTo(owner, GROUP) && level.insideMap(mark.pos)) shown[mark.pos] = true;
        boolean[] sweep = sweptCells(level, route, route.length);
        // Reserve the landing marker before marking the path or its impact area.
        mark(level, owner, route[route.length - 1], IMPACT_COLOR, Icons.SKULL, delay, shown);
        for (int i = 1; i < route.length - 1; i++)
            mark(level, owner, route[i], ROUTE_COLOR, Icons.TARGET, delay, shown);
        for (int i = 0; i < sweep.length; i++) {
            if (sweep[i]) mark(level, owner, i, IMPACT_COLOR, Icons.WARNING, delay, shown);
        }
    }

    private static void mark(TowerBossLevel level, WarKnight owner, int cell, int color,
                             Icons icon, float delay, boolean[] shown) {
        if (shown[cell] || !(level.visited[cell] || level.mapped[cell])) return;
        TargetedCell marker = GameScene.targetedCell(owner, GROUP, cell, color, delay);
        if (marker != null && icon != Icons.TARGET) marker.warningIcon(icon);
        shown[cell] = true;
    }

    static void resolve(WarBattleController battle, TowerBossLevel level, WarKnight owner,
                        int[] route, Object damage) {
        int length = 1;
        for (int i = 1; i < route.length && active(battle, owner); i++) {
            int cell = route[i];
            if (!canCross(level, owner, cell)) break;
            if (level.isDestructibleBossCover(cell)) level.destroyBossCover(cell);
            if (!legalStep(level, owner, cell)) break;
            length = i + 1;
        }
        int dx = Integer.compare(route[route.length - 1] % level.width(), route[0] % level.width());
        int dy = Integer.compare(route[route.length - 1] / level.width(), route[0] / level.width());
        Set<Integer> path = new HashSet<>();
        for (int i = 0; i < length; i++) path.add(route[i]);
        boolean[] sweep = sweptCells(level, route, length);
        Set<Char> sweptTargets = new LinkedHashSet<>();
        for (int cell = 0; cell < sweep.length; cell++) {
            if (!sweep[cell]) continue;
            Char target = Actor.findChar(cell);
            if (target != null && target != owner) sweptTargets.add(target);
        }

        // Clear the centerline first so the knight can use its planned landing.
        Set<Char> affected = new HashSet<>();
        for (int i = 1; i < length && active(battle, owner); i++) {
            Char target = Actor.findChar(route[i]);
            if (target == null || target == owner || !target.isAlive() || !affected.add(target)) continue;
            push(level, target, -dy, dx, true, path, damage);
            grantAdrenaline(battle, owner, target);
        }

        if (!active(battle, owner)) return;
        for (int i = length - 1; i >= 0; i--) {
            int cell = route[i];
            Char occupant = Actor.findChar(cell);
            if ((occupant != null && occupant != owner) || !legalStep(level, owner, cell)) continue;
            int old = owner.pos;
            owner.pos = cell;
            if (owner.sprite != null) {
                if (old != cell && owner.sprite.parent != null && (level.heroFOV[old] || level.heroFOV[cell])) {
                    if (owner.sprite instanceof WarKnightSprite && SPDSettings.charAnimations())
                        ((WarKnightSprite) owner.sprite).charge();
                    owner.sprite.jump(old, cell, null); // Visual only; never holds an Actor open.
                } else owner.sprite.place(cell);
            }
            if (old != cell) level.occupyCell(owner);
            if (!active(battle, owner)) return;
            Sample.INSTANCE.play(Assets.Sounds.BLAST);
            if (GameScene.fogReady() && level.heroFOV[cell]) CellEmitter.center(cell).burst(BlastParticle.FACTORY, 14);
            Set<Char> targets = new LinkedHashSet<>();
            forEachFootprintCell(level, cell, cell, pos -> {
                Char target = Actor.findChar(pos);
                if (target != null && target != owner) targets.add(target);
            });
            for (Char target : targets) {
                if (!active(battle, owner)) break;
                if (!target.isAlive()) continue;
                int hit = IMPACT_DAMAGE - target.drRoll();
                if (hit > 0) target.damage(hit, damage, DamageTag.PHYSICAL);
            }
            sweptTargets.addAll(targets);
            for (Char target : sweptTargets) {
                if (!active(battle, owner)) break;
                if (!target.isAlive() || !affected.add(target)) continue;
                int source = target.pos;
                int center = targets.contains(target) ? cell : nearestRouteCell(level, route, length, source);
                int pushX = Integer.compare(source % level.width(), center % level.width());
                int pushY = Integer.compare(source / level.width(), center / level.width());
                push(level, target, pushX, pushY, false, path, damage);
                grantAdrenaline(battle, owner, target);
            }
            return;
        }
    }

    private static void grantAdrenaline(WarBattleController battle, WarKnight owner, Char target) {
        if (active(battle, owner) && target.isAlive() && target.alignment == owner.alignment)
            Buff.affectUnadjusted(target, Adrenaline.class, Adrenaline.DURATION);
    }

    private static int nearestRouteCell(TowerBossLevel level, int[] route, int length, int source) {
        int center = route[0], distance = level.distance(source, center);
        for (int i = 1; i < length; i++) {
            int nextDistance = level.distance(source, route[i]);
            if (nextDistance < distance) {
                center = route[i];
                distance = nextDistance;
            }
        }
        return center;
    }

    private static void push(TowerBossLevel level, Char target, int dx, int dy, boolean eitherSide,
                             Set<Integer> route, Object damage) {
        int source = target.pos, width = level.width();
        int x = source % width, y = source / width;
        int best = source, bestDistance = 0;
        for (int sign = 1; sign >= (eitherSide ? -1 : 1); sign -= 2) {
            for (int distance = 1; distance <= 2; distance++) {
                int nx = x + dx * sign * distance, ny = y + dy * sign * distance;
                if (nx <= 0 || nx >= width - 1 || ny <= 0 || ny >= level.height() - 1) break;
                int cell = nx + ny * width;
                if (!legalStep(level, target, cell) || route.contains(cell) || Actor.findChar(cell) != null) break;
                if (distance > bestDistance) { best = cell; bestDistance = distance; }
            }
        }
        if (best != source)
            WandOfBlastWave.placeKnockbackImmediately(target, new Ballistica(source, best, Ballistica.PROJECTILE),
                    bestDistance, damage, null);
    }

    private static boolean legalStep(TowerBossLevel level, Char actor, int cell) {
        return level.insideMap(cell) && level.passable[cell] && !level.solid[cell] && !level.pit[cell]
                && (!Char.hasProp(actor, Char.Property.LARGE) || level.openSpace[cell]);
    }

    private static boolean canCross(TowerBossLevel level, Char actor, int cell) {
        return legalStep(level, actor, cell) || level.isDestructibleBossCover(cell);
    }

    static boolean validRoute(TowerBossLevel level, int[] route) {
        if (route.length == 0 || route.length > Math.max(level.width(), level.height())) return false;
        for (int i = 0; i < route.length; i++) {
            if (!level.insideMap(route[i]) || i > 0 && !level.adjacent(route[i - 1], route[i])) return false;
        }
        return true;
    }

    private static boolean active(WarBattleController battle, WarKnight owner) {
        return Dungeon.hero != null && Dungeon.hero.isAlive()
                && battle.phase() == WarBattleRules.Phase.LAST_STAND && battle.liveOwner() == owner;
    }

    private static boolean[] sweptCells(TowerBossLevel level, int[] route, int length) {
        boolean[] cells = new boolean[level.length()];
        for (int i = 0; i < length; i++) {
            int from = i > 0 ? route[i - 1] : route[i];
            forEachFootprintCell(level, from, route[i], cell -> cells[cell] = true);
        }
        return cells;
    }

    private static void forEachFootprintCell(TowerBossLevel level, int from, int to, IntConsumer consumer) {
        int width = level.width();
        int x1 = from % width, x2 = to % width, y1 = from / width, y2 = to / width;
        // Cover the whole step, including the two corners between consecutive diagonal squares.
        int left = Math.max(1, Math.min(x1, x2) - IMPACT_RADIUS);
        int right = Math.min(width - 2, Math.max(x1, x2) + IMPACT_RADIUS);
        int top = Math.max(1, Math.min(y1, y2) - IMPACT_RADIUS);
        int bottom = Math.min(level.height() - 2, Math.max(y1, y2) + IMPACT_RADIUS);
        for (int cy = top; cy <= bottom; cy++)
            for (int cx = left; cx <= right; cx++)
                consumer.accept(cx + cy * width);
    }
}
