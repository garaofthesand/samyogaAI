package com.tridentSoft.samyogaAI.api;

public interface CustomerPlanResolver {

	String resolvePlanCode(String customerId);

	void evictCustomerPlan(String customerId);

}
