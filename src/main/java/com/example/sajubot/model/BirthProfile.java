package com.example.sajubot.model;

import java.time.LocalDate;
import java.time.LocalTime;

public record BirthProfile(
        LocalDate birthDate,
        LocalTime birthTime,
        boolean timeUnknown,
        Gender gender,
        CalendarType calendarType
) {
    public String summary() {
        String timeText = timeUnknown || birthTime == null ? "시간 모름" : birthTime.toString();
        return "%s %s %s %s".formatted(birthDate, timeText, gender.label(), calendarType.label());
    }
}
