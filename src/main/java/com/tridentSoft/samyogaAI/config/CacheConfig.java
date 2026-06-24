package com.tridentSoft.samyogaAI.config;

import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableCaching
public class CacheConfig {

	public static final String PLAN_AI_CONFIG_CACHE = "planAiConfig";

	public static final String AI_ROUTER_CONFIG_CACHE = "aiRouterConfig";

	public static final String CUSTOMER_PLAN_CACHE = "customerPlan";

	@Bean
	CacheManager cacheManager() {
		return new ConcurrentMapCacheManager(
				PLAN_AI_CONFIG_CACHE,
				AI_ROUTER_CONFIG_CACHE,
				CUSTOMER_PLAN_CACHE);
	}

}
