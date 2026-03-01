package com.jinjin.oauth2server.error;

import com.jinjin.oauth2server.error.dto.ErrorResponse;
import com.jinjin.oauth2server.error.service.AppException;
import com.jinjin.oauth2server.error.service.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * ✅ 0) 정적 리소스 없음 (ex: /.well-known/appspecific/...)
     * - 기존에는 handleAll로 들어가서 500으로 찍혔음 → 404로 내려주기
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoResourceFound(NoResourceFoundException ex, HttpServletRequest request) {

        HttpStatus status = HttpStatus.NOT_FOUND;

        // ✅ 404는 서버 오류가 아니므로 ERROR로 찍지 않음
        log.debug("🟨 NoResourceFound status={} path={} msg={}",
                status.value(), request.getRequestURI(), ex.getMessage());

        return build(status, status.getReasonPhrase(), "Not Found", request.getRequestURI());
    }

    /**
     * ✅ 0-2) 매핑된 컨트롤러/핸들러 없음 (선택)
     * - 필요하면 404로 내려주기
     */
    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoHandlerFound(NoHandlerFoundException ex, HttpServletRequest request) {

        HttpStatus status = HttpStatus.NOT_FOUND;

        log.debug("🟨 NoHandlerFound status={} path={} msg={}",
                status.value(), request.getRequestURI(), ex.getMessage());

        return build(status, status.getReasonPhrase(), "Not Found", request.getRequestURI());
    }

    /**
     * ✅ 1) 애플리케이션 표준 예외
     */
    @ExceptionHandler(AppException.class)
    public ResponseEntity<ErrorResponse> handleAppException(AppException ex, HttpServletRequest request) {

        ErrorCode code = ex.getCode();
        HttpStatus status = code.status();

        logByStatus(status, "AppException", request.getRequestURI(), ex, code);

        String message = safeMessage(ex.getMessage(), code.defaultMessage());
        return build(status, status.getReasonPhrase(), message, request.getRequestURI());
    }

    /**
     * ✅ 2) 예상 못한 예외 (진짜 500만 여기로)
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleAll(Exception ex, HttpServletRequest request) {

        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;

        log.error("💥 UnhandledException status={} path={} msg={}",
                status.value(), request.getRequestURI(), ex.getMessage(), ex);

        return build(status, status.getReasonPhrase(), "서버 내부 오류가 발생했습니다.", request.getRequestURI());
    }

    // =========================
    // 공통 유틸
    // =========================

    private ResponseEntity<ErrorResponse> build(HttpStatus status, String error, String message, String path) {
        return ResponseEntity.status(status)
                .body(ErrorResponse.of(status.value(), error, message, path));
    }

    private void logByStatus(HttpStatus status, String type, String path, Exception ex, ErrorCode code) {
        if (status.is5xxServerError()) {
            log.error("❌ {} status={} code={} path={} msg={}",
                    type, status.value(), code.name(), path, ex.getMessage(), ex);
        } else {
            log.warn("⚠️ {} status={} code={} path={} msg={}",
                    type, status.value(), code.name(), path, ex.getMessage());
        }
    }

    private String safeMessage(String primary, String fallback) {
        if (primary != null && !primary.isBlank()) return primary;
        if (fallback != null && !fallback.isBlank()) return fallback;
        return "에러가 발생했습니다.";
    }
}