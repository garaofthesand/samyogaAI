package com.tridentSoft.samyogaAI.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@ConfigurationProperties(prefix = "gemini")
public class GeminiProperties {

	private String apiKey;

	private String baseUrl = "https://generativelanguage.googleapis.com";

	private String model = "gemini-1.5-flash";

}
