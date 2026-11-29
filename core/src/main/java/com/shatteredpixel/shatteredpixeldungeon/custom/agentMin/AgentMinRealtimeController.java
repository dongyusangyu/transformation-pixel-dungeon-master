package com.shatteredpixel.shatteredpixeldungeon.custom.agentMin;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroAction;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.watabou.utils.Random;

public class AgentMinRealtimeController {

	private static final AgentMinPythonClient CLIENT = new AgentMinPythonClient();
	private static final Object CONTROL = new Object();
	private static Decision active;
	private static volatile long controlEpoch;
	private static boolean talentUpgradePending;

	private static final class Decision {
		final Hero hero;
		final Level level;
		final int position;
		final long generation;
		final float time;
		final HeroAction action;
		final boolean ready;
		final long epoch;

		Decision(Hero hero, Level level) {
			this.hero = hero;
			this.level = level;
			epoch = ++controlEpoch;
			position = hero.pos;
			generation = hero.inputGeneration();
			time = Actor.absoluteTime();
			action = hero.curAction;
			ready = hero.ready;
		}

		boolean enabled() {
			return epoch == controlEpoch && AgentMinBridgeConfig.ENABLED;
		}

		boolean ownsWorld() {
			return enabled() && Dungeon.hero == hero && Dungeon.level == level && hero.isAlive();
		}

		boolean current() {
			return atDecisionPoint() && hero.inputGeneration() == generation;
		}

		private boolean atDecisionPoint() {
			return ownsWorld() && hero.pos == position
					&& hero.curAction == action && hero.ready == ready && Float.compare(time, Actor.absoluteTime()) == 0;
		}

		void runDeferredIfCurrent(Runnable effect) {
			synchronized (CONTROL) {
				long input = hero.inputGeneration();
				// Hero.ready may finish publishing this input while the effect waits to render.
				if (atDecisionPoint() && (input == generation || input == generation + 1)) {
					effect.run();
				}
			}
		}
	}

	private AgentMinRealtimeController() {
	}

	public static void enable() {
		synchronized (CONTROL) {
			AgentMinBridgeConfig.ENABLED = true;
		}
		AgentMinRuntimeLog.log("realtime controller enabled");
	}

	public static void disable() {
		synchronized (CONTROL) {
			AgentMinBridgeConfig.ENABLED = false;
			talentUpgradePending = false;
			controlEpoch++;
			CLIENT.close();
		}
		AgentMinRuntimeLog.log("realtime controller disabled");
	}

	public static void onHeroLevelUp() {
		runDecision(true);
	}

	public static void onHeroReady() {
		runDecision(false);
	}

	private static void runDecision(boolean levelUp) {
		Decision decision;
		synchronized (CONTROL) {
			Hero hero = Dungeon.hero;
			Level level = Dungeon.level;
			if (!AgentMinBridgeConfig.ENABLED || hero == null || level == null || !hero.isAlive()) {
				return;
			}
			if (levelUp) {
				talentUpgradePending = true;
				AgentMinRuntimeLog.log("talent upgrade pending after level up");
			}
			if (active != null) {
				return;
			}
			decision = active = new Decision(hero, level);
		}
		try {
			if (processTalentUpgrades(decision, !levelUp) || levelUp) {
				return;
			}
			AgentMinState state;
			AgentMinEncodedState encoded;
			String observation;
			synchronized (CONTROL) {
				if (!decision.current()) {
					return;
				}
				state = AgentMinStateBuilder.capture(decision.hero, decision.level);
				encoded = AgentMinStateEncoder.encode(state);
				observation = AgentMinJsonBridge.observationJson(encoded);
			}
			String response = CLIENT.requestAction(observation, decision::enabled);
			synchronized (CONTROL) {
				if (!decision.current()) {
					return;
				}
				int actionId = acceptResponse(response);
				AgentMinAction action = wandProbeAction(encoded.actionSpace);
				if (action != null) {
					actionId = action.actionId;
					AgentMinRuntimeLog.log("wand probe selected action=" + actionId + " target=" + action.targetCell);
				} else {
					action = encoded.actionSpace == null ? null : encoded.actionSpace.get(actionId);
				}
				if (action == null) {
					int requestedAction = actionId;
					action = fallbackAction(encoded.actionSpace);
					actionId = action == null ? -1 : action.actionId;
					if (action != null) {
						AgentMinRuntimeLog.log("python bridge fallback requested=" + requestedAction
								+ " action=" + actionId + " " + action.label);
					}
				}
				float sentReward = AgentMinRewardTracker.consumePendingReward();
				if (action != null) {
					boolean executed = AgentMinActionExecutor.execute(action, state, decision::runDeferredIfCurrent);
					if (!executed && decision.ownsWorld()) {
						AgentMinRewardTracker.onActionFailed();
						if (AgentMinActionExecutor.lastFailureConsumesTime()) {
							decision.hero.rest(false);
						}
					}
					AgentMinRuntimeLog.step(actionId, action, executed, sentReward);
				} else {
					AgentMinRewardTracker.onActionFailed();
					decision.hero.rest(false);
				}
			}
		} catch (Throwable t) {
			AgentMinRuntimeLog.log((levelUp ? "forced talent upgrade failed: " : "realtime step failed: ") + t.getMessage());
		} finally {
			synchronized (CONTROL) {
				if (decision.epoch != controlEpoch) {
					CLIENT.close();
				}
				active = null;
			}
		}
	}

