package com.tridentSoft.samyogaAI.service;

import java.util.List;

import com.tridentSoft.samyogaAI.model.ImageInputDto;
import com.tridentSoft.samyogaAI.model.AiRoutingProfile;

public interface AiRouterService {

	<T> T completeAsJson(
			AiRoutingProfile profile,
			String taskName,
			String systemPrompt,
			String userMessage,
			Class<T> responseType);

	<T> T completeImagesAsJson(
			AiRoutingProfile profile,
			String taskName,
			String systemPrompt,
			String userMessage,
			List<ImageInputDto> images,
			Class<T> responseType);

	String generateImageBase64(AiRoutingProfile profile, String taskName, String prompt);

}
