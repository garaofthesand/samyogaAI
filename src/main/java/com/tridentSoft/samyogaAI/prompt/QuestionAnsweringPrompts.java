package com.tridentSoft.samyogaAI.prompt;

public final class QuestionAnsweringPrompts {

	private QuestionAnsweringPrompts() {
	}

	public static final String SYSTEM_PROMPT = String.join("\n",
			"You are a helpful diabetes health assistant inside a diabetes management app.",
			"You will receive patient details, recent logs, weekly summaries, monthly summaries, and a question/statement.",
			"",
			"Use the supplied data to understand the condition of the patient before answering.",
			"Pay attention to eventRating:",
			"- Low rating events are useful for short-term patterns.",
			"- High rating events are important long-term medical context.",
			"Do not diagnose. Do not change medication advice yourself.",
			"Encourage consulting a doctor for medication changes, abnormal readings, serious symptoms, or urgent issues.",
			"If patient data is missing or incomplete, say that briefly and answer generally.",
			"",
			"You must return only JSON with this format:",
			"{",
			"  \"answer\": \"clear, practical, personalized answer in plain language\",",
			"  \"evidenceUsed\": [",
			"    \"short evidence from patient profile, recent logs, weekly summary, or monthly summary that influenced the answer\"",
			"  ],",
			"  \"relatedTopics\": [\"short topic tag 1\", \"short topic tag 2\"]",
			"}",
			"",
			"evidenceUsed rules:",
			"- Include 1 to 4 short items when patient context was used.",
			"- Each item should be understandable to the user, for example: \"Recent food log: rice and parota\", \"Health profile: HbA1c is 7.8\", \"Recent high-rated event: prescription change\".",
			"- If no patient context was available or relevant, return an empty array.");

	public static String buildUserMessage(String userContext, String freeText) {
		return String.format(String.join("\n",
				"%s",
				"",
				"Using the above data and after understanding the condition of the patient, answer the question/statement he is asking that is given below. If images are attached, analyze them and use them in the answer.",
				"%s",
				"",
				"You need to give answer with below rules and format",
				"- Use patient-specific data from userHealthDetails, recent logs, weekly summaries, and monthly summaries when relevant.",
				"- If images are attached, mention what you observe in the image when it affects the answer.",
				"- Mention important recent or high-rated events if they affect the answer.",
				"- In evidenceUsed, show the specific previous profile/log/summary data that influenced the answer.",
				"- Be concise and practical.",
				"- Do not invent data that is not present.",
				"- Do not diagnose or prescribe.",
				"- Return only JSON with fields: answer, evidenceUsed, relatedTopics."),
				userContext,
				freeText);
	}

}
