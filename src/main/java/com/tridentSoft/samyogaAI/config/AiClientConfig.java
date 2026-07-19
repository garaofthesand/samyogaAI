package com.tridentSoft.samyogaAI.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tridentSoft.samyogaAI.api.PromptAuditListener;
import com.tridentSoft.samyogaAI.api.AiUsageListener;
import com.tridentSoft.samyogaAI.audit.AiUsageReporter;
import com.tridentSoft.samyogaAI.client.GeminiClient;
import com.tridentSoft.samyogaAI.client.GeminiClientImpl;
import com.tridentSoft.samyogaAI.client.OllamaClient;
import com.tridentSoft.samyogaAI.client.OllamaClientImpl;
import com.tridentSoft.samyogaAI.client.OpenAiClient;
import com.tridentSoft.samyogaAI.client.OpenAiClientImpl;
import com.tridentSoft.samyogaAI.client.OpenRouterClient;
import com.tridentSoft.samyogaAI.client.OpenRouterClientImpl;

@Configuration
@EnableConfigurationProperties({
		OpenAiProperties.class,
		OpenRouterProperties.class,
		OllamaProperties.class,
		GeminiProperties.class,
		AiRouterProperties.class,
		AiTaskRoutingProperties.class
})
public class AiClientConfig {

	@Bean
	AiUsageReporter aiUsageReporter(AiUsageListener aiUsageListener) {
		return new AiUsageReporter(aiUsageListener);
	}

	@Bean
	RestClient openAiRestClient(OpenAiProperties properties) {
		return RestClient.builder()
				.baseUrl(properties.getBaseUrl())
				.defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + properties.getApiKey())
				.defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
				.build();
	}

	@Bean
	OpenAiClient openAiClient(
			@Qualifier("openAiRestClient") RestClient openAiRestClient,
			OpenAiProperties properties,
			ObjectMapper objectMapper,
			PromptAuditListener promptAuditListener,
			AiUsageReporter aiUsageReporter) {
		return new OpenAiClientImpl(openAiRestClient, properties, objectMapper, promptAuditListener, aiUsageReporter);
	}

	@Bean
	RestClient openRouterRestClient(OpenRouterProperties properties) {
		RestClient.Builder builder = RestClient.builder()
				.baseUrl(properties.getBaseUrl())
				.defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
		if (properties.getHttpReferer() != null && !properties.getHttpReferer().isBlank()) {
			builder.defaultHeader("HTTP-Referer", properties.getHttpReferer());
		}
		if (properties.getAppTitle() != null && !properties.getAppTitle().isBlank()) {
			builder.defaultHeader("X-Title", properties.getAppTitle());
		}
		return builder.build();
	}

	@Bean
	OpenRouterClient openRouterClient(
			@Qualifier("openRouterRestClient") RestClient openRouterRestClient,
			OpenRouterProperties properties,
			ObjectMapper objectMapper,
			PromptAuditListener promptAuditListener,
			AiUsageReporter aiUsageReporter) {
		return new OpenRouterClientImpl(openRouterRestClient, properties, objectMapper, promptAuditListener, aiUsageReporter);
	}

	@Bean
	RestClient ollamaRestClient(OllamaProperties properties) {
		return RestClient.builder()
				.baseUrl(properties.getBaseUrl())
				.defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
				.build();
	}

	@Bean
	RestClient geminiRestClient(GeminiProperties properties) {
		return RestClient.builder()
				.baseUrl(properties.getBaseUrl())
				.defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
				.build();
	}

	@Bean
	OllamaClient ollamaClient(
			@Qualifier("ollamaRestClient") RestClient ollamaRestClient,
			OllamaProperties properties,
			ObjectMapper objectMapper,
			PromptAuditListener promptAuditListener,
			AiUsageReporter aiUsageReporter) {
		return new OllamaClientImpl(ollamaRestClient, properties, objectMapper, promptAuditListener, aiUsageReporter);
	}

	@Bean
	GeminiClient geminiClient(
			@Qualifier("geminiRestClient") RestClient geminiRestClient,
			GeminiProperties properties,
			ObjectMapper objectMapper,
			PromptAuditListener promptAuditListener,
			AiUsageReporter aiUsageReporter) {
		return new GeminiClientImpl(geminiRestClient, properties, objectMapper, promptAuditListener, aiUsageReporter);
	}

}
