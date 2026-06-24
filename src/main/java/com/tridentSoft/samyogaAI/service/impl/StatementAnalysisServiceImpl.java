package com.tridentSoft.samyogaAI.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.tridentSoft.samyogaAI.api.AiGateway;
import com.tridentSoft.samyogaAI.api.StatementAnalysisService;
import com.tridentSoft.samyogaAI.api.UserContextProvider;
import com.tridentSoft.samyogaAI.model.ImageInputDto;
import com.tridentSoft.samyogaAI.model.StatementAnalysisResult;
import com.tridentSoft.samyogaAI.prompt.StatementAnalysisPrompts;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StatementAnalysisServiceImpl implements StatementAnalysisService {

	private final AiGateway aiGateway;

	private final UserContextProvider userContextProvider;

	@Override
	public StatementAnalysisResult analyze(String freeText, String customerId) {
		return analyzeInternal(freeText, customerId, null);
	}

	@Override
	public StatementAnalysisResult analyze(String freeText, String customerId, List<ImageInputDto> images) {
		return analyzeInternal(freeText, customerId, images);
	}

	private StatementAnalysisResult analyzeInternal(String freeText, String customerId, List<ImageInputDto> images) {
		String userMessage = StatementAnalysisPrompts.buildUserMessage(
				userContextProvider.buildUserContext(customerId),
				freeText);

		if (images != null && !images.isEmpty()) {
			return aiGateway.completeImagesAsJson(
					customerId,
					"statement-analysis-with-images",
					StatementAnalysisPrompts.SYSTEM_PROMPT,
					userMessage,
					images,
					StatementAnalysisResult.class);
		}

		return aiGateway.completeAsJson(
				customerId,
				"statement-analysis",
				StatementAnalysisPrompts.SYSTEM_PROMPT,
				userMessage,
				StatementAnalysisResult.class);
	}

}
