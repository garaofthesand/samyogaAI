package com.tridentSoft.samyogaAI.api;

import java.util.List;

import com.tridentSoft.samyogaAI.model.ImageInputDto;

public interface AiGateway {

	<T> T completeAsJson(
			String customerId,
			String taskName,
			String systemPrompt,
			String userMessage,
			Class<T> responseType);

	<T> T completeImagesAsJson(
			String customerId,
			String taskName,
			String systemPrompt,
			String userMessage,
			List<ImageInputDto> images,
			Class<T> responseType);

	String generateImageBase64(String customerId, String taskName, String prompt);

	boolean isImageFeaturesEnabled(String customerId);

}
