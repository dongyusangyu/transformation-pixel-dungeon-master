package com.shatteredpixel.shatteredpixeldungeon.levels.towers;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LifeLink;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.WarOwned;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.WarKnight;
import com.shatteredpixel.shatteredpixeldungeon.effects.Beam;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static com.shatteredpixel.shatteredpixeldungeon.levels.towers.WarBattleRules.*;

/** Active duel moves, scheduled by the owner's existing action and the encounter's world clock. */
final class WarDuelActions {
    private enum Action { LINK, FLANK }
    private float linkAt, flankAt;
    private Action pending;

    void start(float time) {
        linkAt = time + LIFE_LINK_COOLDOWN;
        flankAt = time + TELEPORT_COOLDOWN;
        pending = null;
    }

    void clear() {
        linkAt = flankAt = 0;
        pending = null;
    }

    boolean tryCast(WarBattleController battle, TowerBossLevel level, WarKnight owner, float time) {
        boolean linkDue = deadlineReached(time, linkAt), flankDue = deadlineReached(time, flankAt);
        if (!linkDue && !flankDue) return false;
        Hero hero = Dungeon.hero;
        if (hero == null || !hero.isAlive() || !level.insideMap(hero.pos)) return false;
        List<Mob> links = new ArrayList<>(), flanks = new ArrayList<>();
        for (Mob mob : level.mobs.toArray(new Mob[0])) {
            if (!isTroop(battle, level, mob)) continue;
            if (linkDue && canLink(owner, mob)) links.add(mob);
            if (flankDue && landingCell(level, hero, mob) >= 0) flanks.add(mob);
        }
        if (links.isEmpty() && flanks.isEmpty()) {
            pending = null;
            return false;
        }
        // A queued ability gets first refusal. An invalid/blocked cast doesn't spend the Boss's action.
        Action first;
        Action second = null;
        if (links.isEmpty()) first = Action.FLANK;
        else if (flanks.isEmpty()) first = Action.LINK;
        else {
            first = pending == null ? (Random.Int(2) == 0 ? Action.LINK : Action.FLANK) : pending;
            second = first == Action.LINK ? Action.FLANK : Action.LINK;
        }
        pending = null;
        if (cast(first, battle, level, owner, hero, links, flanks, time)) {
            if (active(battle, owner)) pending = second;
            return true;
        }
        return second != null && active(battle, owner)
                && cast(second, battle, level, owner, hero, links, flanks, time);
    }

    private boolean cast(Action action, WarBattleController battle, TowerBossLevel level, WarKnight owner,
                         Hero hero, List<Mob> links, List<Mob> flanks, float time) {
        if (action == Action.LINK) {
            if (!link(owner, Random.element(links))) return false;
            if (active(battle, owner)) linkAt = time + LIFE_LINK_COOLDOWN;
        } else {
            if (!flank(battle, level, owner, hero, flanks)) return false;
            if (active(battle, owner)) flankAt = time + TELEPORT_COOLDOWN;
        }
        return true;
    }

    private static boolean active(WarBattleController battle, WarKnight owner) {
        return battle.acceptsCallback(owner.encounterToken(), Phase.DUEL) && battle.liveOwner() == owner;
    }

    private static boolean isTroop(WarBattleController battle, TowerBossLevel level, Mob mob) {
        if (!mob.isAlive() || !mob.isActive() || mob.alignment != Char.Alignment.ENEMY
                || Actor.findById(mob.id()) != mob || !level.insideMap(mob.pos)) return false;
        return battle.isDuelTroop(mob.buff(WarOwned.class));
    }

    private static boolean canLink(WarKnight owner, Mob mob) {
        if (owner.isImmune(LifeLink.class) || mob.isImmune(LifeLink.class)) return false;
        for (LifeLink existing : owner.buffs(LifeLink.class)) if (existing.object == mob.id()) return false;
        for (LifeLink existing : mob.buffs(LifeLink.class)) if (existing.object == owner.id()) return false;
        return true;
    }

    private static boolean link(WarKnight owner, Mob mob) {
        LifeLink ours = Buff.append(owner, LifeLink.class, LIFE_LINK_DURATION);
        if (ours.target != owner) return false;
        LifeLink theirs = Buff.append(mob, LifeLink.class, LIFE_LINK_DURATION);
        if (theirs.target != mob) {
            ours.detach();
            return false;
        }
        ours.object = mob.id();
        theirs.object = owner.id();
        owner.yell(Messages.get(owner, "duel_link"));
        if (owner.sprite != null && owner.sprite.parent != null && owner.sprite.visible
                && mob.sprite != null && mob.sprite.visible) {
            owner.sprite.parent.add(new Beam.HealthRay(owner.sprite.destinationCenter(), mob.sprite.destinationCenter()));
        }
        return true;
    }

    private static int landingCell(TowerBossLevel level, Hero hero, Mob mob) {
        if (mob.sprite == null || mob.sprite.parent == null || Char.hasProp(mob, Char.Property.IMMOVABLE)
                || level.adjacent(hero.pos, mob.pos)) return -1;
        boolean large = Char.hasProp(mob, Char.Property.LARGE);
        int open = -1;
        for (int offset : PathFinder.NEIGHBOURS8) {
            int cell = hero.pos + offset;
            if (!level.insideMap(cell) || !TowerBossLayout.isArenaCell(cell) || !level.passable[cell]
                    || level.solid[cell] || level.avoid[cell] || Actor.findChar(cell) != null) continue;
            if (level.openSpace[cell]) {
                if (open < 0) open = cell;
            } else if (!large) {
                // Save large-compatible landings for the second troop when possible.
                return cell;
            }
        }
        return open;
    }

    private static boolean flank(WarBattleController battle, TowerBossLevel level, WarKnight owner,
                                 Hero hero, List<Mob> troops) {
        troops.sort(Comparator.comparingInt((Mob mob) -> level.distance(hero.pos, mob.pos))
                .reversed().thenComparingInt(Mob::id));
        int moved = 0;
        for (Mob mob : troops) {
            if (moved == 2 || !active(battle, owner) || Dungeon.hero != hero || !hero.isAlive()) break;
            if (!isTroop(battle, level, mob) || !level.mobs.contains(mob)) continue;
            int destination = landingCell(level, hero, mob);
            if (destination < 0) continue;
            // The admitted move can trigger a plant or trap that moves the troop again.
            // Count the flank, not the position left after native landing effects.
            level.teleportEncounterCreature(mob, destination);
            moved++;
        }
        if (moved > 0 && active(battle, owner)) owner.yell(Messages.get(owner, "duel_flank"));
        return moved > 0;
    }

    void store(Bundle bundle) {
        bundle.put("war_duel_link_at", linkAt);
        bundle.put("war_duel_flank_at", flankAt);
        if (pending != null) bundle.put("war_duel_pending", pending.name());
    }

    void restore(Bundle bundle, float time) {
        start(time);
        if (bundle.contains("war_duel_link_at")) linkAt = bundle.getFloat("war_duel_link_at");
        if (bundle.contains("war_duel_flank_at")) flankAt = bundle.getFloat("war_duel_flank_at");
        String action = bundle.getString("war_duel_pending");
        if (Action.LINK.name().equals(action)) pending = Action.LINK;
        else if (Action.FLANK.name().equals(action)) pending = Action.FLANK;
    }
}
