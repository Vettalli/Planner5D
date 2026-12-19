package org.example.framework.browser;

public enum BrowserType {
    CHROMIUM,
    CHROME,
    EDGE,
    FIREFOX;

    public static BrowserType from(String value) {
        if (value == null || value.isBlank()) {
            return CHROMIUM;
        }
        try {
            return BrowserType.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return CHROMIUM;
        }
    }

    public boolean isChromiumBased() {
        return this != FIREFOX;
    }
}
