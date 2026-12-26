package com.base.dto.response;

import com.base.entity.DayEntry;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record DayEntryResponse(UUID id, LocalDate entryDate, MoodResponse mood, String dailySummary,
                               long completedActionCount, BigDecimal scoredActionTotal,
                               Instant createdAt, Instant updatedAt, Long version) {
    public static DayEntryResponse from(DayEntry day, MoodResponse mood, long count, BigDecimal scoreTotal) {
        return new DayEntryResponse(day.getId(), day.getEntryDate(), mood, day.getDailySummary(), count,
                scoreTotal, day.getCreatedAt(), day.getUpdatedAt(), day.getVersion());
    }
}
