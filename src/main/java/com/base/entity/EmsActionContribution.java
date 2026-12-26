package com.base.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "ems_action_contribution", uniqueConstraints = @UniqueConstraint(name = "uk_ems_action_reference", columnNames = {"source_system", "source_action_id"}), indexes = {
        @Index(name = "idx_ems_contribution_user_day", columnList = "user_id,day_entry_id,eligible"),
        @Index(name = "idx_ems_contribution_user_completed", columnList = "user_id,completed_at"),
        @Index(name = "idx_ems_contribution_user_pillar", columnList = "user_id,pillar_code,completed_at")
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class EmsActionContribution extends BaseEntity {
    @Column(name = "user_id", nullable = false, updatable = false)
    private UUID userId;
    @Column(name = "source_system", nullable = false, length = 20, updatable = false)
    private String sourceSystem = "EMS";
    @Column(name = "source_action_id", nullable = false, length = 100, updatable = false)
    private String sourceActionId;
    @Column(name = "source_event_id", length = 150)
    private String sourceEventId;
    @Column(name = "source_version")
    private Long sourceVersion;
    @Column(name = "execution_status", nullable = false, length = 40)
    private String executionStatus;
    @Column(name = "completed_at")
    private Instant completedAt;
    @Column(name = "source_updated_at")
    private Instant sourceUpdatedAt;
    @Column(name = "action_score", precision = 24, scale = 8)
    private BigDecimal actionScore;
    @Column(name = "pillar_code", length = 50)
    private String pillarCode;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "day_entry_id")
    private DayEntry dayEntry;
    @Column(nullable = false)
    private boolean eligible;

    public EmsActionContribution(UUID userId, String sourceActionId) {
        this.userId = userId;
        this.sourceActionId = sourceActionId;
    }

    public void apply(String eventId, Long sourceVersion, String status, Instant completedAt, Instant sourceUpdatedAt,
                      BigDecimal score, String pillarCode, DayEntry dayEntry, boolean eligible) {
        this.sourceEventId = eventId;
        this.sourceVersion = sourceVersion;
        this.executionStatus = status;
        this.completedAt = completedAt;
        this.sourceUpdatedAt = sourceUpdatedAt;
        this.actionScore = score;
        this.pillarCode = pillarCode;
        this.dayEntry = dayEntry;
        this.eligible = eligible;
    }
}
