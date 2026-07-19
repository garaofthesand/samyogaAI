package com.tridentSoft.samyogaAI.config;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.util.StringUtils;

import com.tridentSoft.samyogaAI.enums.AiProvider;
import com.tridentSoft.samyogaAI.util.AiProviderUtils;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@ConfigurationProperties(prefix = "ai.task")
public class AiTaskRoutingProperties {

	private Map<String, String> providers = new HashMap<>();

	public Optional<AiProvider> resolveProvider(String taskName) {
		if (!StringUtils.hasText(taskName)) {
			return Optional.empty();
		}

		String configuredProvider = providers.get(taskName);
		if (!StringUtils.hasText(configuredProvider)) {
			return Optional.empty();
		}

		AiProvider resolved = AiProviderUtils.resolveProvider(configuredProvider, null);
		return resolved != null ? Optional.of(resolved) : Optional.empty();
	}

}
