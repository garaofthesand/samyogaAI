package com.tridentSoft.samyogaAI.api;

public class NoOpAiUsageQuotaGuard implements AiUsageQuotaGuard {

	@Override
	public void assertWithinDailyQuota(String customerId) {
		// No-op default.
	}

}
