package com.apitesting.framework.http;

public final class CapturedExchange {
    public final String method;
    public final String uri;
    public final String requestBody;
    public final int statusCode;
    public final String responseBody;

    public CapturedExchange(String method, String uri, String requestBody, int statusCode, String responseBody) {
        this.method = method;
        this.uri = uri;
        this.requestBody = requestBody;
        this.statusCode = statusCode;
        this.responseBody = responseBody;
    }
}
