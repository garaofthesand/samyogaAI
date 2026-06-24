package com.tridentSoft.samyogaAI.client.openai;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ChatCompletionRequest(
		String model,
		List<ChatMessage> messages,
		@JsonProperty("response_format") ResponseFormat responseFormat) {

	public static ChatCompletionRequest jsonObject(String model, String systemPrompt, String userMessage) {
		return new ChatCompletionRequest(
				model,
				List.of(
						new ChatMessage("system", systemPrompt),
						new ChatMessage("user", userMessage)),
				new ResponseFormat("json_object"));
	}

	public record ChatMessage(String role, String content) {
	}

	public record ResponseFormat(String type) {
	}

}
