package com.apitesting.framework.domain.post;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class Post {
    private String id;
    private String spaceId;
    private String authorMemberId;
    private String title;
    private String body;
    private String createdAt;
    private String updatedAt;
}
