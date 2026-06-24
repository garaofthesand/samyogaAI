package com.tridentSoft.samyogaAI.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImageInputDto {

	@NotBlank(message = "imageBase64 must not be blank")
	@Size(max = 10_000_000, message = "imageBase64 must not exceed 10000000 characters")
	private String imageBase64;

	@Builder.Default
	private String imageMimeType = "image/jpeg";

}
