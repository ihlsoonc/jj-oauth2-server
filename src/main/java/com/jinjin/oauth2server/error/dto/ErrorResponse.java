package com.jinjin.oauth2server.error.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
// import java.util.HashMap;
// import java.util.Map;

/**
 * 오류 발생시 client에 반환하는 표준 response
 */
@Getter
@Builder
@AllArgsConstructor
public class ErrorResponse {

    private final boolean success;
    private final int status;        // HTTP 상태 코드
    private final String error;      // 에러 타입 (예: "Bad Request")
    private final String message;    // 상세 메시지
    private final String path;       // 요청 경로
    private final Instant timestamp; // 발생 시간

    /**
     * ✅ factory method (실무에서 가장 많이 씀)
     */
    public static ErrorResponse of(int status, String error, String message, String path) {
        return ErrorResponse.builder()
                .success(false)
                .status(status)
                .error(error)
                .message(message)
                .path(path)
                .timestamp(Instant.now())
                .build();
    }
}