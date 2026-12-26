package com.base.dto.response;

import com.base.entity.PillarMetricDefinition;
import com.base.enums.PillarMetricDataType;
import java.util.UUID;

public record PillarMetricResponse(UUID id, UUID pillarId, String name, String description, String unit,
                                   PillarMetricDataType dataType, boolean active, int displayOrder, Long version) {
    public static PillarMetricResponse from(PillarMetricDefinition metric) {
        return new PillarMetricResponse(metric.getId(), metric.getPillar().getId(), metric.getName(),
                metric.getDescription(), metric.getUnit(), metric.getDataType(), metric.isActive(),
                metric.getDisplayOrder(), metric.getVersion());
    }
}
