package com.tridentSoft.samyogaAI.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record GeminiGenerateContentResponse(List<Candidate> candidates) {

	@JsonIgnoreProperties(ignoreUnknown = true)
	public record Candidate(Content content) {
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	public record Content(List<Part> parts) {
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	public record Part(String text) {
	}

	public String content() {
		if (candidates == null || candidates.isEmpty()
				|| candidates.get(0).content() == null
				|| candidates.get(0).content().parts() == null
				|| candidates.get(0).content().parts().isEmpty()) {
			return null;
		}
		return candidates.get(0).content().parts().get(0).text();
	}

}
