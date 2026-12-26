package com.base.dto.response;

import com.base.entity.JournalEntry;
import com.base.enums.JournalEntryType;
import com.fasterxml.jackson.databind.JsonNode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record JournalEntryResponse(UUID id, JournalEntryType entryType, LocalDate entryDate,
                                   String title, JsonNode content, String contentFormat,
                                   Instant createdAt, Instant updatedAt, Long version) {
    public static JournalEntryResponse from(JournalEntry entry) {
        return new JournalEntryResponse(entry.getId(), entry.getEntryType(),
                entry.getDayEntry() == null ? null : entry.getDayEntry().getEntryDate(), entry.getTitle(),
                entry.getContent(), entry.getContentFormat(), entry.getCreatedAt(), entry.getUpdatedAt(), entry.getVersion());
    }
}
