package com.jinjin.oauth2server.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "client")
public class ClientWebProperties {

    //  실행 환경 (dev / prod / stage)
    private String env = "dev";

    //  프론트엔드 포트 목록 (예: 9000, 3000)
    private List<Integer> webPorts = new ArrayList<>();

    //  허용할 origin 목록 (직접 지정)
    private List<String> allowedOrigins = new ArrayList<>();

    //  현재 환경이 dev인지 확인
    public boolean isDev() {
        return "dev".equalsIgnoreCase(env);
    }

    /**
     *  CORS allowed origins 생성
     * - allowedOrigins(수동) + webPorts(자동 생성) 통합
     * - 중복 제거 + 입력 순서 유지
     */
    public List<String> resolveOrigins() {
        Set<String> origins = new LinkedHashSet<>();

        // 1) 수동 지정 origin 추가
        addManualOrigins(origins);

        // 2) 포트 기반 origin 자동 생성
        addPortOrigins(origins);

        return new ArrayList<>(origins);
    }

    // -------------------------
    // 내부 헬퍼 메서드
    // -------------------------

    private void addManualOrigins(Set<String> origins) {
        for (String origin : safeList(allowedOrigins)) {
            String normalized = normalizeOrigin(origin);
            if (normalized != null) {
                origins.add(normalized);
            }
        }
    }

    private void addPortOrigins(Set<String> origins) {
        for (Integer port : safeList(webPorts)) {
            if (port == null) continue;

            origins.add("http://localhost:" + port);
            origins.add("http://127.0.0.1:" + port);
        }
    }

    /**
     *  origin 문자열 정리
     * - null/빈문자 제거
     * - 양끝 공백 제거
     */
    private String normalizeOrigin(String origin) {
        if (origin == null) return null;
        String o = origin.trim();
        return o.isEmpty() ? null : o;
    }

    /**
     *  null-safe 리스트
     */
    private static <T> List<T> safeList(List<T> list) {
        return (list == null) ? List.of() : list;
    }
}