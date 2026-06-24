package com.tridentSoft.samyogaAI.client;

import java.util.List;

import com.tridentSoft.samyogaAI.model.ImageInputDto;

public interface OpenAiClient {

	<T> T completeAsJson(String systemPrompt, String userMessage, Class<T> responseType);

	<T> T completeAsJson(String model, String systemPrompt, String userMessage, Class<T> responseType);

	<T> T completeImageAsJson(
			String systemPrompt,
			String userMessage,
			String imageBase64,
			String imageMimeType,
			Class<T> responseType);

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

	String generateImageBase64(String prompt);

}
