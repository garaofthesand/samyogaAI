package com.tridentSoft.samyogaAI.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class QuestionAnswerResult {

	private String answer;

	private List<String> evidenceUsed;

	private List<String> relatedTopics;

}
