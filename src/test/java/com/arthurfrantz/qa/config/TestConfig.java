package com.arthurfrantz.qa.config;

public final class TestConfig {

    private static final String DEFAULT_BASE_URL = "https://ecommerce-controle-estoque.vercel.app";
    private static final String DEFAULT_TENANT_SLUG = "loja-modelo";
    private static final String DEFAULT_BROWSER = "chrome";
    private static final int DEFAULT_TIMEOUT_SECONDS = 15;

    private TestConfig() {
    }

    public static String baseUrl() {
        String raw = readSetting("baseUrl", "BASE_URL", DEFAULT_BASE_URL);
        return raw.endsWith("/") ? raw.substring(0, raw.length() - 1) : raw;
    }

    public static String tenantSlug() {
        return readSetting("tenantSlug", "TENANT_SLUG", DEFAULT_TENANT_SLUG);
    }

    public static String storefrontUrl() {
        return baseUrl() + "/loja/" + tenantSlug();
    }

    public static String browser() {
        return readSetting("browser", "BROWSER", DEFAULT_BROWSER).toLowerCase();
    }

    public static boolean isHeadless() {
        return Boolean.parseBoolean(readSetting("headless", "HEADLESS", "true"));
    }

    public static int timeoutSeconds() {
        String value = readSetting("timeoutSeconds", "TIMEOUT_SECONDS", String.valueOf(DEFAULT_TIMEOUT_SECONDS));
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ignored) {
            return DEFAULT_TIMEOUT_SECONDS;
        }
    }

    private static String readSetting(String sysProp, String envVar, String defaultValue) {
        String fromProp = System.getProperty(sysProp);
        if (fromProp != null && !fromProp.isBlank()) {
            return fromProp.trim();
        }
        String fromEnv = System.getenv(envVar);
        if (fromEnv != null && !fromEnv.isBlank()) {
            return fromEnv.trim();
        }
        return defaultValue;
    }
}
