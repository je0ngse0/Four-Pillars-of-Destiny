package com.example.sajubot.model;

import java.util.Map;

public record SajuChart(
        BirthProfile profile,
        String yearPillar,
        String monthPillar,
        String dayPillar,
        String hourPillar,
        String dayMaster,
        String dayMasterElement,
        Map<String, Integer> elementBalance
) {
    public String compactSummary() {
        return """
                입력: %s
                년주: %s / 월주: %s / 일주: %s / 시주: %s
                일간: %s(%s)
                오행 분포: 목 %d, 화 %d, 토 %d, 금 %d, 수 %d
                """.formatted(
                profile.summary(),
                yearPillar,
                monthPillar,
                dayPillar,
                hourPillar,
                dayMaster,
                dayMasterElement,
                elementBalance.getOrDefault("목", 0),
                elementBalance.getOrDefault("화", 0),
                elementBalance.getOrDefault("토", 0),
                elementBalance.getOrDefault("금", 0),
                elementBalance.getOrDefault("수", 0)
        );
    }
}
