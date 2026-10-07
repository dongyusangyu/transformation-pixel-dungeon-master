package com.shatteredpixel.shatteredpixeldungeon.ui;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.WeaponSpecialAction;

/** Shared automatic target state for actions that open the cell selector. */
public final class ActionTargeting {

	private static WeaponSpecialAction activeAction;
	private static Char activeTarget;
	private static int activeCell = -1;

	private ActionTargeting() {
	}

	public static void begin(WeaponSpecialAction action) {
		clearAll();
		if (action != null) {
			action.specialActionWeapon().usesTargeting = true;
		}
		activeAction = action;

		Hero hero = Dungeon.hero;
		if (action == null || hero == null || Dungeon.level == null
				|| Dungeon.level.heroFOV == null) {
			return;
		}

		Char bestTarget = null;
		int bestCell = -1;
		int bestDistance = Integer.MAX_VALUE;
		int bestId = Integer.MAX_VALUE;
		for (Char candidate : Actor.chars()) {
			if (!isVisibleEnemy(candidate)) {
				continue;
			}
			int cell = action.actionTargetCell(candidate);
			if (cell < 0) {
				continue;
			}
			int distance = Dungeon.level.distance(hero.pos, candidate.pos);
			if (distance < bestDistance || (distance == bestDistance && candidate.id() < bestId)) {
				bestTarget = candidate;
				bestCell = cell;
				bestDistance = distance;
				bestId = candidate.id();
			}
		}

		activeTarget = bestTarget;
		activeCell = bestCell;
		if (bestTarget != null) {
			QuickSlotButton.target(bestTarget);
		}
		ActionIndicator1.refresh();
	}

	public static Char target(WeaponSpecialAction action) {
		return activeAction == action && isVisibleEnemy(activeTarget) ? activeTarget : null;
	}

	public static int cell(WeaponSpecialAction action) {
		return target(action) == null ? -1 : activeCell;
	}

	/** Returns the cell selected by an active action for AgentMin's monitor fallback. */
	public static int preferredCell() {
		if (ActionIndicator1.action instanceof WeaponSpecialAction) {
			WeaponSpecialAction weaponAction = (WeaponSpecialAction) ActionIndicator1.action;
			return cell(weaponAction);
		}
		if (ActionIndicator.action != null && ActionIndicator.action.isActionInProgress()) {
			Char target = ActionIndicator.action.actionTarget();
			if (isVisibleEnemy(target)) {
				return ActionIndicator.action.actionTargetCell();
			}
		}
		return -1;
	}

	public static void clear(WeaponSpecialAction action) {
		if (activeAction == action) {
			activeAction.specialActionWeapon().usesTargeting = false;
			activeAction = null;
			activeTarget = null;
			activeCell = -1;
		}
	}

	public static void clearAll() {
		if (activeAction != null) {
			activeAction.specialActionWeapon().usesTargeting = false;
		}
		activeAction = null;
		activeTarget = null;
		activeCell = -1;
	}

	private static boolean isVisibleEnemy(Char candidate) {
		if (candidate == null || Dungeon.hero == null || Dungeon.level == null
				|| Dungeon.level.heroFOV == null
				|| !candidate.isAlive() || candidate.alignment != Char.Alignment.ENEMY
				|| candidate.pos < 0 || candidate.pos >= Dungeon.level.heroFOV.length
				|| !Dungeon.level.heroFOV[candidate.pos]) {
			return false;
		}
		return !(candidate instanceof Mob) || ((Mob) candidate).isVisibleEnemyForHero();
	}
}
