/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.custom.treasurehunt.TreasureHuntGame;
import com.shatteredpixel.shatteredpixeldungeon.custom.treasurehunt.TreasureHuntRecords;
import com.shatteredpixel.shatteredpixeldungeon.custom.treasurehunt.TreasureHuntRewards;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Dongyusangyu;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class WndTreasureHuntMenu extends WndOptions {

	private static final int TEN_STEP = 0;
	private static final int ENDLESS = 1;
	private static final int SCORES = 2;
	private static final int RULES = 3;
	private static final int LEAVE = 4;
	private static final int WHALE = 5;
	static final String RESULT_CLOSE = "treasure.hunt.result.close";

	private final boolean tenStepStarted;
	private final boolean tenStepPending;
	private final Dongyusangyu sourceNpc;

	public WndTreasureHuntMenu() {
		this(null);
	}

	public WndTreasureHuntMenu(Dongyusangyu sourceNpc) {
		super(
				Messages.get(WndTreasureHuntMenu.class, "title"),
				Messages.get(WndTreasureHuntMenu.class, "prompt"),
				treasureOptions(sourceNpc != null)
		);
		this.sourceNpc = sourceNpc;
		tenStepStarted = TreasureHuntRecords.tenStepStarted();
		tenStepPending = TreasureHuntRecords.canClaimTenStepReward();
		optionControlId(TEN_STEP, tenStepPending ? "treasure.hunt.menu.claim" : "treasure.hunt.menu.ten_step");
		optionControlId(ENDLESS, "treasure.hunt.menu.endless");
		optionControlId(SCORES, "treasure.hunt.menu.scores");
		optionControlId(RULES, "treasure.hunt.menu.rules");
		optionControlId(LEAVE, "treasure.hunt.menu.leave");
		if (sourceNpc != null) optionControlId(WHALE, "whale.challenge");
	}

	private static String[] treasureOptions(boolean withWhaleChallenge) {
		String[] normal = {
				tenStepOption(),
				Messages.get(WndTreasureHuntMenu.class, "endless"),
				Messages.get(WndTreasureHuntMenu.class, "scores"),
				Messages.get(WndTreasureHuntMenu.class, "rules"),
				Messages.get(WndTreasureHuntMenu.class, "leave")
		};
		if (!withWhaleChallenge) return normal;
		String[] withChallenge = java.util.Arrays.copyOf(normal, normal.length + 1);
		withChallenge[WHALE] = Messages.get(WndTreasureHuntMenu.class, "whale");
		return withChallenge;
	}

	@Override
	protected boolean enabled(int index) {
		return index != TEN_STEP
				|| !TreasureHuntRecords.tenStepStarted()
				|| TreasureHuntRecords.canClaimTenStepReward();
	}

	@Override
	protected boolean optionCurrent(int index) {
		return index != TEN_STEP || (tenStepStarted == TreasureHuntRecords.tenStepStarted()
				&& tenStepPending == TreasureHuntRecords.canClaimTenStepReward());
	}

	@Override
	protected void onSelect(int index) {
		switch (index) {
			case TEN_STEP:
				if (TreasureHuntRecords.canClaimTenStepReward()) {
					settlePendingTenStep();
				} else {
					startTenStep();
				}
				break;
			case ENDLESS:
				GameScene.show(new WndTreasureHunt(
						TreasureHuntGame.Mode.ENDLESS, System.nanoTime()));
				break;
			case SCORES:
				showScores();
				break;
			case RULES:
				showRules();
				break;
			case WHALE:
				if (sourceNpc != null) GameScene.show(new WndWhaleChallenge(sourceNpc));
				break;
			default:
				break;
		}
	}

	private static String tenStepOption() {
		if (!TreasureHuntRecords.tenStepStarted()) {
			return Messages.get(WndTreasureHuntMenu.class, "ten_step");
		} else if (TreasureHuntRecords.canClaimTenStepReward()) {
			return Messages.get(WndTreasureHuntMenu.class, "ten_step_pending");
		} else {
			return Messages.get(WndTreasureHuntMenu.class, "ten_step_played");
		}
	}

	private static void startTenStep() {
		if (!TreasureHuntRecords.beginTenStep()) {
			return;
		}

		saveRecords();
		GameScene.show(new WndTreasureHunt(
				TreasureHuntGame.Mode.TEN_STEP, System.nanoTime()));
	}

	private static void settlePendingTenStep() {
		if (!TreasureHuntRecords.claimTenStepReward()) {
			return;
		}

		Item reward = TreasureHuntRewards.grantTenStepReward(
				Dungeon.hero, TreasureHuntRecords.tenStepScore(),
				TreasureHuntRecords.tenStepCompleted());
		saveRecords();
		GLog.p(Messages.get(WndTreasureHuntMenu.class, "reward_received", reward.name()));
		GameScene.show(closeOnly(
				Messages.get(WndTreasureHuntMenu.class, "pending_title"),
				Messages.get(WndTreasureHuntMenu.class, "pending_result",
						TreasureHuntRecords.tenStepScore(), reward.name()),
				Messages.get(WndTreasureHuntMenu.class, "close"), RESULT_CLOSE
		));
	}

	private static void showScores() {
		StringBuilder ranking = new StringBuilder();
		int[] topScores = TreasureHuntRecords.topScores();
		if (topScores.length == 0) {
			ranking.append(Messages.get(WndTreasureHuntMenu.class, "no_scores"));
		} else {
			for (int index = 0; index < topScores.length; index++) {
				if (index > 0) {
					ranking.append('\n');
				}
				ranking.append(Messages.get(WndTreasureHuntMenu.class, "rank_line",
						index + 1, topScores[index]));
			}
		}

		GameScene.show(closeOnly(
				Messages.get(WndTreasureHuntMenu.class, "scores_title"),
				Messages.get(WndTreasureHuntMenu.class, "scores_info",
						TreasureHuntRecords.lastEndlessScore(),
						TreasureHuntRecords.bestEndlessScore(),
						TreasureHuntRecords.endlessGamesPlayed(),
						TreasureHuntRecords.totalEndlessScore(),
						ranking.toString()),
				Messages.get(WndTreasureHuntMenu.class, "close"), "treasure.hunt.scores.close"
		));
	}

	private static void showRules() {
		GameScene.show(closeOnly(
				Messages.get(WndTreasureHuntMenu.class, "rules_title"),
				Messages.get(WndTreasureHuntMenu.class, "rules_info"),
				Messages.get(WndTreasureHuntMenu.class, "close"), "treasure.hunt.rules.close"
		));
	}

	static WndOptions closeOnly(String title, String message, String close, String controlId) {
		return new WndOptions(title, message, close) {
			{
				optionControlId(0, controlId);
			}
		};
	}

	static void saveRecords() {
		if (GamesInProgress.curSlot >= 0) {
			Dungeon.saveGame(GamesInProgress.curSlot);
		}
	}
}
