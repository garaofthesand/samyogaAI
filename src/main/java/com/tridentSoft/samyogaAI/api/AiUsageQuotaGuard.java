package com.tridentSoft.samyogaAI.api;

public interface AiUsageQuotaGuard {

	void assertWithinDailyQuota(String customerId);

}
