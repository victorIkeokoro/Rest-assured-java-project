package com.apitesting.framework.domain.post;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CreatePostRequest {
    private final String authorMemberId;
    private final String title;
    private final String body;
}
