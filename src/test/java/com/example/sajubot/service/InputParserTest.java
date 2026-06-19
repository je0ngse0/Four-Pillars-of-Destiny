package com.example.sajubot.service;

import com.example.sajubot.model.CalendarType;
import com.example.sajubot.model.FeatureType;
import com.example.sajubot.model.Gender;
import com.example.sajubot.model.ParsedInput;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

import static org.assertj.core.api.Assertions.assertThat;

class InputParserTest {

    private final InputParser parser = new InputParser(Clock.fixed(
            Instant.parse("2026-06-19T00:00:00Z"),
            ZoneId.of("Asia/Seoul")
    ));

    @Test
    void parsesIsoDateTimeGenderAndCalendar() {
        ParsedInput parsed = parser.parse("오늘의 운세 1998-03-12 14:30 여자 양력");

        assertThat(parsed.featureType()).isEqualTo(FeatureType.TODAY);
        assertThat(parsed.profiles()).hasSize(1);
        assertThat(parsed.primaryProfile().birthDate()).hasToString("1998-03-12");
        assertThat(parsed.primaryProfile().birthTime()).hasToString("14:30");
        assertThat(parsed.primaryProfile().gender()).isEqualTo(Gender.FEMALE);
        assertThat(parsed.primaryProfile().calendarType()).isEqualTo(CalendarType.SOLAR);
    }

    @Test
    void parsesKoreanDateAndAfternoonTime() {
        ParsedInput parsed = parser.parse("1998년 3월 12일 오후 2시 30분 남자");

        assertThat(parsed.featureType()).isEqualTo(FeatureType.OVERALL);
        assertThat(parsed.primaryProfile().birthDate()).hasToString("1998-03-12");
        assertThat(parsed.primaryProfile().birthTime()).hasToString("14:30");
        assertThat(parsed.primaryProfile().gender()).isEqualTo(Gender.MALE);
    }

    @Test
    void handlesUnknownTime() {
        ParsedInput parsed = parser.parse("1998-03-12 시간 모름 여자");

        assertThat(parsed.primaryProfile().timeUnknown()).isTrue();
        assertThat(parsed.primaryProfile().birthTime()).isNull();
    }

    @Test
    void defaultsMissingCalendarToSolarWithWarning() {
        ParsedInput parsed = parser.parse("1998-03-12 14:30 여자");

        assertThat(parsed.primaryProfile().calendarType()).isEqualTo(CalendarType.SOLAR);
        assertThat(parsed.warnings()).anyMatch(warning -> warning.contains("양력으로 처리"));
    }

    @Test
    void rejectsInvalidDate() {
        ParsedInput parsed = parser.parse("1998-02-31 14:30 여자 양력");

        assertThat(parsed.profiles()).isEmpty();
        assertThat(parsed.warnings()).anyMatch(warning -> warning.contains("생년월일"));
    }

    @Test
    void rejectsFutureDate() {
        ParsedInput parsed = parser.parse("2099-01-01 14:30 여자 양력");

        assertThat(parsed.profiles()).isEmpty();
        assertThat(parsed.warnings()).anyMatch(warning -> warning.contains("미래"));
    }

    @Test
    void parsesCompatibilityProfiles() {
        ParsedInput parsed = parser.parse("궁합 1998-03-12 14:30 여자 양력 / 1997-11-02 08:10 남자 양력");

        assertThat(parsed.featureType()).isEqualTo(FeatureType.COMPATIBILITY);
        assertThat(parsed.profiles()).hasSize(2);
    }
}
