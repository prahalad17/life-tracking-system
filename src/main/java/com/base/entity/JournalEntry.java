package com.base.entity;

import com.base.enums.JournalEntryType;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.UUID;

@Entity
@Table(name = "journal_entry", indexes = {
        @Index(name = "idx_journal_user_created", columnList = "user_id,created_at"),
        @Index(name = "idx_journal_user_day", columnList = "user_id,day_entry_id")
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class JournalEntry extends BaseEntity {
    @Column(name = "user_id", nullable = false, updatable = false)
    private UUID userId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "day_entry_id")
    private DayEntry dayEntry;

    @Enumerated(EnumType.STRING)
    @Column(name = "entry_type", nullable = false, length = 20)
    private JournalEntryType entryType;

    @Column(nullable = false, length = 200)
    private String title;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false)
    private JsonNode content;

    @Column(name = "content_format", nullable = false, length = 40)
    private String contentFormat = "tiptap-json-v1";

    public JournalEntry(UUID userId, DayEntry dayEntry, JournalEntryType entryType, String title, JsonNode content) {
        this.userId = userId;
        updateDetails(dayEntry, entryType, title, content);
    }

    public void updateDetails(DayEntry dayEntry, JournalEntryType entryType, String title, JsonNode content) {
        this.dayEntry = dayEntry;
        this.entryType = entryType;
        this.title = title == null ? null : title.trim();
        this.content = content == null ? null : content.deepCopy();
        this.contentFormat = "tiptap-json-v1";
    }
}
