package com.tridentSoft.samyogaAI.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.tridentSoft.samyogaAI.entity.PlanAiConfig;

public interface PlanAiConfigRepository extends JpaRepository<PlanAiConfig, String> {

	Optional<PlanAiConfig> findByPlanCodeIgnoreCaseAndActiveTrue(String planCode);

}
