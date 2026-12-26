package com.base.repository;

import com.base.entity.DayEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DayEntryRepository extends JpaRepository<DayEntry, UUID> {
    Optional<DayEntry> findByIdAndUserId(UUID id, UUID userId);
    Optional<DayEntry> findByUserIdAndEntryDate(UUID userId, LocalDate entryDate);
    @EntityGraph(attributePaths = "mood")
    List<DayEntry> findByUserIdAndEntryDateBetweenOrderByEntryDateAsc(UUID userId, LocalDate from, LocalDate to);
}
