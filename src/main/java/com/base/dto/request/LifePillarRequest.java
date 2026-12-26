package com.base.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record LifePillarRequest(@NotBlank @Size(max = 50) String code,
                                @NotBlank @Size(max = 100) String name,
                                @Size(max = 1000) String description,
                                @Size(max = 120) String icon,
                                @NotNull @PositiveOrZero Integer displayOrder,
                                @NotNull Boolean active,
                                @PositiveOrZero Long version) { }
