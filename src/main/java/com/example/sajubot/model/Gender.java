package com.example.sajubot.model;

public enum Gender {
    FEMALE("여자"),
    MALE("남자"),
    UNKNOWN("미상");

    private final String label;

    Gender(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
