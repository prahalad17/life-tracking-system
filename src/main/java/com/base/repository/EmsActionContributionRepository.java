package com.base.repository;

import com.base.entity.EmsActionContribution;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmsActionContributionRepository extends JpaRepository<EmsActionContribution, UUID> {
    Optional<EmsActionContribution> findBySourceSystemAndSourceActionId(String sourceSystem, String sourceActionId);
    List<EmsActionContribution> findByUserIdAndDayEntry_IdAndEligibleTrue(UUID userId, UUID dayEntryId);
    @EntityGraph(attributePaths = "dayEntry")
    List<EmsActionContribution> findByUserIdAndDayEntry_EntryDateAndEligibleTrueOrderByCompletedAtAsc(UUID userId, java.time.LocalDate entryDate);
    List<EmsActionContribution> findByUserIdAndEligibleTrueAndCompletedAtGreaterThanEqualAndCompletedAtLessThan(UUID userId, Instant from, Instant to);
    List<EmsActionContribution> findByUserIdAndPillarCodeAndEligibleTrueAndCompletedAtGreaterThanEqualAndCompletedAtLessThan(UUID userId, String pillarCode, Instant from, Instant to);
    @EntityGraph(attributePaths = "dayEntry")
    List<EmsActionContribution> findByUserIdAndEligibleTrueAndDayEntry_EntryDateBetweenOrderByDayEntry_EntryDateAscCompletedAtAsc(UUID userId, java.time.LocalDate from, java.time.LocalDate to);
    @EntityGraph(attributePaths = "dayEntry")
    List<EmsActionContribution> findByUserIdAndPillarCodeAndEligibleTrueAndDayEntry_EntryDateBetweenOrderByDayEntry_EntryDateAscCompletedAtAsc(UUID userId, String pillarCode, java.time.LocalDate from, java.time.LocalDate to);

    @Query("select c.dayEntry.id as dayEntryId, count(c.id) as completedActionCount, sum(c.actionScore) as scoredActionTotal " +
            "from EmsActionContribution c where c.userId = :userId and c.eligible = true and c.dayEntry.id in :dayEntryIds group by c.dayEntry.id")
    List<DayAggregateProjection> aggregateDays(@Param("userId") UUID userId, @Param("dayEntryIds") List<UUID> dayEntryIds);
}
