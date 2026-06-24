package com.tridentSoft.samyogaAI.service.impl;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.tridentSoft.samyogaAI.api.CustomerPlanResolver;
import com.tridentSoft.samyogaAI.config.CacheConfig;
import com.tridentSoft.samyogaAI.service.CustomerPlanService;
import com.tridentSoft.samyogaAI.util.AiProviderUtils;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomerPlanServiceImpl implements CustomerPlanService {

	private final CustomerPlanResolver customerPlanResolver;

	@Override
	@Cacheable(cacheNames = CacheConfig.CUSTOMER_PLAN_CACHE, key = "#customerId", unless = "#customerId == null")
	public String resolvePlanCode(String customerId) {
		if (!StringUtils.hasText(customerId)) {
			return "FREE";
		}
		return AiProviderUtils.normalizePlanCode(customerPlanResolver.resolvePlanCode(customerId));
	}

	@Override
	@CacheEvict(cacheNames = CacheConfig.CUSTOMER_PLAN_CACHE, key = "#customerId")
	public void evictCustomerPlan(String customerId) {
		customerPlanResolver.evictCustomerPlan(customerId);
	}

}
