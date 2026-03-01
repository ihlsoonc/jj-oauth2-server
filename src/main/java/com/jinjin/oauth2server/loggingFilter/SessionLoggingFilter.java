
package com.jinjin.oauth2server.loggingFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Slf4j
@Component
public class SessionLoggingFilter extends OncePerRequestFilter {


    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false); // 현재 세션이 있으면 가져오기 (없으면 null)
        if (session != null) {
            log.info("🔍 [Session Logging] Session ID: {}", session.getId());
        } else {
            log.info("⚠️ [Session Logging] No active session found");
        }

        filterChain.doFilter(request, response);
    }
}
