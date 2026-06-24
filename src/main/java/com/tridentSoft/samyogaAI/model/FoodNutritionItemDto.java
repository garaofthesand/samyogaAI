package com.tridentSoft.samyogaAI.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FoodNutritionItemDto {

	private String name;

	private String estimatedQuantity;

	private Integer calories;

	private Double carbsGrams;

	private Double proteinGrams;

	private Double fatGrams;

}
