package com.tridentSoft.samyogaAI.client;

import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tridentSoft.samyogaAI.config.OllamaProperties;
import com.tridentSoft.samyogaAI.model.OllamaChatRequest;
import com.tridentSoft.samyogaAI.model.OllamaChatResponse;
import com.tridentSoft.samyogaAI.exception.AiException;
import com.tridentSoft.samyogaAI.api.PromptAuditListener;
import com.tridentSoft.samyogaAI.audit.AiUsageReporter;

public class OllamaClientImpl implements OllamaClient {

	private final RestClient restClient;

	private final OllamaProperties properties;

	private final ObjectMapper objectMapper;

	private final PromptAuditListener PromptAuditListener;

	private final AiUsageReporter aiUsageReporter;

	public OllamaClientImpl(
			RestClient ollamaRestClient,
			OllamaProperties properties,
			ObjectMapper objectMapper,
			PromptAuditListener PromptAuditListener,
			AiUsageReporter aiUsageReporter) {
		this.restClient = ollamaRestClient;
		this.properties = properties;
		this.objectMapper = objectMapper;
		this.PromptAuditListener = PromptAuditListener;
		this.aiUsageReporter = aiUsageReporter;
	}

	@Override
	public <T> T completeAsJson(String systemPrompt, String userMessage, Class<T> responseType) {
		return completeAsJson(properties.getDefaultModel(), systemPrompt, userMessage, responseType);
	}

	@Override
	public <T> T completeAsJson(String model, String systemPrompt, String userMessage, Class<T> responseType) {
		PromptAuditListener.recordPrompt(
				model,
				responseType.getSimpleName(),
				systemPrompt,
				userMessage);

		try {
			long startNanos = System.nanoTime();
			OllamaChatResponse response = restClient.post()
					.uri("/api/chat")
					.body(OllamaChatRequest.json(model, systemPrompt, userMessage))
					.retrieve()
					.body(OllamaChatResponse.class);

			if (response == null || response.content() == null) {
				throw new AiException("Ollama returned an empty response");
			}

			long responseTimeMs = (System.nanoTime() - startNanos) / 1_000_000L;
			aiUsageReporter.record("OLLAMA", model, response.inputTokens(), response.outputTokens(), responseTimeMs);
			return objectMapper.readValue(response.content(), responseType);
		}
		catch (ResourceAccessException ex) {
			throw new AiException("Ollama is unreachable. Check that Ollama is running.", ex);
		}
		catch (JsonProcessingException ex) {
			throw new AiException("Failed to parse Ollama JSON response", ex);
		}
	}

}
