package com.base.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "day_entry", uniqueConstraints = @UniqueConstraint(name = "uk_day_entry_user_date", columnNames = {"user_id", "entry_date"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DayEntry extends BaseEntity {
    @Column(name = "user_id", nullable = false, updatable = false)
    private UUID userId;

    @Column(name = "entry_date", nullable = false, updatable = false)
    private LocalDate entryDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mood_id")
    private Mood mood;

    @Column(name = "daily_summary", length = 2000)
    private String dailySummary;

    public DayEntry(UUID userId, LocalDate entryDate, Mood mood, String dailySummary) {
        this.userId = userId;
        this.entryDate = entryDate;
        updateDetails(mood, dailySummary);
    }

    public void updateDetails(Mood mood, String dailySummary) {
        this.mood = mood;
        this.dailySummary = dailySummary == null || dailySummary.isBlank() ? null : dailySummary.trim();
    }
}
