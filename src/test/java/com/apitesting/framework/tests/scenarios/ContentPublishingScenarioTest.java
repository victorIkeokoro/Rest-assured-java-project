package com.apitesting.framework.tests.scenarios;

import com.apitesting.framework.client.PlatformApi;
import com.apitesting.framework.config.RuntimeConfigLoader;
import com.apitesting.framework.domain.ErrorResponse;
import com.apitesting.framework.domain.member.CreateMemberRequest;
import com.apitesting.framework.domain.member.Member;
import com.apitesting.framework.domain.post.CreatePostRequest;
import com.apitesting.framework.domain.post.Post;
import com.apitesting.framework.domain.space.CreateSpaceRequest;
import com.apitesting.framework.domain.space.Space;
import com.apitesting.framework.domain.space.SpaceVisibility;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.response.Response;
import org.assertj.core.api.Assertions;
import org.testng.annotations.Test;

import java.util.List;

public class ContentPublishingScenarioTest {

    @Test
    public void memberCanPublishPostIntoSpace() {
        PlatformApi api = new PlatformApi(RuntimeConfigLoader.load());

        Member author = api.members().create(CreateMemberRequest.builder()
                .name("Linus")
                .email("linus@example.com")
                .build());

        Space space = api.spaces().create(CreateSpaceRequest.builder()
                .name("Engineering")
                .visibility(SpaceVisibility.PRIVATE)
                .build());

        Post post = api.posts().createInSpace(space.getId(), CreatePostRequest.builder()
                .authorMemberId(author.getId())
                .title("Release Notes")
                .body("We shipped a new version.")
                .build());

        Assertions.assertThat(post.getSpaceId()).isEqualTo(space.getId());
        Assertions.assertThat(post.getAuthorMemberId()).isEqualTo(author.getId());

        List<Post> posts = api.posts().listForSpace(space.getId());
        Assertions.assertThat(posts).extracting(Post::getId).contains(post.getId());

        Post fetched = api.posts().get(post.getId());
        Assertions.assertThat(fetched.getTitle()).isEqualTo("Release Notes");
    }

    @Test
    public void createPost_relationshipError_unknownAuthor() {
        PlatformApi api = new PlatformApi(RuntimeConfigLoader.load());
        Space space = api.spaces().create(CreateSpaceRequest.builder()
                .name("General")
                .visibility(SpaceVisibility.PUBLIC)
                .build());

        Response r = api.posts().createInSpaceRaw(space.getId(), CreatePostRequest.builder()
                .authorMemberId("does-not-exist")
                .title("Hello")
                .body("World")
                .build());

        Assertions.assertThat(r.statusCode()).isEqualTo(400);
        r.then().body(JsonSchemaValidator.matchesJsonSchemaInClasspath("schemas/error.json"));
        ErrorResponse er = r.as(ErrorResponse.class);
        Assertions.assertThat(er.getError().getCode()).isEqualTo("RELATIONSHIP_ERROR");
    }
}
