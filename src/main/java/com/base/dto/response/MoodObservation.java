package com.base.dto.response;

import java.time.LocalDate;

public record MoodObservation(LocalDate entryDate, String moodCode) { }
