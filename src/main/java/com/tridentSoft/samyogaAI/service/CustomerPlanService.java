package com.tridentSoft.samyogaAI.service;

public interface CustomerPlanService {

	String resolvePlanCode(String customerId);

	void evictCustomerPlan(String customerId);

}
