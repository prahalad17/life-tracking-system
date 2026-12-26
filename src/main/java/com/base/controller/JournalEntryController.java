package com.base.controller;

import com.base.common.dto.response.PageResponse;
import com.base.dto.request.JournalEntryRequest;
import com.base.dto.response.JournalEntryResponse;
import com.base.enums.JournalEntryType;
import com.base.service.impl.JournalEntryService;
import com.base.util.ApiPaging;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/journals")
public class JournalEntryController {
    private final JournalEntryService journals;
    public JournalEntryController(JournalEntryService journals) { this.journals = journals; }

    @PostMapping
    public ResponseEntity<JournalEntryResponse> create(@Valid @RequestBody JournalEntryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(journals.create(request));
    }

    @GetMapping("/{id}")
    public JournalEntryResponse get(@PathVariable UUID id) { return journals.get(id); }

    @GetMapping
    public PageResponse<JournalEntryResponse> list(@RequestParam(required = false) JournalEntryType type,
                                                   @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                                                   @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                                   @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                                                   @RequestParam(defaultValue = "0") int page,
                                                   @RequestParam(defaultValue = "20") int size) {
        return new PageResponse<>(journals.list(type, date, from, to, ApiPaging.descending(page, size, "createdAt")));
    }

    @PutMapping("/{id}")
    public JournalEntryResponse update(@PathVariable UUID id, @Valid @RequestBody JournalEntryRequest request) { return journals.update(id, request); }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) { journals.delete(id); return ResponseEntity.noContent().build(); }
}
