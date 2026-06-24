package com.tridentSoft.samyogaAI.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "ai_router_config")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiRouterConfigEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "config_key", length = 60, nullable = false, unique = true)
	private String configKey;

	@Column(nullable = false)
	private boolean enabled;

	@Lob
	@Column(name = "router_prompt", nullable = false)
	private String routerPrompt;

	@Column(name = "router_model", length = 120, nullable = false)
	private String routerModel;

	@Column(name = "local_confidence_threshold", nullable = false)
	private double localConfidenceThreshold;

	@Column(name = "fallback_text_provider", length = 40, nullable = false)
	private String fallbackTextProvider;

	@Column(name = "fallback_vision_provider", length = 40, nullable = false)
	private String fallbackVisionProvider;

	@Column(name = "fallback_image_generation_provider", length = 40, nullable = false)
	private String fallbackImageGenerationProvider;

	@Column(nullable = false)
	private boolean active;

}
