package com.tridentSoft.samyogaAI.client.openai;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ChatCompletionResponse(List<Choice> choices, Usage usage) {

	@JsonIgnoreProperties(ignoreUnknown = true)
	public record Usage(
			@JsonProperty("prompt_tokens") Integer promptTokens,
			@JsonProperty("completion_tokens") Integer completionTokens) {
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	public record Choice(Message message) {
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	public record Message(String content) {
	}

	public String content() {
		if (choices == null || choices.isEmpty() || choices.get(0).message() == null) {
			return null;
		}
		return choices.get(0).message().content();
	}

	public Integer inputTokens() {
		return usage != null ? usage.promptTokens() : null;
	}

	public Integer outputTokens() {
		return usage != null ? usage.completionTokens() : null;
	}

}
