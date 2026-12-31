/*
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2025 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.custom.quiz;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class DungeonDoctorAnswerRegistry {

	private static final Map<String, Answer> ANSWERS = createAnswers();

	private DungeonDoctorAnswerRegistry() {
	}

	public static Map<String, Answer> answers() {
		return ANSWERS;
	}

	private static Map<String, Answer> createAnswers() {
		LinkedHashMap<String, Answer> answers = new LinkedHashMap<>();
		register(answers, "Q001", 0);
		register(answers, "Q002", 3);
		register(answers, "Q003", 2);
		register(answers, "Q004", 1);
		register(answers, "Q005", 0);
		register(answers, "Q006", 3);
		register(answers, "Q007", 2);
		register(answers, "Q008", 1);
		register(answers, "Q009", 0);
		register(answers, "Q010", 3);
		register(answers, "Q011", 2);
		register(answers, "Q012", 1);
		register(answers, "Q013", 0);
		register(answers, "Q014", 3);
		register(answers, "Q015", 2);
		register(answers, "Q016", 1);
		register(answers, "Q017", 0);
		register(answers, "Q018", 3);
		register(answers, "Q019", 2);
		register(answers, "Q020", 1);
		register(answers, "Q021", 0);
		register(answers, "Q022", 3);
		register(answers, "Q023", 2);
		register(answers, "Q024", 1);
		register(answers, "Q025", 0);
		register(answers, "Q026", 3);
		register(answers, "Q027", 2);
		register(answers, "Q028", 1);
		register(answers, "Q029", 0);
		register(answers, "Q030", 3);
		register(answers, "Q031", 2);
		register(answers, "Q032", 1);
		register(answers, "Q033", 0);
		register(answers, "Q034", 3);
		register(answers, "Q035", 2);
		register(answers, "Q036", 1);
		register(answers, "Q037", 0);
		register(answers, "Q038", 3);
		register(answers, "Q039", 2);
		register(answers, "Q040", 1);
		register(answers, "Q041", 0);
		register(answers, "Q042", 3);
		register(answers, "Q043", 2);
		register(answers, "Q044", 1);
		register(answers, "Q045", 0);
		register(answers, "Q046", 3);
		register(answers, "Q047", 2);
		register(answers, "Q048", 1);
		register(answers, "Q049", 0);
		register(answers, "Q050", 3);
		register(answers, "Q051", 2);
		register(answers, "Q052", 1);
		register(answers, "Q053", 0);
		register(answers, "Q054", 3);
		register(answers, "Q055", 2);
		register(answers, "Q056", 1);
		register(answers, "Q057", 0);
		register(answers, "Q058", 3);
		register(answers, "Q059", 2);
		register(answers, "Q060", 1);
		register(answers, "Q061", 0);
		register(answers, "Q062", 3);
		register(answers, "Q063", 2);
		register(answers, "Q064", 1);
		register(answers, "Q065", 0);
		register(answers, "Q066", 3);
		register(answers, "Q067", 2);
		register(answers, "Q068", 1);
		register(answers, "Q069", 0);
		register(answers, "Q070", 3);
		register(answers, "Q071", 0);
		register(answers, "Q072", 1);
		register(answers, "Q073", 0);
		register(answers, "Q074", 3);
		register(answers, "Q075", 2);
		register(answers, "Q076", 1);
		register(answers, "Q077", 0);
		register(answers, "Q078", 3);
		register(answers, "Q079", 2);
		register(answers, "Q080", 1);
		register(answers, "Q081", 0);
		register(answers, "Q082", 3);
		register(answers, "Q083", 2);
		register(answers, "Q084", 1);
		register(answers, "Q085", 0);
		register(answers, "Q086", 3);
		register(answers, "Q087", 2);
		register(answers, "Q088", 1);
		register(answers, "Q089", 0);
		register(answers, "Q090", 3);
		register(answers, "Q091", 2);
		register(answers, "Q092", 1);
		register(answers, "Q093", 0);
		register(answers, "Q094", 3);
		register(answers, "Q095", 2);
		register(answers, "Q096", 1);
		register(answers, "Q097", 0);
		register(answers, "Q098", 3);
		register(answers, "Q099", 2);
		register(answers, "Q100", 1);
		register(answers, "Q101", 0);
		register(answers, "Q102", 3);
		register(answers, "Q103", 2);
		register(answers, "Q104", 1);
		register(answers, "Q105", 0);
		register(answers, "Q106", 3);
		register(answers, "Q107", 2);
		register(answers, "Q108", 1);
		register(answers, "Q109", 0);
		register(answers, "Q110", 3);
		register(answers, "Q111", 2);
		register(answers, "Q112", 1);
		register(answers, "Q113", 0);
		register(answers, "Q114", 3);
		register(answers, "Q115", 2);
		register(answers, "Q116", 1);
		register(answers, "Q117", 0);
		register(answers, "Q118", 3);
		register(answers, "Q119", 2);
		register(answers, "Q120", 1);
		register(answers, "Q121", 0);
		register(answers, "Q122", 3);
		register(answers, "Q123", 2);
		register(answers, "Q124", 1);
		register(answers, "Q125", 0);
		register(answers, "Q126", 3);
		register(answers, "Q127", 2);
		register(answers, "Q128", 1);
		register(answers, "Q129", 0);
		register(answers, "Q130", 3);
		register(answers, "Q131", 2);
		register(answers, "Q132", 1);
		register(answers, "Q133", 0);
		register(answers, "Q134", 3);
		register(answers, "Q135", 2);
		register(answers, "Q136", 1);
		register(answers, "Q137", 0);
		register(answers, "Q138", 3);
		register(answers, "Q139", 2);
		register(answers, "Q140", 1);
		register(answers, "Q141", 0);
		register(answers, "Q142", 3);
		register(answers, "Q143", 2);
		register(answers, "Q144", 1);
		register(answers, "Q145", 0);
		register(answers, "Q146", 3);
		register(answers, "Q147", 2);
		register(answers, "Q148", 1);
		register(answers, "Q149", 0);
		register(answers, "Q150", 3);
		register(answers, "Q151", 2);
		register(answers, "Q152", 1);
		register(answers, "Q153", 0);
		register(answers, "Q154", 3);
		register(answers, "Q155", 2);
		register(answers, "Q156", 1);
		register(answers, "Q157", 0);
		register(answers, "Q158", 3);
		register(answers, "Q159", 2);
		register(answers, "Q160", 1);
		register(answers, "Q161", 0);
		register(answers, "Q162", 3);
		register(answers, "Q163", 2);
		register(answers, "Q164", 1);
		register(answers, "Q165", 0);
		register(answers, "Q166", 3);
		register(answers, "Q167", 2);
		register(answers, "Q168", 1);
		register(answers, "Q169", 0);
		register(answers, "Q170", 3);
		register(answers, "Q171", 2);
		register(answers, "Q172", 1);
		register(answers, "Q173", 0);
		register(answers, "Q174", 3);
		register(answers, "Q175", 2);
		register(answers, "Q176", 1);
		register(answers, "Q177", 0);
		register(answers, "Q178", 3);
		register(answers, "Q179", 2);
		register(answers, "Q180", 1);
		register(answers, "Q181", 1);
		register(answers, "Q182", 1);
		register(answers, "Q183", 1);
		register(answers, "Q184", 1);
		register(answers, "Q185", 1);
		register(answers, "Q186", 1);
		register(answers, "Q187", 2);
		register(answers, "Q188", 0);
		register(answers, "Q189", 0);
		register(answers, "Q190", 0);
		register(answers, "Q191", 2);
		register(answers, "Q192", 1);
		register(answers, "Q193", 3);
		register(answers, "Q194", 0);
		register(answers, "Q195", 2);
		register(answers, "Q196", 1);
		register(answers, "Q197", 3);
		register(answers, "Q198", 0);
		register(answers, "Q199", 2);
		register(answers, "Q200", 1);
		DungeonDoctorQuestionBankValidator.validateIds(answers.keySet());
		return Collections.unmodifiableMap(answers);
	}

	private static void register(Map<String, Answer> answers, String id, int correctIndex) {
		if (answers.containsKey(id)) {
			throw new IllegalArgumentException("duplicate dungeon doctor answer");
		}
		answers.put(id, new Answer(correctIndex, id));
	}

	public static final class Answer {

		private final int correctIndex;
		private final String id;

		Answer(int correctIndex, String id) {
			if (correctIndex < 0 || correctIndex >= QuizQuestion.OPTION_COUNT
					|| id == null || id.trim().isEmpty()) {
				throw new IllegalArgumentException("invalid dungeon doctor answer");
			}
			this.correctIndex = correctIndex;
			this.id = id;
		}

		public int correctIndex() {
			return correctIndex;
		}

		public String explanation() {
			return Messages.get(DungeonDoctorAnswerRegistry.class, id);
		}
	}
}
