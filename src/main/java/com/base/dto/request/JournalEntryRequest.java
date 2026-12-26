package com.base.dto.request;

import com.base.enums.JournalEntryType;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record JournalEntryRequest(@NotNull JournalEntryType entryType,
                                  LocalDate entryDate,
                                  @NotBlank @Size(max = 200) String title,
                                  @NotNull JsonNode content,
                                  @PositiveOrZero Long version) { }
