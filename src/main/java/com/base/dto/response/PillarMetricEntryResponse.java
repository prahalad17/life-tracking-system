package com.base.dto.response;

import com.base.entity.PillarMetricEntry;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PillarMetricEntryResponse(UUID id, UUID metricId, BigDecimal value, Instant recordedAt,
                                        String notes, Instant createdAt, Instant updatedAt, Long version) {
    public static PillarMetricEntryResponse from(PillarMetricEntry entry) {
        return new PillarMetricEntryResponse(entry.getId(), entry.getMetric().getId(), entry.getValue(),
                entry.getRecordedAt(), entry.getNotes(), entry.getCreatedAt(), entry.getUpdatedAt(), entry.getVersion());
    }
}
