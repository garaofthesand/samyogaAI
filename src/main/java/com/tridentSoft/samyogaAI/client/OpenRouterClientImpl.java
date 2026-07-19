package com.tridentSoft.samyogaAI.client;

import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.util.StringUtils;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tridentSoft.samyogaAI.api.PromptAuditListener;
import com.tridentSoft.samyogaAI.audit.AiUsageReporter;
import com.tridentSoft.samyogaAI.client.openai.ChatCompletionRequest;
import com.tridentSoft.samyogaAI.client.openai.ChatCompletionResponse;
import com.tridentSoft.samyogaAI.client.openai.VisionChatCompletionRequest;
import com.tridentSoft.samyogaAI.config.OpenRouterProperties;
import com.tridentSoft.samyogaAI.exception.AiException;
import com.tridentSoft.samyogaAI.model.ImageInputDto;

public class OpenRouterClientImpl implements OpenRouterClient {

	private final RestClient restClient;

	private final OpenRouterProperties properties;

	private final ObjectMapper objectMapper;

	private final PromptAuditListener promptAuditListener;

	private final AiUsageReporter aiUsageReporter;

	public OpenRouterClientImpl(
			RestClient restClient,
			OpenRouterProperties properties,
			ObjectMapper objectMapper,
			PromptAuditListener promptAuditListener,
			AiUsageReporter aiUsageReporter) {
		this.restClient = restClient;
		this.properties = properties;
		this.objectMapper = objectMapper;
		this.promptAuditListener = promptAuditListener;
		this.aiUsageReporter = aiUsageReporter;
	}

	@Override
	public <T> T completeAsJson(String systemPrompt, String userMessage, Class<T> responseType) {
		return completeAsJson(properties.getNanoModel(), systemPrompt, userMessage, responseType);
	}

	@Override
	public <T> T completeAsJson(String model, String systemPrompt, String userMessage, Class<T> responseType) {
		assertApiKeyConfigured();
		promptAuditListener.recordPrompt(
				model,
				responseType.getSimpleName(),
				systemPrompt,
				userMessage);

		ChatCompletionRequest request = ChatCompletionRequest.jsonObject(
				model,
				systemPrompt,
				userMessage);

		try {
			long startNanos = System.nanoTime();
			ChatCompletionResponse response = authorizedPost()
					.body(request)
					.retrieve()
					.body(ChatCompletionResponse.class);

			if (response == null || response.content() == null) {
				throw new AiException("OpenRouter returned an empty response");
			}

			long responseTimeMs = (System.nanoTime() - startNanos) / 1_000_000L;
			aiUsageReporter.record("OPENROUTER", model, response.inputTokens(), response.outputTokens(), responseTimeMs);
			return objectMapper.readValue(response.content(), responseType);
		}
		catch (RestClientResponseException ex) {
			throw new AiException(buildOpenRouterErrorMessage(ex), ex);
		}
		catch (ResourceAccessException ex) {
			throw new AiException("OpenRouter API is unreachable. Please check network connectivity.", ex);
		}
		catch (JsonProcessingException ex) {
			throw new AiException("Failed to parse OpenRouter JSON response", ex);
		}
	}

	@Override
	public <T> T completeImagesAsJson(
			String systemPrompt,
			String userMessage,
			List<ImageInputDto> images,
			Class<T> responseType) {
		return completeImagesAsJson(properties.getVisionModel(), systemPrompt, userMessage, images, responseType);
	}

	@Override
	public <T> T completeImagesAsJson(
			String model,
			String systemPrompt,
			String userMessage,
			List<ImageInputDto> images,
			Class<T> responseType) {
		assertApiKeyConfigured();
		promptAuditListener.recordPrompt(
				model,
				responseType.getSimpleName(),
				systemPrompt,
				userMessage + "\n[base64 images omitted, count=" + images.size() + "]");

		VisionChatCompletionRequest request = VisionChatCompletionRequest.jsonObject(
				model,
				systemPrompt,
				userMessage,
				images.stream()
						.map(image -> toImageDataUrl(image.getImageBase64(), image.getImageMimeType()))
						.toList());

		try {
			long startNanos = System.nanoTime();
			ChatCompletionResponse response = authorizedPost()
					.body(request)
					.retrieve()
					.body(ChatCompletionResponse.class);

			if (response == null || response.content() == null) {
				throw new AiException("OpenRouter returned an empty response");
			}

			long responseTimeMs = (System.nanoTime() - startNanos) / 1_000_000L;
			aiUsageReporter.record("OPENROUTER", model, response.inputTokens(), response.outputTokens(), responseTimeMs);
			return objectMapper.readValue(response.content(), responseType);
		}
		catch (RestClientResponseException ex) {
			throw new AiException(buildOpenRouterErrorMessage(ex), ex);
		}
		catch (ResourceAccessException ex) {
			throw new AiException("OpenRouter API is unreachable. Please check network connectivity.", ex);
		}
		catch (JsonProcessingException ex) {
			throw new AiException("Failed to parse OpenRouter JSON response", ex);
		}
	}

	private void assertApiKeyConfigured() {
		if (!StringUtils.hasText(properties.resolveApiKey())) {
			throw new AiException(
					"OpenRouter API key is not configured. Set OPENROUTER_API_KEY (restart IDE after setx) "
							+ "or openrouter.api-key in application-local.properties.");
		}
	}

	private RestClient.RequestBodySpec authorizedPost() {
		return restClient.post()
				.uri("/chat/completions")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + properties.resolveApiKey());
	}

	private String toImageDataUrl(String imageBase64, String imageMimeType) {
		if (imageBase64.startsWith("data:")) {
			return imageBase64;
		}
		String resolvedMimeType = imageMimeType == null || imageMimeType.isBlank()
				? "image/jpeg"
				: imageMimeType;
		return "data:" + resolvedMimeType + ";base64," + imageBase64;
	}

	private String buildOpenRouterErrorMessage(RestClientResponseException ex) {
		int statusCode = ex.getStatusCode().value();
		return switch (statusCode) {
			case 401 -> "OpenRouter authentication failed. Check OPENROUTER_API_KEY.";
			case 402 -> "OpenRouter credits exhausted or payment required.";
			case 403 -> "OpenRouter request is forbidden for this API key.";
			case 404 -> "OpenRouter endpoint or model was not found. Check openrouter.*-model settings.";
			case 429 -> "OpenRouter rate limit exceeded.";
			default -> "OpenRouter API call failed with status " + statusCode;
		};
	}

}
