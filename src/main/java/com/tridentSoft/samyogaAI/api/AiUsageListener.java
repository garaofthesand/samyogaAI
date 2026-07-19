package com.tridentSoft.samyogaAI.api;

import java.time.OffsetDateTime;

public interface AiUsageListener {

	void recordUsage(
			String customerId,
			String taskName,
			String model,
			String provider,
			int inputTokens,
			int outputTokens,
			long responseTimeMs,
			OffsetDateTime createdAt);

}
