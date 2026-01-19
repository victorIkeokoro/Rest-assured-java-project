package com.apitesting.framework.http;

import java.time.Duration;

public final class RetryPolicy {
    private final int maxRetries;
    private final Duration backoff;

    public RetryPolicy(int maxRetries, Duration backoff) {
        this.maxRetries = Math.max(0, maxRetries);
        this.backoff = backoff == null ? Duration.ZERO : backoff;
    }

    public int maxRetries() {
        return maxRetries;
    }

    public Duration backoff() {
        return backoff;
    }
}
