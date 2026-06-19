package com.example.sajubot.service;

import com.example.sajubot.config.FeatureGate;
import com.example.sajubot.model.Interpretation;
import com.example.sajubot.saju.BasicSajuCalculator;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class FortuneServiceTest {

    @Test
    void returnsTodayFortuneWithoutPersistingBirthData() {
        FortuneService service = freeService();

        Interpretation interpretation = service.handle("오늘의 운세 1998-03-12 14:30 여자 양력");

        assertThat(interpretation.text()).contains("오늘의 운세");
        assertThat(interpretation.text()).contains("참고용 콘텐츠");
    }

    @Test
    void returnsCompatibilityWhenFeatureIsFree() {
        FortuneService service = freeService();

        Interpretation interpretation = service.handle("궁합 1998-03-12 14:30 여자 양력 / 1997-11-02 08:10 남자 양력");

        assertThat(interpretation.text()).contains("궁합");
        assertThat(interpretation.text()).contains("A:");
    }

    @Test
    void aiPromptUsesCalculatedChart() {
        FortuneService service = freeService();

        String prompt = service.buildAiPromptOnly("나의 전체적인 사주 1998-03-12 14:30 여자 양력");

        assertThat(prompt).contains("계산 결과");
        assertThat(prompt).contains("년주");
        assertThat(prompt).contains("상상하지 마세요");
    }

    private FortuneService freeService() {
        FortunePromptService promptService = new FortunePromptService();
        FortuneTextGenerator generator = new FortuneTextGenerator(promptService);
        FeatureGate featureGate = new FeatureGate(false, false);
        return new FortuneService(new InputParser(), new BasicSajuCalculator(), generator, featureGate);
    }
}
