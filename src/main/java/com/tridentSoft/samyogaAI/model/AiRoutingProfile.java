package com.tridentSoft.samyogaAI.model;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class AiRoutingProfile {

	String customerId;

	String planCode;

	PlanAiConfigDto planConfig;

	AiRouterConfigDto routerConfig;

}
