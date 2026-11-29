/*
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2025 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.DungeonDoctor;
import com.shatteredpixel.shatteredpixeldungeon.custom.quiz.DungeonDoctorQuiz;
import com.shatteredpixel.shatteredpixeldungeon.custom.quiz.QuizQuestion;
import com.shatteredpixel.shatteredpixeldungeon.custom.quiz.QuizRun;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;

import java.util.Locale;

public class WndDungeonDoctor extends WndOptions {

	enum MainAction {
		START,
		STATISTICS,
		RESET,
		TALENT_RESET,
		LEAVE
	}

	enum StartState {
		UNAVAILABLE,
		MASTERED,
		READY
	}

	private final DungeonDoctor doctor;

	public WndDungeonDoctor(DungeonDoctor doctor) {
		super(doctor.sprite(), Messages.titleCase(doctor.name()),
				Messages.get(WndDungeonDoctor.class, "welcome"),
				Messages.get(WndDungeonDoctor.class, "start"),
				Messages.get(WndDungeonDoctor.class, "statistics"),
				Messages.get(WndDungeonDoctor.class, "reset"),
				Messages.get(WndDungeonDoctor.class, "talent_reset"),
				Messages.get(WndDungeonDoctor.class, "leave"));
		this.doctor = doctor;
		nameOptions(this, "start", "statistics", "reset_bank", "reset_talents", "leave");
	}

	private static void nameOptions(WndOptions window, String... ids) {
		for (int index = 0; index < ids.length; index++) {
			window.optionControlId(index, "dungeon.doctor." + ids[index]);
		}
	}

	private static void showOptions(WndOptions window, String... ids) {
		nameOptions(window, ids);
		GameScene.show(window);
	}

	@Override
	protected void onSelect(int index) {
		super.onSelect(index);
		switch (mainAction(index)) {
			case START:
				startQuiz();
				break;
			case STATISTICS:
				showStatistics();
				break;
			case RESET:
				confirmReset();
				break;
			case TALENT_RESET:
				confirmTalentReset();
				break;
			case LEAVE:
				break;
		}
	}

	private void startQuiz() {
		if (startState(DungeonDoctorQuiz.questions().isEmpty(), null)
				== StartState.UNAVAILABLE) {
			showOptions(new WndOptions(
					Messages.get(WndDungeonDoctor.class, "empty_title"),
					Messages.get(WndDungeonDoctor.class, "empty_body"),
					Messages.get(WndDungeonDoctor.class, "close")), "close");
			return;
		}

		QuizRun run = new QuizRun(
				DungeonDoctorQuiz.newSession(), WndDungeonDoctor::recordAnswer);
		QuizQuestion question = run.nextQuestion();
		if (startState(false, question) == StartState.MASTERED) {
			showOptions(new WndOptions(
					Messages.get(WndDungeonDoctor.class, "mastered_title"),
					Messages.get(WndDungeonDoctor.class, "mastered_body"),
					Messages.get(WndDungeonDoctor.class, "close")), "close");
			return;
		}
		showQuestion(run, question);
	}

	private void showNextQuestion(QuizRun run) {
		QuizQuestion question = run.nextQuestion();
		if (question == null) {
			return;
		}
		showQuestion(run, question);
	}

	private void showQuestion(QuizRun run, QuizQuestion question) {
		String[] options = question.options().toArray(new String[QuizQuestion.OPTION_COUNT]);
		GameScene.show(new WndOptions(
				Messages.get(WndDungeonDoctor.class, "question_title"),
				question.prompt(), options) {
			@Override
			protected void onSelect(int index) {
				super.onSelect(index);
				showResult(run, run.answer(index));
			}
		});
	}

	private void showResult(QuizRun run, QuizRun.Answer answer) {
		QuizQuestion question = answer.question();
		String outcome = Messages.get(WndDungeonDoctor.class,
				answer.correct() ? "correct" : "incorrect");
		String body = Messages.get(WndDungeonDoctor.class, "result",
				outcome, question.correctAnswer());
		if (!question.explanation().isEmpty()) {
			body += "\n\n" + question.explanation();
		}

		boolean hasNext = run.hasNextQuestion();
		String[] options = hasNext
				? new String[]{
						Messages.get(WndDungeonDoctor.class, "next"),
						Messages.get(WndDungeonDoctor.class, "finish")}
				: new String[]{Messages.get(WndDungeonDoctor.class, "complete")};
		showOptions(new WndOptions(
				Messages.get(WndDungeonDoctor.class, "result_title"), body, options) {
			@Override
			protected void onSelect(int index) {
				super.onSelect(index);
				if (hasNext && index == 0) {
					showNextQuestion(run);
				} else {
					run.finish();
				}
			}
		}, hasNext ? new String[]{"next", "finish"} : new String[]{"complete"});
	}

	private void showStatistics() {
		String accuracy = String.format(Locale.ROOT, "%.1f%%",
				SPDSettings.quizAccuracyPercent());
		showOptions(new WndOptions(
				Messages.get(WndDungeonDoctor.class, "statistics_title"),
				Messages.get(WndDungeonDoctor.class, "statistics_body",
						SPDSettings.quizAnswersTotal(),
						SPDSettings.quizAnswersCorrect(),
						accuracy),
				Messages.get(WndDungeonDoctor.class, "close")), "close");
	}

	private void confirmReset() {
		showOptions(new WndOptions(
				Messages.get(WndDungeonDoctor.class, "reset_title"),
				Messages.get(WndDungeonDoctor.class, "reset_body"),
				Messages.get(WndDungeonDoctor.class, "reset_confirm"),
				Messages.get(WndDungeonDoctor.class, "cancel")) {
			@Override
			protected void onSelect(int index) {
				super.onSelect(index);
				if (resetIfConfirmed(index)) {
					showResetComplete();
				}
			}
		}, "bank.confirm", "bank.cancel");
	}

	private void showResetComplete() {
		showOptions(new WndOptions(
				Messages.get(WndDungeonDoctor.class, "reset_complete_title"),
				Messages.get(WndDungeonDoctor.class, "reset_complete_body"),
				Messages.get(WndDungeonDoctor.class, "close")), "close");
	}

	private void confirmTalentReset() {
		if (!doctor.canResetTalentPoints()) {
			showTalentResetMessage("talent_reset_used_title", "talent_reset_used_body");
			return;
		}
		if (DungeonDoctor.investedTalentPoints(Dungeon.hero) == 0) {
			showTalentResetMessage("talent_reset_empty_title", "talent_reset_empty_body");
			return;
		}

		showOptions(new WndOptions(
				Messages.get(WndDungeonDoctor.class, "talent_reset_title"),
				Messages.get(WndDungeonDoctor.class, "talent_reset_body"),
				Messages.get(WndDungeonDoctor.class, "talent_reset_confirm"),
				Messages.get(WndDungeonDoctor.class, "cancel")) {
			@Override
			protected void onSelect(int index) {
				super.onSelect(index);
				if (index == 0) {
					int resetPoints = doctor.resetTalentPoints(Dungeon.hero);
					if (resetPoints > 0) {
						showOptions(new WndOptions(
								Messages.get(WndDungeonDoctor.class, "talent_reset_complete_title"),
								Messages.get(WndDungeonDoctor.class, "talent_reset_complete_body", resetPoints),
								Messages.get(WndDungeonDoctor.class, "close")), "close");
					}
				}
			}
		}, "talents.confirm", "talents.cancel");
	}

	private void showTalentResetMessage(String titleKey, String bodyKey) {
		showOptions(new WndOptions(
				Messages.get(WndDungeonDoctor.class, titleKey),
				Messages.get(WndDungeonDoctor.class, bodyKey),
				Messages.get(WndDungeonDoctor.class, "close")), "close");
	}

	static MainAction mainAction(int index) {
		switch (index) {
			case 0:
				return MainAction.START;
			case 1:
				return MainAction.STATISTICS;
			case 2:
				return MainAction.RESET;
			case 3:
				return MainAction.TALENT_RESET;
			default:
				return MainAction.LEAVE;
		}
	}

	static StartState startState(
			boolean questionBankEmpty, QuizQuestion firstQuestion) {
		if (questionBankEmpty) {
			return StartState.UNAVAILABLE;
		}
		return firstQuestion == null ? StartState.MASTERED : StartState.READY;
	}

	static void recordAnswer(QuizQuestion question, boolean correct) {
		SPDSettings.recordQuizAnswer(correct);
		if (correct) {
			SPDSettings.recordCorrectQuizQuestion(question.id());
		}
	}

	static boolean resetIfConfirmed(int index) {
		if (index != 0) {
			return false;
		}
		SPDSettings.resetCorrectQuizQuestions();
		return true;
	}
}
