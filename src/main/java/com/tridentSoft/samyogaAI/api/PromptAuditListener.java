package com.tridentSoft.samyogaAI.api;

public interface PromptAuditListener {

	void recordPrompt(String model, String responseType, String systemPrompt, String userMessage);

}
