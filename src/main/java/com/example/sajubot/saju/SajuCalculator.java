package com.example.sajubot.saju;

import com.example.sajubot.model.BirthProfile;
import com.example.sajubot.model.SajuChart;

public interface SajuCalculator {
    SajuChart calculate(BirthProfile profile);
}
