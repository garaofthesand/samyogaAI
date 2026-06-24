package com.tridentSoft.samyogaAI.api;

import com.tridentSoft.samyogaAI.model.HealthSummaryAnalysisResult;

public interface HealthSummaryAiService {

	HealthSummaryAnalysisResult summarizeWeekly(String customerId, String userMessage);

	HealthSummaryAnalysisResult summarizeMonthly(String customerId, String userMessage);

}
