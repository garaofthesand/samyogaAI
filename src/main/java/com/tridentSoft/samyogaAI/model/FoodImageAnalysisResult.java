package com.tridentSoft.samyogaAI.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.tridentSoft.samyogaAI.model.FoodNutritionItemDto;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FoodImageAnalysisResult {

	private String summary;

	private List<FoodNutritionItemDto> foods;

	private Integer totalCalories;

	private Double totalCarbsGrams;

	private Double totalProteinGrams;

	private Double totalFatGrams;

	private Double confidence;

	private List<String> assumptions;

	private String userFeedback;

}
