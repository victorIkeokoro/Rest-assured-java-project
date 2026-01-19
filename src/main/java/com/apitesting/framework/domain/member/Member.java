package com.apitesting.framework.domain.member;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class Member {
    private String id;
    private String name;
    private String email;
    private MemberStatus status;
    private String createdAt;
    private String updatedAt;
}
