package com.tridentSoft.samyogaAI.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.tridentSoft.samyogaAI.entity.AiRouterConfigEntity;
import com.tridentSoft.samyogaAI.entity.PlanAiConfig;
import com.tridentSoft.samyogaAI.prompt.AiRouterPrompts;
import com.tridentSoft.samyogaAI.repository.AiRouterConfigRepository;
import com.tridentSoft.samyogaAI.repository.PlanAiConfigRepository;
import com.tridentSoft.samyogaAI.service.PlanAiConfigService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class AiConfigDataSeeder implements ApplicationRunner {

	private static final String DEFAULT_CONFIG_KEY = "DEFAULT";

	private final PlanAiConfigRepository planAiConfigRepository;

	private final AiRouterConfigRepository aiRouterConfigRepository;

	private final AiRouterProperties aiRouterProperties;

	private final OllamaProperties ollamaProperties;

	private final PlanAiConfigService planAiConfigService;

	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		seedPlanConfigs();
		seedRouterConfig();
		syncPlanProviders();
		planAiConfigService.evictPlanConfig("FREE");
		planAiConfigService.evictPlanConfig("PRO");
		planAiConfigService.evictPlanConfig("ULTIMATE");
	}

	private void syncPlanProviders() {
		syncPlanIfPresent("FREE",
				"OPENROUTER_NANO", "OPENROUTER_NANO", "OPENROUTER_NANO",
				"OPENROUTER_NANO", "OPENROUTER_NANO", "OPENROUTER_NANO");
		syncPlanIfPresent("PRO",
				"OPENROUTER_MINI", "OPENROUTER_MINI", "OPENROUTER_MINI",
				"OPENROUTER_MINI", "OPENROUTER_MINI", "OPENROUTER_MINI");
		syncPlanIfPresent("ULTIMATE",
				"OPENROUTER_GPT5", "OPENROUTER_GPT5", "OPENROUTER_GPT5",
				"OPENROUTER_GPT5", "OPENROUTER_GPT5", "OPENROUTER_GPT5");
	}

	private void syncPlanIfPresent(
			String planCode,
			String defaultTextProvider,
			String defaultVisionProvider,
			String defaultImageGenerationProvider,
			String maxTextProvider,
			String maxVisionProvider,
			String maxImageGenerationProvider) {
		planAiConfigRepository.findById(planCode).ifPresent(plan -> {
			boolean changed = false;
			if (!defaultTextProvider.equals(plan.getDefaultTextProvider())) {
				plan.setDefaultTextProvider(defaultTextProvider);
				changed = true;
			}
			if (!defaultVisionProvider.equals(plan.getDefaultVisionProvider())) {
				plan.setDefaultVisionProvider(defaultVisionProvider);
				changed = true;
			}
			if (!defaultImageGenerationProvider.equals(plan.getDefaultImageGenerationProvider())) {
				plan.setDefaultImageGenerationProvider(defaultImageGenerationProvider);
				changed = true;
			}
			if (!maxTextProvider.equals(plan.getMaxTextProvider())) {
				plan.setMaxTextProvider(maxTextProvider);
				changed = true;
			}
			if (!maxVisionProvider.equals(plan.getMaxVisionProvider())) {
				plan.setMaxVisionProvider(maxVisionProvider);
				changed = true;
			}
			if (!maxImageGenerationProvider.equals(plan.getMaxImageGenerationProvider())) {
				plan.setMaxImageGenerationProvider(maxImageGenerationProvider);
				changed = true;
			}
			if ("FREE".equals(planCode) && plan.isSmartRoutingEnabled()) {
				plan.setSmartRoutingEnabled(false);
				changed = true;
			}
			if (changed) {
				planAiConfigRepository.save(plan);
			}
		});
	}

	private void seedPlanConfigs() {
		seedPlanIfMissing("FREE", false,
				"OPENROUTER_NANO", "OPENROUTER_NANO", "OPENROUTER_NANO",
				"OPENROUTER_NANO", "OPENROUTER_NANO", "OPENROUTER_NANO",
				false, 0.75);
		seedPlanIfMissing("PRO", true,
				"OPENROUTER_MINI", "OPENROUTER_MINI", "OPENROUTER_MINI",
				"OPENROUTER_MINI", "OPENROUTER_MINI", "OPENROUTER_MINI",
				true, 0.75);
		seedPlanIfMissing("ULTIMATE", true,
				"OPENROUTER_GPT5", "OPENROUTER_GPT5", "OPENROUTER_GPT5",
				"OPENROUTER_GPT5", "OPENROUTER_GPT5", "OPENROUTER_GPT5",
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
		aiRouterConfigRepository.findByConfigKeyIgnoreCaseAndActiveTrue(DEFAULT_CONFIG_KEY)
				.ifPresentOrElse(this::syncRouterConfig, this::createDefaultRouterConfig);
	}

	private void syncRouterConfig(AiRouterConfigEntity existing) {
		boolean changed = false;
		String configuredRouterModel = ollamaProperties.getRouterModel();
		if (!configuredRouterModel.equals(existing.getRouterModel())) {
			existing.setRouterModel(configuredRouterModel);
			changed = true;
		}
		if (existing.isEnabled() != aiRouterProperties.isEnabled()) {
			existing.setEnabled(aiRouterProperties.isEnabled());
			changed = true;
		}
		if (changed) {
			aiRouterConfigRepository.save(existing);
		}
	}

	private void createDefaultRouterConfig() {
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
