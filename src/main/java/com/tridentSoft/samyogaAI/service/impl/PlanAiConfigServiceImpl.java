package com.tridentSoft.samyogaAI.service.impl;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import com.tridentSoft.samyogaAI.config.CacheConfig;
import com.tridentSoft.samyogaAI.model.PlanAiConfigDto;
import com.tridentSoft.samyogaAI.entity.PlanAiConfig;
import com.tridentSoft.samyogaAI.enums.AiProvider;
import com.tridentSoft.samyogaAI.repository.PlanAiConfigRepository;
import com.tridentSoft.samyogaAI.service.PlanAiConfigService;
import com.tridentSoft.samyogaAI.util.AiProviderUtils;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PlanAiConfigServiceImpl implements PlanAiConfigService {

	private static final AiProvider DEFAULT_TEXT = AiProvider.OPENROUTER_NANO;

	private static final AiProvider DEFAULT_VISION = AiProvider.OPENROUTER_NANO;

	private static final AiProvider DEFAULT_IMAGE = AiProvider.OPENROUTER_NANO;

	private final PlanAiConfigRepository planAiConfigRepository;

	@Override
	@Cacheable(cacheNames = CacheConfig.PLAN_AI_CONFIG_CACHE, key = "T(com.tridentSoft.samyogaAI.util.AiProviderUtils).normalizePlanCode(#planCode)")
	public PlanAiConfigDto getByPlanCode(String planCode) {
		String normalizedPlanCode = AiProviderUtils.normalizePlanCode(planCode);
		return planAiConfigRepository.findByPlanCodeIgnoreCaseAndActiveTrue(normalizedPlanCode)
				.map(this::toDto)
				.orElseGet(() -> defaultPlanConfig(normalizedPlanCode));
	}

	@Override
	@CacheEvict(cacheNames = CacheConfig.PLAN_AI_CONFIG_CACHE, key = "T(com.tridentSoft.samyogaAI.util.AiProviderUtils).normalizePlanCode(#planCode)")
	public void evictPlanConfig(String planCode) {
		// Cache eviction only.
	}

	private PlanAiConfigDto toDto(PlanAiConfig entity) {
		return PlanAiConfigDto.builder()
				.planCode(entity.getPlanCode())
				.smartRoutingEnabled(entity.isSmartRoutingEnabled())
				.defaultTextProvider(AiProviderUtils.resolveProvider(entity.getDefaultTextProvider(), DEFAULT_TEXT))
				.defaultVisionProvider(AiProviderUtils.resolveProvider(entity.getDefaultVisionProvider(), DEFAULT_VISION))
				.defaultImageGenerationProvider(
						AiProviderUtils.resolveProvider(entity.getDefaultImageGenerationProvider(), DEFAULT_IMAGE))
				.maxTextProvider(AiProviderUtils.resolveProvider(entity.getMaxTextProvider(), DEFAULT_TEXT))
				.maxVisionProvider(AiProviderUtils.resolveProvider(entity.getMaxVisionProvider(), DEFAULT_VISION))
				.maxImageGenerationProvider(
						AiProviderUtils.resolveProvider(entity.getMaxImageGenerationProvider(), DEFAULT_IMAGE))
				.imageFeaturesEnabled(entity.isImageFeaturesEnabled())
				.localConfidenceThreshold(entity.getLocalConfidenceThreshold())
				.build();
	}

	private PlanAiConfigDto defaultPlanConfig(String planCode) {
		return switch (planCode) {
			case "PRO" -> PlanAiConfigDto.builder()
					.planCode("PRO")
					.smartRoutingEnabled(true)
					.defaultTextProvider(AiProvider.OPENROUTER_MINI)
					.defaultVisionProvider(AiProvider.OPENROUTER_MINI)
					.defaultImageGenerationProvider(AiProvider.OPENROUTER_MINI)
					.maxTextProvider(AiProvider.OPENROUTER_MINI)
					.maxVisionProvider(AiProvider.OPENROUTER_MINI)
					.maxImageGenerationProvider(AiProvider.OPENROUTER_MINI)
					.imageFeaturesEnabled(true)
					.build();
			case "ULTIMATE" -> PlanAiConfigDto.builder()
					.planCode("ULTIMATE")
					.smartRoutingEnabled(true)
					.defaultTextProvider(AiProvider.OPENROUTER_GPT5)
					.defaultVisionProvider(AiProvider.OPENROUTER_GPT5)
					.defaultImageGenerationProvider(AiProvider.OPENROUTER_GPT5)
					.maxTextProvider(AiProvider.OPENROUTER_GPT5)
					.maxVisionProvider(AiProvider.OPENROUTER_GPT5)
					.maxImageGenerationProvider(AiProvider.OPENROUTER_GPT5)
					.imageFeaturesEnabled(true)
					.build();
			default -> PlanAiConfigDto.builder()
					.planCode("FREE")
					.smartRoutingEnabled(false)
					.defaultTextProvider(AiProvider.OPENROUTER_NANO)
					.defaultVisionProvider(AiProvider.OPENROUTER_NANO)
					.defaultImageGenerationProvider(AiProvider.OPENROUTER_NANO)
					.maxTextProvider(AiProvider.OPENROUTER_NANO)
					.maxVisionProvider(AiProvider.OPENROUTER_NANO)
					.maxImageGenerationProvider(AiProvider.OPENROUTER_NANO)
					.imageFeaturesEnabled(false)
					.build();
		};
	}

}
