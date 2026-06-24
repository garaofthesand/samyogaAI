package com.tridentSoft.samyogaAI.service.impl;

import org.springframework.stereotype.Service;

import com.tridentSoft.samyogaAI.api.AiGateway;
import com.tridentSoft.samyogaAI.api.HealthSummaryAiService;
import com.tridentSoft.samyogaAI.model.HealthSummaryAnalysisResult;
import com.tridentSoft.samyogaAI.prompt.HealthSummaryPrompts;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HealthSummaryAiServiceImpl implements HealthSummaryAiService {

	private final AiGateway aiGateway;

	@Override
	public HealthSummaryAnalysisResult summarizeWeekly(String customerId, String userMessage) {
		return aiGateway.completeAsJson(
				customerId,
				"weekly-health-summary",
				HealthSummaryPrompts.WEEKLY_SUMMARY_PROMPT,
				userMessage,
				HealthSummaryAnalysisResult.class);
	}

	@Override
	public HealthSummaryAnalysisResult summarizeMonthly(String customerId, String userMessage) {
		return aiGateway.completeAsJson(
				customerId,
				"monthly-health-summary",
				HealthSummaryPrompts.MONTHLY_SUMMARY_PROMPT,
				userMessage,
				HealthSummaryAnalysisResult.class);
	}

}
