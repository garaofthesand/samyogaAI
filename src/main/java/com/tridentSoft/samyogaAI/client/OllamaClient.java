package com.tridentSoft.samyogaAI.client;

public interface OllamaClient {

	<T> T completeAsJson(String systemPrompt, String userMessage, Class<T> responseType);

	<T> T completeAsJson(String model, String systemPrompt, String userMessage, Class<T> responseType);

}
