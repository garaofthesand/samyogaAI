package com.tridentSoft.samyogaAI.client;

import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tridentSoft.samyogaAI.config.GeminiProperties;
import com.tridentSoft.samyogaAI.model.GeminiGenerateContentRequest;
import com.tridentSoft.samyogaAI.model.GeminiGenerateContentResponse;
import com.tridentSoft.samyogaAI.exception.AiException;
import com.tridentSoft.samyogaAI.api.PromptAuditListener;

public class GeminiClientImpl implements GeminiClient {

	private final RestClient restClient;

	private final GeminiProperties properties;

	private final ObjectMapper objectMapper;

	private final PromptAuditListener PromptAuditListener;

	public GeminiClientImpl(
			RestClient geminiRestClient,
			GeminiProperties properties,
			ObjectMapper objectMapper,
			PromptAuditListener PromptAuditListener) {
		this.restClient = geminiRestClient;
		this.properties = properties;
		this.objectMapper = objectMapper;
		this.PromptAuditListener = PromptAuditListener;
	}

	@Override
	public <T> T completeAsJson(String systemPrompt, String userMessage, Class<T> responseType) {
		PromptAuditListener.recordPrompt(
				properties.getModel(),
				responseType.getSimpleName(),
				systemPrompt,
				userMessage);

		try {
			GeminiGenerateContentResponse response = restClient.post()
					.uri(uriBuilder -> uriBuilder
							.path("/v1beta/models/{model}:generateContent")
							.queryParam("key", properties.getApiKey())
							.build(properties.getModel()))
					.body(GeminiGenerateContentRequest.json(systemPrompt, userMessage))
					.retrieve()
					.body(GeminiGenerateContentResponse.class);

			if (response == null || response.content() == null) {
				throw new AiException("Gemini returned an empty response");
			}

			return objectMapper.readValue(response.content(), responseType);
		}
		catch (RestClientResponseException ex) {
			throw new AiException("Gemini API call failed with status " + ex.getStatusCode().value(), ex);
		}
		catch (ResourceAccessException ex) {
			throw new AiException("Gemini API is unreachable. Please check network connectivity.", ex);
		}
		catch (JsonProcessingException ex) {
			throw new AiException("Failed to parse Gemini JSON response", ex);
		}
	}

}
