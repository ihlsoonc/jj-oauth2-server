package com.jinjin.oauth2server.loggingFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Slf4j
public class RequestLoggingFilter extends OncePerRequestFilter {

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String uri = request.getRequestURI();

        //  로그인/정적 리소스는 제외 (폼 로그인 깨짐/로그 폭발 방지)
        return uri.equals("/css")
                || uri.startsWith("/js/")
                || uri.startsWith("/images/")
                || uri.equals("/favicon.ico")
                || uri.startsWith("/.well-known/appspecific/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        //  요청 바디를 캐싱하기 위해 래핑 (체인에 "래핑된 요청"을 전달해야 함)
        ContentCachingRequestWrapper wrappedRequest = new ContentCachingRequestWrapper(request);

        try {
            //  제일 중요: 반드시 다음 필터/서블릿으로 넘겨야 함
            filterChain.doFilter(wrappedRequest, response);
        } finally {
            //  체인 실행 후에 캐시에 바디가 채워짐
            byte[] content = wrappedRequest.getContentAsByteArray();
            if (content.length > 0) {
                String requestBody = new String(content, StandardCharsets.UTF_8);

                //  너무 길면 잘라서 로그 폭발 방지
                int max = 2000;
                if (requestBody.length() > max) {
                    requestBody = requestBody.substring(0, max) + "...(truncated)";
                }

                log.debug("🟦 Request Body: {}", requestBody);
            }

            log.info("🟦 --------------- Request ended: {} {}", response.getStatus(), request.getRequestURI());
        }
    }
}