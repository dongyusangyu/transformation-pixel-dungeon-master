package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.war;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.WarOwned;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.HeavyBoomerang;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.PortableBlackHole;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.WarBattleController;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import static com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.war.WarEquipmentLoans.Slot.MISSILE;

public final class WarMissileAdapter {
    private WarMissileAdapter() { }
    /** Graph authority permits native pre-init binding, not unregistered runtime delivery. */
    static boolean isGraphSource(MissileWeapon.SourceScope source, Char caster, Level level) {
        if (source == null || !source.isWellFormed() || !(caster instanceof PrimordialHuntress)
                || level == null || level != Dungeon.level || !caster.isAlive()
                || source.casterId() != caster.id()) return false;
        PrimordialHuntress unit = (PrimordialHuntress) caster;
        if (unit.removalRequested()) return false;
        WarBattleController battle = unit.combatSource();
        if (battle == null || !battle.controls(unit) || source.ownerId() != battle.ownerId()
                || !source.encounterToken().equals(battle.encounterToken())
                || source.waveIndex() != battle.waveIndex() || unit.loanId(MISSILE) != source.heldLoanId()) return false;
        WarEquipmentLoans.Loan loan = battle.loans().loan(source.heldLoanId());
        return loan != null && loan.unitId() == caster.id() && loan.slot() == MISSILE
                && loan.state() == WarEquipmentLoans.State.HELD && loan.item() instanceof MissileWeapon;
    }
    /** Consume actual existing native Buffs; no saved execution, Item inventory or Host scheduling. */
    public static void resumeReturns(WarBattleController battle, Level level,
            Iterable<? extends Char> characters) {
        if (battle == null || level == null || level != Dungeon.level || battle.liveOwner() == null) return;
        List<Char> graph = snapshot(characters);
        for (Char caster : graph) if (caster instanceof PrimordialHuntress) {
            PrimordialHuntress unit = (PrimordialHuntress) caster;
            WarOwned identity = unit.buff(WarOwned.class);
            if (identity == null || identity.role() != WarOwned.Role.PRIMORDIAL
                    || !identity.belongsTo(battle.ownerId(), battle.encounterToken())) continue;
            if (unit.removalRequested()) {
                retireCaster(unit, graph); // Persisted explicit termination is conclusive even before init.
                continue;
            }
            // A missing Host bind is not proof of retirement; leave parked carriers intact.
            if (unit.combatSource() != battle || !battle.controls(unit)) continue;
            for (HeavyBoomerang.CircleBack back : unit.buffs(HeavyBoomerang.CircleBack.class)) {
                MissileWeapon.SourceScope source = back.sourceScope();
                if (back.isContextualReturn() && isGraphSource(source, unit, level))
                    back.resume(unit, level, source, WarMissileAdapter::isGraphSource);
            }
        }
    }
    static void retireLoan(int ownerId, String token, int casterId, long loanId,
            Iterable<? extends Char> characters) {
        if (casterId <= 0 || loanId <= 0) return;
        retireMatching(characters, source -> matches(source, ownerId, token)
                && source.casterId() == casterId && source.heldLoanId() == loanId);
    }
    static void retireCaster(int ownerId, String token, int casterId,
            Iterable<? extends Char> characters) {
        if (casterId <= 0) return;
        retireMatching(characters, source -> matches(source, ownerId, token) && source.casterId() == casterId);
    }
    public static void retireEncounter(int ownerId, String token,
            Iterable<? extends Char> characters) {
        retireMatching(characters, source -> matches(source, ownerId, token));
    }
    public static void retireWave(int ownerId, String token, int wave,
            Iterable<? extends Char> characters) {
        retireMatching(characters, source -> matches(source, ownerId, token) && source.waveIndex() == wave);
    }
    /** Resolve explicit caster exit from its retained real identity, even if the owner is no longer live. */
    static void retireCaster(PrimordialHero unit, Iterable<? extends Char> characters) {
        WarOwned identity = unit.buff(WarOwned.class);
        if (identity == null || identity.role() != WarOwned.Role.PRIMORDIAL) return;
        retireMatching(characters, source -> source.casterId() == unit.id()
                && identity.belongsTo(source.ownerId(), source.encounterToken()));
    }
    private static boolean matches(MissileWeapon.SourceScope source, int ownerId, String token) {
        return ownerId > 0 && token != null && !token.isEmpty()
                && source.ownerId() == ownerId && token.equals(source.encounterToken());
    }
    private static void retireMatching(Iterable<? extends Char> characters,
            Predicate<MissileWeapon.SourceScope> selected) {
        List<Char> graph = snapshot(characters);
        Set<MissileWeapon.SourceScope> scopes = new LinkedHashSet<>();
        for (Char carrier : graph) {
            for (HeavyBoomerang.CircleBack back : carrier.buffs(HeavyBoomerang.CircleBack.class)) {
                MissileWeapon.SourceScope source = back.sourceScope();
                if (back.isContextualReturn() && source != null && source.isWellFormed() && selected.test(source)) scopes.add(source);
            }
            for (PortableBlackHole.ContextualMark mark : carrier.buffs(PortableBlackHole.ContextualMark.class)) {
                MissileWeapon.SourceScope source = mark.sourceScope();
                if (source != null && source.isWellFormed() && selected.test(source)) scopes.add(source);
            }
        }
        for (MissileWeapon.SourceScope scope : scopes) {
            for (Char carrier : graph)
                for (HeavyBoomerang.CircleBack back : carrier.buffs(HeavyBoomerang.CircleBack.class))
                    if (back.isContextualReturn() && scope.equals(back.sourceScope())) back.retireContextualReturn();
            PortableBlackHole.retireContextualMarks(scope, graph);
        }
    }
    private static List<Char> snapshot(Iterable<? extends Char> characters) {
        List<Char> result = new ArrayList<>();
        Set<Char> seen = Collections.newSetFromMap(new IdentityHashMap<Char, Boolean>());
        if (characters != null) for (Char character : characters)
            if (character != null && seen.add(character)) result.add(character);
        return result;
    }
    /** Temporary native graph snapshot taken by actual custody/removal callers before callback mutations. */
    static List<Char> sourceGraph(Level level, Char extra) {
        List<Char> result = new ArrayList<>();
        if (level == Dungeon.level && Dungeon.hero != null) result.add(Dungeon.hero);
        if (level != null && level.mobs != null)
            for (Mob member : level.mobs.toArray(new Mob[0])) result.add(member);
        if (extra != null) result.add(extra);
        return snapshot(result);
    }
    static MissileWeapon.CharExecution prepare(
            PrimordialHuntress caster, MissileWeapon.SourceScope source,
            int effectiveLevel, int targetCell, MissileWeapon.Completion completion) {
        if (!isCurrentSource(source, caster, Dungeon.level)) return null;
        MissileWeapon original = (MissileWeapon) caster.combatSource().loans().loan(source.heldLoanId()).item();
        return original.prepareCharExecution(caster, effectiveLevel, targetCell, source,
                WarMissileAdapter::isCurrentSource, completion);
    }
    static boolean isCurrentSource(MissileWeapon.SourceScope source, Char caster, Level level) {
        return isGraphSource(source, caster, level) && Actor.findById(caster.id()) == caster
                && Actor.chars().contains(caster);
    }
}