	private static int acceptResponse(String response) {
		if (response != null) {
			AgentMinPolicyContext.updateFromResponse(response);
		}
		return AgentMinJsonBridge.parseActionId(response);
	}

	private static boolean processTalentUpgrades(Decision decision, boolean checkForPoints) {
		boolean handled = false;
		for (int upgrades = 0; upgrades < 8; upgrades++) {
			AgentMinState state;
			AgentMinActionSpace forcedSpace;
			String observation;
			synchronized (CONTROL) {
				if (!decision.current()) {
					return true;
				}
				if (checkForPoints && upgrades == 0 && hasAvailableTalentPoint(decision.hero)) {
					talentUpgradePending = true;
				}
				if (!talentUpgradePending || !hasAvailableTalentPoint(decision.hero)) {
					talentUpgradePending = false;
					return handled;
				}
				state = AgentMinStateBuilder.capture(decision.hero, decision.level);
				forcedSpace = AgentMinActionSpaceBuilder.buildTalentUpgrade(state);
				if (forcedSpace == null || forcedSpace.actionCount <= 0) {
					AgentMinRuntimeLog.log("forced talent upgrade skipped: no upgradeable talent action");
					talentUpgradePending = false;
					return handled;
				}
				AgentMinEncodedState encoded = AgentMinStateEncoder.encode(state);
				encoded.actionSpace = forcedSpace;
				encoded.forcedSkill = forcedSpace.forcedSkill;
				observation = AgentMinJsonBridge.observationJson(encoded);
			}
			String response = CLIENT.requestAction(observation, decision::enabled);
			synchronized (CONTROL) {
				if (!decision.current()) {
					return true;
				}
				int actionId = acceptResponse(response);
				AgentMinAction action = forcedSpace.get(actionId);
				if (action == null) {
					int requestedAction = actionId;
					action = fallbackAction(forcedSpace);
					actionId = action == null ? -1 : action.actionId;
					if (action != null) {
						AgentMinRuntimeLog.log("forced talent fallback requested=" + requestedAction
								+ " action=" + actionId + " " + action.label);
					}
				}
				float sentReward = AgentMinRewardTracker.consumePendingReward();
				if (action == null) {
					AgentMinRewardTracker.onTalentUpgradeDecision(false);
					AgentMinRuntimeLog.log("forced talent upgrade failed: no selected action");
					talentUpgradePending = false;
					return true;
				}
				boolean executed = AgentMinActionExecutor.execute(action, state);
				if (!executed) {
					AgentMinRewardTracker.onActionFailed();
				}
				AgentMinRuntimeLog.step(actionId, action, executed, sentReward);
				handled = true;
				if (!executed) {
					talentUpgradePending = false;
					return true;
				}
			}
		}
		synchronized (CONTROL) {
			if (decision.current()) {
				talentUpgradePending = hasAvailableTalentPoint(decision.hero);
			}
		}
		return true;
	}

	private static boolean hasAvailableTalentPoint(Hero hero) {
		if (hero.talents == null) {
			return false;
		}
		for (int tier = 1; tier <= Talent.MAX_TALENT_TIERS; tier++) {
			if (hero.talentPointsAvailable(tier) > 0) {
				return true;
			}
		}
		return false;
	}

	private static AgentMinAction fallbackAction(AgentMinActionSpace space) {
		if (space == null || space.actions.isEmpty()) {
			return null;
		}
		AgentMinAction best = null;
		AgentMinAction wait = null;
		for (AgentMinAction action : space.actions) {
			if (action == null || !action.valid) {
				continue;
			}
			if (action.kind == AgentMinAction.Kind.WAIT) {
				wait = action;
				continue;
			}
			if (best == null || action.priority > best.priority) {
				best = action;
			}
		}
		return best == null ? wait : best;
	}

	private static AgentMinAction wandProbeAction(AgentMinActionSpace space) {
		if (!AgentMinBridgeConfig.WAND_PROBE || space == null || space.actions.isEmpty()) {
			return null;
		}
		int count = 0;
		for (AgentMinAction action : space.actions) {
			if (action != null && action.valid && action.kind == AgentMinAction.Kind.ZAP_WAND) {
				count++;
			}
		}
		if (count == 0) {
			return null;
		}
		int selected = Random.Int(count);
		for (AgentMinAction action : space.actions) {
			if (action != null && action.valid && action.kind == AgentMinAction.Kind.ZAP_WAND && selected-- == 0) {
				return action;
			}
		}
		return null;
	}
}
