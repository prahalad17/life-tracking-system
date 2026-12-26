package com.base.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Table(name = "life_pillar", uniqueConstraints = @UniqueConstraint(name = "uk_life_pillar_user_code", columnNames = {"user_id", "code"}), indexes = @Index(name = "idx_life_pillar_user_order", columnList = "user_id,display_order"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class LifePillar extends BaseEntity {
    @Column(name = "user_id", nullable = false, updatable = false)
    private UUID userId;

    @Column(nullable = false, length = 50)
    private String code;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 1000)
    private String description;

    @Column(length = 120)
    private String icon;

    @Column(nullable = false)
    private int displayOrder;

    @Column(nullable = false)
    private boolean active = true;

    public LifePillar(UUID userId, String code, String name, String description, String icon, int displayOrder) {
        this.userId = userId;
        updateDetails(code, name, description, icon, displayOrder, true);
    }

    public LifePillar(UUID userId, String code, String name, String description, String icon, int displayOrder, boolean active) {
        this.userId = userId;
        updateDetails(code, name, description, icon, displayOrder, active);
    }

    public void updateDetails(String code, String name, String description, String icon, int displayOrder, boolean active) {
        this.code = code.trim().toUpperCase(java.util.Locale.ROOT);
        this.name = name.trim();
        this.description = normalize(description);
        this.icon = normalize(icon);
        this.displayOrder = displayOrder;
        this.active = active;
    }

    private static String normalize(String value) { return value == null || value.isBlank() ? null : value.trim(); }
}
