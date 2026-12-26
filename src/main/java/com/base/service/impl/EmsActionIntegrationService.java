package com.base.service.impl;

import com.base.dto.request.EmsActionEventRequest;
import com.base.dto.response.EmsActionEventResponse;
import com.base.entity.DayEntry;
import com.base.entity.EmsActionContribution;
import com.base.exception.DataConflictException;
import com.base.repository.EmsActionContributionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneId;
import java.util.Locale;
import java.util.Set;

@Service
public class EmsActionIntegrationService {
    private static final Set<String> SUPPORTED_STATUSES = Set.of("IN_PROGRESS", "PARTIALLY_COMPLETED", "COMPLETED", "AVOIDED", "DELETED");
    private final EmsActionContributionRepository contributions;
    private final UserPreferencesService preferences;
    private final DayEntryService days;

    public EmsActionIntegrationService(EmsActionContributionRepository contributions, UserPreferencesService preferences, DayEntryService days) {
        this.contributions = contributions;
        this.preferences = preferences;
        this.days = days;
    }

    @Transactional
    public EmsActionEventResponse accept(EmsActionEventRequest request) {
        String actionId = request.actionId().trim();
        String status = request.status().trim().toUpperCase(Locale.ROOT);
        if (!SUPPORTED_STATUSES.contains(status)) throw new IllegalArgumentException("Unsupported EMS execution status");
        boolean eligible = "COMPLETED".equals(status);
        if (eligible && request.completedAt() == null) throw new IllegalArgumentException("completedAt is required for a completed EMS action");

        EmsActionContribution contribution = contributions.findBySourceSystemAndSourceActionId("EMS", actionId).orElse(null);
        if (contribution != null && !contribution.getUserId().equals(request.userId())) {
            throw new DataConflictException("An EMS action reference cannot be moved between users");
        }
        if (contribution != null && request.sourceVersion() != null && contribution.getSourceVersion() != null
                && request.sourceVersion() <= contribution.getSourceVersion()) {
            return new EmsActionEventResponse(contribution.getId(), actionId, contribution.isEligible(), false);
        }
        if (contribution == null) contribution = new EmsActionContribution(request.userId(), actionId);
        Long acceptedVersion = request.sourceVersion() == null ? contribution.getSourceVersion() : request.sourceVersion();
        String acceptedEventId = request.eventId() == null ? contribution.getSourceEventId() : request.eventId();

        DayEntry day = null;
        if (eligible) {
            ZoneId zone = preferences.requireTimeZone(request.userId());
            day = days.getOrCreate(request.userId(), request.completedAt().atZone(zone).toLocalDate());
        }
        contribution.apply(acceptedEventId, acceptedVersion, status, request.completedAt(), request.sourceUpdatedAt(),
                request.score(), normalizePillar(request.pillarCode()), day, eligible);
        EmsActionContribution saved = contributions.saveAndFlush(contribution);
        return new EmsActionEventResponse(saved.getId(), actionId, eligible, true);
    }

    private static String normalizePillar(String pillarCode) {
        return pillarCode == null || pillarCode.isBlank() ? null : pillarCode.trim().toUpperCase(Locale.ROOT);
    }
}
