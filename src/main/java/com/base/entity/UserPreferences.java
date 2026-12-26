package com.base.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Table(name = "user_preferences", uniqueConstraints = @UniqueConstraint(name = "uk_user_preferences_user", columnNames = "user_id"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UserPreferences extends BaseEntity {
    @Column(name = "user_id", nullable = false, updatable = false)
    private UUID userId;

    @Column(name = "time_zone", nullable = false, length = 80)
    private String timeZone;

    public UserPreferences(UUID userId, String timeZone) {
        this.userId = userId;
        this.timeZone = timeZone;
    }

    public void updateTimeZone(String timeZone) { this.timeZone = timeZone; }
}
