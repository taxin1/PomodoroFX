package com.pomodorofx.model;

import java.time.Duration;

public enum TimerMode {
    FOCUS("Focus", Duration.ofMinutes(25), "focus"),
    SHORT_BREAK("Short Break", Duration.ofMinutes(5), "short-break"),
    LONG_BREAK("Long Break", Duration.ofMinutes(15), "long-break");

    private final String displayName;
    private final Duration defaultDuration;
    private final String cssClass;

    TimerMode(String displayName, Duration defaultDuration, String cssClass) {
        this.displayName = displayName;
        this.defaultDuration = defaultDuration;
        this.cssClass = cssClass;
    }

    public String getDisplayName() {
        return displayName;
    }

    public Duration getDefaultDuration() {
        return defaultDuration;
    }

    public String getCssClass() {
        return cssClass;
    }
}
