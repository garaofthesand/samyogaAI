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
import com.tridentSoft.samyogaAI.client.GeminiClient;
import com.tridentSoft.samyogaAI.client.GeminiClientImpl;
import com.tridentSoft.samyogaAI.client.OllamaClient;
import com.tridentSoft.samyogaAI.client.OllamaClientImpl;
import com.tridentSoft.samyogaAI.client.OpenAiClient;
import com.tridentSoft.samyogaAI.client.OpenAiClientImpl;

@Configuration
@EnableConfigurationProperties({
		OpenAiProperties.class,
		OllamaProperties.class,
		GeminiProperties.class,
		AiRouterProperties.class
})
public class AiClientConfig {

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
			PromptAuditListener promptAuditListener) {
		return new OpenAiClientImpl(openAiRestClient, properties, objectMapper, promptAuditListener);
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
			PromptAuditListener promptAuditListener) {
		return new OllamaClientImpl(ollamaRestClient, properties, objectMapper, promptAuditListener);
	}

	@Bean
	GeminiClient geminiClient(
			@Qualifier("geminiRestClient") RestClient geminiRestClient,
			GeminiProperties properties,
			ObjectMapper objectMapper,
			PromptAuditListener promptAuditListener) {
		return new GeminiClientImpl(geminiRestClient, properties, objectMapper, promptAuditListener);
	}

}
