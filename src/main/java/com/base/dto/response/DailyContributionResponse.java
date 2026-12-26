package com.base.dto.response;

import com.base.entity.EmsActionContribution;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record DailyContributionResponse(String sourceSystem, String actionId, String executionStatus,
                                        Instant completedAt, BigDecimal score, String pillarCode,
                                        String eventId, Long sourceVersion) {
    public static DailyContributionResponse from(EmsActionContribution c) {
        return new DailyContributionResponse(c.getSourceSystem(), c.getSourceActionId(), c.getExecutionStatus(),
                c.getCompletedAt(), c.getActionScore(), c.getPillarCode(), c.getSourceEventId(), c.getSourceVersion());
    }
}
