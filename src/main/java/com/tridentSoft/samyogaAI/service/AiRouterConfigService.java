package com.tridentSoft.samyogaAI.service;

import com.tridentSoft.samyogaAI.model.AiRouterConfigDto;

public interface AiRouterConfigService {

	AiRouterConfigDto getActiveConfig();

	void evictActiveConfig();

}
