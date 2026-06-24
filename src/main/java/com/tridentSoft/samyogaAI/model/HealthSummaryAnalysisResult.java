package com.tridentSoft.samyogaAI.model;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class HealthSummaryAnalysisResult {

	private Map<String, Object> summaryData;

}
