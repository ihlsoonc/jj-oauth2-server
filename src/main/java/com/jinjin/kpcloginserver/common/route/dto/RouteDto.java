package com.jinjin.kpcloginserver.common.route.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RouteDto {
    private String key;
    private String module;

    // Constructor
    public RouteDto(String key, String module) {
        this.key = key;
        this.module = module;
    }
}
