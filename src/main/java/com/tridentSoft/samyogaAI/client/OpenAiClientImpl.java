package com.tridentSoft.samyogaAI.client;

import java.util.List;

import org.springframework.util.StringUtils;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tridentSoft.samyogaAI.client.openai.ChatCompletionRequest;
import com.tridentSoft.samyogaAI.client.openai.ChatCompletionResponse;
import com.tridentSoft.samyogaAI.client.openai.ImageGenerationRequest;
import com.tridentSoft.samyogaAI.client.openai.ImageGenerationResponse;
import com.tridentSoft.samyogaAI.client.openai.VisionChatCompletionRequest;
import com.tridentSoft.samyogaAI.config.OpenAiProperties;
import com.tridentSoft.samyogaAI.model.ImageInputDto;
import com.tridentSoft.samyogaAI.exception.AiException;
import com.tridentSoft.samyogaAI.api.PromptAuditListener;
import com.tridentSoft.samyogaAI.audit.AiUsageReporter;

public class OpenAiClientImpl implements OpenAiClient {

	private final RestClient restClient;

	private final OpenAiProperties properties;

	private final ObjectMapper objectMapper;

	private final PromptAuditListener PromptAuditListener;

	private final AiUsageReporter aiUsageReporter;

	public OpenAiClientImpl(
			RestClient restClient,
			OpenAiProperties properties,
			ObjectMapper objectMapper,
			PromptAuditListener PromptAuditListener,
			AiUsageReporter aiUsageReporter) {
		this.restClient = restClient;
		this.properties = properties;
		this.objectMapper = objectMapper;
		this.PromptAuditListener = PromptAuditListener;
		this.aiUsageReporter = aiUsageReporter;
	}

	@Override
	public <T> T completeAsJson(String systemPrompt, String userMessage, Class<T> responseType) {
		return completeAsJson(properties.getModel(), systemPrompt, userMessage, responseType);
	}

	@Override
	public <T> T completeAsJson(String model, String systemPrompt, String userMessage, Class<T> responseType) {
		PromptAuditListener.recordPrompt(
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
			ChatCompletionResponse response = restClient.post()
					.uri("/chat/completions")
					.body(request)
					.retrieve()
					.body(ChatCompletionResponse.class);

			if (response == null || response.content() == null) {
				throw new AiException("OpenAI returned an empty response");
			}

			long responseTimeMs = (System.nanoTime() - startNanos) / 1_000_000L;
			aiUsageReporter.record("OPENAI", model, response.inputTokens(), response.outputTokens(), responseTimeMs);
			return objectMapper.readValue(response.content(), responseType);
		}
		catch (RestClientResponseException ex) {
			throw new AiException(buildOpenAiErrorMessage(ex), ex);
		}
		catch (ResourceAccessException ex) {
			throw new AiException("OpenAI API is unreachable. Please check network connectivity.", ex);
		}
		catch (JsonProcessingException ex) {
			throw new AiException("Failed to parse OpenAI JSON response", ex);
		}
	}

	@Override
	public <T> T completeImageAsJson(
			String systemPrompt,
			String userMessage,
			String imageBase64,
			String imageMimeType,
			Class<T> responseType) {
		return completeImagesAsJson(
				systemPrompt,
				userMessage,
				List.of(ImageInputDto.builder()
						.imageBase64(imageBase64)
						.imageMimeType(imageMimeType)
						.build()),
				responseType);
	}

	@Override
	public <T> T completeImagesAsJson(
			String systemPrompt,
			String userMessage,
			List<ImageInputDto> images,
			Class<T> responseType) {
		return completeImagesAsJson(properties.getModel(), systemPrompt, userMessage, images, responseType);
	}

	@Override
	public <T> T completeImagesAsJson(
			String model,
			String systemPrompt,
			String userMessage,
			List<ImageInputDto> images,
			Class<T> responseType) {
		PromptAuditListener.recordPrompt(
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
			ChatCompletionResponse response = restClient.post()
					.uri("/chat/completions")
					.body(request)
					.retrieve()
					.body(ChatCompletionResponse.class);

			if (response == null || response.content() == null) {
				throw new AiException("OpenAI returned an empty response");
			}

			long responseTimeMs = (System.nanoTime() - startNanos) / 1_000_000L;
			aiUsageReporter.record("OPENAI", model, response.inputTokens(), response.outputTokens(), responseTimeMs);
			return objectMapper.readValue(response.content(), responseType);
		}
		catch (RestClientResponseException ex) {
			throw new AiException(buildOpenAiErrorMessage(ex), ex);
		}
		catch (ResourceAccessException ex) {
			throw new AiException("OpenAI API is unreachable. Please check network connectivity.", ex);
		}
		catch (JsonProcessingException ex) {
			throw new AiException("Failed to parse OpenAI JSON response", ex);
		}
	}

	@Override
	public String generateImageBase64(String prompt) {
		if (!StringUtils.hasText(properties.getApiKey())) {
			throw new AiException("Image generation requires OPENAI_API_KEY. OpenRouter does not support image generation.");
		}

		PromptAuditListener.recordPrompt(
				properties.getImageModel(),
				ImageGenerationResponse.class.getSimpleName(),
				"Generate an image for the user request.",
				prompt);

		ImageGenerationRequest request = new ImageGenerationRequest(
				properties.getImageModel(),
				prompt,
				properties.getImageSize());

		try {
			long startNanos = System.nanoTime();
			ImageGenerationResponse response = restClient.post()
					.uri("/images/generations")
					.body(request)
					.retrieve()
					.body(ImageGenerationResponse.class);

			String imageBase64 = resolveImageBase64(response);
			if (imageBase64 == null) {
				throw new AiException("OpenAI returned an empty image response");
			}

			long responseTimeMs = (System.nanoTime() - startNanos) / 1_000_000L;
			aiUsageReporter.record("OPENAI", properties.getImageModel(), 0, 0, responseTimeMs);
			return imageBase64;
		}
		catch (RestClientResponseException ex) {
			throw new AiException(buildOpenAiErrorMessage(ex), ex);
		}
		catch (ResourceAccessException ex) {
			throw new AiException("OpenAI API is unreachable. Please check network connectivity.", ex);
		}
	}

	private String resolveImageBase64(ImageGenerationResponse response) {
		if (response == null) {
			return null;
		}
		String imageBase64 = response.firstImageBase64();
		if (StringUtils.hasText(imageBase64)) {
			return imageBase64;
		}
		String imageUrl = response.firstImageUrl();
		if (!StringUtils.hasText(imageUrl)) {
			return null;
		}
		byte[] imageBytes = RestClient.create().get().uri(imageUrl).retrieve().body(byte[].class);
		if (imageBytes == null || imageBytes.length == 0) {
			return null;
		}
		return java.util.Base64.getEncoder().encodeToString(imageBytes);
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

	private String buildOpenAiErrorMessage(RestClientResponseException ex) {
		int statusCode = ex.getStatusCode().value();
		return switch (statusCode) {
			case 401 -> "OpenAI authentication failed. Check OPENAI_API_KEY.";
			case 403 -> "OpenAI request is forbidden for this API key or project.";
			case 404 -> "OpenAI endpoint or model was not found. Check openai.model.";
			case 429 -> "OpenAI rate limit or quota exceeded.";
			default -> "OpenAI API call failed with status " + statusCode;
		};
	}

}
