package com.tridentSoft.samyogaAI.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Validated
@ConfigurationProperties(prefix = "ollama")
public class OllamaProperties {

	@NotBlank(message = "ollama.base-url must not be blank")
	private String baseUrl = "http://localhost:11434";

	@NotBlank(message = "ollama.router-model must not be blank")
	private String routerModel = "qwen2.5:3b-instruct";

	@NotBlank(message = "ollama.default-model must not be blank")
	private String defaultModel = "qwen2.5:3b-instruct";

}
