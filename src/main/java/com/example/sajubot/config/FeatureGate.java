package com.example.sajubot.config;

import com.example.sajubot.model.FeatureType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class FeatureGate {

    private final boolean compatibilityPaid;
    private final boolean futureSpousePaid;

    public FeatureGate(
            @Value("${saju.features.compatibility-paid:false}") boolean compatibilityPaid,
            @Value("${saju.features.future-spouse-paid:false}") boolean futureSpousePaid
    ) {
        this.compatibilityPaid = compatibilityPaid;
        this.futureSpousePaid = futureSpousePaid;
    }

    public boolean requiresPayment(FeatureType featureType) {
        return switch (featureType) {
            case COMPATIBILITY -> compatibilityPaid;
            case FUTURE_SPOUSE -> futureSpousePaid;
            default -> false;
        };
    }
}
