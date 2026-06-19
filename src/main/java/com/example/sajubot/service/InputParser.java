package com.example.sajubot.service;

import com.example.sajubot.model.BirthProfile;
import com.example.sajubot.model.CalendarType;
import com.example.sajubot.model.FeatureType;
import com.example.sajubot.model.Gender;
import com.example.sajubot.model.ParsedInput;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class InputParser {

    private static final Pattern ISO_DATE = Pattern.compile("(\\d{4})[-./](\\d{1,2})[-./](\\d{1,2})");
    private static final Pattern KOREAN_DATE = Pattern.compile("(\\d{4})\\s*년\\s*(\\d{1,2})\\s*월\\s*(\\d{1,2})\\s*일?");
    private static final Pattern CLOCK_TIME = Pattern.compile("(\\d{1,2})\\s*[:시]\\s*(\\d{1,2})?");
    private static final Pattern AM_PM = Pattern.compile("(오전|오후)\\s*(\\d{1,2})\\s*시\\s*(\\d{1,2})?\\s*분?");

    private final Clock clock;

    public InputParser() {
        this(Clock.systemDefaultZone());
    }

    InputParser(Clock clock) {
        this.clock = clock;
    }

    public ParsedInput parse(String userText) {
        String text = userText == null ? "" : userText.trim();
        FeatureType featureType = FeatureType.fromText(text);
        List<String> warnings = new ArrayList<>();
        List<BirthProfile> profiles = new ArrayList<>();

        if (featureType == FeatureType.COMPATIBILITY) {
            for (String segment : splitCompatibilityText(text)) {
                parseProfile(segment, warnings).ifPresent(profiles::add);
            }
        } else {
            parseProfile(text, warnings).ifPresent(profiles::add);
        }

        return new ParsedInput(featureType, profiles, warnings);
    }

    private List<String> splitCompatibilityText(String text) {
        String withoutMenu = text.replace("궁합", " ");
        String[] segments = withoutMenu.split("\\s*/\\s*|\\n+|\\s+상대\\s*[:：]?\\s*");
        List<String> result = new ArrayList<>();
        for (String segment : segments) {
            if (!segment.isBlank()) {
                result.add(segment.trim());
            }
        }
        return result;
    }

    private java.util.Optional<BirthProfile> parseProfile(String text, List<String> warnings) {
        LocalDate birthDate = parseDate(text);
        if (birthDate == null) {
            warnings.add("생년월일을 찾지 못했어요. 예: 1998-03-12 14:30 여자 양력");
            return java.util.Optional.empty();
        }
        if (birthDate.isAfter(LocalDate.now(clock))) {
            warnings.add("미래 생년월일은 사용할 수 없어요.");
            return java.util.Optional.empty();
        }

        boolean timeUnknown = containsTimeUnknown(text);
        LocalTime birthTime = timeUnknown ? null : parseTime(text);
        if (!timeUnknown && birthTime == null) {
            timeUnknown = true;
            warnings.add("태어난 시간이 없어 '시간 모름'으로 계산했어요.");
        }

        CalendarType calendarType = parseCalendarType(text);
        if (!text.contains("양력") && !text.contains("음력")) {
            warnings.add("양력/음력 표기가 없어 양력으로 처리했어요.");
        }
        if (calendarType == CalendarType.LUNAR) {
            warnings.add("MVP에서는 음력 날짜를 별도 변환 없이 입력값 기준으로 계산해요. 정확도를 높이려면 양력 변환 날짜를 입력해 주세요.");
        }

        return java.util.Optional.of(new BirthProfile(
                birthDate,
                birthTime,
                timeUnknown,
                parseGender(text),
                calendarType
        ));
    }

    private LocalDate parseDate(String text) {
        Matcher iso = ISO_DATE.matcher(text);
        if (iso.find()) {
            return safeDate(iso.group(1), iso.group(2), iso.group(3));
        }
        Matcher korean = KOREAN_DATE.matcher(text);
        if (korean.find()) {
            return safeDate(korean.group(1), korean.group(2), korean.group(3));
        }
        return null;
    }

    private LocalDate safeDate(String year, String month, String day) {
        try {
            return LocalDate.of(Integer.parseInt(year), Integer.parseInt(month), Integer.parseInt(day));
        } catch (DateTimeException | NumberFormatException ignored) {
            return null;
        }
    }

    private LocalTime parseTime(String text) {
        Matcher ampm = AM_PM.matcher(text);
        if (ampm.find()) {
            int hour = Integer.parseInt(ampm.group(2));
            int minute = ampm.group(3) == null ? 0 : Integer.parseInt(ampm.group(3));
            if ("오후".equals(ampm.group(1)) && hour < 12) {
                hour += 12;
            }
            if ("오전".equals(ampm.group(1)) && hour == 12) {
                hour = 0;
            }
            return safeTime(hour, minute);
        }

        Matcher time = CLOCK_TIME.matcher(text);
        while (time.find()) {
            int hour = Integer.parseInt(time.group(1));
            int minute = time.group(2) == null ? 0 : Integer.parseInt(time.group(2));
            LocalTime parsed = safeTime(hour, minute);
            if (parsed != null) {
                return parsed;
            }
        }
        return null;
    }

    private LocalTime safeTime(int hour, int minute) {
        try {
            return LocalTime.of(hour, minute);
        } catch (DateTimeException ignored) {
            return null;
        }
    }

    private boolean containsTimeUnknown(String text) {
        return text.contains("시간 모름") || text.contains("태어난 시간 모름") || text.contains("시 모름");
    }

    private Gender parseGender(String text) {
        String lower = text.toLowerCase(java.util.Locale.ROOT);
        if (text.contains("여자") || text.contains("여성") || lower.contains("female")) {
            return Gender.FEMALE;
        }
        if (text.contains("남자") || text.contains("남성") || lower.contains("male")) {
            return Gender.MALE;
        }
        return Gender.UNKNOWN;
    }

    private CalendarType parseCalendarType(String text) {
        return text.contains("음력") ? CalendarType.LUNAR : CalendarType.SOLAR;
    }
}
