package com.tridentSoft.samyogaAI.client.openai;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ImageGenerationResponse(List<ImageData> data) {

	@JsonIgnoreProperties(ignoreUnknown = true)
	public record ImageData(@JsonProperty("b64_json") String b64Json, String url) {
	}

	public String firstImageBase64() {
		if (data == null || data.isEmpty()) {
			return null;
		}
		ImageData imageData = data.get(0);
		if (imageData.b64Json() != null && !imageData.b64Json().isBlank()) {
			return imageData.b64Json();
		}
		return null;
	}

	public String firstImageUrl() {
		if (data == null || data.isEmpty()) {
			return null;
		}
		return data.get(0).url();
	}

}
