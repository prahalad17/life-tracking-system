package com.base.dto.request;

import com.base.enums.PillarMetricDataType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record PillarMetricRequest(@NotBlank @Size(max = 120) String name,
                                  @Size(max = 1000) String description,
                                  @Size(max = 40) String unit,
                                  @NotNull PillarMetricDataType dataType,
                                  @NotNull @PositiveOrZero Integer displayOrder,
                                  @NotNull Boolean active,
                                  @PositiveOrZero Long version) { }
