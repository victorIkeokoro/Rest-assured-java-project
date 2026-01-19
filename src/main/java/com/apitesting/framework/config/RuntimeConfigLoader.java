package com.apitesting.framework.config;

import java.io.IOException;
import java.io.InputStream;
import java.time.Duration;
import java.util.Properties;

/**
 * Configuration strategy:
 * 1) load classpath config/default.properties
 * 2) overlay classpath config/<env>.properties
 * 3) overlay System properties (-Dframework.*)
 * 4) overlay environment variables (FRAMEWORK_*)
 */
public final class RuntimeConfigLoader {
    private RuntimeConfigLoader() {}

    public static RuntimeConfig load() {
        String env = firstNonBlank(
                System.getProperty("framework.env"),
                System.getenv("FRAMEWORK_ENV"),
                "local"
        );

        Properties props = new Properties();
        loadClasspath(props, "config/default.properties");
        loadClasspath(props, "config/" + env + ".properties");

        String baseUrl = firstNonBlank(
                System.getProperty("framework.baseUrl"),
                System.getenv("FRAMEWORK_BASE_URL"),
                props.getProperty("framework.baseUrl")
        );

        String token = firstNonBlank(
                System.getProperty("framework.apiToken"),
                System.getenv("FRAMEWORK_API_TOKEN"),
                props.getProperty("framework.apiToken")
        );

        Duration connectTimeout = Duration.ofMillis(longProp(
                "framework.connectTimeoutMs",
                props.getProperty("framework.connectTimeoutMs"),
                5000
        ));

        Duration socketTimeout = Duration.ofMillis(longProp(
                "framework.socketTimeoutMs",
                props.getProperty("framework.socketTimeoutMs"),
                20000
        ));

        int maxRetries = (int) longProp(
                "framework.maxRetries",
                props.getProperty("framework.maxRetries"),
                1
        );

        if (isBlank(baseUrl)) {
            throw new IllegalStateException("Missing framework.baseUrl (provide via config, -Dframework.baseUrl, or FRAMEWORK_BASE_URL)");
        }

        return RuntimeConfig.builder()
                .environment(env)
                .baseUrl(baseUrl)
                .apiToken(isBlank(token) ? null : token)
                .connectTimeout(connectTimeout)
                .socketTimeout(socketTimeout)
                .maxRetries(maxRetries)
                .build();
    }

    private static void loadClasspath(Properties props, String resourcePath) {
        try (InputStream is = RuntimeConfigLoader.class.getClassLoader().getResourceAsStream(resourcePath)) {
            if (is != null) {
                props.load(is);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load config resource: " + resourcePath, e);
        }
    }

    private static long longProp(String sysKey, String fallback, long defaultValue) {
        String raw = firstNonBlank(System.getProperty(sysKey), System.getenv(envKey(sysKey)), fallback);
        if (isBlank(raw)) {
            return defaultValue;
        }
        try {
            return Long.parseLong(raw.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid numeric value for " + sysKey + ": " + raw, e);
        }
    }

    private static String envKey(String sysKey) {
        // framework.socketTimeoutMs -> FRAMEWORK_SOCKET_TIMEOUT_MS
        String key = sysKey.replace("framework.", "");
        return "FRAMEWORK_" + toSnakeUpper(key);
    }

    private static String toSnakeUpper(String key) {
        StringBuilder out = new StringBuilder(key.length() + 8);
        for (int i = 0; i < key.length(); i++) {
            char c = key.charAt(i);
            if (Character.isUpperCase(c) && i > 0) {
                char prev = key.charAt(i - 1);
                if (Character.isLowerCase(prev) || Character.isDigit(prev)) {
                    out.append('_');
                }
            }
            out.append(Character.toUpperCase(c));
        }
        return out.toString().replace(".", "_");
    }

    private static String firstNonBlank(String... values) {
        if (values == null) return null;
        for (String v : values) {
            if (!isBlank(v)) return v;
        }
        return null;
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
