package com.tridentSoft.samyogaAI.model;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.tridentSoft.samyogaAI.enums.EventType;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class StatementAnalysisResult {

	private List<ExtractedEvent> events;

	private List<String> unparsedNotes;

	private String userFeedback;

	private List<String> evidenceUsed;

	@Data
	@JsonIgnoreProperties(ignoreUnknown = true)
	public static class ExtractedEvent {

		private EventType eventType;

		private String heading;

		private Integer eventRating;

		private Double confidence;

		private String occurredAt;

		private String summary;

		private Map<String, Object> data;

	}

}
