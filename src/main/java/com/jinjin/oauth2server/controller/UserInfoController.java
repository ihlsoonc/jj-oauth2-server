package com.jinjin.oauth2server.controller;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.extern.slf4j.Slf4j;

@RestController
@Slf4j
public class UserInfoController {

    @GetMapping(value = "/userinfo", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> me(Authentication authentication) {
        log.info("🟦 ---------------  userinfo controller invoked");
        if (authentication == null) {
            return ResponseEntity.status(401).contentType(MediaType.APPLICATION_JSON)
                    .body(errorBody("unauthorized", "No authentication"));
        }

        //  JWT 인증이 아니면: 401 + JSON (캐스팅 예외 방지)
        if (!(authentication instanceof JwtAuthenticationToken jwtAuth)) {
            return ResponseEntity.status(401).contentType(MediaType.APPLICATION_JSON)
                    .body(errorBody("unauthorized", "Authentication is not JWT"));
        }

        Jwt jwt = jwtAuth.getToken();

        Map<String, Object> body = new HashMap<>();

        //  OIDC UserInfo로 쓸 수 있는 최소/기본 클레임들
        body.put("sub", jwt.getSubject()); // 필수 성격의 식별자
        body.put("iss", jwt.getIssuer() != null ? jwt.getIssuer().toString() : null);
        body.put("aud", jwt.getAudience());

        //  발급/만료 시간 (null 안전)
        body.put("iat", jwt.getIssuedAt() != null ? Instant.ofEpochSecond(jwt.getIssuedAt().getEpochSecond()) : null);
        body.put("exp", jwt.getExpiresAt() != null ? Instant.ofEpochSecond(jwt.getExpiresAt().getEpochSecond()) : null);

        //  scope는 JWT에서 흔히 "scope"(String) 또는 "scp"(List)로 올 수 있음
        // - Spring Authorization Server 기본은 보통 "scope" 문자열이 많이 나옵니다.
        Object scope = jwt.getClaims().get("scope");
        if (scope == null) scope = jwt.getClaims().get("scp");
        body.put("scope", scope);

        //  클라이언트 식별(케이스별로 다름): azp 또는 client_id 또는 aud 등
        // - azp: authorized party (OIDC에서 종종 사용)
        body.put("azp", jwt.getClaimAsString("azp"));
        body.put("client_id", jwt.getClaimAsString("client_id"));

        //  (선택) 사용자 표시용: name/preferred_username/email 등
        // - 토큰에 없으면 null로 나감
        body.put("name", jwt.getClaimAsString("name"));
        body.put("preferred_username", jwt.getClaimAsString("preferred_username"));
        body.put("email", jwt.getClaimAsString("email"));

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(body);
    }

    private Map<String, Object> errorBody(String error, String message) {
        Map<String, Object> body = new HashMap<>();
        body.put("error", error);
        body.put("message", message);
        return body;
    }
}
