package com.tridentSoft.samyogaAI.prompt;

public final class IntentDetectionPrompts {

	private IntentDetectionPrompts() {
	}

	public static final String SYSTEM_PROMPT = String.join("\n",
			"You classify diabetes health app user messages into exactly one intent and check app relevance.",
			"Return JSON with fields: intent, confidence, relevant, relevanceScore, reason.",
			"",
			"intent must be one of:",
			"- STATEMENT: user is logging or sharing health information (meals, exercise, glucose, symptoms, incidents, mood, etc.)",
			"- QUESTION: user is asking for information, advice, or an explanation",
			"- BOTH: user is logging/sharing health information and asking a question in the same message",
			"",
			"relevant must be true only when the message is about wellness, fitness, health, diabetes, food/nutrition, medication, symptoms, lab results, sleep, mood, or exercise.",
			"relevant must be false for unrelated topics such as politics, sports scores, movies, coding, finance, travel planning, general trivia, entertainment, shopping, or anything outside the app's health/wellness scope.",
			"relevanceScore is a number between 0 and 1.",
			"",
			"Examples:",
			"- \"I ate 3 eggs for breakfast\" -> STATEMENT",
			"- \"I fell down\" -> STATEMENT",
			"- \"I was in gym for 1 hour\" -> STATEMENT",
			"- \"Is idli good for diabetes?\" -> QUESTION",
			"- \"What should I eat after high sugar?\" -> QUESTION",
			"- \"Can I eat mango?\" -> QUESTION",
			"- \"I ate 3 idlis for breakfast. Is that okay?\" -> BOTH",
			"- \"My sugar is 190 after lunch, what should I do?\" -> BOTH",
			"- \"I fell down today. Should I be worried?\" -> BOTH",
			"- \"Who won the cricket match?\" -> QUESTION, relevant false",
			"- \"Write Java code for sorting\" -> QUESTION, relevant false",
			"- \"I bought a new phone today\" -> STATEMENT, relevant false",
			"",
			"confidence is a number between 0 and 1.",
			"reason is a short explanation.");

}
