package com.base.service.impl;

import com.base.dto.response.TimeZoneResponse;
import com.base.entity.UserPreferences;
import com.base.exception.ResourceNotFoundException;
import com.base.repository.UserPreferencesRepository;
import com.base.security.UserContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DateTimeException;
import java.time.ZoneId;

@Service
public class UserPreferencesService {
    private final UserPreferencesRepository preferences;
    private final UserContext users;

    public UserPreferencesService(UserPreferencesRepository preferences, UserContext users) {
        this.preferences = preferences;
        this.users = users;
    }

    @Transactional(readOnly = true)
    public TimeZoneResponse getTimeZone() {
        UserPreferences current = preferences.findByUserId(users.userId())
                .orElseThrow(() -> new ResourceNotFoundException("Time zone is not configured"));
        return TimeZoneResponse.of(ZoneId.of(current.getTimeZone()));
    }

    @Transactional
    public TimeZoneResponse setTimeZone(String value) {
        ZoneId zone;
        try {
            String requested = value.trim();
            if (!ZoneId.getAvailableZoneIds().contains(requested)) throw new DateTimeException("not an IANA zone");
            zone = ZoneId.of(requested);
        }
        catch (DateTimeException ex) { throw new IllegalArgumentException("timeZone must be a valid IANA time-zone ID"); }
        UserPreferences current = preferences.findByUserId(users.userId()).orElse(null);
        if (current == null) preferences.save(new UserPreferences(users.userId(), zone.getId()));
        else current.updateTimeZone(zone.getId());
        return TimeZoneResponse.of(zone);
    }

    @Transactional(readOnly = true)
    public ZoneId requireTimeZone(java.util.UUID userId) {
        UserPreferences current = preferences.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("The user's time zone must be configured before EMS activity is processed"));
        return ZoneId.of(current.getTimeZone());
    }
}
