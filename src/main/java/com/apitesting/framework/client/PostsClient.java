package com.apitesting.framework.client;

import com.apitesting.framework.domain.post.CreatePostRequest;
import com.apitesting.framework.domain.post.Post;
import com.apitesting.framework.http.RestAssuredClient;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.response.Response;

import java.util.List;

public final class PostsClient {
    private final RestAssuredClient http;

    PostsClient(RestAssuredClient http) {
        this.http = http;
    }

    public Response createInSpaceRaw(String spaceId, CreatePostRequest request) {
        return http.post("/api/v1/spaces/" + spaceId + "/posts", request);
    }

    public Post createInSpace(String spaceId, CreatePostRequest request) {
        Response r = createInSpaceRaw(spaceId, request);
        http.expect(r, 201);
        r.then().body(JsonSchemaValidator.matchesJsonSchemaInClasspath("schemas/posts/post.json"));
        return r.as(Post.class);
    }

    public List<Post> listForSpace(String spaceId) {
        Response r = http.get("/api/v1/spaces/" + spaceId + "/posts");
        http.expect(r, 200);
        r.then().body(JsonSchemaValidator.matchesJsonSchemaInClasspath("schemas/posts/post_list.json"));
        return r.jsonPath().getList("$", Post.class);
    }

    public Post get(String postId) {
        Response r = http.get("/api/v1/posts/" + postId);
        http.expect(r, 200);
        r.then().body(JsonSchemaValidator.matchesJsonSchemaInClasspath("schemas/posts/post.json"));
        return r.as(Post.class);
    }
}
