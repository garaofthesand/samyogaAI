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

	private static final AiProvider DEFAULT_TEXT = AiProvider.OPENAI_GPT_NANO;

	private static final AiProvider DEFAULT_VISION = AiProvider.OPENAI_GPT_NANO;

	private static final AiProvider DEFAULT_IMAGE = AiProvider.OPENAI_GPT_NANO;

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
					.defaultTextProvider(AiProvider.OPENAI_GPT_MINI)
					.defaultVisionProvider(AiProvider.OPENAI_GPT_MINI)
					.defaultImageGenerationProvider(AiProvider.OPENAI_GPT_MINI)
					.maxTextProvider(AiProvider.OPENAI_GPT_MINI)
					.maxVisionProvider(AiProvider.OPENAI_GPT_MINI)
					.maxImageGenerationProvider(AiProvider.OPENAI_GPT_MINI)
					.imageFeaturesEnabled(true)
					.build();
			case "ULTIMATE" -> PlanAiConfigDto.builder()
					.planCode("ULTIMATE")
					.smartRoutingEnabled(true)
					.defaultTextProvider(AiProvider.OPENAI_GPT5)
					.defaultVisionProvider(AiProvider.OPENAI_GPT5)
					.defaultImageGenerationProvider(AiProvider.OPENAI_GPT5)
					.maxTextProvider(AiProvider.OPENAI_GPT5)
					.maxVisionProvider(AiProvider.OPENAI_GPT5)
					.maxImageGenerationProvider(AiProvider.OPENAI_GPT5)
					.imageFeaturesEnabled(true)
					.build();
			default -> PlanAiConfigDto.builder()
					.planCode("FREE")
					.smartRoutingEnabled(true)
					.defaultTextProvider(AiProvider.OLLAMA)
					.defaultVisionProvider(AiProvider.OPENAI_GPT_NANO)
					.defaultImageGenerationProvider(AiProvider.OPENAI_GPT_NANO)
					.maxTextProvider(AiProvider.OPENAI_GPT_NANO)
					.maxVisionProvider(AiProvider.OPENAI_GPT_NANO)
					.maxImageGenerationProvider(AiProvider.OPENAI_GPT_NANO)
					.imageFeaturesEnabled(false)
					.build();
		};
	}

}
