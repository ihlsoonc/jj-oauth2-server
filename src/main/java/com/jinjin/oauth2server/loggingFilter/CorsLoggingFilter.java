package com.jinjin.oauth2server.loggingFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.stream.Collectors;

import org.springframework.web.filter.OncePerRequestFilter;

@Slf4j
public class CorsLoggingFilter extends OncePerRequestFilter {  

    private static final int PREFIX_LEN = 30;
     @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String uri = request.getRequestURI();

        //  로그인/정적/디버그성 경로는 제외 (로그 폭발 방지)
        return uri.equals("/css")
                || uri.startsWith("/js/")
                || uri.startsWith("/images/")
                || uri.equals("/favicon.ico")
                || uri.startsWith("/.well-known/appspecific/");

}
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        log.info("🟦 --------------- [CORS + REQUEST] {} {} [Query] {} [IP] {}",
                request.getMethod(),
                request.getRequestURL(),
                request.getQueryString(),
                request.getRemoteAddr());


        //  헤더 로깅 (Authorization, DPoP만 20자리 + ... 처리)
        String headersLog = Collections.list(request.getHeaderNames()).stream()
                .map(name -> name + ": " + formatHeader(name, request.getHeader(name)))
                .collect(Collectors.joining("\n"));

        log.info("-- Headers:\n{}", headersLog);

        // Authorization(Bearer) 디코드 (원문은 앞 20자만 출력)
        String authorizationHeader = request.getHeader("Authorization");
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            String token = authorizationHeader.substring(7);
            try {
                String[] tokenParts = token.split("\\.");
                if (tokenParts.length == 3) {
                    String payloadJson = new String(
                            Base64.getUrlDecoder().decode(tokenParts[1]),
                            StandardCharsets.UTF_8
                    );
                    log.info("-- JWT Payload = {}", payloadJson);
                } else {
                    log.warn("-- Invalid JWT format (parts={})", tokenParts.length);
                }
            } catch (Exception e) {
                log.error("-- JWT decode error: {}", e.getMessage(), e);
            }

        } else {
            log.warn("-- No Authorization Bearer token");
        }

        filterChain.doFilter(request, response);
    }

    // ------------------------
    // helpers
    // ------------------------

    private String formatHeader(String name, String value) {

        if (value == null) return "null";

        //  Authorization / DPoP 기존 처리
        if ("authorization".equalsIgnoreCase(name) || "dpop".equalsIgnoreCase(name)) {
            return value.length() > 20 ? value.substring(0, 20) + "..." : value;
        }

        //  Cookie 마스킹 (핵심)
        if ("cookie".equalsIgnoreCase(name)) {
            return Arrays.stream(value.split(";"))
                    .map(cookie -> {
                        String[] parts = cookie.trim().split("=", 2);
                        String key = parts[0];
                        return key + "=xxx";
                    })  
                    .collect(Collectors.joining("; "));
        }

        return value;
    }

}
