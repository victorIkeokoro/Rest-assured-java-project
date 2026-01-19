package com.apitesting.framework.http;

import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.filter.FilterableRequestSpecification;
import io.restassured.filter.FilterableResponseSpecification;
import io.restassured.response.Response;

/** Captures request/response for later reporting (kept per thread). */
public final class RequestResponseCaptureFilter implements Filter {
    @Override
    public Response filter(FilterableRequestSpecification requestSpec,
                           FilterableResponseSpecification responseSpec,
                           FilterContext ctx) {
        Response response = ctx.next(requestSpec, responseSpec);
        RequestResponseStore.set(new CapturedExchange(
                requestSpec.getMethod(),
                requestSpec.getURI(),
                safeString(requestSpec.getBody()),
                response.statusCode(),
                safeString(response.asString())
        ));
        return response;
    }

    private static String safeString(Object o) {
        return o == null ? "" : String.valueOf(o);
    }
}
