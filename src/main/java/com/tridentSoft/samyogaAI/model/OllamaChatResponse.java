package com.tridentSoft.samyogaAI.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record OllamaChatResponse(
		OllamaMessage message,
		@JsonProperty("prompt_eval_count") Integer promptEvalCount,
		@JsonProperty("eval_count") Integer evalCount) {

	@JsonIgnoreProperties(ignoreUnknown = true)
	public record OllamaMessage(String content) {
	}

	public String content() {
		return message == null ? null : message.content();
	}

	public Integer inputTokens() {
		return promptEvalCount;
	}

	public Integer outputTokens() {
		return evalCount;
	}

}
