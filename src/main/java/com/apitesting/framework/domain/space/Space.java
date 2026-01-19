package com.apitesting.framework.domain.space;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class Space {
    private String id;
    private String name;
    private SpaceVisibility visibility;
    private String createdAt;
    private String updatedAt;
}
