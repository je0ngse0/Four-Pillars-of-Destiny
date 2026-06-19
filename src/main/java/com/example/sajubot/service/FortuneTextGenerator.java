package com.example.sajubot.service;

import com.example.sajubot.model.FeatureType;
import com.example.sajubot.model.SajuChart;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

@Service
public class FortuneTextGenerator {

    private static final String DISCLAIMER = "\n\n※ 이 결과는 재미와 자기이해를 위한 참고용 콘텐츠예요. 중요한 결정은 현실적인 정보와 전문가 조언을 함께 확인해 주세요.";

    private final FortunePromptService promptService;

    public FortuneTextGenerator(FortunePromptService promptService) {
        this.promptService = promptService;
    }

    public String generate(FeatureType featureType, List<SajuChart> charts, List<String> warnings) {
        if (charts.isEmpty()) {
            return "생년월일시를 읽지 못했어요.\n예: 1998-03-12 14:30 여자 양력";
        }

        String warningBlock = warnings.isEmpty() ? "" : "참고: " + String.join(" ", warnings) + "\n\n";
        String body = switch (featureType) {
            case TODAY -> today(charts.get(0));
            case MONTH -> month(charts.get(0));
            case OVERALL -> overall(charts.get(0));
            case COMPATIBILITY -> compatibility(charts);
            case FUTURE_SPOUSE -> futureSpouse(charts.get(0));
        };
        return warningBlock + body + DISCLAIMER;
    }

    public String buildAiPrompt(FeatureType featureType, List<SajuChart> charts) {
        return promptService.buildPrompt(featureType, charts);
    }

    private String today(SajuChart chart) {
        String strong = strongestElement(chart.elementBalance());
        String weak = weakestElement(chart.elementBalance());
        return """
                오늘의 운세

                %s 일간의 흐름은 오늘 '정리와 선택'에 잘 맞아요. 강한 %s 기운은 추진력을 주지만, 부족한 %s 기운은 놓친 디테일로 나타날 수 있어요.

                오늘은 새 일을 크게 벌이기보다 이미 잡고 있던 일을 하나씩 마무리하는 쪽이 좋아요. 대화에서는 빠른 결론보다 상대가 원하는 포인트를 먼저 확인하면 흐름이 부드러워집니다.
                """.formatted(chart.dayMaster(), strong, weak);
    }

    private String month(SajuChart chart) {
        String strong = strongestElement(chart.elementBalance());
        return """
                이달의 운세

                %s 기준으로 보면 %s은 관계와 루틴을 다시 조정하기 좋은 달이에요. %s 기운이 비교적 두드러져서 결정력은 생기지만, 같은 방식만 반복하면 피로감도 같이 쌓일 수 있어요.

                이번 달에는 돈, 일, 관계 중 하나를 정해 기준을 단순하게 만드는 것이 좋아요. 운을 끌어올리는 키워드는 '작게 시작해서 꾸준히 확인하기'입니다.
                """.formatted(chart.dayMaster(), YearMonth.now(), strong);
    }

    private String overall(SajuChart chart) {
        String strong = strongestElement(chart.elementBalance());
        String weak = weakestElement(chart.elementBalance());
        return """
                나의 전체적인 사주

                원국 요약
                %s

                당신의 중심은 %s 일간이고, 오행에서는 %s 기운이 비교적 강하게 보입니다. 이 조합은 한 번 방향을 잡으면 밀고 가는 힘으로 나타나기 쉬워요.

                반대로 %s 기운은 의식적으로 보완하면 좋아요. 일상에서는 기록, 휴식, 사람과의 피드백처럼 부족한 감각을 현실적인 습관으로 채우는 방식이 잘 맞습니다.
                """.formatted(chart.compactSummary(), chart.dayMaster(), strong, weak);
    }

    private String compatibility(List<SajuChart> charts) {
        if (charts.size() < 2) {
            return "궁합은 두 사람의 정보가 필요해요.\n예: 궁합 1998-03-12 14:30 여자 양력 / 1997-11-02 08:10 남자 양력";
        }
        SajuChart first = charts.get(0);
        SajuChart second = charts.get(1);
        int overlap = sharedElementScore(first.elementBalance(), second.elementBalance());
        String tone = overlap >= 5 ? "서로 익숙하게 맞물리는 편" : "서로 다른 리듬을 조율할수록 좋아지는 편";
        return """
                궁합

                A: %s 일간 / B: %s 일간

                두 사람은 %s이에요. 같은 오행이 겹치는 지점은 공감대로 작동하고, 차이가 큰 지점은 처음에는 매력으로 보이다가 생활 방식 차이로 느껴질 수 있습니다.

                관계를 좋게 쓰는 포인트는 역할을 빨리 고정하지 않는 거예요. 한 사람만 맞추는 관계보다, 서로의 속도와 표현 방식을 번갈아 존중할 때 궁합의 장점이 살아납니다.
                """.formatted(first.dayMaster(), second.dayMaster(), tone);
    }

    private String futureSpouse(SajuChart chart) {
        String weak = weakestElement(chart.elementBalance());
        return """
                내 미래의 배우자

                %s 일간 기준으로 보면, 당신에게 오래 맞는 인연은 부족한 %s 기운을 자연스럽게 보완해 주는 사람으로 그려볼 수 있어요.

                화려한 첫인상보다 생활의 리듬, 말의 책임감, 갈등 후 회복 방식이 더 중요합니다. 미래 배우자상은 '나를 바꾸려는 사람'보다 '내가 안정적으로 나다울 수 있게 하는 사람'에 가깝습니다.
                """.formatted(chart.dayMaster(), weak);
    }

    private String strongestElement(Map<String, Integer> balance) {
        return balance.entrySet().stream()
                .max(Comparator.comparingInt(Map.Entry::getValue))
                .map(Map.Entry::getKey)
                .orElse("미상");
    }

    private String weakestElement(Map<String, Integer> balance) {
        return balance.entrySet().stream()
                .min(Comparator.comparingInt(Map.Entry::getValue))
                .map(Map.Entry::getKey)
                .orElse("미상");
    }

    private int sharedElementScore(Map<String, Integer> first, Map<String, Integer> second) {
        return first.keySet().stream()
                .mapToInt(key -> Math.min(first.getOrDefault(key, 0), second.getOrDefault(key, 0)))
                .sum();
    }
}
