package com.example.sajubot.service;

import com.example.sajubot.config.FeatureGate;
import com.example.sajubot.model.BirthProfile;
import com.example.sajubot.model.FeatureType;
import com.example.sajubot.model.Interpretation;
import com.example.sajubot.model.ParsedInput;
import com.example.sajubot.model.SajuChart;
import com.example.sajubot.saju.SajuCalculator;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FortuneService {

    private final InputParser inputParser;
    private final SajuCalculator sajuCalculator;
    private final FortuneTextGenerator textGenerator;
    private final FeatureGate featureGate;

    public FortuneService(
            InputParser inputParser,
            SajuCalculator sajuCalculator,
            FortuneTextGenerator textGenerator,
            FeatureGate featureGate
    ) {
        this.inputParser = inputParser;
        this.sajuCalculator = sajuCalculator;
        this.textGenerator = textGenerator;
        this.featureGate = featureGate;
    }

    public Interpretation handle(String userText) {
        ParsedInput parsedInput = inputParser.parse(userText);
        FeatureType featureType = parsedInput.featureType();

        if (featureGate.requiresPayment(featureType)) {
            return new Interpretation(featureType, "%s은 현재 유료 기능으로 준비 중이에요. 지금은 무료 기능인 오늘의 운세, 이달의 운세, 전체 사주를 이용해 주세요.".formatted(featureType.label()));
        }

        List<SajuChart> charts = parsedInput.profiles().stream()
                .map(sajuCalculator::calculate)
                .toList();
        String text = textGenerator.generate(featureType, charts, parsedInput.warnings());
        return new Interpretation(featureType, text);
    }

    public String buildAiPromptOnly(String userText) {
        ParsedInput parsedInput = inputParser.parse(userText);
        List<SajuChart> charts = parsedInput.profiles().stream()
                .map(sajuCalculator::calculate)
                .toList();
        return textGenerator.buildAiPrompt(parsedInput.featureType(), charts);
    }
}
