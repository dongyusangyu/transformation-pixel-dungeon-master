package com.shatteredpixel.shatteredpixeldungeon.levels.towers;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.TowerBoss;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.WarKnight;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.TargetedCell;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

import java.util.LinkedHashSet;
import java.util.Set;

/** Holds the locked P3 action on the same persisted world clock as the controller. */
final class WarLastStandActions {
    private static final String GROUP = "war_last_stand_bombardment";
    private static final int BOMB_DAMAGE = 20;
    private static final int SAFE_COLOR = 0x76D4F4;
    private static final int LOW_COLOR = 0xFFE45C, MID_COLOR = 0xFF913C, HIGH_COLOR = 0xFF4646;
    private float bombardReadyAt, chargeReadyAt, effectAt;
    private float resolvedAt = Float.NEGATIVE_INFINITY;
    private int origin = -1, consumed;
    private int[] centers, chargeRoute;
    private transient WarBombardmentGeometry.Plan geometry;
    private transient boolean resolving;

    void start(float elapsed) {
        clear();
        resolvedAt = Float.NEGATIVE_INFINITY;
        bombardReadyAt = elapsed + WarBattleRules.BOMBARD_COOLDOWN;
        chargeReadyAt = elapsed + WarBattleRules.CHARGE_COOLDOWN;
    }

    boolean act(TowerBossLevel level, WarKnight owner, float elapsed, boolean canStart) {
        if (resolving || resolvedAt == elapsed) return true;
        if (pending()) {
            // Only the controller commits impact, after same-time native damage ticks.
            if (!WarBattleRules.deadlineReached(elapsed, effectAt)) refreshWarnings(level, owner, elapsed);
            return true;
        }
        Hero hero = Dungeon.hero;
        if (!canStart || hero == null || !hero.isAlive() || !level.insideMap(hero.pos)) return false;
        if (WarBombardmentGeometry.isInsideInnerArea(level, owner.pos, hero.pos)) {
            if (!WarBattleRules.deadlineReached(elapsed, chargeReadyAt)) return false;
            chargeRoute = WarCharge.plan(level, owner, hero.pos);
            effectAt = elapsed + TowerBoss.protectedWarningDelay(WarBattleRules.CHARGE_WARNING);
            refreshWarnings(level, owner, elapsed);
            owner.announceCharge();
            return true;
        }
        if (!WarBattleRules.deadlineReached(elapsed, bombardReadyAt)) return false;

        origin = owner.pos;
        geometry = WarBombardmentGeometry.plan(level, origin);
        centers = geometry.centers().stream().mapToInt(Integer::intValue).toArray();
        effectAt = elapsed + TowerBoss.protectedWarningDelay(WarBattleRules.BOMBARD_WARNING);
        consumed = 0;
        refreshWarnings(level, owner, elapsed);
        owner.announceBombardment();
        return true;
    }

    private boolean pending() {
        return centers != null || chargeRoute != null;
    }

    float timeUntilEffect(float elapsed) {
        return pending() ? effectAt - elapsed : Float.POSITIVE_INFINITY;
    }

    boolean resolveDue(WarBattleController battle, TowerBossLevel level, WarKnight owner, float elapsed) {
        if (resolving || !pending() || !active(battle, owner)
                || !WarBattleRules.deadlineReached(elapsed, effectAt)) return false;
        resolvedAt = elapsed;
        if (centers != null) resolveBombardment(battle, level, owner, elapsed);
        else resolveCharge(battle, level, owner, elapsed);
        return true;
    }

    void refreshWarnings(TowerBossLevel level, WarKnight owner, float elapsed) {
        if (resolving) return;
        if (chargeRoute != null) {
            if (WarCharge.validRoute(level, chargeRoute)) WarCharge.refreshWarnings(level, owner, chargeRoute, effectAt - elapsed);
            return;
        }
        if (centers == null) return;
        WarBombardmentGeometry.Plan plan = geometry(level);
        if (plan == null) return;
        boolean[] shown = new boolean[level.length()];
        for (TargetedCell cell : TargetedCell.all()) {
            if (cell.belongsTo(owner, GROUP) && cell.pos >= 0 && cell.pos < shown.length) shown[cell.pos] = true;
        }
        for (int cell = 0; cell < shown.length; cell++) {
            if (shown[cell] || !level.insideMap(cell) || !(level.visited[cell] || level.mapped[cell])) continue;
            boolean safe = plan.isInsideInnerArea(cell);
            int hits = plan.coverageAt(cell);
            if (!safe && hits == 0) continue;
            int color = safe ? SAFE_COLOR : hits <= 3 ? LOW_COLOR : hits <= 6 ? MID_COLOR : HIGH_COLOR;
            TargetedCell mark = GameScene.targetedCell(owner, GROUP, cell, color, effectAt - elapsed);
            if (mark != null) {
                if (safe) mark.warningIcon(Icons.CHECKED);
                else if (hits > 6) mark.warningIcon(Icons.WARNING);
                else if (hits > 3) mark.warningIcon(Icons.PLUS);
            }
        }
    }

