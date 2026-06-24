package com.tridentSoft.samyogaAI.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.tridentSoft.samyogaAI.api.AiGateway;
import com.tridentSoft.samyogaAI.api.FoodImageAnalysisAiService;
import com.tridentSoft.samyogaAI.model.FoodImageAnalysisResult;
import com.tridentSoft.samyogaAI.model.ImageInputDto;
import com.tridentSoft.samyogaAI.prompt.FoodImageAnalysisPrompts;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FoodImageAnalysisAiServiceImpl implements FoodImageAnalysisAiService {

	private final AiGateway aiGateway;

	@Override
	public FoodImageAnalysisResult analyze(String customerId, String imageBase64, String imageMimeType) {
		return aiGateway.completeImagesAsJson(
				customerId,
				"food-image-analysis",
				FoodImageAnalysisPrompts.SYSTEM_PROMPT,
				FoodImageAnalysisPrompts.buildUserMessage(customerId),
				List.of(ImageInputDto.builder()
						.imageBase64(imageBase64)
						.imageMimeType(imageMimeType)
						.build()),
				FoodImageAnalysisResult.class);
	}

}
