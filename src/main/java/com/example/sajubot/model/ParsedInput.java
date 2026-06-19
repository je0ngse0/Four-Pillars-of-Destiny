package com.example.sajubot.model;

import java.util.List;

public record ParsedInput(
        FeatureType featureType,
        List<BirthProfile> profiles,
        List<String> warnings
) {
    public BirthProfile primaryProfile() {
        return profiles.isEmpty() ? null : profiles.get(0);
    }
}
