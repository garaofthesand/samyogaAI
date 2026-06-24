package com.tridentSoft.samyogaAI.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@ConfigurationProperties(prefix = "ai.router")
public class AiRouterProperties {

	private boolean enabled = true;

	private double localConfidenceThreshold = 0.75;

	private String defaultTextProvider = "OPENAI_GPT_MINI";

	private String defaultVisionProvider = "OPENAI_GPT_MINI";

	private String defaultImageGenerationProvider = "OPENAI_GPT_MINI";

}
