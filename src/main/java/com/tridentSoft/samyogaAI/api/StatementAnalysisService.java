package com.tridentSoft.samyogaAI.api;

import java.util.List;

import com.tridentSoft.samyogaAI.model.ImageInputDto;
import com.tridentSoft.samyogaAI.model.StatementAnalysisResult;

public interface StatementAnalysisService {

	StatementAnalysisResult analyze(String freeText, String customerId);

	StatementAnalysisResult analyze(String freeText, String customerId, List<ImageInputDto> images);

}
