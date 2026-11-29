package com.shatteredpixel.shatteredpixeldungeon.levels.towers;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.war.PrimordialHero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.WarKnight;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Coordinates for one commit only; not a second persistent seat or future-wave authority. */
final class WarDeploymentPlan {
    final TowerBossLevel level;
    final int ownerId, width, height;
    final String encounterToken;
    final TowerBossLayout.ArenaBounds bounds;
    final Hero hero;
    final WarKnight owner;
    final List<WarShadowTemplates.WavePlan> recipes;
    final List<PrimordialHero> living;
    final Map<Mob, Integer> moves;
    final Map<Integer, Integer> terrainChanges;
    final Set<Integer> webCells, smokeCells;
    final boolean initial;
    private final WarBattleController.Preparation preparation;
    private final int[] primordials, shadows;
    private final int wave, eye;

    WarDeploymentPlan(TowerBossLevel level, Hero hero, WarKnight owner, int ownerId, String encounterToken,
            TowerBossLayout.ArenaBounds bounds, WarBattleController.Preparation preparation,
            int[] primordials, int wave, int eye, int[] shadows,
            List<WarShadowTemplates.WavePlan> recipes, List<PrimordialHero> living, boolean initial,
            Map<Mob, Integer> moves, Map<Integer, Integer> terrainChanges, Set<Integer> webCells, Set<Integer> smokeCells) {
        this.level = level; this.ownerId = ownerId; this.encounterToken = encounterToken;
        this.hero = hero; this.owner = owner;
        this.recipes = Collections.unmodifiableList(new ArrayList<>(recipes));
        this.living = Collections.unmodifiableList(new ArrayList<>(living)); this.initial = initial;
        this.moves = Collections.unmodifiableMap(new LinkedHashMap<>(moves));
        this.terrainChanges = Collections.unmodifiableMap(new LinkedHashMap<>(terrainChanges));
        this.webCells = Collections.unmodifiableSet(new LinkedHashSet<>(webCells));
        this.smokeCells = Collections.unmodifiableSet(new LinkedHashSet<>(smokeCells));
        this.width = level.width(); this.height = level.height(); this.bounds = bounds;
        this.preparation = preparation; this.primordials = primordials.clone();
        this.wave = wave; this.eye = eye; this.shadows = shadows.clone();
    }

    WarBattleController.Preparation preparation() { return preparation; }
    int[] primordialCells() { return primordials.clone(); }
    int waveIndex() { return wave; }
    int eyeCell() { return eye; }
    int[] shadowCells() { return shadows.clone(); }
    boolean reserves(int cell) {
        if ((cell >= preparation.heroCell && cell <= preparation.bossCell) || cell == eye) return true;
        for (int c : primordials) if (c == cell) return true;
        for (int c : shadows) if (c == cell) return true;
        return false;
    }
}
