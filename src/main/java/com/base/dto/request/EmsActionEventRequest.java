package com.base.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record EmsActionEventRequest(@NotBlank @Size(max = 100) String actionId,
                                    @NotNull UUID userId,
                                    @NotBlank @Size(max = 40) String status,
                                    Instant completedAt,
                                    @DecimalMin("-9999999999999999.99999999")
                                    @DecimalMax("9999999999999999.99999999") @Digits(integer = 16, fraction = 8) BigDecimal score,
                                    @Size(max = 50) String pillarCode,
                                    @Size(max = 150) String eventId,
                                    @PositiveOrZero Long sourceVersion,
                                    Instant sourceUpdatedAt) { }
