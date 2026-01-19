package com.apitesting.framework.domain.member;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CreateMemberRequest {
    private final String name;
    private final String email;
}
