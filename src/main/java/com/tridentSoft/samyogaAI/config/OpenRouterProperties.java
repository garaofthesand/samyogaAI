package com.tridentSoft.samyogaAI.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Validated
@ConfigurationProperties(prefix = "openrouter")
public class OpenRouterProperties {

	private String apiKey;

	@NotBlank(message = "openrouter.base-url must not be blank")
	private String baseUrl = "https://openrouter.ai/api/v1";

	@NotBlank(message = "openrouter.nano-model must not be blank")
	private String nanoModel = "openai/gpt-4.1-nano";

	@NotBlank(message = "openrouter.mini-model must not be blank")
	private String miniModel = "openai/gpt-4o-mini";

	@NotBlank(message = "openrouter.gpt5-model must not be blank")
	private String gpt5Model = "openai/gpt-4o";

	@NotBlank(message = "openrouter.vision-model must not be blank")
	private String visionModel = "openai/gpt-4o-mini";

	private String httpReferer = "https://diabmgr.local";

	private String appTitle = "DiabMgr";

	public String resolveApiKey() {
		if (StringUtils.hasText(apiKey)) {
			return apiKey.trim();
		}
		String envKey = System.getenv("OPENROUTER_API_KEY");
		if (StringUtils.hasText(envKey)) {
			return envKey.trim();
		}
		return null;
	}

}
