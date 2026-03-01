package com.jinjin.oauth2server.error.service;

/**
 * 애플리케이션 공통 예외
 */
public class AppException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final ErrorCode code;

    public AppException(ErrorCode code) {
        super(resolveMessage(code, null));
        this.code = code;
    }

    public AppException(ErrorCode code, String message) {
        super(resolveMessage(code, message));
        this.code = code;
    }

    public AppException(ErrorCode code, String message, Throwable cause) {
        super(resolveMessage(code, message), cause);
        this.code = code;
    }

    public ErrorCode getCode() {
        return code;
    }

    /**
     * 메시지 fallback 처리
     */
    private static String resolveMessage(ErrorCode code, String message) {
        if (message != null && !message.isBlank()) {
            return message;
        }
        return code.defaultMessage();
    }
}