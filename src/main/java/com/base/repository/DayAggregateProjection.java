package com.base.repository;

import java.math.BigDecimal;
import java.util.UUID;

public interface DayAggregateProjection {
    UUID getDayEntryId();
    Long getCompletedActionCount();
    BigDecimal getScoredActionTotal();
}
