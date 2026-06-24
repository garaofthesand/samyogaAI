package com.tridentSoft.samyogaAI.model;

import com.tridentSoft.samyogaAI.enums.AiProvider;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class PlanAiConfigDto {

	String planCode;

	boolean smartRoutingEnabled;

	AiProvider defaultTextProvider;

	AiProvider defaultVisionProvider;

	AiProvider defaultImageGenerationProvider;

	AiProvider maxTextProvider;

	AiProvider maxVisionProvider;

	AiProvider maxImageGenerationProvider;

	boolean imageFeaturesEnabled;

	Double localConfidenceThreshold;

}
