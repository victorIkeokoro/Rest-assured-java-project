package com.apitesting.framework.client;

import com.apitesting.framework.domain.space.CreateSpaceRequest;
import com.apitesting.framework.domain.space.Space;
import com.apitesting.framework.http.RestAssuredClient;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.response.Response;

import java.util.List;

public final class SpacesClient {
    private final RestAssuredClient http;

    SpacesClient(RestAssuredClient http) {
        this.http = http;
    }

    public Response createRaw(CreateSpaceRequest request) {
        return http.post("/api/v1/spaces", request);
    }

    public Space create(CreateSpaceRequest request) {
        Response r = createRaw(request);
        http.expect(r, 201);
        r.then().body(JsonSchemaValidator.matchesJsonSchemaInClasspath("schemas/spaces/space.json"));
        return r.as(Space.class);
    }

    public List<Space> list() {
        Response r = http.get("/api/v1/spaces");
        http.expect(r, 200);
        r.then().body(JsonSchemaValidator.matchesJsonSchemaInClasspath("schemas/spaces/space_list.json"));
        return r.jsonPath().getList("$", Space.class);
    }

    public Response getRaw(String spaceId) {
        return http.get("/api/v1/spaces/" + spaceId);
    }

    public Space get(String spaceId) {
        Response r = getRaw(spaceId);
        http.expect(r, 200);
        r.then().body(JsonSchemaValidator.matchesJsonSchemaInClasspath("schemas/spaces/space.json"));
        return r.as(Space.class);
    }
}
