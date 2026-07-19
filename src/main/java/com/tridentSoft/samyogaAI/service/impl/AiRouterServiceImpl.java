package com.tridentSoft.samyogaAI.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.tridentSoft.samyogaAI.client.GeminiClient;
import com.tridentSoft.samyogaAI.client.OllamaClient;
import com.tridentSoft.samyogaAI.client.OpenAiClient;
import com.tridentSoft.samyogaAI.client.OpenRouterClient;
import com.tridentSoft.samyogaAI.config.GeminiProperties;
import com.tridentSoft.samyogaAI.config.OpenAiProperties;
import com.tridentSoft.samyogaAI.config.OpenRouterProperties;
import com.tridentSoft.samyogaAI.config.AiTaskRoutingProperties;
import com.tridentSoft.samyogaAI.model.ImageInputDto;
import com.tridentSoft.samyogaAI.model.AiRouterConfigDto;
import com.tridentSoft.samyogaAI.model.AiRoutingDecision;
import com.tridentSoft.samyogaAI.model.AiRoutingProfile;
import com.tridentSoft.samyogaAI.model.PlanAiConfigDto;
import com.tridentSoft.samyogaAI.enums.AiProvider;
import com.tridentSoft.samyogaAI.service.AiRouterService;
import com.tridentSoft.samyogaAI.util.AiProviderUtils;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AiRouterServiceImpl implements AiRouterService {

	private final OllamaClient ollamaClient;

	private final OpenAiClient openAiClient;

	private final OpenRouterClient openRouterClient;

	private final GeminiClient geminiClient;

	private final OpenAiProperties openAiProperties;

	private final OpenRouterProperties openRouterProperties;

	private final GeminiProperties geminiProperties;

	private final AiTaskRoutingProperties aiTaskRoutingProperties;

	@Override
	public <T> T completeAsJson(
			AiRoutingProfile profile,
			String taskName,
			String systemPrompt,
			String userMessage,
			Class<T> responseType) {
		PlanAiConfigDto planConfig = profile.getPlanConfig();
		Optional<AiProvider> taskProvider = aiTaskRoutingProperties.resolveProvider(taskName);
		if (taskProvider.isPresent()) {
			AiProvider provider = applyTextCap(taskProvider.get(), planConfig);
			provider = upgradeToPlanDefaultIfHigherTier(provider, planConfig.getDefaultTextProvider());
			return dispatchText(provider, systemPrompt, userMessage, responseType);
		}

		AiRouterConfigDto routerConfig = profile.getRouterConfig();
		AiRoutingDecision decision = route(profile, taskName, "TEXT_JSON", systemPrompt, userMessage, false);
		AiProvider provider = applyTextCap(normalizeLowConfidenceLocalDecision(decision, planConfig, routerConfig), planConfig);
		return dispatchText(provider, systemPrompt, userMessage, responseType);
	}

	@Override
	public <T> T completeImagesAsJson(
			AiRoutingProfile profile,
			String taskName,
			String systemPrompt,
			String userMessage,
			List<ImageInputDto> images,
			Class<T> responseType) {
		PlanAiConfigDto planConfig = profile.getPlanConfig();
		Optional<AiProvider> taskProvider = aiTaskRoutingProperties.resolveProvider(taskName);
		if (taskProvider.isPresent()) {
			AiProvider provider = applyVisionCap(taskProvider.get(), planConfig);
			provider = upgradeToPlanDefaultIfHigherTier(provider, planConfig.getDefaultVisionProvider());
			return dispatchVision(provider, systemPrompt, userMessage, images, responseType);
		}

		AiRouterConfigDto routerConfig = profile.getRouterConfig();
		AiRoutingDecision decision = route(profile, taskName, "VISION_JSON", systemPrompt, userMessage, true);
		AiProvider provider = applyVisionCap(resolveVisionProvider(decision, planConfig, routerConfig), planConfig);
		return dispatchVision(provider, systemPrompt, userMessage, images, responseType);
	}

	@Override
	public String generateImageBase64(AiRoutingProfile profile, String taskName, String prompt) {
		PlanAiConfigDto planConfig = profile.getPlanConfig();
		AiRouterConfigDto routerConfig = profile.getRouterConfig();
		AiRoutingDecision decision = route(profile, taskName, "IMAGE_GENERATION", "Generate an image.", prompt, false);
		AiProvider provider = applyImageGenerationCap(
				resolveImageGenerationProvider(decision, planConfig, routerConfig),
				planConfig);
		return dispatchImageGeneration(provider, prompt);
	}

	private AiRoutingDecision route(
			AiRoutingProfile profile,
			String taskName,
			String taskType,
			String systemPrompt,
			String userMessage,
			boolean hasImages) {
		PlanAiConfigDto planConfig = profile.getPlanConfig();
		AiRouterConfigDto routerConfig = profile.getRouterConfig();

		if (!routerConfig.isEnabled() || !planConfig.isSmartRoutingEnabled()) {
			return defaultDecision(planConfig, taskType);
		}

		String routingMessage = String.join("\n",
				"taskName: " + taskName,
				"taskType: " + taskType,
				"customerPlan: " + profile.getPlanCode(),
				"hasImages: " + hasImages,
				"",
				"System prompt preview:",
				truncate(systemPrompt, 1500),
				"",
				"User message preview:",
				truncate(userMessage, 2500));

		try {
			AiRoutingDecision decision = ollamaClient.completeAsJson(
					routerConfig.getRouterModel(),
					routerConfig.getRouterPrompt(),
					routingMessage,
					AiRoutingDecision.class);
			if (decision == null || decision.getProvider() == null) {
				return defaultDecision(planConfig, taskType);
			}
			return decision;
		}
		catch (RuntimeException ex) {
			return defaultDecision(planConfig, taskType);
		}
	}

	private AiProvider resolveVisionProvider(
			AiRoutingDecision decision,
			PlanAiConfigDto planConfig,
			AiRouterConfigDto routerConfig) {
		AiProvider provider = supportsVision(decision.getProvider())
				? decision.getProvider()
				: planConfig.getDefaultVisionProvider();
		if (!supportsVision(provider)) {
			provider = routerConfig.getFallbackVisionProvider();
		}
		return provider;
	}

	private AiProvider resolveImageGenerationProvider(
			AiRoutingDecision decision,
			PlanAiConfigDto planConfig,
			AiRouterConfigDto routerConfig) {
		AiProvider provider = supportsImageGeneration(decision.getProvider())
				? decision.getProvider()
				: planConfig.getDefaultImageGenerationProvider();
		if (!supportsImageGeneration(provider)) {
			provider = routerConfig.getFallbackImageGenerationProvider();
		}
		return provider;
	}

	private <T> T dispatchText(
			AiProvider provider,
			String systemPrompt,
			String userMessage,
			Class<T> responseType) {
		if (provider == AiProvider.GEMINI && !StringUtils.hasText(geminiProperties.getApiKey())) {
			provider = AiProvider.OPENAI_GPT_MINI;
		}
		return switch (provider) {
			case OLLAMA -> ollamaClient.completeAsJson(systemPrompt, userMessage, responseType);
			case OPENROUTER_NANO -> openRouterClient.completeAsJson(
					openRouterProperties.getNanoModel(),
					systemPrompt,
					userMessage,
					responseType);
			case OPENROUTER_MINI -> openRouterClient.completeAsJson(
					openRouterProperties.getMiniModel(),
					systemPrompt,
					userMessage,
					responseType);
			case OPENROUTER_GPT5 -> openRouterClient.completeAsJson(
					openRouterProperties.getGpt5Model(),
					systemPrompt,
					userMessage,
					responseType);
			case OPENAI_GPT5 -> openAiClient.completeAsJson(
					openAiProperties.getGpt5Model(),
					systemPrompt,
					userMessage,
					responseType);
			case OPENAI_GPT_MINI -> openAiClient.completeAsJson(
					openAiProperties.getGptMiniModel(),
					systemPrompt,
					userMessage,
					responseType);
			case OPENAI_GPT_NANO -> openAiClient.completeAsJson(
					openAiProperties.getGptNanoModel(),
					systemPrompt,
					userMessage,
					responseType);
			case GEMINI -> geminiClient.completeAsJson(systemPrompt, userMessage, responseType);
		};
	}

	private <T> T dispatchVision(
			AiProvider provider,
			String systemPrompt,
			String userMessage,
			List<ImageInputDto> images,
			Class<T> responseType) {
		return switch (provider) {
			case OPENROUTER_GPT5 -> openRouterClient.completeImagesAsJson(
					openRouterProperties.getGpt5Model(),
					systemPrompt,
					userMessage,
					images,
					responseType);
			case OPENROUTER_MINI -> openRouterClient.completeImagesAsJson(
					openRouterProperties.getMiniModel(),
					systemPrompt,
					userMessage,
					images,
					responseType);
			case OPENROUTER_NANO -> openRouterClient.completeImagesAsJson(
					openRouterProperties.getVisionModel(),
					systemPrompt,
					userMessage,
					images,
					responseType);
			case OPENAI_GPT5 -> openAiClient.completeImagesAsJson(
					openAiProperties.getGpt5Model(),
					systemPrompt,
					userMessage,
					images,
					responseType);
			case OPENAI_GPT_MINI -> openAiClient.completeImagesAsJson(
					openAiProperties.getGptMiniModel(),
					systemPrompt,
					userMessage,
					images,
					responseType);
			case OPENAI_GPT_NANO -> openAiClient.completeImagesAsJson(
					openAiProperties.getGptNanoModel(),
					systemPrompt,
					userMessage,
					images,
					responseType);
			case GEMINI, OLLAMA -> openAiClient.completeImagesAsJson(
					openAiProperties.getGptMiniModel(),
					systemPrompt,
					userMessage,
					images,
					responseType);
		};
	}

	private String dispatchImageGeneration(AiProvider provider, String prompt) {
		return switch (provider) {
			case OPENROUTER_GPT5, OPENROUTER_MINI, OPENROUTER_NANO -> openAiClient.generateImageBase64(prompt);
			case OPENAI_GPT5, OPENAI_GPT_MINI, OPENAI_GPT_NANO, OLLAMA, GEMINI -> openAiClient.generateImageBase64(prompt);
		};
	}

	private AiProvider normalizeLowConfidenceLocalDecision(
			AiRoutingDecision decision,
			PlanAiConfigDto planConfig,
			AiRouterConfigDto routerConfig) {
		double threshold = resolveConfidenceThreshold(planConfig, routerConfig);
		if (decision.getProvider() == AiProvider.OLLAMA
				&& decision.getConfidence() != null
				&& decision.getConfidence() < threshold) {
			return planConfig.getDefaultTextProvider() == AiProvider.OLLAMA
					? AiProvider.OPENAI_GPT_NANO
					: planConfig.getDefaultTextProvider();
		}
		return decision.getProvider();
	}

	private AiProvider applyTextCap(AiProvider provider, PlanAiConfigDto planConfig) {
		return AiProviderUtils.capProvider(provider, planConfig.getMaxTextProvider());
	}

	private AiProvider upgradeToPlanDefaultIfHigherTier(AiProvider chosen, AiProvider planDefault) {
		if (planDefault == null) {
			return chosen;
		}
		if (AiProviderUtils.providerRank(planDefault) > AiProviderUtils.providerRank(chosen)) {
			return planDefault;
		}
		return chosen;
	}

	private AiProvider applyVisionCap(AiProvider provider, PlanAiConfigDto planConfig) {
		return AiProviderUtils.capProvider(provider, planConfig.getMaxVisionProvider());
	}

	private AiProvider applyImageGenerationCap(AiProvider provider, PlanAiConfigDto planConfig) {
		return AiProviderUtils.capProvider(provider, planConfig.getMaxImageGenerationProvider());
	}

	private double resolveConfidenceThreshold(PlanAiConfigDto planConfig, AiRouterConfigDto routerConfig) {
		if (planConfig.getLocalConfidenceThreshold() != null) {
			return planConfig.getLocalConfidenceThreshold();
		}
		return routerConfig.getLocalConfidenceThreshold();
	}

	private boolean supportsVision(AiProvider provider) {
		return provider == AiProvider.OPENAI_GPT5
				|| provider == AiProvider.OPENAI_GPT_MINI
				|| provider == AiProvider.OPENAI_GPT_NANO
				|| provider == AiProvider.OPENROUTER_GPT5
				|| provider == AiProvider.OPENROUTER_MINI
				|| provider == AiProvider.OPENROUTER_NANO;
	}

	private boolean supportsImageGeneration(AiProvider provider) {
		return provider == AiProvider.OPENAI_GPT5
				|| provider == AiProvider.OPENAI_GPT_MINI
				|| provider == AiProvider.OPENAI_GPT_NANO
				|| provider == AiProvider.OPENROUTER_GPT5
				|| provider == AiProvider.OPENROUTER_MINI
				|| provider == AiProvider.OPENROUTER_NANO;
	}

	private AiRoutingDecision defaultDecision(PlanAiConfigDto planConfig, String taskType) {
		AiRoutingDecision decision = new AiRoutingDecision();
		decision.setProvider(switch (taskType) {
			case "VISION_JSON" -> planConfig.getDefaultVisionProvider();
			case "IMAGE_GENERATION" -> planConfig.getDefaultImageGenerationProvider();
			default -> planConfig.getDefaultTextProvider();
		});
		decision.setConfidence(1.0);
		decision.setDifficulty("DEFAULT");
		decision.setReason("Plan/default provider for " + planConfig.getPlanCode());
		return decision;
	}

	private String truncate(String value, int maxLength) {
		if (value == null || value.length() <= maxLength) {
			return value;
		}
		return value.substring(0, maxLength) + "...";
	}

}
