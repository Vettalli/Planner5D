package org.example.framework.config;

import java.io.IOException;
import java.io.InputStream;
import java.time.Duration;
import java.util.Properties;

public final class Config {
    private static final Properties PROPS = load();

    private Config() {
    }

    private static Properties load() {
        Properties p = new Properties();
        try (InputStream in = Config.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in != null) {
                p.load(in);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read config.properties", e);
        }
        return p;
    }

    public static String get(String key) {
        String value = System.getProperty(key);
        if (value == null) {
            value = System.getenv(key.toUpperCase().replace('.', '_'));
        }
        if (value == null) {
            value = PROPS.getProperty(key);
        }
        if (value == null) {
            throw new IllegalStateException("Missing config key: " + key);
        }
        return value.trim();
    }

    public static String getOrNull(String key) {
        String value = System.getProperty(key);
        if (value == null) {
            value = System.getenv(key.toUpperCase().replace('.', '_'));
        }
        if (value == null) {
            value = PROPS.getProperty(key);
        }
        return value == null || value.isBlank() ? null : value.trim();
    }

    public static int getInt(String key) {
        return Integer.parseInt(get(key));
    }

    public static boolean getBoolean(String key) {
        return Boolean.parseBoolean(get(key));
    }

    public static String browser() {
        return get("browser");
    }

    public static boolean headless() {
        return getBoolean("headless");
    }

    public static int slowMo() {
        return getInt("slow.mo");
    }

    public static int viewportWidth() {
        return getInt("viewport.width");
    }

    public static int viewportHeight() {
        return getInt("viewport.height");
    }

    public static int timeoutMs() {
        return getInt("timeout.ms");
    }

    public static Duration mailCodeTimeout() {
        return Duration.ofMillis(getInt("mail.code.timeout.ms"));
    }

    public static Duration resendCodeCooldown() {
        return Duration.ofMillis(getInt("resend.code.cooldown.ms"));
    }

    public static Duration paywallTimeout() {
        return Duration.ofMillis(getInt("paywall.timeout.ms"));
    }

    public static Duration projectSaveDelay() {
        return Duration.ofMillis(getInt("project.save.delay.ms"));
    }

    public static String uiBaseUrl() {
        return get("ui.base.url");
    }

    public static String apiBaseUrl() {
        return get("api.base.url");
    }
}
