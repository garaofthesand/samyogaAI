package com.tridentSoft.samyogaAI.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.tridentSoft.samyogaAI.enums.AiProvider;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class AiRoutingDecision {

	private AiProvider provider;

	private Double confidence;

	private String difficulty;

	private String reason;

}
