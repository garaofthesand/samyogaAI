package com.tridentSoft.samyogaAI.api;

import java.util.List;

import com.tridentSoft.samyogaAI.model.ImageInputDto;
import com.tridentSoft.samyogaAI.model.QuestionAnswerResult;

public interface QuestionAnsweringService {

	QuestionAnswerResult answer(String freeText, String customerId);

	QuestionAnswerResult answer(String freeText, String customerId, List<ImageInputDto> images);

}
