package com.apitesting.framework.domain.space;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CreateSpaceRequest {
    private final String name;
    private final SpaceVisibility visibility;
}
