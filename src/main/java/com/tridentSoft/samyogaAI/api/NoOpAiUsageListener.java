package com.tridentSoft.samyogaAI.api;

import java.time.OffsetDateTime;

public class NoOpAiUsageListener implements AiUsageListener {

	@Override
	public void recordUsage(
			String customerId,
			String taskName,
			String model,
			String provider,
			int inputTokens,
			int outputTokens,
			long responseTimeMs,
			OffsetDateTime createdAt) {
		// No-op default.
	}

}
