package com.tridentSoft.samyogaAI.client.openai;

public record ImageGenerationRequest(
		String model,
		String prompt,
		String size) {
}
