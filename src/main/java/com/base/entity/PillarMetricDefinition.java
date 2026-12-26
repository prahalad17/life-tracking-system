package com.base.entity;

import com.base.enums.PillarMetricDataType;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Table(name = "pillar_metric_definition", uniqueConstraints = @UniqueConstraint(name = "uk_metric_pillar_name", columnNames = {"pillar_id", "name"}), indexes = @Index(name = "idx_metric_user_pillar", columnList = "user_id,pillar_id,display_order"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PillarMetricDefinition extends BaseEntity {
    @Column(name = "user_id", nullable = false, updatable = false)
    private UUID userId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pillar_id", nullable = false)
    private LifePillar pillar;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(length = 1000)
    private String description;

    @Column(length = 40)
    private String unit;

    @Enumerated(EnumType.STRING)
    @Column(name = "data_type", nullable = false, length = 20)
    private PillarMetricDataType dataType;

    @Column(nullable = false)
    private boolean active = true;

    @Column(nullable = false)
    private int displayOrder;

    public PillarMetricDefinition(UUID userId, LifePillar pillar, String name, String description, String unit, PillarMetricDataType dataType, int displayOrder) {
        this.userId = userId;
        updateDetails(pillar, name, description, unit, dataType, displayOrder, true);
    }

    public PillarMetricDefinition(UUID userId, LifePillar pillar, String name, String description, String unit, PillarMetricDataType dataType, int displayOrder, boolean active) {
        this.userId = userId;
        updateDetails(pillar, name, description, unit, dataType, displayOrder, active);
    }

    public void updateDetails(LifePillar pillar, String name, String description, String unit, PillarMetricDataType dataType, int displayOrder, boolean active) {
        this.pillar = pillar;
        this.name = name.trim();
        this.description = normalize(description);
        this.unit = normalize(unit);
        this.dataType = dataType;
        this.displayOrder = displayOrder;
        this.active = active;
    }

    private static String normalize(String value) { return value == null || value.isBlank() ? null : value.trim(); }
}
