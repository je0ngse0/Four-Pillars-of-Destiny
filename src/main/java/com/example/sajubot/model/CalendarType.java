package com.example.sajubot.model;

public enum CalendarType {
    SOLAR("양력"),
    LUNAR("음력");

    private final String label;

    CalendarType(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
