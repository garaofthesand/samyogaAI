package com.tridentSoft.samyogaAI.api;

public class NoOpPromptAuditListener implements PromptAuditListener {

	@Override
	public void recordPrompt(String model, String responseType, String systemPrompt, String userMessage) {
		// No-op default.
	}

}
