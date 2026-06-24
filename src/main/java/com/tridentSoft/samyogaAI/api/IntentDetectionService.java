package com.tridentSoft.samyogaAI.api;

import com.tridentSoft.samyogaAI.model.IntentDetectionResult;

public interface IntentDetectionService {

	IntentDetectionResult detect(String customerId, String freeText);

}
