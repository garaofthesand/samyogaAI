package com.tridentSoft.samyogaAI.client;

import java.util.List;

import com.tridentSoft.samyogaAI.model.ImageInputDto;

public interface OpenRouterClient {

	<T> T completeAsJson(String systemPrompt, String userMessage, Class<T> responseType);

	<T> T completeAsJson(String model, String systemPrompt, String userMessage, Class<T> responseType);

	<T> T completeImagesAsJson(
			String systemPrompt,
			String userMessage,
			List<ImageInputDto> images,
			Class<T> responseType);

	<T> T completeImagesAsJson(
			String model,
			String systemPrompt,
			String userMessage,
			List<ImageInputDto> images,
			Class<T> responseType);

}
