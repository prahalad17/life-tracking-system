package com.base.service.impl;

import com.base.dto.response.PerformanceBucketResponse;
import com.base.dto.response.PerformanceReportResponse;
import com.base.dto.response.PillarActivityReportResponse;
import com.base.dto.response.PillarPerformanceSummary;
import com.base.dto.response.MoodObservation;
import com.base.entity.DayEntry;
import com.base.entity.EmsActionContribution;
import com.base.entity.LifePillar;
import com.base.enums.ReportGranularity;
import com.base.exception.ResourceNotFoundException;
import com.base.repository.DayEntryRepository;
import com.base.repository.EmsActionContributionRepository;
import com.base.repository.LifePillarRepository;
import com.base.security.UserContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

@Service
public class PerformanceService {
    private final DayEntryRepository days;
    private final EmsActionContributionRepository contributions;
    private final LifePillarRepository pillars;
    private final UserContext users;

    public PerformanceService(DayEntryRepository days, EmsActionContributionRepository contributions,
                              LifePillarRepository pillars, UserContext users) {
        this.days = days;
        this.contributions = contributions;
        this.pillars = pillars;
        this.users = users;
    }

    @Transactional(readOnly = true)
    public PerformanceReportResponse report(LocalDate from, LocalDate to, ReportGranularity granularity) {
        DayEntryService.validateRange(from, to);
        UUID userId = users.userId();
        List<DayEntry> dayEntries = days.findByUserIdAndEntryDateBetweenOrderByEntryDateAsc(userId, from, to);
        List<EmsActionContribution> activity = contributions.findByUserIdAndEligibleTrueAndDayEntry_EntryDateBetweenOrderByDayEntry_EntryDateAscCompletedAtAsc(userId, from, to);
        Map<LocalDate, MutableBucket> daily = new TreeMap<>();
        for (DayEntry day : dayEntries) {
            MutableBucket bucket = daily.computeIfAbsent(day.getEntryDate(), ignored -> new MutableBucket());
            if (day.getMood() != null) bucket.moods.add(new MoodObservation(day.getEntryDate(), day.getMood().getCode()));
        }
        for (EmsActionContribution contribution : activity) {
            daily.computeIfAbsent(contribution.getDayEntry().getEntryDate(), ignored -> new MutableBucket()).add(contribution.getActionScore());
        }
        List<PerformanceBucketResponse> buckets = collapse(daily, granularity);
        MutableBucket total = new MutableBucket();
        Map<String, MutableBucket> byPillar = new HashMap<>();
        activity.forEach(c -> {
            total.add(c.getActionScore());
            byPillar.computeIfAbsent(c.getPillarCode(), ignored -> new MutableBucket()).add(c.getActionScore());
        });
        List<PillarPerformanceSummary> pillarActivity = byPillar.entrySet().stream()
                .sorted(Comparator.comparing(Map.Entry<String, MutableBucket>::getKey, Comparator.nullsLast(Comparator.naturalOrder())))
                .map(e -> new PillarPerformanceSummary(e.getKey(), e.getValue().count, e.getValue().scoreTotal())).toList();
        return new PerformanceReportResponse(from, to, granularity, total.count, total.scoreTotal(), buckets, pillarActivity);
    }

    @Transactional(readOnly = true)
    public PillarActivityReportResponse pillarActivity(UUID pillarId, LocalDate from, LocalDate to, ReportGranularity granularity) {
        DayEntryService.validateRange(from, to);
        UUID userId = users.userId();
        LifePillar pillar = pillars.findByIdAndUserId(pillarId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Life pillar not found"));
        List<EmsActionContribution> activity = contributions.findByUserIdAndPillarCodeAndEligibleTrueAndDayEntry_EntryDateBetweenOrderByDayEntry_EntryDateAscCompletedAtAsc(userId, pillar.getCode(), from, to);
        Map<LocalDate, MutableBucket> daily = new TreeMap<>();
        MutableBucket total = new MutableBucket();
        for (EmsActionContribution contribution : activity) {
            LocalDate date = contribution.getDayEntry().getEntryDate();
            daily.computeIfAbsent(date, ignored -> new MutableBucket()).add(contribution.getActionScore());
            total.add(contribution.getActionScore());
        }
        return new PillarActivityReportResponse(pillar.getId(), pillar.getCode(), pillar.getName(), from, to,
                granularity, total.count, total.scoreTotal(), collapse(daily, granularity));
    }

    private static List<PerformanceBucketResponse> collapse(Map<LocalDate, MutableBucket> daily, ReportGranularity granularity) {
        Map<LocalDate, MutableBucket> grouped = new TreeMap<>();
        daily.forEach((date, source) -> {
            LocalDate key = switch (granularity) {
                case DAILY -> date;
                case WEEKLY -> date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                case MONTHLY -> date.withDayOfMonth(1);
            };
            MutableBucket bucket = grouped.computeIfAbsent(key, ignored -> new MutableBucket());
            bucket.count += source.count;
            bucket.scoreSum = bucket.scoreSum.add(source.scoreSum);
            bucket.scoredCount += source.scoredCount;
            bucket.moods.addAll(source.moods);
        });
        return grouped.entrySet().stream().map(e -> new PerformanceBucketResponse(e.getKey(), e.getValue().count,
                e.getValue().scoreTotal(), List.copyOf(e.getValue().moods))).toList();
    }

    private static final class MutableBucket {
        private long count;
        private BigDecimal scoreSum = BigDecimal.ZERO;
        private long scoredCount;
        private final List<MoodObservation> moods = new ArrayList<>();
        private void add(BigDecimal score) {
            count++;
            if (score != null) { scoreSum = scoreSum.add(score); scoredCount++; }
        }
        private BigDecimal scoreTotal() { return scoredCount == 0 ? null : scoreSum; }
    }
}
