package com.base.service.impl;

import com.base.dto.request.EmsActionEventRequest;
import com.base.entity.DayEntry;
import com.base.entity.EmsActionContribution;
import com.base.repository.EmsActionContributionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmsActionIntegrationServiceTest {
    @Mock EmsActionContributionRepository contributions;
    @Mock UserPreferencesService preferences;
    @Mock DayEntryService days;

    @Test
    void derivesDayFromUsersTimeZoneAndKeepsUnscoredActionEligible() {
        UUID userId = UUID.randomUUID();
        Instant completedAt = Instant.parse("2026-12-26T07:30:00Z");
        DayEntry day = new DayEntry(userId, LocalDate.of(2026, 12, 25), null, null);
        when(contributions.findBySourceSystemAndSourceActionId("EMS", "action-1")).thenReturn(Optional.empty());
        when(preferences.requireTimeZone(userId)).thenReturn(ZoneId.of("America/Los_Angeles"));
        when(days.getOrCreate(userId, LocalDate.of(2026, 12, 25))).thenReturn(day);
        when(contributions.saveAndFlush(any(EmsActionContribution.class))).thenAnswer(call -> call.getArgument(0));

        var result = new EmsActionIntegrationService(contributions, preferences, days).accept(
                new EmsActionEventRequest("action-1", userId, "COMPLETED", completedAt, null, "health", "event-1", 1L, completedAt));

        EmsActionContribution stored = captureSavedContribution();
        assertTrue(result.eligible());
        assertTrue(result.applied());
        assertNull(stored.getActionScore());
        assertEquals("HEALTH", stored.getPillarCode());
        assertEquals(LocalDate.of(2026, 12, 25), stored.getDayEntry().getEntryDate());
    }

    @Test
    void ignoresOutOfOrderSourceVersion() {
        UUID userId = UUID.randomUUID();
        Instant completedAt = Instant.parse("2026-12-26T12:00:00Z");
        EmsActionContribution existing = new EmsActionContribution(userId, "action-1");
        existing.apply("newer", 5L, "COMPLETED", completedAt, completedAt, null, null,
                new DayEntry(userId, LocalDate.of(2026, 12, 26), null, null), true);
        when(contributions.findBySourceSystemAndSourceActionId("EMS", "action-1")).thenReturn(Optional.of(existing));

        var result = new EmsActionIntegrationService(contributions, preferences, days).accept(
                new EmsActionEventRequest("action-1", userId, "IN_PROGRESS", null, null, null, "old", 4L, completedAt));

        assertFalse(result.applied());
        assertTrue(existing.isEligible());
        verifyNoInteractions(preferences, days);
        verify(contributions, never()).saveAndFlush(any());
    }

    private EmsActionContribution captureSavedContribution() {
        var captor = org.mockito.ArgumentCaptor.forClass(EmsActionContribution.class);
        verify(contributions).saveAndFlush(captor.capture());
        return captor.getValue();
    }
}
