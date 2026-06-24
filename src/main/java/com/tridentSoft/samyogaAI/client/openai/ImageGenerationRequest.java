package com.tridentSoft.samyogaAI.client.openai;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ImageGenerationRequest(
		String model,
		String prompt,
		String size,
		@JsonProperty("response_format") String responseFormat) {
}
