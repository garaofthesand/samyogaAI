package com.tridentSoft.samyogaAI.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "plan_ai_config")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlanAiConfig {

	@Id
	@Column(name = "plan_code", length = 40)
	private String planCode;

	@Column(name = "smart_routing_enabled", nullable = false)
	private boolean smartRoutingEnabled;

	@Column(name = "default_text_provider", length = 40, nullable = false)
	private String defaultTextProvider;

	@Column(name = "default_vision_provider", length = 40, nullable = false)
	private String defaultVisionProvider;

	@Column(name = "default_image_generation_provider", length = 40, nullable = false)
	private String defaultImageGenerationProvider;

	@Column(name = "max_text_provider", length = 40, nullable = false)
	private String maxTextProvider;

	@Column(name = "max_vision_provider", length = 40, nullable = false)
	private String maxVisionProvider;

	@Column(name = "max_image_generation_provider", length = 40, nullable = false)
	private String maxImageGenerationProvider;

	@Column(name = "image_features_enabled", nullable = false)
	private boolean imageFeaturesEnabled;

	@Column(name = "local_confidence_threshold")
	private Double localConfidenceThreshold;

	@Column(nullable = false)
	private boolean active;

}
