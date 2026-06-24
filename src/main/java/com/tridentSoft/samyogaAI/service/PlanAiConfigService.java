package com.tridentSoft.samyogaAI.service;

import com.tridentSoft.samyogaAI.model.PlanAiConfigDto;

public interface PlanAiConfigService {

	PlanAiConfigDto getByPlanCode(String planCode);

	void evictPlanConfig(String planCode);

}
