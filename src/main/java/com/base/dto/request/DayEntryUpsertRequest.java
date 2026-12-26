package com.base.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

public record DayEntryUpsertRequest(@NotNull LocalDate entryDate, UUID moodId,
                                    @Size(max = 2000) String dailySummary,
                                    @PositiveOrZero Long version) { }
