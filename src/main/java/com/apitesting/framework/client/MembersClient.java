package com.apitesting.framework.client;

import com.apitesting.framework.domain.member.CreateMemberRequest;
import com.apitesting.framework.domain.member.Member;
import com.apitesting.framework.domain.member.UpdateMemberRequest;
import com.apitesting.framework.http.RestAssuredClient;
import io.restassured.response.Response;
import io.restassured.module.jsv.JsonSchemaValidator;

import java.util.List;

public final class MembersClient {
    private final RestAssuredClient http;

    MembersClient(RestAssuredClient http) {
        this.http = http;
    }

    public Response createRaw(CreateMemberRequest request) {
        return http.post("/api/v1/members", request);
    }

    public Member create(CreateMemberRequest request) {
        Response r = createRaw(request);
        http.expect(r, 201);
        r.then().body(JsonSchemaValidator.matchesJsonSchemaInClasspath("schemas/members/member.json"));
        return r.as(Member.class);
    }

    public Response getRaw(String memberId) {
        return http.get("/api/v1/members/" + memberId);
    }

    public Member get(String memberId) {
        Response r = getRaw(memberId);
        http.expect(r, 200);
        r.then().body(JsonSchemaValidator.matchesJsonSchemaInClasspath("schemas/members/member.json"));
        return r.as(Member.class);
    }

    public List<Member> list() {
        Response r = http.get("/api/v1/members");
        http.expect(r, 200);
        r.then().body(JsonSchemaValidator.matchesJsonSchemaInClasspath("schemas/members/member_list.json"));
        return r.jsonPath().getList("$", Member.class);
    }

    public Member update(String memberId, UpdateMemberRequest request) {
        Response r = http.put("/api/v1/members/" + memberId, request);
        http.expect(r, 200);
        r.then().body(JsonSchemaValidator.matchesJsonSchemaInClasspath("schemas/members/member.json"));
        return r.as(Member.class);
    }

    public void delete(String memberId) {
        Response r = http.delete("/api/v1/members/" + memberId);
        http.expect(r, 204);
    }
}
