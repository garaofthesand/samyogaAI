package com.tridentSoft.samyogaAI.client.openai;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record VisionChatCompletionRequest(
		String model,
		List<VisionChatMessage> messages,
		@JsonProperty("response_format") ResponseFormat responseFormat) {

	public static VisionChatCompletionRequest jsonObject(
			String model,
			String systemPrompt,
			String userText,
			String imageDataUrl) {
		return jsonObject(model, systemPrompt, userText, List.of(imageDataUrl));
	}

	public static VisionChatCompletionRequest jsonObject(
			String model,
			String systemPrompt,
			String userText,
			List<String> imageDataUrls) {
		List<ContentPart> contentParts = new java.util.ArrayList<>();
		contentParts.add(new ContentPart("text", userText, null));
		imageDataUrls.stream()
				.map(imageDataUrl -> new ContentPart("image_url", null, new ImageUrl(imageDataUrl)))
				.forEach(contentParts::add);

		return new VisionChatCompletionRequest(
				model,
				List.of(
						new VisionChatMessage("system", systemPrompt),
						new VisionChatMessage("user", contentParts)),
				new ResponseFormat("json_object"));
	}

	@JsonInclude(JsonInclude.Include.NON_NULL)
	public record VisionChatMessage(String role, Object content) {
	}

	@JsonInclude(JsonInclude.Include.NON_NULL)
	public record ContentPart(
			String type,
			String text,
			@JsonProperty("image_url") ImageUrl imageUrl) {
	}

	public record ImageUrl(String url) {
	}

	public record ResponseFormat(String type) {
	}

}
