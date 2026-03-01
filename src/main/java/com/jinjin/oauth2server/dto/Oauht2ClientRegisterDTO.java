package com.jinjin.oauth2server.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Oauht2ClientRegisterDTO {

    private String clientName;
    private String clientSecret;
    private String redirectUris;
    private String postLogoutRedirectUris;
    private String scopes;
}