package com.apitesting.framework.http;

import io.restassured.response.Response;

public final class ApiException extends RuntimeException {
    private final int statusCode;
    private final String responseBody;

    public ApiException(String message, Response response) {
        super(message);
        this.statusCode = response == null ? -1 : response.statusCode();
        this.responseBody = response == null ? null : safeBody(response);
    }

    public int statusCode() {
        return statusCode;
    }

    public String responseBody() {
        return responseBody;
    }

    private static String safeBody(Response response) {
        try {
            return response.asString();
        } catch (Exception e) {
            return "<unavailable>";
        }
    }
}
