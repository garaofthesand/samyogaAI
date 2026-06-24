package com.tridentSoft.samyogaAI.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Validated
@ConfigurationProperties(prefix = "openai")
public class OpenAiProperties {

	private String apiKey;

	@NotBlank(message = "openai.base-url must not be blank")
	private String baseUrl = "https://api.openai.com/v1";

	@NotBlank(message = "openai.model must not be blank")
	private String model = "gpt-4o-mini";

	private String gpt5Model = "gpt-5";

	private String gptMiniModel = "gpt-4o-mini";

	private String gptNanoModel = "gpt-4o-mini";

	@NotBlank(message = "openai.image-model must not be blank")
	private String imageModel = "gpt-image-1";

	@NotBlank(message = "openai.image-size must not be blank")
	private String imageSize = "1024x1024";

	private boolean promptLoggingEnabled = true;

	private String promptLogPath = "logs/openai-prompts.jsonl";

}
