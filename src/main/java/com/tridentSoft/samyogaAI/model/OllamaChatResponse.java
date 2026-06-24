package com.tridentSoft.samyogaAI.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record OllamaChatResponse(OllamaMessage message) {

	@JsonIgnoreProperties(ignoreUnknown = true)
	public record OllamaMessage(String content) {
	}

	public String content() {
		return message == null ? null : message.content();
	}

}
