package com.tridentSoft.samyogaAI.enums;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum AiProvider {

	OLLAMA,
	OPENROUTER_NANO,
	OPENROUTER_MINI,
	OPENROUTER_GPT5,
	OPENAI_GPT5,
	OPENAI_GPT_MINI,
	OPENAI_GPT_NANO,
	GEMINI;

	@JsonCreator
	public static AiProvider fromValue(String value) {
		if (value == null) {
			return null;
		}
		return AiProvider.valueOf(value.trim().toUpperCase());
	}

}
