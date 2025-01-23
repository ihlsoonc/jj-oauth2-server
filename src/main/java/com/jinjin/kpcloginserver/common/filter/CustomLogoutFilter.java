/* 주요 클래스 설명 */
/* - CustomLogoutFilter:
       사용자가 로그아웃 요청 시 처리하는 커스텀 필터 클래스
       Refresh 토큰을 DB에서 삭제하고 쿠키에서도 제거하여 로그아웃을 완성 */

/* - 주요 필드:
       . jwtUtil: JWT 유틸리티 클래스, 토큰 검증 및 처리
       . refreshRepository: Refresh 토큰 관리용 데이터베이스 리포지토리  */

/* - 주요 메서드:
       . doFilter(ServletRequest, ServletResponse, FilterChain):
         - HTTP 요청을 CustomLogoutFilter에 맞게 변환 후 처리
       . doFilter(HttpServletRequest, HttpServletResponse, FilterChain):
         - 로그아웃 요청("/logout")을 처리
         - Refresh 토큰 검증 및 삭제
         - 쿠키에 저장된 Refresh 토큰 제거 */

/* - 동작 과정:
       . 로그아웃 요청인지 확인 (URI: `/logout`, 메서드: `POST`)
       . Refresh 토큰 검증:
         - 쿠키에서 Refresh 토큰 추출
         - 유효성 검사 (만료 여부, 카테고리 확인)
         - 데이터베이스에서 존재 여부 확인
       . Refresh 토큰 삭제:
         - 데이터베이스에서 Refresh 토큰 제거
         - 쿠키에서 Refresh 토큰 제거
       . 성공 시 200 OK 상태 코드 반환 */

/* - 주요 예외 처리:
       . Refresh 토큰 누락, 만료, 잘못된 카테고리, DB 미존재 시 HTTP 400 상태 코드 반환 */

package com.jinjin.kpcloginserver.common.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.filter.GenericFilterBean;

import com.jinjin.kpcloginserver.common.error.dto.ErrorResponse;
import com.jinjin.kpcloginserver.common.jwt.repository.RefreshRepository;
import com.jinjin.kpcloginserver.common.jwt.service.JWTUtil;

import java.io.IOException;
import java.util.Map;


/*
 * logout시 refresh token을 db에서 삭제하고 cookie를 삭제함.
 */

public class CustomLogoutFilter extends GenericFilterBean {
    private static final Logger logger = LoggerFactory.getLogger(CustomLogoutFilter.class);

    private final JWTUtil jwtUtil;
    private final RefreshRepository refreshRepository;

    public CustomLogoutFilter(JWTUtil jwtUtil, RefreshRepository refreshRepository) {
        this.jwtUtil = jwtUtil;
        this.refreshRepository = refreshRepository;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        doFilter((HttpServletRequest) request, (HttpServletResponse) response, chain);
    }

    private void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws IOException, ServletException {

        // Path and method verification
        String requestUri = request.getRequestURI();

        if (!requestUri.matches("/logout")) {
            filterChain.doFilter(request, response);
            return;
        }

        String requestMethod = request.getMethod();

        if (!requestMethod.equals("POST")) {
            logger.info("\n------   During logout Request method is not POST. Passing through filter chain.");
            filterChain.doFilter(request, response);
            return;
        }

        // Get refresh token from cookies
        String refreshToken = jwtUtil.getRefreshTokenFromCookies(request, "Refresh");
        if (refreshToken == null) {
            logger.error("\n------   During logout No cookies found in the request.");
        }

        // Refresh 토큰 검증
        Map<String, Object> validationResult = jwtUtil.validateRefresh(refreshToken);
        if (Boolean.FALSE.equals(validationResult.get("valid"))) {
            ErrorResponse errorResponse = new ErrorResponse(
                HttpStatus.UNAUTHORIZED.value(),
                (String) validationResult.get("errorCode"),
                (String) validationResult.get("message")
            );
            logger.error("\n\n------ {} : {}",errorResponse);
            response.setContentType("application/json; charset=UTF-8"); // UTF-8 설정
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            // JSON 형태로 응답 본문 작성
            String responseBody = errorResponse.toJson();
            response.getWriter().write(responseBody); // 응답 본문 전송
        
            return; 
        }

        // Delete refresh token from DB
        refreshRepository.deleteByrefresh(refreshToken);

        // Set refresh token cookie value to null
        Cookie cookie = new Cookie("Refresh", null);
        cookie.setMaxAge(0);
        cookie.setPath("/");
        response.addCookie(cookie);
        response.setStatus(HttpServletResponse.SC_OK);
    }
}
