package com.base.dto.response;

import java.math.BigDecimal;

public record PillarPerformanceSummary(String pillarCode, long completedActionCount, BigDecimal scoredActionTotal) { }
