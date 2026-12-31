package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.war;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.WarCommander;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ShieldBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Dread;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.WarOwned;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.DirectableAlly;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.WarKnight;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.WarBattleController;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.WarBattleRules.OrderKind;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.WarBattleRules.Phase;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.PrimordialHeroSprite;
import com.watabou.utils.Bundle;

/** Shared native ally body. Concrete classes supply damage, range, speed and skills. */
public abstract class PrimordialHero extends DirectableAlly {
    private HeroClass heroClass;
    private OrderKind order = OrderKind.WANDER;
    private int destination = -1, fixedTargetId = -1;
    private boolean deployed;
    private boolean removalRequested;
    private transient boolean removalEntering, removalDetached;
    // Only scalar history for this body's current real weapon loan, never an Item/view cache.
    private int weaponEffectOwner, weaponEffectUnit;
    private String weaponEffectToken;
    private long weaponEffectLoan;
    private Weapon.EffectState weaponEffectState;

    protected PrimordialHero(HeroClass heroClass) {
        if (heroClass != HeroClass.WARRIOR && heroClass != HeroClass.MAGE
                && heroClass != HeroClass.ROGUE && heroClass != HeroClass.HUNTRESS)
            throw new IllegalArgumentException("Not a primordial class");
        this.heroClass = heroClass;
        spriteClass = PrimordialHeroSprite.class;
        HP = HT = 300; defenseSkill = 20;
        WANDERING = new OrderedWandering();
        HUNTING = new OrderedHunting();
        state = WANDERING;
    }
    @Override public CharSprite sprite() { return new PrimordialHeroSprite(heroClass); }
    @Override public boolean canInteract(Char other) {
        WarBattleController battle = WarCommander.source(other);
        return (other == Dungeon.hero && battle != null && battle.controls(this)) || super.canInteract(other);
    }
    @Override public boolean interact(Char other) {
        WarBattleController battle = WarCommander.source(other);
        if (other == Dungeon.hero && battle != null && battle.controls(this)) {
            com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.show(
                    new com.shatteredpixel.shatteredpixeldungeon.windows.WndWarCommand(battle,this));
            return true;
        }
        return super.interact(other);
    }
    @Override public int attackSkill(Char target) { return 50; }
    public final HeroClass heroClass() { return heroClass; }
    public final boolean removalRequested() { return removalRequested; }
    public final OrderKind orderKind() { return order; }
    public final int orderDestination() { return destination; }
    public final int orderTargetId() { return fixedTargetId; }

    /** Called only after the Host has committed the real unit to its bound level. */
    public final boolean onDeployed(WarBattleController battle) {
        if (deployed || battle == null || !battle.controls(this)) return false;
        WarKnight boss = owner();
        if (boss == null || boss.controller() != battle || battle.liveOwner() != boss) return false;
        deployed = true;
        onFirstDeployment();
        return true;
    }
    protected void onFirstDeployment() { }

    /** Explicit wave consumer; permanent history, HP and order/source identity survive. */
    public final void resetWaveEffects() {
        for (Buff buff : buffs())
            if (buff instanceof ShieldBuff || buff.type == Buff.buffType.NEGATIVE) buff.detach();
        onWaveEffectsReset();
    }
    protected void onWaveEffectsReset() { }

    /** Combat source remains resolvable at the die entrance, where this unit already has zero HP. */
    protected final WarBattleController combatSource() {
        if (removalRequested) return null;
        WarOwned source = buff(WarOwned.class);
        if (source == null || source.role() != WarOwned.Role.PRIMORDIAL
                || Dungeon.level == null || Dungeon.level.mobs == null
                || !Dungeon.level.mobs.contains(this)) return null;
        WarKnight boss = owner();
        WarBattleController battle = boss == null ? null : boss.controller();
        return battle != null && battle.liveOwner() == boss
                && source.belongsTo(battle.ownerId(), battle.encounterToken())
                && battle.acceptsCallback(battle.encounterToken(), Phase.COMMAND) ? battle : null;
    }
    protected final boolean canCommitAgainst(Char target) {
        WarBattleController battle = combatSource();
        if (battle == null || !battle.controls(this) || !(target instanceof Mob)
                || target == this || target == Dungeon.hero || target instanceof WarKnight
                || !target.isAlive() || !Dungeon.level.mobs.contains(target)) return false;
        WarOwned other = target.buff(WarOwned.class);
        if (other != null && !other.belongsTo(battle.ownerId(), battle.encounterToken())) return false;
        if (legalHostile(target)) return true;
        // Native Amok can select visible allied mobs; manual ATTACK orders remain hostile-only.
        return buff(Amok.class) != null && canSeeTarget(target)
                && (target.alignment == Alignment.ENEMY || target.alignment == Alignment.ALLY);
    }

