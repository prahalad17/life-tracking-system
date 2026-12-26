package com.base.dto.response;

import com.base.enums.ReportGranularity;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record PillarActivityReportResponse(UUID pillarId, String pillarCode, String pillarName,
                                           LocalDate from, LocalDate to, ReportGranularity granularity,
                                           long completedActionCount, BigDecimal scoredActionTotal,
                                           List<PerformanceBucketResponse> buckets) { }
