package com.jinjin.oauth2server.filter;

import java.io.IOException;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
@Slf4j
@Component
public class SecurityContextLoggingFilter extends OncePerRequestFilter {


    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    
        if (authentication != null) {
            log.info("\n\n====================== [Security Context 필터 로그] ✅ 요청 URL: {} ", request.getRequestURI());
            
            // ✅ Principal이 JWT 객체라면 내부 Claims 정보 출력
            if (authentication.getPrincipal() instanceof Jwt jwt) {
                log.info("✅ jwt.getClaims (사용자): {}", jwt.getClaims());  // JWT 내부 정보 출력
            } else {
                log.info("✅ authentication.getPrincipal (사용자): {}", authentication.getPrincipal());
            }
    
            log.info("✅ Authorities (권한 목록): {}", authentication.getAuthorities());
            log.info("✅ 인증 여부: {}", authentication.isAuthenticated());
        } else {
            log.warn("🚨 SecurityContext에 인증 정보가 없습니다.");
        }
    
        filterChain.doFilter(request, response);
    }
}

