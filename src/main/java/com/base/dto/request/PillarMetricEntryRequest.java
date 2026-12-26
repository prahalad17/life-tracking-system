package com.base.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;

public record PillarMetricEntryRequest(@NotNull @DecimalMin("-9999999999999999.99999999")
                                       @DecimalMax("9999999999999999.99999999") @Digits(integer = 16, fraction = 8) BigDecimal value,
                                       @NotNull Instant recordedAt,
                                       @Size(max = 2000) String notes,
                                       @PositiveOrZero Long version) { }
