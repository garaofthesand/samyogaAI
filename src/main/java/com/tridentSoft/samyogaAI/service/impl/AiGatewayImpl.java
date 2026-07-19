package com.tridentSoft.samyogaAI.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.tridentSoft.samyogaAI.api.AiGateway;
import com.tridentSoft.samyogaAI.api.AiUsageQuotaGuard;
import com.tridentSoft.samyogaAI.audit.AiUsageContextHolder;
import com.tridentSoft.samyogaAI.exception.AiException;
import com.tridentSoft.samyogaAI.model.AiRoutingProfile;
import com.tridentSoft.samyogaAI.model.ImageInputDto;
import com.tridentSoft.samyogaAI.model.PlanAiConfigDto;
import com.tridentSoft.samyogaAI.service.AiRouterConfigService;
import com.tridentSoft.samyogaAI.service.AiRouterService;
import com.tridentSoft.samyogaAI.service.CustomerPlanService;
import com.tridentSoft.samyogaAI.service.PlanAiConfigService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AiGatewayImpl implements AiGateway {

	private final CustomerPlanService customerPlanService;

	private final PlanAiConfigService planAiConfigService;

	private final AiRouterConfigService aiRouterConfigService;

	private final AiRouterService aiRouterService;

	private final AiUsageQuotaGuard aiUsageQuotaGuard;

	@Override
	public <T> T completeAsJson(
			String customerId,
			String taskName,
			String systemPrompt,
			String userMessage,
			Class<T> responseType) {
		aiUsageQuotaGuard.assertWithinDailyQuota(customerId);
		return withUsageContext(customerId, taskName, () -> aiRouterService.completeAsJson(
				resolveRoutingProfile(customerId),
				taskName,
				systemPrompt,
				userMessage,
				responseType));
	}

	@Override
	public <T> T completeImagesAsJson(
			String customerId,
			String taskName,
			String systemPrompt,
			String userMessage,
			List<ImageInputDto> images,
			Class<T> responseType) {
		assertImageFeaturesEnabled(customerId);
		aiUsageQuotaGuard.assertWithinDailyQuota(customerId);
		return withUsageContext(customerId, taskName, () -> aiRouterService.completeImagesAsJson(
				resolveRoutingProfile(customerId),
				taskName,
				systemPrompt,
				userMessage,
				images,
				responseType));
	}

	@Override
	public String generateImageBase64(String customerId, String taskName, String prompt) {
		assertImageFeaturesEnabled(customerId);
		aiUsageQuotaGuard.assertWithinDailyQuota(customerId);
		return withUsageContext(customerId, taskName, () -> aiRouterService.generateImageBase64(
				resolveRoutingProfile(customerId),
				taskName,
				prompt));
	}

	@Override
	public boolean isImageFeaturesEnabled(String customerId) {
		return resolvePlanConfig(customerId).isImageFeaturesEnabled();
	}

	private PlanAiConfigDto resolvePlanConfig(String customerId) {
		return planAiConfigService.getByPlanCode(customerPlanService.resolvePlanCode(customerId));
	}

	private AiRoutingProfile resolveRoutingProfile(String customerId) {
		String planCode = customerPlanService.resolvePlanCode(customerId);
		PlanAiConfigDto planConfig = planAiConfigService.getByPlanCode(planCode);
		return AiRoutingProfile.builder()
				.customerId(customerId)
				.planCode(planCode)
				.planConfig(planConfig)
				.routerConfig(aiRouterConfigService.getActiveConfig())
				.build();
	}

	private void assertImageFeaturesEnabled(String customerId) {
		if (!isImageFeaturesEnabled(customerId)) {
			throw new AiException("Image input/output is available only for paid plans");
		}
	}

	private <T> T withUsageContext(String customerId, String taskName, java.util.function.Supplier<T> action) {
		AiUsageContextHolder.set(customerId, taskName);
		try {
			return action.get();
		}
		finally {
			AiUsageContextHolder.clear();
		}
	}

}
