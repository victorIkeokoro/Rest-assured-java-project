package com.apitesting.framework.config;

import java.time.Duration;
import java.util.Objects;

/** Immutable runtime configuration for the API test framework. */
public final class RuntimeConfig {
    private final String environment;
    private final String baseUrl;
    private final String apiToken;
    private final Duration connectTimeout;
    private final Duration socketTimeout;
    private final int maxRetries;

    private RuntimeConfig(Builder b) {
        this.environment = Objects.requireNonNull(b.environment, "environment");
        this.baseUrl = Objects.requireNonNull(b.baseUrl, "baseUrl");
        this.apiToken = b.apiToken;
        this.connectTimeout = Objects.requireNonNull(b.connectTimeout, "connectTimeout");
        this.socketTimeout = Objects.requireNonNull(b.socketTimeout, "socketTimeout");
        this.maxRetries = b.maxRetries;
    }

    public String environment() {
        return environment;
    }

    public String baseUrl() {
        return baseUrl;
    }

    public String apiToken() {
        return apiToken;
    }

    public Duration connectTimeout() {
        return connectTimeout;
    }

    public Duration socketTimeout() {
        return socketTimeout;
    }

    public int maxRetries() {
        return maxRetries;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private String environment = "local";
        private String baseUrl;
        private String apiToken;
        private Duration connectTimeout = Duration.ofSeconds(5);
        private Duration socketTimeout = Duration.ofSeconds(20);
        private int maxRetries = 1;

        public Builder environment(String environment) {
            this.environment = environment;
            return this;
        }

        public Builder baseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
            return this;
        }

        public Builder apiToken(String apiToken) {
            this.apiToken = apiToken;
            return this;
        }

        public Builder connectTimeout(Duration connectTimeout) {
            this.connectTimeout = connectTimeout;
            return this;
        }

        public Builder socketTimeout(Duration socketTimeout) {
            this.socketTimeout = socketTimeout;
            return this;
        }

        public Builder maxRetries(int maxRetries) {
            this.maxRetries = maxRetries;
            return this;
        }

        public RuntimeConfig build() {
            return new RuntimeConfig(this);
        }
    }
}
