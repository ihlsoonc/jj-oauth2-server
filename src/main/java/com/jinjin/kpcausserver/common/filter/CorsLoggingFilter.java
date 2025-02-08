
/* 주요 클래스 설명 */
/* - CorsLoggingFilter: 디버깅 용
       HTTP 요청의 CORS 관련 정보를 로깅하는 필터 클래스
       Spring Boot에서 HTTP 요청 처리 체인에 추가됨 */
       
package com.jinjin.kpcausserver.common.filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.Enumeration;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Order(1)
public class CorsLoggingFilter extends HttpFilter {

    @Override
    protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;


        log.info("\n\n----------------------  Request Info ----------------------");
        log.info("\n\n---- Cors logging -- [Method] {}", httpRequest.getMethod());
        log.info("\n\n---- Cors logging -- [URL] {}", httpRequest.getRequestURL());
        log.info("\n\n---- Cors logging -- [Query String] {}", httpRequest.getQueryString());
        log.info("\n\n---- Cors logging -- [Remote Addr] {}", httpRequest.getRemoteAddr());
        log.info("\n\n---- Cors logging -- [Remote Host] {}", httpRequest.getRemoteHost());

        // 요청 헤더 로깅
        log.info("\n\n\n---- Cors logging -- [Headers]");
        Enumeration<String> headerNames = httpRequest.getHeaderNames();
        while (headerNames.hasMoreElements()) {
            String headerName = headerNames.nextElement();
            String headerValue = httpRequest.getHeader(headerName);
            log.info("\n\n---  {}: {}", headerName, headerValue);
        }

        // 요청 파라미터 로깅
        // log.info("\n\n\n---- Cors logging -- [Parameters]");
        // Enumeration<String> paramNames = httpRequest.getParameterNames();
        // while (paramNames.hasMoreElements()) {
        //     String paramName = paramNames.nextElement();
        //     String paramValue = httpRequest.getParameter(paramName);
        //     log.info("\n\n---   {}: {}", paramName, paramValue);
        // }

        // Origin 확인
        String origin = httpRequest.getHeader("Origin");
        if (origin == null) {
            String host = httpRequest.getHeader("Host");
            String userAgent = httpRequest.getHeader("User-Agent");
            log.info("\n\n--- [Origin is NULL] Host: {} | User-Agent: {}", host, userAgent);
        }
        // if (origin == null) {
        //     String host = request.getHeader("Host");
        //     String userAgent = request.getHeader("User-Agent");
        //     log.info("\n\n----------------------   In CorsLoggingFilter.java, Origin null Host: " + host+" "+userAgent+"\n");
        // }
        
        // 다음 필터 또는 서블릿 실행
        chain.doFilter(request, response);


    }
}


