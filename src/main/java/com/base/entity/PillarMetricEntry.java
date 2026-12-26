package com.base.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "pillar_metric_entry", indexes = @Index(name = "idx_metric_entry_user_metric_date", columnList = "user_id,metric_id,record_status,recorded_at"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PillarMetricEntry extends BaseEntity {
    @Column(name = "user_id", nullable = false, updatable = false)
    private UUID userId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "metric_id", nullable = false)
    private PillarMetricDefinition metric;

    @Column(name = "metric_value", nullable = false, precision = 24, scale = 8)
    private BigDecimal value;

    @Column(name = "recorded_at", nullable = false)
    private Instant recordedAt;

    @Column(length = 2000)
    private String notes;

    public PillarMetricEntry(UUID userId, PillarMetricDefinition metric, BigDecimal value, Instant recordedAt, String notes) {
        this.userId = userId;
        updateDetails(metric, value, recordedAt, notes);
    }

    public void updateDetails(PillarMetricDefinition metric, BigDecimal value, Instant recordedAt, String notes) {
        this.metric = metric;
        this.value = value;
        this.recordedAt = recordedAt;
        this.notes = notes == null || notes.isBlank() ? null : notes.trim();
    }
}
