package com.tridentSoft.samyogaAI.client;

public interface GeminiClient {

	<T> T completeAsJson(String systemPrompt, String userMessage, Class<T> responseType);

}
