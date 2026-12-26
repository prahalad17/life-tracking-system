package com.base.service.impl;

import com.base.entity.DayEntry;
import com.base.entity.EmsActionContribution;
import com.base.enums.ReportGranularity;
import com.base.repository.DayEntryRepository;
import com.base.repository.EmsActionContributionRepository;
import com.base.repository.LifePillarRepository;
import com.base.security.UserContext;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PerformanceServiceTest {
    @Mock DayEntryRepository days;
    @Mock EmsActionContributionRepository contributions;
    @Mock LifePillarRepository pillars;
    @Mock UserContext users;

    @Test
    void countsUnscoredCompletedActionsWithoutAddingScore() {
        UUID userId = UUID.randomUUID();
        LocalDate date = LocalDate.of(2026, 12, 26);
        DayEntry day = new DayEntry(userId, date, null, null);
        EmsActionContribution scored = contribution(userId, "a1", day, new BigDecimal("7.5"));
        EmsActionContribution unscored = contribution(userId, "a2", day, null);
        when(users.userId()).thenReturn(userId);
        when(days.findByUserIdAndEntryDateBetweenOrderByEntryDateAsc(userId, date, date)).thenReturn(List.of(day));
        when(contributions.findByUserIdAndEligibleTrueAndDayEntry_EntryDateBetweenOrderByDayEntry_EntryDateAscCompletedAtAsc(userId, date, date))
                .thenReturn(List.of(scored, unscored));

        var report = new PerformanceService(days, contributions, pillars, users).report(date, date, ReportGranularity.DAILY);

        assertEquals(2, report.completedActionCount());
        assertEquals(new BigDecimal("7.5"), report.scoredActionTotal());
        assertEquals(2, report.buckets().getFirst().completedActionCount());
        assertEquals(new BigDecimal("7.5"), report.pillarActivity().getFirst().scoredActionTotal());
    }

    private static EmsActionContribution contribution(UUID userId, String actionId, DayEntry day, BigDecimal score) {
        EmsActionContribution contribution = new EmsActionContribution(userId, actionId);
        contribution.apply(actionId, 1L, "COMPLETED", Instant.parse("2026-12-26T12:00:00Z"), null, score, "HEALTH", day, true);
        return contribution;
    }
}
