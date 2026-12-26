package com.base.service.impl;

import com.base.dto.request.DayEntryUpsertRequest;
import com.base.dto.response.DayEntryResponse;
import com.base.dto.response.MoodResponse;
import com.base.dto.response.DailyContributionResponse;
import com.base.entity.DayEntry;
import com.base.entity.Mood;
import com.base.exception.DataConflictException;
import com.base.exception.ResourceNotFoundException;
import com.base.repository.DayAggregateProjection;
import com.base.repository.DayEntryRepository;
import com.base.repository.EmsActionContributionRepository;
import com.base.repository.MoodRepository;
import com.base.security.UserContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Service
public class DayEntryService {
    private final DayEntryRepository days;
    private final MoodRepository moods;
    private final EmsActionContributionRepository contributions;
    private final UserContext users;

    public DayEntryService(DayEntryRepository days, MoodRepository moods, EmsActionContributionRepository contributions, UserContext users) {
        this.days = days;
        this.moods = moods;
        this.contributions = contributions;
        this.users = users;
    }

    @Transactional
    public DayEntryResponse upsert(DayEntryUpsertRequest request) {
        UUID userId = users.userId();
        Optional<DayEntry> current = days.findByUserIdAndEntryDate(userId, request.entryDate());
        Mood mood = request.moodId() == null ? null : moods.findById(request.moodId())
                .filter(Mood::isActive).orElseThrow(() -> new ResourceNotFoundException("Mood not found"));
        DayEntry day;
        if (current.isEmpty()) {
            day = days.save(new DayEntry(userId, request.entryDate(), mood, request.dailySummary()));
        } else {
            day = current.get();
            checkVersion(day.getVersion(), request.version());
            day.updateDetails(mood, request.dailySummary());
            days.flush();
        }
        return response(day);
    }

    @Transactional(readOnly = true)
    public DayEntryResponse get(LocalDate date) {
        DayEntry day = days.findByUserIdAndEntryDate(users.userId(), date)
                .orElseThrow(() -> new ResourceNotFoundException("Day entry not found"));
        return response(day);
    }

    @Transactional(readOnly = true)
    public List<DayEntryResponse> range(LocalDate from, LocalDate to) {
        validateRange(from, to);
        List<DayEntry> found = days.findByUserIdAndEntryDateBetweenOrderByEntryDateAsc(users.userId(), from, to);
        if (found.isEmpty()) return List.of();
        Map<UUID, DayAggregateProjection> aggregateMap = new HashMap<>();
        contributions.aggregateDays(users.userId(), found.stream().map(DayEntry::getId).toList())
                .forEach(a -> aggregateMap.put(a.getDayEntryId(), a));
        return found.stream().map(day -> response(day, aggregateMap.get(day.getId()))).toList();
    }

    @Transactional(readOnly = true)
    public List<MoodResponse> moods() {
        return moods.findByActiveTrueOrderByDisplayOrderAsc().stream().map(MoodResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<DailyContributionResponse> contributions(LocalDate date) {
        return contributions.findByUserIdAndDayEntry_EntryDateAndEligibleTrueOrderByCompletedAtAsc(users.userId(), date)
                .stream().map(DailyContributionResponse::from).toList();
    }

    @Transactional
    public DayEntry getOrCreate(UUID userId, LocalDate date) {
        return days.findByUserIdAndEntryDate(userId, date).orElseGet(() -> days.save(new DayEntry(userId, date, null, null)));
    }

    private DayEntryResponse response(DayEntry day) {
        DayAggregateProjection aggregate = contributions.aggregateDays(users.userId(), List.of(day.getId())).stream().findFirst().orElse(null);
        return response(day, aggregate);
    }

    private DayEntryResponse response(DayEntry day, DayAggregateProjection aggregate) {
        long count = aggregate == null ? 0 : aggregate.getCompletedActionCount();
        BigDecimal total = aggregate == null ? null : aggregate.getScoredActionTotal();
        MoodResponse mood = day.getMood() == null ? null : MoodResponse.from(day.getMood());
        return DayEntryResponse.from(day, mood, count, total);
    }

    static void validateRange(LocalDate from, LocalDate to) {
        if (from == null || to == null || to.isBefore(from)) throw new IllegalArgumentException("from and to are required and to must not precede from");
    }

    static void checkVersion(Long actual, Long supplied) {
        if (supplied == null || !actual.equals(supplied)) throw new DataConflictException("Resource version is stale or missing; reload it before updating");
    }
}
