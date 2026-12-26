package com.base.dto.response;

import com.base.enums.ReportGranularity;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record PerformanceReportResponse(LocalDate from, LocalDate to, ReportGranularity granularity,
                                        long completedActionCount, BigDecimal scoredActionTotal,
                                        List<PerformanceBucketResponse> buckets,
                                        List<PillarPerformanceSummary> pillarActivity) { }
