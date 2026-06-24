package com.tridentSoft.samyogaAI.model;

import java.util.List;

public record GeminiGenerateContentRequest(
		List<GeminiContent> contents,
		GeminiGenerationConfig generationConfig) {

	public static GeminiGenerateContentRequest json(String systemPrompt, String userMessage) {
		return new GeminiGenerateContentRequest(
				List.of(new GeminiContent("user", List.of(
						new GeminiPart(systemPrompt + "\n\n" + userMessage)))),
				new GeminiGenerationConfig("application/json"));
	}

	public record GeminiContent(String role, List<GeminiPart> parts) {
	}

	public record GeminiPart(String text) {
	}

	public record GeminiGenerationConfig(String responseMimeType) {
	}

}