    private WarKnight owner() {
        WarOwned source = buff(WarOwned.class);
        if (source == null || Dungeon.level == null || Dungeon.level.mobs == null) return null;
        for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0]))
            if (mob instanceof WarKnight && mob.isAlive()
                    && source.belongsTo(mob.id(), ((WarKnight) mob).encounterToken())) return (WarKnight) mob;
        return null;
    }
    public final boolean sharesPlayerVision() {
        WarKnight boss = owner();
        WarBattleController battle = boss == null ? null : boss.controller();
        return battle != null && battle.canSharePrimordialVision(this);
    }
    /** Only the controller's loan record owns the item; units keep no Item snapshots. */
    public final long loanId(WarEquipmentLoans.Slot slot) {
        WarKnight boss=owner();
        WarEquipmentLoans.Loan loan=boss==null || boss.controller()==null?null:boss.controller().loans().loanFor(id(),slot);
        return loan==null?0:loan.id();
    }
    /** Retention is source/loan-bound, not permission to execute outside native combat admission. */
    private WarEquipmentLoans.Loan currentWeaponHistoryLoan() {
        if (removalRequested || !isAlive() || Dungeon.level == null || Dungeon.level.mobs == null
                || !Dungeon.level.mobs.contains(this)) return null;
        WarOwned source = buff(WarOwned.class);
        WarKnight boss = owner();
        WarBattleController battle = boss == null ? null : boss.controller();
        if (source == null || source.role() != WarOwned.Role.PRIMORDIAL || battle == null
                || battle.liveOwner() != boss || !source.belongsTo(battle.ownerId(), battle.encounterToken())) return null;
        WarEquipmentLoans.Loan loan = battle.loans().loanFor(id(), WarEquipmentLoans.Slot.WEAPON);
        return loan != null && loan.id() > 0 && loan.unitId() == id()
                && loan.slot() == WarEquipmentLoans.Slot.WEAPON && loan.state() == WarEquipmentLoans.State.HELD
                && WarEquipmentLoans.accepts(heroClass(), WarEquipmentLoans.Slot.WEAPON, loan.item()) ? loan : null;
    }

    private void clearWeaponEffectHistory() {
        weaponEffectState = null;
        weaponEffectOwner = weaponEffectUnit = 0;
        weaponEffectToken = null;
        weaponEffectLoan = 0;
    }

    private void reconcileWeaponEffectHistory() {
        if (weaponEffectState == null) return;
        WarEquipmentLoans.Loan loan = currentWeaponHistoryLoan();
        WarOwned source = buff(WarOwned.class);
        if (loan == null || weaponEffectUnit != id() || weaponEffectLoan != loan.id()
                || !source.belongsTo(weaponEffectOwner, weaponEffectToken)) clearWeaponEffectHistory();
    }

    /** A new concrete view each time; only the matching real HELD loan shares its proc scalar. */
    protected final Weapon nativeWeaponView() {
        reconcileWeaponEffectHistory();
        Item item = heldEquipment(WarEquipmentLoans.Slot.WEAPON);
        if (!(item instanceof Weapon)) return null;
        WarEquipmentLoans.Loan loan = currentWeaponHistoryLoan();
        if (loan == null || loan.item() != item) return null;
        if (weaponEffectState == null) {
            WarKnight boss = owner();
            weaponEffectOwner = boss.controller().ownerId();
            weaponEffectUnit = id();
            weaponEffectToken = boss.controller().encounterToken();
            weaponEffectLoan = loan.id();
            weaponEffectState = ((Weapon)item).snapshotEffectState();
        }
        return ((Weapon)item).nativeExecutionView(this, weaponEffectState);
    }

    /** Current authorized HELD record only; the book retains sole original custody. */
    protected final com.shatteredpixel.shatteredpixeldungeon.items.Item heldEquipment(WarEquipmentLoans.Slot slot) {
        WarBattleController battle = combatSource();
        if (battle == null || !battle.controls(this)) return null;
        return loanedItem(battle, slot);
    }

    private Item loanedItem(WarBattleController battle, WarEquipmentLoans.Slot slot) {
        WarEquipmentLoans.Loan loan = battle.loans().loanFor(id(), slot);
        return loan != null && loan.unitId() == id() && loan.slot() == slot
                && loan.state() == WarEquipmentLoans.State.HELD
                && WarEquipmentLoans.accepts(heroClass(), slot, loan.item()) ? loan.item() : null;
    }

    @Override public Weapon primaryWeapon() {
        Item item = heldEquipment(WarEquipmentLoans.Slot.WEAPON);
        return item instanceof Weapon ? (Weapon) item : null;
    }

    @Override public String description() {
        StringBuilder text = new StringBuilder(super.description());
        WarKnight knight = owner();
        WarBattleController battle = knight == null ? null : knight.controller();
        if (battle == null || battle.liveOwner() != knight || !battle.controls(this)) return text.toString();
        String separator = "\n\n";
        for (WarEquipmentLoans.Slot slot : WarEquipmentLoans.slots(heroClass())) {
            text.append(separator).append(describeEquipment(slot, loanedItem(battle, slot)));
            separator = "\n";
        }
        return text.toString();
    }

    protected String describeEquipment(WarEquipmentLoans.Slot slot, Item item) {
        String key = slot == WarEquipmentLoans.Slot.ARMOR ? "desc_armor" : "desc_weapon";
        return Messages.get(this, key, item == null ? Messages.get(PrimordialHero.class, "desc_none") : item.title());
    }
    @Override protected synchronized void onRemove() {
        Level level = Dungeon.level;
        WarOwned source = buff(WarOwned.class);
        boolean mayHaveSharedSight = !removalRequested && source != null && source.role() == WarOwned.Role.PRIMORDIAL
                && level != null && level.mobs != null && level.mobs.contains(this)
                && pos >= 0 && pos < level.length();
        removalRequested = true; // Establish source termination before custody can fail or reenter.
        clearWeaponEffectHistory();
        if (removalEntering || removalDetached) return;
        removalEntering = true;
        try {
            WarMissileAdapter.retireCaster(this, WarMissileAdapter.sourceGraph(Dungeon.level, this));
            WarKnight boss = owner();
            WarEquipmentLoans loans = boss == null || boss.controller() == null ? null : boss.controller().loans();
            if (loans != null) {
                if (loans.returnInProgress()) return;
                loans.returnForUnit(id());
                if (loans.returnInProgress()) return;
                for (WarEquipmentLoans.Slot slot : WarEquipmentLoans.Slot.values())
                    if (loans.loanFor(id(), slot) != null) return;
            }
            super.onRemove();
            removalDetached = true;
        } finally {
            removalEntering = false;
            if (mayHaveSharedSight && level == Dungeon.level) {
                Dungeon.observe();
                GameScene.updateFog();
            }
        }
    }
    /** Same-book outer return drain; never reenter an active removal stack or revive its actor. */
    final boolean retryRemoval(WarEquipmentLoans loans) {
        if (!removalRequested || removalEntering || removalDetached || loans == null
                || Dungeon.level == null || Dungeon.level.mobs == null || !Dungeon.level.mobs.contains(this)) return false;
        WarKnight boss = owner();
        WarOwned source = buff(WarOwned.class);
        if (boss == null || boss.controller() == null || boss.controller().loans() != loans
                || source == null || source.role() != WarOwned.Role.PRIMORDIAL
                || !source.belongsTo(boss.controller().ownerId(), boss.controller().encounterToken())) return false;
        Actor.remove(this);
        return true;
    }
    private Char at(int cell) {
        if (Dungeon.level == null || cell < 0 || cell >= Dungeon.level.length()) return null;
        if (Dungeon.hero != null && Dungeon.hero.pos == cell) return Dungeon.hero;
        for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) if (mob.pos == cell) return mob;
        return null;
    }
    private boolean legalHostile(Char target) {
        if (!(target instanceof Mob) || !Dungeon.level.mobs.contains(target) || !target.isAlive()
                || target == Dungeon.hero || target instanceof WarKnight || target instanceof PrimordialHero
                || !Actor.isHostile(this, target)) return false;
        WarOwned own = buff(WarOwned.class), other = target.buff(WarOwned.class);
        WarKnight boss = owner();
        return own != null && boss != null && (other == null
                || other.belongsTo(boss.id(), boss.encounterToken()));
    }
    private Char fixedTarget() {
        if (Dungeon.level == null || Dungeon.level.mobs == null) return null;
        for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0]))
            if (mob.id() == fixedTargetId && legalHostile(mob)) return mob;
        return null;
    }
    /** Cell selection, including restore before Actor.init, uses actual level occupants. */
    public final boolean orderToCell(int cell) {
        WarKnight boss = owner();
        WarBattleController battle = boss == null ? null : boss.controller();
        if (battle == null || Dungeon.level == null || cell < 0 || cell >= Dungeon.level.length()) return false;
        Char target = at(cell);
        OrderKind kind = target == Dungeon.hero || target == boss ? OrderKind.WANDER
                : target == null || target == this ? OrderKind.HOLD : OrderKind.ATTACK;
        return battle.issueOrder(id(), kind, cell, target == null ? -1 : target.id());
    }
    @Override public final void directTocell(int cell) { orderToCell(cell); }

    /** Controller-only installation boundary; repeats full authorization before any mutation. */
    public final boolean acceptOrder(WarBattleController battle, OrderKind kind, int cell, int targetId) {
        if (battle == null || kind == null || !battle.controls(this)) return false;
        boolean autonomous = kind == OrderKind.WANDER && cell == -1 && targetId == -1;
        if (!autonomous && (cell < 0 || cell >= Dungeon.level.length())) return false;
        Char selected = at(cell);
        if (targetId >= 0 && (selected == null || selected.id() != targetId)) return false;
        if (autonomous) {
            // Explicit autonomous order, not a fallback for an invalid attack.
        } else if (selected == Dungeon.hero || selected == owner()) {
            kind = OrderKind.WANDER;
        } else if (kind == OrderKind.HOLD) {
            if (cell != pos && (selected != null || !Dungeon.level.passable[cell]
                    || Dungeon.findPath(this, cell, Dungeon.level.passable, new boolean[Dungeon.level.length()], false) == null)) return false;
        } else if (kind != OrderKind.ATTACK || selected == null || selected.id() != targetId || !legalHostile(selected)) {
            return false;
        }
        AiState previous = state;
        // Reuse native 0T command installation, but never turn a sleeping/controlled unit into a hunter.
        order = OrderKind.WANDER;
        if (kind == OrderKind.HOLD) super.defendPos(cell);
        else if (kind == OrderKind.ATTACK) super.targetChar(selected);
        else super.wander(this);
        order = kind; destination = kind == OrderKind.HOLD ? cell : -1;
        fixedTargetId = kind == OrderKind.ATTACK ? selected.id() : -1;
        if (kind == OrderKind.WANDER) { target = -1; enemyID = -1; recentlyAttackedBy.clear(); }
        path = null;
        if (previous != WANDERING && previous != HUNTING) state = previous;
        return true;
    }
    @Override public void aggro(Char target) {
        if (order == OrderKind.ATTACK) return;
        if (order == OrderKind.HOLD) { enemy = target; return; }
        super.aggro(target);
    }
    private boolean forced() {
        return buff(Terror.class) != null || buff(Dread.class) != null
                || buff(Amok.class) != null || buff(Charm.class) != null;
    }
    @Override protected boolean canSeeTarget(Char candidate) {
        if (candidate == Dungeon.hero || candidate instanceof WarKnight) {
            Terror terror = buff(Terror.class);
            Dread dread = buff(Dread.class);
            // Native fear must still perceive its real source while fleeing; this is not combat selection.
            boolean fearSource = candidate != null && state == FLEEING
                    && ((terror != null && terror.object == candidate.id())
                    || (dread != null && dread.object == candidate.id()));
            if (!fearSource) return false;
        }
        // Both native candidate collection/ranking and recent-attacker retargeting use this hook.
        return super.canSeeTarget(candidate);
    }
    @Override protected Char chooseEnemy() {
        if (forced()) {
            Char forced = super.chooseEnemy();
            // A fear source is not an attack target; confusion/charm still cannot attack spectators.
            return buff(Terror.class) != null || buff(Dread.class) != null
                    || (forced != Dungeon.hero && !(forced instanceof WarKnight)) ? forced : null;
        }
        if (order == OrderKind.ATTACK) {
            Char fixed = fixedTarget();
            if (fixed != null) return fixed;
            AiState previous = state;
            order = OrderKind.WANDER; destination = fixedTargetId = -1;
            super.wander(this);
            target = -1; enemyID = -1; recentlyAttackedBy.clear();
            if (previous != WANDERING && previous != HUNTING) state = previous;
        }
        Char chosen = super.chooseEnemy();
        return chosen == Dungeon.hero || chosen instanceof WarKnight ? null : chosen;
    }
    @Override protected boolean act() {
        if (removalRequested) { spend(TICK); return true; }
        WarOwned source = buff(WarOwned.class);
        WarKnight boss = owner();
        if (source == null) { destroyWithoutRewards(); return true; }
        if (source.cleanupIfOwnerInvalid(boss)) return true;
        WarBattleController battle = boss.controller();
        // Buffs retain their native scheduled ticks. Do not run any unit AI in paused phases.
        if (battle == null || !battle.controls(this) || battle.phase() != Phase.COMMAND) {
            spend(TICK); return true;
        }
        return super.act();
    }
    private class OrderedWandering extends Mob.Wandering {
        @Override public boolean act(boolean inFov, boolean alerted) {
            if (order == OrderKind.HOLD) return hold(inFov);
            if (order == OrderKind.ATTACK) { state = HUNTING; return HUNTING.act(inFov, alerted); }
            Boolean support = trySupportAction();
            return support != null ? support : super.act(inFov, alerted);
        }
    }
    private class OrderedHunting extends Mob.Hunting {
        @Override public boolean act(boolean inFov, boolean alerted) {
            if (order == OrderKind.HOLD) return hold(inFov);
            Boolean support = trySupportAction();
            return support != null ? support : super.act(inFov, alerted);
        }
        @Override protected boolean handleRecentAttackers() {
            if (order == OrderKind.ATTACK && !forced()) { recentlyAttackedBy.clear(); return false; }
            return super.handleRecentAttackers();
        }
        @Override protected boolean handleUnreachableTarget(boolean inFov, boolean alerted) {
            if (order == OrderKind.ATTACK && !forced()) { spend(TICK); return true; }
            return super.handleUnreachableTarget(inFov, alerted);
        }
    }
    private boolean hold(boolean inFov) {
        if (pos != destination) {
            int from = pos;
            if (getCloser(destination)) {
                spend(1 / speed());
                if (pos == destination) movingToDefendPos = false;
                return moveSprite(from, pos);
            }
        } else {
            Boolean support = trySupportAction();
            if (support != null) return support;
            if (inFov && enemy != null && !isCharmedBy(enemy) && canAttack(enemy)) return doAttack(enemy);
        }
        spend(TICK);
        return true;
    }

    /** Null means normal ordered behavior; otherwise the support action spent this turn. */
    protected Boolean trySupportAction() { return null; }
    @Override public void storeInBundle(Bundle b) {
        super.storeInBundle(b);
        b.put("primordial_class", heroClass); b.put("war_order", order);
        b.put("war_destination", destination); b.put("war_target", fixedTargetId);
        b.put("primordial_deployed", deployed);
        b.put("primordial_removal_requested", removalRequested);
        // A transition may disable combatSource while the original record is still HELD.
        reconcileWeaponEffectHistory();
        if (weaponEffectState != null) {
            b.put("war_weapon_effect_owner", weaponEffectOwner);
            b.put("war_weapon_effect_unit", weaponEffectUnit);
            b.put("war_weapon_effect_token", weaponEffectToken);
            b.put("war_weapon_effect_loan", weaponEffectLoan);
            b.put("war_weapon_effect_state", weaponEffectState);
        } else {
            b.remove("war_weapon_effect_owner"); b.remove("war_weapon_effect_unit");
            b.remove("war_weapon_effect_token"); b.remove("war_weapon_effect_loan"); b.remove("war_weapon_effect_state");
        }
    }
    @Override public void restoreFromBundle(Bundle b) {
        super.restoreFromBundle(b);
        heroClass = b.getEnum("primordial_class", HeroClass.class);
        order = b.getEnum("war_order", OrderKind.class);
        destination = b.getInt("war_destination"); fixedTargetId = b.getInt("war_target");
        deployed = b.getBoolean("primordial_deployed");
        removalRequested = b.getBoolean("primordial_removal_requested");
        removalEntering = removalDetached = false;
        clearWeaponEffectHistory();
        if (b.contains("war_weapon_effect_state")) {
            weaponEffectOwner = b.getInt("war_weapon_effect_owner");
            weaponEffectUnit = b.getInt("war_weapon_effect_unit");
            weaponEffectToken = b.getString("war_weapon_effect_token");
            weaponEffectLoan = b.getLong("war_weapon_effect_loan");
            weaponEffectState = (Weapon.EffectState)b.get("war_weapon_effect_state");
        }
        // Owner and real loan book may be restored/bound later; validate on the next view/save.
    }
}
