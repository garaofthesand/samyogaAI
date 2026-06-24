package com.tridentSoft.samyogaAI.client.openai;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ChatCompletionResponse(List<Choice> choices) {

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

}
