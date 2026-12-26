package com.base.controller;

import com.base.dto.request.DayEntryUpsertRequest;
import com.base.dto.response.DayEntryResponse;
import com.base.dto.response.MoodResponse;
import com.base.dto.response.DailyContributionResponse;
import com.base.service.impl.DayEntryService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class DayEntryController {
    private final DayEntryService days;
    public DayEntryController(DayEntryService days) { this.days = days; }

    @PutMapping("/days")
    public DayEntryResponse upsert(@Valid @RequestBody DayEntryUpsertRequest request) { return days.upsert(request); }

    @GetMapping("/days/{date}")
    public DayEntryResponse get(@PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) { return days.get(date); }

    @GetMapping("/days/{date}/action-contributions")
    public List<DailyContributionResponse> contributions(@PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return days.contributions(date);
    }

    @GetMapping("/days")
    public List<DayEntryResponse> range(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return days.range(from, to);
    }

    @GetMapping("/moods")
    public List<MoodResponse> moods() { return days.moods(); }
}
