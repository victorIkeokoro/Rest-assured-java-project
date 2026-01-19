package com.apitesting.framework.http;

import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.time.Duration;
import java.util.function.Supplier;

import static io.restassured.RestAssured.given;

/**
 * Thin wrapper around RestAssured enforcing consistent behavior: retry, status verification, and failure ergonomics.
 */
public final class RestAssuredClient {
    private final Supplier<RequestSpecification> baseSpec;
    private final RetryPolicy retryPolicy;

    public RestAssuredClient(Supplier<RequestSpecification> baseSpec, RetryPolicy retryPolicy) {
        this.baseSpec = baseSpec;
        this.retryPolicy = retryPolicy;
    }

    public Response get(String path) {
        return execute(() -> given().spec(baseSpec.get()).get(path));
    }

    public Response post(String path, Object body) {
        return execute(() -> given().spec(baseSpec.get()).body(body).post(path));
    }

    public Response put(String path, Object body) {
        return execute(() -> given().spec(baseSpec.get()).body(body).put(path));
    }

    public Response delete(String path) {
        return execute(() -> given().spec(baseSpec.get()).delete(path));
    }

    public Response expect(Response response, int expectedStatus) {
        if (response.statusCode() != expectedStatus) {
            throw new ApiException("Unexpected status. expected=" + expectedStatus + " actual=" + response.statusCode(), response);
        }
        return response;
    }

    private Response execute(Supplier<Response> call) {
        int attempts = 0;
        int maxAttempts = 1 + retryPolicy.maxRetries();
        while (true) {
            attempts++;
            Response response = call.get();
            if (!shouldRetry(response) || attempts >= maxAttempts) {
                return response;
            }
            sleep(retryPolicy.backoff());
        }
    }

    private static boolean shouldRetry(Response response) {
        int code = response.statusCode();
        return code == 429 || code == 502 || code == 503 || code == 504;
    }

    private static void sleep(Duration d) {
        try {
            Thread.sleep(Math.max(0L, d.toMillis()));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
