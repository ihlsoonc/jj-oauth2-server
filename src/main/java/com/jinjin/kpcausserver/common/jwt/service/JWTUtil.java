package com.jinjin.kpcausserver.common.jwt.service;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.jinjin.kpcausserver.common.jwt.entity.RefreshEntity;
import com.jinjin.kpcausserver.common.jwt.repository.AccessRepository;
import com.jinjin.kpcausserver.common.jwt.repository.RefreshRepository;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;


/* 주요 메서드 설명 */
/* 1. JWTUtil 생성자:
      - JWT 비밀 키를 설정하고 `RefreshRepository`를 초기화
      - 비밀 키는 애플리케이션 속성에서 주입 */

/* 2. getCategory(String token):
      - JWT에서 "category" 클레임 값을 추출 */

/* 3. getUsername(String token):
      - JWT에서 "username" 클레임 값을 추출 */

/* 4. getRole(String token):
      - JWT에서 "role" 클레임 값을 추출 */

/* 5. isExpired(String token):
      - JWT의 만료 날짜를 확인하여 토큰이 만료되었는지 여부를 반환 */

/* 6. createJwt(String category, String username, String role, Long expiredMs):
      - 주어진 클레임과 만료 시간을 기반으로 JWT를 생성
      - 생성된 JWT를 문자열로 반환 */

/* 7. addRefreshEntity(String username, String refresh, Long expiredMs):
      - Refresh 토큰 정보를 `RefreshEntity` 객체로 생성하여 데이터베이스에 저장
      - 만료 시간은 현재 시간에서 설정된 밀리초를 더한 값 */

/* 8. createCookie(String key, String value, int maxAge):
      - 주어진 이름(key)과 값(value)으로 HTTP 전용 쿠키를 생성
      - `maxAge`는 쿠키의 만료 시간을 초 단위로 설정 */
      
/* 9. getRefreshTokenFromCookies(HttpServletRequest request, String cookieName):
      - HTTP 요청의 쿠키 배열에서 지정된 이름의 쿠키 값을 추출
      - 쿠키가 없거나 이름이 일치하지 않을 경우 `null`을 반환 */

@Slf4j
// @AllArgsConstructor
@Component
public class JWTUtil {

    private SecretKey secretKey;
    private RefreshRepository refreshRepository;
    private AccessRepository accessRepository;
    // @Value("${jwt.secret}")
    // public void setSecretKey(String secret) {
    //     SignatureAlgorithm algorithm = SignatureAlgorithm.HS256; // Jwts.SIG.HS256
    //     String algorithmName = Keys.secretKeyFor(algorithm).getAlgorithm(); // "HmacSHA256"
        
    //     this.secretKey = new SecretKeySpec(
    //         secret.getBytes(StandardCharsets.UTF_8),
    //         algorithmName // Jwts.SIG.HS256.key().build().getAlgorithm()
    //     );
    // }
    public JWTUtil(
            @Value("${jwt.secret}") String secret,
            RefreshRepository refreshRepository, AccessRepository accessRepository) {
        this.secretKey = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), Jwts.SIG.HS256.key().build().getAlgorithm());
        this.refreshRepository = refreshRepository;
        this.accessRepository = accessRepository;
    }

    public String getCategory(String token) {
        return Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token).getPayload().get("category", String.class);
    }
    
    public String getUsername(String token) {
        return Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token).getPayload().get("username", String.class);
    }

    public String getRole(String token) {
        return Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token).getPayload().get("role", String.class);
    }

    public Boolean isExpired(String token) {
        return Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token).getPayload().getExpiration().before(new Date());
    }

    public String createJwt(String category, String username, String role, Long expiredMs) {
        return Jwts.builder()
                .claim("category", category)
                .claim("username", username)
                .claim("role", role)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + expiredMs))
                .signWith(secretKey)
                .compact();
    }

    public void addRefreshEntity(String username, String refresh, Long expiredMs) {
        Date expirationDate = new Date(System.currentTimeMillis() + expiredMs);

        RefreshEntity refreshEntity = new RefreshEntity();
        refreshEntity.setUsername(username);
        refreshEntity.setRefresh(refresh);
        refreshEntity.setExpiration(expirationDate);
        refreshRepository.save(refreshEntity);
    }

    public Cookie createCookie(String key, String value, int maxAge) {
        Cookie cookie = new Cookie(key, value);
        cookie.setMaxAge(maxAge); // 초 단위로 설정
        cookie.setHttpOnly(true);
        // cookie.setSecure(true); // HTTPS 환경에서 사용
        // cookie.setPath("/"); // 필요에 따라 경로 설정
        return cookie;
    }

    public String getRefreshTokenFromCookies(HttpServletRequest request, String cookieName) {
    if (request.getCookies() != null) {
        for (Cookie cookie : request.getCookies()) {
            if (cookie.getName().equals(cookieName)) {
                return cookie.getValue();
            }
        }
    }
    return null; // 쿠키가 없거나 이름이 일치하지 않으면 null 반환
    }

    public String getAccessTokenFromHeader(HttpServletRequest request) {
        // Authorization 헤더에서 값 추출
        String authorizationHeader = request.getHeader("Authorization");
    
        // 헤더가 존재하고 "Bearer "로 시작하는지 확인
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            // "Bearer " 이후의 토큰 값 반환
            return authorizationHeader.substring(7);
        }
    
        // Authorization 헤더가 없거나 올바르지 않은 경우 null 반환
        return null;
    }
    
    // Refresh 토큰 유효성 검사 메서드
    public Map<String, Object> validateRefresh(String refreshToken) {
        // "Refresh" 쿠키 값이 없는 경우 처리
        if (refreshToken == null || refreshToken.isEmpty()) {
            Map<String, Object> validationResult = new HashMap<>();
            validationResult.put("valid", false);
            validationResult.put("errorCode", "REFRESH_INVALID");
            validationResult.put("message", "Refresh token is null.");
            return validationResult;
        }
    
        // Refresh 토큰 유효성 검사
        try {
            isExpired(refreshToken);
        } catch (Exception e) {         //테스트필요요            
        // } catch (ExpiredJwtException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("valid", false);
            errorResponse.put("errorCode", "REFRESH_INVALID");
            errorResponse.put("message", "Refresh token is expired.");
            return errorResponse;
        }
    
        // 토큰이 "Refresh"인지 확인
        String category = getCategory(refreshToken);
        if (!"Refresh".equals(category)) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("valid", false);
            errorResponse.put("errorCode", "REFRESH_INVALID");
            errorResponse.put("message", "Refresh token has invalid category.");
            return errorResponse;
        }
    
        // DB에 토큰 존재 여부 확인
        boolean isExist = refreshRepository.existsByrefresh(refreshToken);
        if (!isExist) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("valid", false);
            errorResponse.put("errorCode", "REFRESH_INVALID");
            errorResponse.put("message", "Refresh not found in DB.");
            return errorResponse;
        }
    
        // 유효한 경우 성공 응답 반환
        Map<String, Object> successResponse = new HashMap<>();
        successResponse.put("valid", true);
        successResponse.put("message", "Refresh token is valid.");
        return successResponse;
    }
    
}