package com.base.controller;

import com.base.dto.response.PerformanceReportResponse;
import com.base.enums.ReportGranularity;
import com.base.service.impl.PerformanceService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/performance")
public class PerformanceController {
    private final PerformanceService performance;
    public PerformanceController(PerformanceService performance) { this.performance = performance; }

    @GetMapping
    public PerformanceReportResponse report(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = "DAILY") ReportGranularity granularity) {
        return performance.report(from, to, granularity);
    }
}
