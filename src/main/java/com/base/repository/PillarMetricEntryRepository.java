package com.base.repository;

import com.base.entity.PillarMetricEntry;
import com.base.enums.RecordStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface PillarMetricEntryRepository extends JpaRepository<PillarMetricEntry, UUID> {
    boolean existsByUserIdAndMetric_Id(UUID userId, UUID metricId);
    Optional<PillarMetricEntry> findByIdAndUserIdAndRecordStatus(UUID id, UUID userId, RecordStatus recordStatus);
    Optional<PillarMetricEntry> findFirstByUserIdAndMetric_IdAndRecordStatusOrderByRecordedAtDesc(UUID userId, UUID metricId, RecordStatus recordStatus);
    Page<PillarMetricEntry> findByUserIdAndMetric_IdAndRecordStatusAndRecordedAtBetween(UUID userId, UUID metricId, RecordStatus recordStatus, Instant from, Instant to, Pageable pageable);
    Page<PillarMetricEntry> findByUserIdAndMetric_IdAndRecordStatusOrderByRecordedAtDesc(UUID userId, UUID metricId, RecordStatus recordStatus, Pageable pageable);
}
