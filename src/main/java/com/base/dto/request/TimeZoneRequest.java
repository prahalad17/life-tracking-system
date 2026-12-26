package com.base.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TimeZoneRequest(@NotBlank @Size(max = 80) String timeZone) { }
