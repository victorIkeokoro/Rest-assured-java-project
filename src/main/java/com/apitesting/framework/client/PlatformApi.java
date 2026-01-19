package com.apitesting.framework.client;

import com.apitesting.framework.config.RuntimeConfig;
import com.apitesting.framework.http.RequestSpecFactory;
import com.apitesting.framework.http.RestAssuredClient;
import com.apitesting.framework.http.RetryPolicy;

import java.time.Duration;

public final class PlatformApi {
    private final MembersClient members;
    private final SpacesClient spaces;
    private final PostsClient posts;

    public PlatformApi(RuntimeConfig config) {
        RequestSpecFactory specFactory = new RequestSpecFactory(config);
        RestAssuredClient client = new RestAssuredClient(specFactory::baseSpec, new RetryPolicy(config.maxRetries(), Duration.ofMillis(250)));
        this.members = new MembersClient(client);
        this.spaces = new SpacesClient(client);
        this.posts = new PostsClient(client);
    }

    public MembersClient members() {
        return members;
    }

    public SpacesClient spaces() {
        return spaces;
    }

    public PostsClient posts() {
        return posts;
    }
}
