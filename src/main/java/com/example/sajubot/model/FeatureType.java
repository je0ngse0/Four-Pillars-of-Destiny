package com.example.sajubot.model;

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;

public enum FeatureType {
    TODAY("today", "오늘의 운세"),
    MONTH("month", "이달의 운세"),
    OVERALL("overall", "나의 전체적인 사주"),
    COMPATIBILITY("compatibility", "궁합"),
    FUTURE_SPOUSE("future_spouse", "내 미래의 배우자");

    private final String code;
    private final String label;

    FeatureType(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public String code() {
        return code;
    }

    public String label() {
        return label;
    }

    public static FeatureType fromText(String text) {
        return explicitFromText(text).orElse(OVERALL);
    }

    public static Optional<FeatureType> explicitFromText(String text) {
        String normalized = text == null ? "" : text.toLowerCase(Locale.ROOT);
        if (normalized.contains("궁합") || normalized.contains("compat")) {
            return Optional.of(COMPATIBILITY);
        }
        if (normalized.contains("배우자") || normalized.contains("spouse")) {
            return Optional.of(FUTURE_SPOUSE);
        }
        if (normalized.contains("이달") || normalized.contains("이번 달") || normalized.contains("month")) {
            return Optional.of(MONTH);
        }
        if (normalized.contains("전체") || normalized.contains("사주") || normalized.contains("overall")) {
            return Optional.of(OVERALL);
        }
        if (normalized.contains("오늘") || normalized.contains("today")) {
            return Optional.of(TODAY);
        }
        return Arrays.stream(values())
                .filter(feature -> normalized.contains(feature.code))
                .findFirst();
    }
}
