package com.base.controller;

import com.base.dto.request.LifePillarRequest;
import com.base.dto.request.PillarMetricEntryRequest;
import com.base.dto.request.PillarMetricRequest;
import com.base.dto.response.LifePillarResponse;
import com.base.dto.response.PillarActivityReportResponse;
import com.base.dto.response.PillarMetricEntryResponse;
import com.base.dto.response.PillarMetricResponse;
import com.base.enums.ReportGranularity;
import com.base.service.impl.PerformanceService;
import com.base.service.impl.PillarService;
import com.base.util.ApiPaging;
import com.base.common.dto.response.PageResponse;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class LifePillarController {
    private final PillarService pillars;
    private final PerformanceService performance;

    public LifePillarController(PillarService pillars, PerformanceService performance) {
        this.pillars = pillars;
        this.performance = performance;
    }

    @PostMapping("/pillars")
    public ResponseEntity<LifePillarResponse> create(@Valid @RequestBody LifePillarRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pillars.create(request));
    }

    @GetMapping("/pillars")
    public List<LifePillarResponse> list() { return pillars.list(); }

    @GetMapping("/pillars/{pillarId}")
    public LifePillarResponse get(@PathVariable UUID pillarId) { return pillars.get(pillarId); }

    @PutMapping("/pillars/{pillarId}")
    public LifePillarResponse update(@PathVariable UUID pillarId, @Valid @RequestBody LifePillarRequest request) { return pillars.update(pillarId, request); }

    @PostMapping("/pillars/{pillarId}/metrics")
    public ResponseEntity<PillarMetricResponse> createMetric(@PathVariable UUID pillarId, @Valid @RequestBody PillarMetricRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pillars.createMetric(pillarId, request));
    }

    @GetMapping("/pillars/{pillarId}/metrics")
    public List<PillarMetricResponse> listMetrics(@PathVariable UUID pillarId) { return pillars.listMetrics(pillarId); }

    @GetMapping("/pillars/{pillarId}/activity-summary")
    public PillarActivityReportResponse activity(@PathVariable UUID pillarId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = "DAILY") ReportGranularity granularity) {
        return performance.pillarActivity(pillarId, from, to, granularity);
    }

    @PutMapping("/metrics/{metricId}")
    public PillarMetricResponse updateMetric(@PathVariable UUID metricId, @Valid @RequestBody PillarMetricRequest request) { return pillars.updateMetric(metricId, request); }

    @PostMapping("/metrics/{metricId}/entries")
    public ResponseEntity<PillarMetricEntryResponse> createEntry(@PathVariable UUID metricId, @Valid @RequestBody PillarMetricEntryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pillars.createEntry(metricId, request));
    }

    @GetMapping("/metrics/{metricId}/latest")
    public PillarMetricEntryResponse latestEntry(@PathVariable UUID metricId) { return pillars.latestEntry(metricId); }

    @GetMapping("/metrics/{metricId}/entries")
    public PageResponse<PillarMetricEntryResponse> history(@PathVariable UUID metricId,
            @RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return new PageResponse<>(pillars.history(metricId, from, to, ApiPaging.descending(page, size, "recordedAt")));
    }

    @PutMapping("/metric-entries/{entryId}")
    public PillarMetricEntryResponse updateEntry(@PathVariable UUID entryId, @Valid @RequestBody PillarMetricEntryRequest request) { return pillars.updateEntry(entryId, request); }

    @DeleteMapping("/metric-entries/{entryId}")
    public ResponseEntity<Void> deleteEntry(@PathVariable UUID entryId) { pillars.deleteEntry(entryId); return ResponseEntity.noContent().build(); }
}
