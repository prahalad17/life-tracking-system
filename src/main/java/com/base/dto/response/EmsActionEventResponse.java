package com.base.dto.response;

import java.util.UUID;

public record EmsActionEventResponse(UUID contributionId, String actionId, boolean eligible, boolean applied) { }
