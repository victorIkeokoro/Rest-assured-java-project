package com.apitesting.framework.domain.member;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UpdateMemberRequest {
    private final String name;
    private final MemberStatus status;
}
