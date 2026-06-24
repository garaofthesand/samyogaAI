package com.tridentSoft.samyogaAI.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.tridentSoft.samyogaAI.enums.IntentType;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class IntentDetectionResult {

	private IntentType intent;

	private Double confidence;

	private Boolean relevant;

	private Double relevanceScore;

	private String reason;

}
