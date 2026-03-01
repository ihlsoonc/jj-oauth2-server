package com.jinjin.oauth2server.error.service;

import org.springframework.http.HttpStatus;

/**
 * 공통 에러 코드 정의
 * - status: HTTP 상태 코드
 * - defaultMessage: 기본 에러 메시지(호출부에서 메시지를 주지 않으면 이 값 사용)
 */
public enum ErrorCode {

    // ======================= 시스템/서버(5xx) =======================
    SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "서버 내부 오류가 발생했습니다."),
    DATA_ACCESS(HttpStatus.INTERNAL_SERVER_ERROR, "데이터베이스 처리 중 오류가 발생했습니다."),
    JWT_ACCESS_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "JWT 처리 중 오류가 발생했습니다."),

    // ======================= 클라이언트/비즈니스(4xx) =======================
    BAD_REQUEST(HttpStatus.BAD_REQUEST, "잘못된 요청입니다."),
    VERIFICATION_FAILED(HttpStatus.BAD_REQUEST, "인증에 실패했습니다."),
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "인증이 필요합니다."),
    FORBIDDEN(HttpStatus.FORBIDDEN, "접근 권한이 없습니다."),

    // ----------------------- 조회 관련 -----------------------
    NOT_FOUND(HttpStatus.NOT_FOUND, "요청한 데이터를 찾을 수 없습니다."),
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "사용자를 찾을 수 없습니다."),

    // ----------------------- 중복 -----------------------
    DUPLICATE_USER(HttpStatus.CONFLICT, "이미 존재하는 사용자입니다."),
    CONFLICT_DUPLICATE(HttpStatus.CONFLICT, "중복된 데이터입니다."),

    // ----------------------- 처리 실패 -----------------------
    UPDATE_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "데이터 수정에 실패했습니다."),
    ZERO_AFFECTED_ROW(HttpStatus.INTERNAL_SERVER_ERROR, "처리된 데이터가 없습니다."),

    // ----------------------- 기타 -----------------------
    NOT_IMPLEMENTED(HttpStatus.NOT_IMPLEMENTED, "아직 구현되지 않은 기능입니다."),
    MULTIPART_INVALID(HttpStatus.BAD_REQUEST, "잘못된 파일 업로드 요청입니다."),
    PAYLOAD_TOO_LARGE(HttpStatus.PAYLOAD_TOO_LARGE, "파일 크기가 허용 범위를 초과했습니다.");

    private final HttpStatus status;
    private final String defaultMessage;

    ErrorCode(HttpStatus status, String defaultMessage) {
        this.status = status;
        this.defaultMessage = defaultMessage;
    }

    public HttpStatus status() {
        return status;
    }

    public String defaultMessage() {
        return defaultMessage;
    }
}

