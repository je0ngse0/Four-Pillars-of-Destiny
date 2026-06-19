package com.example.sajubot.service;

import com.example.sajubot.model.FeatureType;
import com.example.sajubot.model.SajuChart;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
public class FortunePromptService {

    public String buildPrompt(FeatureType featureType, List<SajuChart> charts) {
        String chartBlock = charts.stream()
                .map(SajuChart::compactSummary)
                .reduce("", (left, right) -> left + "\n" + right);
        return """
                당신은 한국어 사주 콘텐츠 작가입니다.
                아래 계산 결과만 근거로 삼고, 생년월일시에서 새로운 사주 정보를 상상하지 마세요.
                톤은 따뜻하고 현실적인 참고용 콘텐츠로 유지하세요.
                건강, 투자, 법률, 결혼 결정은 단정하지 마세요.

                기능: %s
                기준일: %s
                기준월: %s

                계산 결과:
                %s
                """.formatted(featureType.label(), LocalDate.now(), YearMonth.now(), chartBlock);
    }
}
