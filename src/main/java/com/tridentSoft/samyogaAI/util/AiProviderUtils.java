package com.tridentSoft.samyogaAI.util;

import org.springframework.util.StringUtils;

import com.tridentSoft.samyogaAI.enums.AiProvider;

public final class AiProviderUtils {

	private AiProviderUtils() {
	}

	public static AiProvider resolveProvider(String providerName, AiProvider fallback) {
		if (!StringUtils.hasText(providerName)) {
			return fallback;
		}
		try {
			return AiProvider.valueOf(providerName.trim().toUpperCase());
		}
		catch (IllegalArgumentException ex) {
			return fallback;
		}
	}

	public static int providerRank(AiProvider provider) {
		if (provider == null) {
			return 0;
		}
		return switch (provider) {
			case OLLAMA -> 0;
			case OPENAI_GPT_NANO, OPENROUTER_NANO -> 1;
			case GEMINI -> 2;
			case OPENAI_GPT_MINI, OPENROUTER_MINI -> 3;
			case OPENAI_GPT5, OPENROUTER_GPT5 -> 4;
		};
	}

	public static AiProvider capProvider(AiProvider chosen, AiProvider maxAllowed) {
		if (chosen == null) {
			return maxAllowed;
		}
		if (maxAllowed == null) {
			return chosen;
		}
		if (providerRank(chosen) <= providerRank(maxAllowed)) {
			return chosen;
		}
		return maxAllowed;
	}

	public static String normalizePlanCode(String planCode) {
		if (!StringUtils.hasText(planCode)) {
			return "FREE";
		}
		return planCode.trim().toUpperCase();
	}

}
