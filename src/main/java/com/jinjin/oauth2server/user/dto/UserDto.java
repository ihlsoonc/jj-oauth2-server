package com.jinjin.oauth2server.user.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserDto {
    private String userid;
    private String username;
    private String name;
    private String email;
    private String role;
}
