package com.tridentSoft.samyogaAI.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.tridentSoft.samyogaAI.api.AiGateway;
import com.tridentSoft.samyogaAI.api.QuestionAnsweringService;
import com.tridentSoft.samyogaAI.api.UserContextProvider;
import com.tridentSoft.samyogaAI.model.ImageInputDto;
import com.tridentSoft.samyogaAI.model.QuestionAnswerResult;
import com.tridentSoft.samyogaAI.prompt.QuestionAnsweringPrompts;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class QuestionAnsweringServiceImpl implements QuestionAnsweringService {

	private final AiGateway aiGateway;

	private final UserContextProvider userContextProvider;

	@Override
	public QuestionAnswerResult answer(String freeText, String customerId) {
		return answerInternal(freeText, customerId, null);
	}

	@Override
	public QuestionAnswerResult answer(String freeText, String customerId, List<ImageInputDto> images) {
		return answerInternal(freeText, customerId, images);
	}

	private QuestionAnswerResult answerInternal(String freeText, String customerId, List<ImageInputDto> images) {
		String userMessage = QuestionAnsweringPrompts.buildUserMessage(
				userContextProvider.buildUserContext(customerId),
				freeText);

		if (images != null && !images.isEmpty()) {
			return aiGateway.completeImagesAsJson(
					customerId,
					"question-answering-with-images",
					QuestionAnsweringPrompts.SYSTEM_PROMPT,
					userMessage,
					images,
					QuestionAnswerResult.class);
		}

		return aiGateway.completeAsJson(
				customerId,
				"question-answering",
				QuestionAnsweringPrompts.SYSTEM_PROMPT,
				userMessage,
				QuestionAnswerResult.class);
	}

}
