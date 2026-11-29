package com.shatteredpixel.shatteredpixeldungeon.levels.towers;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.tboss.Sewage;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.WarOwned;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.slime.RapidWaterfall.RapidWater;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.Blade_Star.Blade_Stair;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.HallowedGround.HallowedTerrain;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.Stasis;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.WallOfLight.LightWall;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Ghoul.GhoulLifeLink;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.war.WarEquipmentLoans.ReturnReason;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.war.WarMissileAdapter;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tmobs.SweeperReboot;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.SkeletonKey.KeyWall;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import java.util.function.Predicate;

public final class WarBattlefield {
    private WarBattlefield() { }

    public static boolean clearCommand(Level level, WarBattleController battle) {
        return clear(level, battle, false, ReturnReason.COMMAND_END);
    }

    public static boolean clearEncounter(Level level, WarBattleController battle) {
        return clear(level, battle, false, ReturnReason.CLEANUP);
    }

    public static boolean clearWave(Level level, WarBattleController battle) {
        return clear(level, battle, true, null);
    }

    static boolean clearFinalWave(Level level, WarBattleController battle) {
        return clear(level, battle, true, ReturnReason.COMMAND_END);
    }

    private static boolean clear(Level level, WarBattleController battle, boolean waveOnly, ReturnReason reason) {
        if (level == null || level != Dungeon.level || level.mobs == null || battle == null
                || battle.ownerId() <= 0 || battle.encounterToken() == null
                || battle.encounterToken().isEmpty() || battle.loans().returnInProgress()) return false;
        final int owner = battle.ownerId(), wave = battle.waveIndex();
        final String token = battle.encounterToken();
        final Char hero = Dungeon.hero, stasis = Stasis.getStasisAlly();
        Predicate<Mob> selected = mob -> {
            WarOwned source = mob.buff(WarOwned.class);
            return source != null && source.belongsTo(owner, token) && (!waveOnly || source.waveId() == wave
                    && (source.role() == WarOwned.Role.SHADOW || source.role() == WarOwned.Role.EYE
                    || source.role() == WarOwned.Role.REINFORCEMENT));
        };
        Set<Char> roots = roots(level);
        Set<Mob> remove = Collections.newSetFromMap(new IdentityHashMap<Mob, Boolean>());
        for (Char root : roots) if (root instanceof Mob && selected.test((Mob) root)) remove.add((Mob) root);
        GhoulLifeLink.TeardownPlan plan = GhoulLifeLink.planTeardown(level, roots, selected);
        if (plan == null) return false;

        // Wave breaks retire projectiles and marks without surrendering surviving units' equipment.
        // Other exits keep the original-item transaction before retiring its carrier.
        if (reason != null) battle.loans().returnAll(reason);
        else WarMissileAdapter.retireWave(owner, token, wave, roots);
        if (level != Dungeon.level || level.mobs == null || Dungeon.hero != hero || Stasis.getStasisAlly() != stasis
                || battle.ownerId() != owner || !token.equals(battle.encounterToken())
                || battle.waveIndex() != wave || battle.loans().returnInProgress()
                || !roots.equals(roots(level))) return false;
        if (!plan.commit()) return false;

        for (Mob mob : remove) {
            if (mob == stasis) {
                if (Stasis.getStasisAlly() != mob) return false;
                Stasis.discardHeldAlly(mob);
            }
            mob.destroyWithoutRewards();
        }
        if (level != Dungeon.level || level.mobs == null) return false;
        for (Char root : roots(level))
            if (root instanceof Mob && selected.test((Mob) root)) return false;
        // Rescan the actual retained closure as well as the visible/Stasis roots.
        GhoulLifeLink.TeardownPlan remaining = GhoulLifeLink.planTeardown(level, roots(level), selected);
        return remaining != null && remaining.commit();
    }

    /** Usual combat fields; leave fixtures and scripted fields belonging to other encounters alone. */
    static boolean clearsOpeningBlob(Blob blob) {
        return blob instanceof Fire || blob instanceof CursedFlame || blob instanceof Inferno
                || blob instanceof ToxicGas || blob instanceof CorrosiveGas || blob instanceof StenchGas
                || blob instanceof ParalyticGas || blob instanceof ConfusionGas || blob instanceof SmokeScreen
                || blob instanceof Pheromone || blob instanceof Freezing || blob instanceof Blizzard
                || blob instanceof Electricity || blob instanceof Web || blob instanceof RuneWeb
                || blob instanceof StormCloud || blob instanceof Regrowth || blob instanceof Sewage
                || blob instanceof LightWall || blob instanceof KeyWall || blob instanceof HallowedTerrain
                || blob instanceof RapidWater || blob instanceof Blade_Stair;
    }

    static void clearOpeningBlobs(Level level) {
        for (Blob blob : level.blobs.values().toArray(new Blob[0])) {
            if (!clearsOpeningBlob(blob)) continue;
            blob.fullyClear();
            level.blobs.remove(blob.getClass(), blob);
            Actor.remove(blob);
            if (blob.emitter != null) {
                blob.emitter.killAndErase();
                blob.emitter = null;
            }
        }
    }

    static Set<Char> openingRoots(Level level) {
        Set<Char> roots = roots(level);
        roots.addAll(Actor.chars());
        return roots;
    }

    private static Set<Char> roots(Level level) {
        Set<Char> roots = Collections.newSetFromMap(new IdentityHashMap<Char, Boolean>());
        Collections.addAll(roots, level.mobs.toArray(new Mob[0]));
        for (SweeperReboot reboot : level.sweeperReboots)
            if (reboot.isPending()) roots.add(reboot.sweeper());
        if (Dungeon.hero != null) roots.add(Dungeon.hero);
        Char stasis = Stasis.getStasisAlly();
        if (stasis != null) roots.add(stasis);
        return roots;
    }
}
