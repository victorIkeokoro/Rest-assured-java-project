package com.apitesting.framework.http;

import com.apitesting.framework.config.RuntimeConfig;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.LogConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

import java.util.UUID;

public final class RequestSpecFactory {
    private final RuntimeConfig config;

    public RequestSpecFactory(RuntimeConfig config) {
        this.config = config;
    }

    public RequestSpecification baseSpec() {
        RestAssuredConfig raConfig = RestAssured.config()
                .logConfig(LogConfig.logConfig().blacklistHeader("Authorization"))
                .httpClient(HttpClientConfig.httpClientConfig()
                        .setParam("http.connection.timeout", (int) config.connectTimeout().toMillis())
                        .setParam("http.socket.timeout", (int) config.socketTimeout().toMillis())
                        .setParam("http.connection-manager.timeout", (int) config.connectTimeout().toMillis()));

        RequestSpecBuilder b = new RequestSpecBuilder()
                .setBaseUri(config.baseUrl())
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .setConfig(raConfig)
                .addHeader("X-Correlation-Id", UUID.randomUUID().toString())
                .addFilter(new RequestResponseCaptureFilter());

        String token = config.apiToken();
        if (token != null && !(token = token.trim()).isEmpty()) {
            b.addHeader("Authorization", "Bearer " + token);
        }

        return b.build();
    }
}
