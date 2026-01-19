package com.apitesting.framework.http;

/** Thread-confined storage for the last HTTP exchange, used for attaching artifacts on test failure. */
public final class RequestResponseStore {
    private RequestResponseStore() {}

    private static final ThreadLocal<CapturedExchange> LAST = new ThreadLocal<>();

    public static void set(CapturedExchange exchange) {
        LAST.set(exchange);
    }

    public static CapturedExchange get() {
        return LAST.get();
    }

    public static void clear() {
        LAST.remove();
    }
}
