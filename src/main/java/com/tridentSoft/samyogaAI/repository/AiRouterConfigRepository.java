package com.tridentSoft.samyogaAI.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.tridentSoft.samyogaAI.entity.AiRouterConfigEntity;

public interface AiRouterConfigRepository extends JpaRepository<AiRouterConfigEntity, Long> {

	Optional<AiRouterConfigEntity> findByConfigKeyIgnoreCaseAndActiveTrue(String configKey);

}
