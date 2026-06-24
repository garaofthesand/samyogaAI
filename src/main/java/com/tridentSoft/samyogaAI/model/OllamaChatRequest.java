package com.tridentSoft.samyogaAI.model;

import java.util.List;

public record OllamaChatRequest(
		String model,
		List<OllamaMessage> messages,
		String format,
		Boolean stream) {

	public static OllamaChatRequest json(String model, String systemPrompt, String userMessage) {
		return new OllamaChatRequest(
				model,
				List.of(
						new OllamaMessage("system", systemPrompt),
						new OllamaMessage("user", userMessage)),
				"json",
				false);
	}

	public record OllamaMessage(String role, String content) {
	}

}
