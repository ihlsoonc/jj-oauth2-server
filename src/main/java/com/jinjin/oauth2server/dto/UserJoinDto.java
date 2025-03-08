
package com.jinjin.oauth2server.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserJoinDto {

    private String userid;
    private String password;
    private String name;
    private String email;
    private String roles;
    private String mobile;
    private String addr1;
    private String addr2;
    private String postcode;

}
