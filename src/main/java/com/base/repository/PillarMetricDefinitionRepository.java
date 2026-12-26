package com.base.repository;

import com.base.entity.PillarMetricDefinition;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PillarMetricDefinitionRepository extends JpaRepository<PillarMetricDefinition, UUID> {
    List<PillarMetricDefinition> findByUserIdAndPillar_IdOrderByDisplayOrderAscNameAsc(UUID userId, UUID pillarId);
    Optional<PillarMetricDefinition> findByIdAndUserId(UUID id, UUID userId);
}
