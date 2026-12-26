package com.base.service.impl;

import com.base.dto.request.JournalEntryRequest;
import com.base.dto.response.JournalEntryResponse;
import com.base.entity.DayEntry;
import com.base.entity.JournalEntry;
import com.base.enums.JournalEntryType;
import com.base.exception.DataConflictException;
import com.base.exception.ResourceNotFoundException;
import com.base.repository.DayEntryRepository;
import com.base.repository.JournalEntryRepository;
import com.base.security.UserContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

@Service
public class JournalEntryService {
    private final JournalEntryRepository journals;
    private final DayEntryService days;
    private final DayEntryRepository dayRepository;
    private final JournalContentValidator validator;
    private final UserContext users;

    public JournalEntryService(JournalEntryRepository journals, DayEntryService days, DayEntryRepository dayRepository,
                               JournalContentValidator validator, UserContext users) {
        this.journals = journals;
        this.days = days;
        this.dayRepository = dayRepository;
        this.validator = validator;
        this.users = users;
    }

    @Transactional
    public JournalEntryResponse create(JournalEntryRequest request) {
        UUID userId = users.userId();
        DayEntry day = dailyDay(userId, request.entryType(), request.entryDate());
        validator.validate(request.content());
        JournalEntry entry = journals.save(new JournalEntry(userId, day, request.entryType(), request.title(), request.content()));
        return JournalEntryResponse.from(entry);
    }

    @Transactional(readOnly = true)
    public JournalEntryResponse get(UUID id) { return JournalEntryResponse.from(owned(id)); }

    @Transactional(readOnly = true)
    public Page<JournalEntryResponse> list(JournalEntryType type, LocalDate date, LocalDate from, LocalDate to, Pageable pageable) {
        UUID userId = users.userId();
        Page<JournalEntry> page;
        if (date != null && (from != null || to != null)) throw new IllegalArgumentException("use date or from/to, not both");
        if ((from == null) != (to == null)) throw new IllegalArgumentException("from and to must be supplied together");
        if (from != null && to.isBefore(from)) throw new IllegalArgumentException("to must not precede from");
        if (date != null) {
            if (type == JournalEntryType.GENERAL) throw new IllegalArgumentException("GENERAL journals do not have a date");
            DayEntry day = dayRepository.findByUserIdAndEntryDate(userId, date).orElse(null);
            if (day == null) return Page.empty(pageable);
            page = journals.findByUserIdAndDayEntry_Id(userId, day.getId(), pageable);
        } else if (from != null) {
            if (type == JournalEntryType.GENERAL) throw new IllegalArgumentException("GENERAL journals do not have a date range");
            page = journals.findByUserIdAndDayEntry_EntryDateBetween(userId, from, to, pageable);
        } else if (type != null) page = journals.findByUserIdAndEntryType(userId, type, pageable);
        else page = journals.findByUserId(userId, pageable);
        return page.map(JournalEntryResponse::from);
    }

    @Transactional
    public JournalEntryResponse update(UUID id, JournalEntryRequest request) {
        JournalEntry entry = owned(id);
        if (request.version() == null || !entry.getVersion().equals(request.version())) throw new DataConflictException("Resource version is stale or missing; reload it before updating");
        DayEntry day = dailyDay(users.userId(), request.entryType(), request.entryDate());
        validator.validate(request.content());
        entry.updateDetails(day, request.entryType(), request.title(), request.content());
        journals.flush();
        return JournalEntryResponse.from(entry);
    }

    @Transactional
    public void delete(UUID id) { journals.delete(owned(id)); }

    private JournalEntry owned(UUID id) {
        return journals.findByIdAndUserId(id, users.userId()).orElseThrow(() -> new ResourceNotFoundException("Journal entry not found"));
    }

    private DayEntry dailyDay(UUID userId, JournalEntryType type, LocalDate date) {
        if (type == JournalEntryType.DAILY) {
            if (date == null) throw new IllegalArgumentException("entryDate is required for a DAILY journal");
            return days.getOrCreate(userId, date);
        }
        if (date != null) throw new IllegalArgumentException("entryDate must be empty for a GENERAL journal");
        return null;
    }
}
