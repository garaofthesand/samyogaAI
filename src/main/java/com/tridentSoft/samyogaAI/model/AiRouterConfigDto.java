package com.tridentSoft.samyogaAI.model;

import com.tridentSoft.samyogaAI.enums.AiProvider;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class AiRouterConfigDto {

	boolean enabled;

	String routerPrompt;

	String routerModel;

	double localConfidenceThreshold;

	AiProvider fallbackTextProvider;

	AiProvider fallbackVisionProvider;

	AiProvider fallbackImageGenerationProvider;

}
