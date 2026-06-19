package com.example.sajubot.saju;

import com.example.sajubot.model.BirthProfile;
import com.example.sajubot.model.CalendarType;
import com.example.sajubot.model.Gender;
import com.example.sajubot.model.SajuChart;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;

class BasicSajuCalculatorTest {

    private final BasicSajuCalculator calculator = new BasicSajuCalculator();

    @Test
    void calculatesPillarsAndElementBalance() {
        BirthProfile profile = new BirthProfile(
                LocalDate.of(1998, 3, 12),
                LocalTime.of(14, 30),
                false,
                Gender.FEMALE,
                CalendarType.SOLAR
        );

        SajuChart chart = calculator.calculate(profile);

        assertThat(chart.yearPillar()).hasSize(2);
        assertThat(chart.monthPillar()).hasSize(2);
        assertThat(chart.dayPillar()).hasSize(2);
        assertThat(chart.hourPillar()).hasSize(2);
        assertThat(chart.dayMaster()).hasSize(1);
        assertThat(chart.elementBalance().values()).allMatch(value -> value >= 0);
    }

    @Test
    void keepsHourPillarUnknownWhenBirthTimeIsUnknown() {
        BirthProfile profile = new BirthProfile(
                LocalDate.of(1998, 3, 12),
                null,
                true,
                Gender.FEMALE,
                CalendarType.SOLAR
        );

        SajuChart chart = calculator.calculate(profile);

        assertThat(chart.hourPillar()).isEqualTo("시주 미상");
    }
}