    private void resolveBombardment(WarBattleController battle, TowerBossLevel level, WarKnight owner, float elapsed) {
        WarBombardmentGeometry.Plan plan = geometry(level);
        TargetedCell.clear(owner, GROUP);
        resolving = true;
        try {
            if (plan == null) return;
            Sample.INSTANCE.play(Assets.Sounds.BLAST);
            SkillDamage damage = new SkillDamage(owner);
            while (centers != null && consumed < centers.length && active(battle, owner)) {
                int center = centers[consumed++];
                if (GameScene.fogReady() && level.heroFOV[center])
                    CellEmitter.center(center).burst(BlastParticle.FACTORY, 5);
                Set<Char> targets = new LinkedHashSet<>();
                plan.forEachImpactCell(center, cell -> {
                    Char target = Actor.findChar(cell);
                    if (target != null && target != owner) targets.add(target);
                });
                for (Char target : targets) {
                    if (!active(battle, owner)) break;
                    if (!target.isAlive()) continue;
                    int hit = BOMB_DAMAGE - target.drRoll();
                    if (hit > 0) target.damage(hit, damage, DamageTag.PHYSICAL);
                }
            }
        } finally {
            resolving = false;
            clear();
            bombardReadyAt = elapsed + WarBattleRules.BOMBARD_COOLDOWN;
        }
    }

    private static boolean active(WarBattleController battle, WarKnight owner) {
        return Dungeon.hero != null && Dungeon.hero.isAlive()
                && battle.phase() == WarBattleRules.Phase.LAST_STAND && battle.liveOwner() == owner;
    }

    private void resolveCharge(WarBattleController battle, TowerBossLevel level, WarKnight owner, float elapsed) {
        int[] route = chargeRoute;
        TargetedCell.clear(owner, WarCharge.GROUP);
        resolving = true;
        chargeRoute = null; // no callback can replay the committed displacement or impact
        chargeReadyAt = elapsed + WarBattleRules.CHARGE_COOLDOWN;
        try {
            if (WarCharge.validRoute(level, route)) WarCharge.resolve(battle, level, owner, route, new SkillDamage(owner));
        } finally {
            resolving = false;
        }
    }

    private WarBombardmentGeometry.Plan geometry(TowerBossLevel level) {
        if (geometry == null) geometry = WarBombardmentGeometry.restore(level, origin, centers);
        return geometry;
    }

    void clear() {
        centers = chargeRoute = null; geometry = null; consumed = 0; origin = -1;
    }

    void store(Bundle bundle) {
        bundle.put("war_bombard_ready", bombardReadyAt);
        bundle.put("war_charge_ready", chargeReadyAt);
        if (Float.isFinite(resolvedAt)) bundle.put("war_p3_resolved_at", resolvedAt);
        if (chargeRoute != null) {
            bundle.put("war_charge_route", chargeRoute);
            bundle.put("war_charge_effect", effectAt);
        }
        if (centers != null) {
            bundle.put("war_bombard_origin", origin);
            bundle.put("war_bombard_centers", centers);
            bundle.put("war_bombard_effect", effectAt);
            bundle.put("war_bombard_consumed", consumed);
        }
    }

    void restore(Bundle bundle, float elapsed) {
        start(elapsed);
        if (bundle.contains("war_p3_resolved_at")) {
            float when = bundle.getFloat("war_p3_resolved_at");
            if (Float.isFinite(when) && when <= elapsed) resolvedAt = when;
        }
        if (bundle.contains("war_bombard_ready")) {
            float ready = bundle.getFloat("war_bombard_ready");
            if (Float.isFinite(ready)) bombardReadyAt = ready;
        }
        if (bundle.contains("war_charge_ready")) {
            float ready = bundle.getFloat("war_charge_ready");
            if (Float.isFinite(ready)) chargeReadyAt = ready;
        }
        if (bundle.contains("war_charge_route")) {
            float due = bundle.getFloat("war_charge_effect");
            if (Float.isFinite(due)) {
                chargeRoute = bundle.getIntArray("war_charge_route");
                effectAt = due;
                return;
            }
        }
        if (!bundle.contains("war_bombard_centers")) return;
        float due = bundle.getFloat("war_bombard_effect");
        if (!Float.isFinite(due)) return;
        origin = bundle.getInt("war_bombard_origin");
        centers = bundle.getIntArray("war_bombard_centers");
        consumed = Math.max(0, Math.min(centers.length, bundle.getInt("war_bombard_consumed")));
        effectAt = due;
    }

    /** Dedicated physical packet; never inherits the player's Bomb item or talents. */
    private static final class SkillDamage implements Char.DeathAttribution {
        private final WarKnight owner;
        SkillDamage(WarKnight owner) { this.owner = owner; }
        @Override public Char responsibleChar(Char victim) { return owner; }
    }
}
