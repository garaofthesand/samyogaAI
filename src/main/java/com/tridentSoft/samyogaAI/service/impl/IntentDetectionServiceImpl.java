package com.tridentSoft.samyogaAI.service.impl;

import org.springframework.stereotype.Service;

import com.tridentSoft.samyogaAI.api.AiGateway;
import com.tridentSoft.samyogaAI.api.IntentDetectionService;
import com.tridentSoft.samyogaAI.model.IntentDetectionResult;
import com.tridentSoft.samyogaAI.prompt.IntentDetectionPrompts;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class IntentDetectionServiceImpl implements IntentDetectionService {

	private final AiGateway aiGateway;

	@Override
	public IntentDetectionResult detect(String customerId, String freeText) {
		return aiGateway.completeAsJson(
				customerId,
				"intent-detection",
				IntentDetectionPrompts.SYSTEM_PROMPT,
				freeText,
				IntentDetectionResult.class);
	}

}
