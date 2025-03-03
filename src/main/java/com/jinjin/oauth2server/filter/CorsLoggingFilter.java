
package com.jinjin.oauth2server.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.web.filter.OncePerRequestFilter;


@Slf4j
public class CorsLoggingFilter extends OncePerRequestFilter {  

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        log.info("\n\n====================== [Cors 필터 로그]  ✅ {} {} [Query String] {} [Remote Addr] {} [Remote Host] {}",
                request.getMethod(), request.getRequestURL(), request.getQueryString(), request.getRemoteAddr(), request.getRemoteHost());

        // 요청 헤더 로깅
        log.info("✅ [Headers] " +
                Collections.list(request.getHeaderNames()).stream()
                        .map(name -> "--- " + name + ": " + request.getHeader(name))
                        .collect(Collectors.joining("\n")));

        // Authorization 헤더 체크
        String authorizationHeader = request.getHeader("Authorization");
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            String token = authorizationHeader.substring(7);
            log.info("✅ [Authorization Header Found] Bearer Token: {}", token);

            try {
                // JWT 디코드 및 파싱
                String[] tokenParts = token.split("\\.");
                if (tokenParts.length == 3) {
                    String payload = new String(Base64.getUrlDecoder().decode(tokenParts[1]), StandardCharsets.UTF_8);
                    log.info("✅ [Decoded JWT Payload] {}", payload);

                    Map<String, Object> payloadMap = objectMapper.readValue(payload, Map.class);

                    // 사용자 이름
                    String username = (String) payloadMap.getOrDefault("username", payloadMap.getOrDefault("sub", "Unknown"));
                    log.info("✅ [JWT Username] {}", username);

                    // 권한(Role)
                    Object rolesObj = payloadMap.get("roles");
                    if (rolesObj == null) {
                        rolesObj = payloadMap.get("authorities");
                    }

                    if (rolesObj instanceof List<?> roles) {
                        log.info("✅ [JWT Roles] {}", roles);
                    } else if (rolesObj instanceof String) {
                        log.info("✅ [JWT Role] {}", rolesObj);
                    } else {
                        log.warn("✅ [No Roles Found] JWT에 roles 또는 authorities 정보가 없습니다.");
                    }

                } else {
                    log.warn("🚨 [Invalid JWT] 잘못된 JWT 토큰 형식입니다.");
                }
            } catch (Exception e) {
                log.error("🚨 [JWT Decode Error] {}", e.getMessage(), e);
            }
        } else {
            log.warn("🚨[No Authorization Header] Authorization 헤더가 없습니다.");
        }

        // 다음 필터 실행
        filterChain.doFilter(request, response);
    }
}

