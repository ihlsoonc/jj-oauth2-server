package com.jinjin.kpcloginserver.common.error.dto;

import lombok.Getter;
import java.util.HashMap;
import java.util.Map;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;

/**
 * 오류 발생시 client에 반환하는 표준 response형태를 정의한 클래스 
 */
@Getter
@AllArgsConstructor
public class ErrorResponse {
    private int status;       // HTTP 상태 코드 (예: 400, 404, 500)
    private String errorCode; // 에러 코드 (예: "Bad Request", "Not Found")
    private String message;   // 에러 메시지 (예: "요청이 잘못되었습니다.")

    /**
     * ErrorResponse 객체를 JSON 문자열로 반환
     *
     * @return JSON 문자열
     */
    public String toJson() {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            return objectMapper.writeValueAsString(this);
        } catch (Exception e) {
            throw new RuntimeException("Error converting ErrorResponse to JSON", e);
        }
    }

    /**
     * ErrorResponse 객체를 Map으로 반환
     *
     * @return Map<String, Object> 형태로 변환된 데이터
     */
    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("status", this.status);
        map.put("errorCode", this.errorCode);
        map.put("message", this.message);
        return map;
    }
}
