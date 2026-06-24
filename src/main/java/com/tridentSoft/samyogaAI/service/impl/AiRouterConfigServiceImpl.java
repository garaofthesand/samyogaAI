package com.tridentSoft.samyogaAI.service.impl;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import com.tridentSoft.samyogaAI.config.AiRouterProperties;
import com.tridentSoft.samyogaAI.config.CacheConfig;
import com.tridentSoft.samyogaAI.config.OllamaProperties;
import com.tridentSoft.samyogaAI.model.AiRouterConfigDto;
import com.tridentSoft.samyogaAI.entity.AiRouterConfigEntity;
import com.tridentSoft.samyogaAI.enums.AiProvider;
import com.tridentSoft.samyogaAI.repository.AiRouterConfigRepository;
import com.tridentSoft.samyogaAI.prompt.AiRouterPrompts;
import com.tridentSoft.samyogaAI.service.AiRouterConfigService;
import com.tridentSoft.samyogaAI.util.AiProviderUtils;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AiRouterConfigServiceImpl implements AiRouterConfigService {

	private static final String DEFAULT_CONFIG_KEY = "DEFAULT";

	private final AiRouterConfigRepository aiRouterConfigRepository;

	private final AiRouterProperties aiRouterProperties;

	private final OllamaProperties ollamaProperties;

	@Override
	@Cacheable(cacheNames = CacheConfig.AI_ROUTER_CONFIG_CACHE, key = "'DEFAULT'")
	public AiRouterConfigDto getActiveConfig() {
		return aiRouterConfigRepository.findByConfigKeyIgnoreCaseAndActiveTrue(DEFAULT_CONFIG_KEY)
				.map(this::toDto)
				.orElseGet(this::defaultConfig);
	}

	@Override
	@CacheEvict(cacheNames = CacheConfig.AI_ROUTER_CONFIG_CACHE, key = "'DEFAULT'")
	public void evictActiveConfig() {
		// Cache eviction only.
	}

	private AiRouterConfigDto toDto(AiRouterConfigEntity entity) {
		return AiRouterConfigDto.builder()
				.enabled(entity.isEnabled())
				.routerPrompt(entity.getRouterPrompt())
				.routerModel(entity.getRouterModel())
				.localConfidenceThreshold(entity.getLocalConfidenceThreshold())
				.fallbackTextProvider(AiProviderUtils.resolveProvider(
						entity.getFallbackTextProvider(),
						AiProvider.OPENAI_GPT_MINI))
				.fallbackVisionProvider(AiProviderUtils.resolveProvider(
						entity.getFallbackVisionProvider(),
						AiProvider.OPENAI_GPT_MINI))
				.fallbackImageGenerationProvider(AiProviderUtils.resolveProvider(
						entity.getFallbackImageGenerationProvider(),
						AiProvider.OPENAI_GPT_MINI))
				.build();
	}

	private AiRouterConfigDto defaultConfig() {
		return AiRouterConfigDto.builder()
				.enabled(aiRouterProperties.isEnabled())
				.routerPrompt(AiRouterPrompts.DEFAULT_ROUTER_PROMPT)
				.routerModel(ollamaProperties.getRouterModel())
				.localConfidenceThreshold(aiRouterProperties.getLocalConfidenceThreshold())
				.fallbackTextProvider(AiProviderUtils.resolveProvider(
						aiRouterProperties.getDefaultTextProvider(),
						AiProvider.OPENAI_GPT_MINI))
				.fallbackVisionProvider(AiProviderUtils.resolveProvider(
						aiRouterProperties.getDefaultVisionProvider(),
						AiProvider.OPENAI_GPT_MINI))
				.fallbackImageGenerationProvider(AiProviderUtils.resolveProvider(
						aiRouterProperties.getDefaultImageGenerationProvider(),
						AiProvider.OPENAI_GPT_MINI))
				.build();
	}

}
