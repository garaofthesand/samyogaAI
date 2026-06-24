package com.tridentSoft.samyogaAI.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import com.tridentSoft.samyogaAI.entity.AiRouterConfigEntity;
import com.tridentSoft.samyogaAI.entity.PlanAiConfig;
import com.tridentSoft.samyogaAI.prompt.AiRouterPrompts;
import com.tridentSoft.samyogaAI.repository.AiRouterConfigRepository;
import com.tridentSoft.samyogaAI.repository.PlanAiConfigRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class AiConfigDataSeeder implements ApplicationRunner {

	private static final String DEFAULT_CONFIG_KEY = "DEFAULT";

	private final PlanAiConfigRepository planAiConfigRepository;

	private final AiRouterConfigRepository aiRouterConfigRepository;

	private final AiRouterProperties aiRouterProperties;

	private final OllamaProperties ollamaProperties;

	@Override
	public void run(ApplicationArguments args) {
		seedPlanConfigs();
		seedRouterConfig();
	}

	private void seedPlanConfigs() {
		seedPlanIfMissing("FREE", true,
				"OLLAMA", "OPENAI_GPT_NANO", "OPENAI_GPT_NANO",
				"OPENAI_GPT_NANO", "OPENAI_GPT_NANO", "OPENAI_GPT_NANO",
				false, 0.75);
		seedPlanIfMissing("PRO", true,
				"OPENAI_GPT_MINI", "OPENAI_GPT_MINI", "OPENAI_GPT_MINI",
				"OPENAI_GPT_MINI", "OPENAI_GPT_MINI", "OPENAI_GPT_MINI",
				true, 0.75);
		seedPlanIfMissing("ULTIMATE", true,
				"OPENAI_GPT5", "OPENAI_GPT5", "OPENAI_GPT5",
				"OPENAI_GPT5", "OPENAI_GPT5", "OPENAI_GPT5",
				true, 0.80);
	}

	private void seedPlanIfMissing(
			String planCode,
			boolean smartRoutingEnabled,
			String defaultTextProvider,
			String defaultVisionProvider,
			String defaultImageGenerationProvider,
			String maxTextProvider,
			String maxVisionProvider,
			String maxImageGenerationProvider,
			boolean imageFeaturesEnabled,
			double localConfidenceThreshold) {
		if (planAiConfigRepository.existsById(planCode)) {
			return;
		}
		planAiConfigRepository.save(PlanAiConfig.builder()
				.planCode(planCode)
				.smartRoutingEnabled(smartRoutingEnabled)
				.defaultTextProvider(defaultTextProvider)
				.defaultVisionProvider(defaultVisionProvider)
				.defaultImageGenerationProvider(defaultImageGenerationProvider)
				.maxTextProvider(maxTextProvider)
				.maxVisionProvider(maxVisionProvider)
				.maxImageGenerationProvider(maxImageGenerationProvider)
				.imageFeaturesEnabled(imageFeaturesEnabled)
				.localConfidenceThreshold(localConfidenceThreshold)
				.active(true)
				.build());
	}

	private void seedRouterConfig() {
		if (aiRouterConfigRepository.findByConfigKeyIgnoreCaseAndActiveTrue(DEFAULT_CONFIG_KEY).isPresent()) {
			return;
		}
		aiRouterConfigRepository.save(AiRouterConfigEntity.builder()
				.configKey(DEFAULT_CONFIG_KEY)
				.enabled(aiRouterProperties.isEnabled())
				.routerPrompt(AiRouterPrompts.DEFAULT_ROUTER_PROMPT)
				.routerModel(ollamaProperties.getRouterModel())
				.localConfidenceThreshold(aiRouterProperties.getLocalConfidenceThreshold())
				.fallbackTextProvider(aiRouterProperties.getDefaultTextProvider())
				.fallbackVisionProvider(aiRouterProperties.getDefaultVisionProvider())
				.fallbackImageGenerationProvider(aiRouterProperties.getDefaultImageGenerationProvider())
				.active(true)
				.build());
	}

}
