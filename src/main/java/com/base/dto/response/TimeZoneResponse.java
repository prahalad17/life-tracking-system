package com.base.dto.response;

import java.time.ZoneId;

public record TimeZoneResponse(String timeZone) {
    public static TimeZoneResponse of(ZoneId zoneId) { return new TimeZoneResponse(zoneId.getId()); }
}
