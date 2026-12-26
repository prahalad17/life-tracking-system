package com.base.repository;

import com.base.entity.JournalEntry;
import com.base.enums.JournalEntryType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface JournalEntryRepository extends JpaRepository<JournalEntry, UUID> {
    Page<JournalEntry> findByUserId(UUID userId, Pageable pageable);
    Page<JournalEntry> findByUserIdAndEntryType(UUID userId, JournalEntryType entryType, Pageable pageable);
    Page<JournalEntry> findByUserIdAndDayEntry_Id(UUID userId, UUID dayEntryId, Pageable pageable);
    Page<JournalEntry> findByUserIdAndDayEntry_EntryDateBetween(UUID userId, java.time.LocalDate from, java.time.LocalDate to, Pageable pageable);
    java.util.Optional<JournalEntry> findByIdAndUserId(UUID id, UUID userId);
}
