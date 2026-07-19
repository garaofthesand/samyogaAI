package com.tridentSoft.samyogaAI.autoconfigure;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

import com.tridentSoft.samyogaAI.api.AiGateway;
import com.tridentSoft.samyogaAI.api.CustomerPlanResolver;
import com.tridentSoft.samyogaAI.api.NoOpPromptAuditListener;
import com.tridentSoft.samyogaAI.api.NoOpAiUsageListener;
import com.tridentSoft.samyogaAI.api.NoOpAiUsageQuotaGuard;
import com.tridentSoft.samyogaAI.api.PromptAuditListener;
import com.tridentSoft.samyogaAI.api.AiUsageListener;
import com.tridentSoft.samyogaAI.api.AiUsageQuotaGuard;
import com.tridentSoft.samyogaAI.api.UserContextProvider;
import com.tridentSoft.samyogaAI.config.AiClientConfig;
import com.tridentSoft.samyogaAI.config.AiConfigDataSeeder;
import com.tridentSoft.samyogaAI.config.CacheConfig;
import com.tridentSoft.samyogaAI.entity.AiRouterConfigEntity;
import com.tridentSoft.samyogaAI.entity.PlanAiConfig;
import com.tridentSoft.samyogaAI.repository.AiRouterConfigRepository;
import com.tridentSoft.samyogaAI.repository.PlanAiConfigRepository;
import com.tridentSoft.samyogaAI.service.impl.AiGatewayImpl;

@AutoConfiguration
@Import({ CacheConfig.class, AiClientConfig.class, AiConfigDataSeeder.class })
@EntityScan(basePackageClasses = { PlanAiConfig.class, AiRouterConfigEntity.class })
@EnableJpaRepositories(basePackageClasses = { PlanAiConfigRepository.class, AiRouterConfigRepository.class })
@ComponentScan(basePackages = "com.tridentSoft.samyogaAI.service.impl")
public class SamyogaAiAutoConfiguration {

	@Bean
	@ConditionalOnMissingBean(AiGateway.class)
	AiGateway aiGateway(AiGatewayImpl aiGatewayImpl) {
		return aiGatewayImpl;
	}

	@Bean
	@ConditionalOnMissingBean(PromptAuditListener.class)
	PromptAuditListener noOpPromptAuditListener() {
		return new NoOpPromptAuditListener();
	}

	@Bean
	@ConditionalOnMissingBean(AiUsageListener.class)
	AiUsageListener noOpAiUsageListener() {
		return new NoOpAiUsageListener();
	}

	@Bean
	@ConditionalOnMissingBean(AiUsageQuotaGuard.class)
	AiUsageQuotaGuard noOpAiUsageQuotaGuard() {
		return new NoOpAiUsageQuotaGuard();
	}

	@Bean
	@ConditionalOnMissingBean(CustomerPlanResolver.class)
	CustomerPlanResolver missingCustomerPlanResolver() {
		throw new IllegalStateException(
				"CustomerPlanResolver bean is required. Provide an implementation that resolves plan codes for customer IDs.");
	}

	@Bean
	@ConditionalOnMissingBean(UserContextProvider.class)
	UserContextProvider missingUserContextProvider() {
		throw new IllegalStateException(
				"UserContextProvider bean is required. Provide an implementation that builds AI user context for customer IDs.");
	}

}
