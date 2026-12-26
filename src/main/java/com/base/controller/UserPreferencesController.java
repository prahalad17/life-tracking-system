package com.base.controller;

import com.base.dto.request.TimeZoneRequest;
import com.base.dto.response.TimeZoneResponse;
import com.base.service.impl.UserPreferencesService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/preferences/time-zone")
public class UserPreferencesController {
    private final UserPreferencesService preferences;
    public UserPreferencesController(UserPreferencesService preferences) { this.preferences = preferences; }

    @GetMapping
    public TimeZoneResponse get() { return preferences.getTimeZone(); }

    @PutMapping
    public TimeZoneResponse set(@Valid @RequestBody TimeZoneRequest request) { return preferences.setTimeZone(request.timeZone()); }
}
