package com.tridentSoft.samyogaAI.api;

import com.tridentSoft.samyogaAI.model.FoodImageAnalysisResult;

public interface FoodImageAnalysisAiService {

	FoodImageAnalysisResult analyze(String customerId, String imageBase64, String imageMimeType);

}
