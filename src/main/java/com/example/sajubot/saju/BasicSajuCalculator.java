package com.example.sajubot.saju;

import com.example.sajubot.model.BirthProfile;
import com.example.sajubot.model.SajuChart;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class BasicSajuCalculator implements SajuCalculator {

    private static final String[] STEMS = {"갑", "을", "병", "정", "무", "기", "경", "신", "임", "계"};
    private static final String[] BRANCHES = {"자", "축", "인", "묘", "진", "사", "오", "미", "신", "유", "술", "해"};
    private static final Map<String, String> ELEMENTS = Map.ofEntries(
            Map.entry("갑", "목"), Map.entry("을", "목"), Map.entry("인", "목"), Map.entry("묘", "목"),
            Map.entry("병", "화"), Map.entry("정", "화"), Map.entry("사", "화"), Map.entry("오", "화"),
            Map.entry("무", "토"), Map.entry("기", "토"), Map.entry("진", "토"), Map.entry("술", "토"), Map.entry("축", "토"), Map.entry("미", "토"),
            Map.entry("경", "금"), Map.entry("신", "금"), Map.entry("유", "금"),
            Map.entry("임", "수"), Map.entry("계", "수"), Map.entry("자", "수"), Map.entry("해", "수")
    );

    @Override
    public SajuChart calculate(BirthProfile profile) {
        String yearPillar = pillar(profile.birthDate().getYear() - 4);
        String monthPillar = pillar((profile.birthDate().getYear() * 12) + profile.birthDate().getMonthValue() + 13);
        String dayPillar = pillar((int) ChronoUnit.DAYS.between(LocalDate.of(1900, 1, 31), profile.birthDate()));
        String hourPillar = profile.timeUnknown() ? "시주 미상" : hourPillar(profile.birthTime(), dayPillar.substring(0, 1));
        String dayMaster = dayPillar.substring(0, 1);
        String dayMasterElement = ELEMENTS.getOrDefault(dayMaster, "미상");

        Map<String, Integer> balance = new LinkedHashMap<>();
        balance.put("목", 0);
        balance.put("화", 0);
        balance.put("토", 0);
        balance.put("금", 0);
        balance.put("수", 0);
        addPillar(balance, yearPillar);
        addPillar(balance, monthPillar);
        addPillar(balance, dayPillar);
        if (!profile.timeUnknown()) {
            addPillar(balance, hourPillar);
        }

        return new SajuChart(profile, yearPillar, monthPillar, dayPillar, hourPillar, dayMaster, dayMasterElement, balance);
    }

    private String pillar(int index) {
        int normalized = Math.floorMod(index, 60);
        return STEMS[normalized % 10] + BRANCHES[normalized % 12];
    }

    private String hourPillar(LocalTime birthTime, String dayStem) {
        int branchIndex = Math.floorMod((birthTime.getHour() + 1) / 2, 12);
        int dayStemIndex = java.util.Arrays.asList(STEMS).indexOf(dayStem);
        int stemIndex = Math.floorMod((dayStemIndex % 5) * 2 + branchIndex, 10);
        return STEMS[stemIndex] + BRANCHES[branchIndex];
    }

    private void addPillar(Map<String, Integer> balance, String pillar) {
        for (int index = 0; index < pillar.length(); index++) {
            String element = ELEMENTS.get(String.valueOf(pillar.charAt(index)));
            if (element != null) {
                balance.computeIfPresent(element, (key, value) -> value + 1);
            }
        }
    }
}
