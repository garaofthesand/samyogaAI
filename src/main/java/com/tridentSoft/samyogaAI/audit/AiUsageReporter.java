package com.tridentSoft.samyogaAI.audit;

import java.time.OffsetDateTime;

import com.tridentSoft.samyogaAI.api.AiUsageListener;

public class AiUsageReporter {

	private final AiUsageListener aiUsageListener;

	public AiUsageReporter(AiUsageListener aiUsageListener) {
		this.aiUsageListener = aiUsageListener;
	}

	public void record(String provider, String model, Integer inputTokens, Integer outputTokens, long responseTimeMs) {
		AiUsageContext context = AiUsageContextHolder.get();
		aiUsageListener.recordUsage(
				context != null ? context.customerId() : null,
				context != null ? context.taskName() : null,
				model,
				provider,
				inputTokens != null ? inputTokens : 0,
				outputTokens != null ? outputTokens : 0,
				responseTimeMs,
				OffsetDateTime.now());
	}

}
