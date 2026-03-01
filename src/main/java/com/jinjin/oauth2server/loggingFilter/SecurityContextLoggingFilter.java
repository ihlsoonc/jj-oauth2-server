package com.jinjin.oauth2server.loggingFilter;

import java.io.IOException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class SecurityContextLoggingFilter extends OncePerRequestFilter {

    // 로그에  다 찍지 않을(길거나 민감할 수 있는) claim 키들
    private static final Set<String> OMIT_CLAIMS = Set.of(
            "access_token", "refresh_token", "session_state"
    );

    //  시간 포맷(한국시간)
    private static final DateTimeFormatter KST_FMT = DateTimeFormatter
            .ofPattern("yyyy-MM-dd HH:mm:ss")
            .withZone(ZoneId.of("Asia/Seoul"));

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        final Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        //  DPoP 필터가 request attribute로 심어둔 값
        final String dpopJkt = asString(request.getAttribute("dpop.jkt"));
        final String dpopJti = asString(request.getAttribute("dpop.jti"));

        //  요청 기본 정보
        final String method = request.getMethod();
        final String uri = request.getRequestURI();
        final String remoteIp = request.getRemoteAddr();

        //  헤더에서 DPoP/Authorization 존재 여부만 기록용
        final boolean hasAuthz = hasHeader(request, "Authorization");
        final boolean hasDpop = hasHeader(request, "DPoP");

        log.info("🟦  ---------------[SECURITY + DPoP] {} {} (ip={})", method, uri, remoteIp);
        log.info("-- Headers: Authorization={}, DPoP={}", yn(hasAuthz), yn(hasDpop));
        log.info("-- DPoP attr: jkt={}, jti={}", nullToDash(dpopJkt), nullToDash(dpopJti));

        if (auth == null) {
            log.warn("-- SecurityContext: <EMPTY>");
            filterChain.doFilter(request, response);
            return;
        }

        log.info("-- Auth: type={}, authenticated={}, authorities={}",
                auth.getClass().getSimpleName(),
                auth.isAuthenticated(),
                formatAuthorities(auth.getAuthorities()));

        // principal이 Jwt면 핵심 claim만 추려서 보기 좋게 출력
        if (auth.getPrincipal() instanceof Jwt jwt) {
            final Map<String, Object> claims = jwt.getClaims();

            final String iss = asString(claims.get("iss"));
            final String sub = asString(claims.get("sub"));
            final String azp = asString(claims.get("azp"));
            final Object aud = claims.get("aud");
            final String typ = asString(claims.get("typ"));

            final Instant iat = jwt.getIssuedAt();
            final Instant exp = jwt.getExpiresAt();

            final String preferredUsername = asString(claims.get("preferred_username"));
            final String email = asString(claims.get("email"));
            final String scope = asString(claims.get("scope"));

            // ✅ cnf.jkt (토큰 바인딩 여부)
            final String cnfJkt = extractCnfJkt(claims);

            log.info("-- JWT: iss={}, typ={}, aud={}, azp={}, sub={}", nullToDash(iss), nullToDash(typ), safeToString(aud), nullToDash(azp), nullToDash(sub));
            log.info("-- JWT: user={}, email={}, scope={}", nullToDash(preferredUsername), nullToDash(email), nullToDash(scope));
            log.info("-- JWT: iat={}, exp={}, ttlSec={}", fmt(iat), fmt(exp), ttlSeconds(iat, exp));

            // ✅ DPoP jkt vs cnf.jkt 비교(있을 때만)
            if (dpopJkt != null || cnfJkt != null) {
                log.info("-- Binding: dpop.jkt={}, jwt.cnf.jkt={}, match={}",
                        nullToDash(dpopJkt),
                        nullToDash(cnfJkt),
                        yn(Objects.equals(dpopJkt, cnfJkt)));
            } else {
                log.info("-- Binding: <none> (jwt.cnf.jkt=null, dpop.jkt=null)");
            }

            // ✅ (선택) claims 전체는 “정리본”만 출력: 너무 길어지지 않게
            log.debug("-- JWT claims (filtered): {}", sanitizeClaims(claims));
        } else {
            // Jwt가 아니면 principal만 요약
            log.info("-- Principal: {}", safeToString(auth.getPrincipal()));
        }

        filterChain.doFilter(request, response);
    }

    // -----------------------
    // helpers (한글 주석 포함)
    // -----------------------

    private static String extractCnfJkt(Map<String, Object> claims) {
        Object cnf = claims.get("cnf");
        if (cnf instanceof Map<?, ?> cnfMap) {
            Object jkt = cnfMap.get("jkt");
            return asString(jkt);
        }
        return null;
    }

    private static Map<String, Object> sanitizeClaims(Map<String, Object> claims) {
        // ✅ 너무 긴 claim이나 민감할 수 있는 claim을 제거하고, 순서를 고정해 가독성 확보
        Map<String, Object> out = new LinkedHashMap<>();

        // 자주 보는 것들을 먼저
        putIfPresent(out, "iss", claims.get("iss"));
        putIfPresent(out, "sub", claims.get("sub"));
        putIfPresent(out, "aud", claims.get("aud"));
        putIfPresent(out, "azp", claims.get("azp"));
        putIfPresent(out, "typ", claims.get("typ"));
        putIfPresent(out, "scope", claims.get("scope"));
        putIfPresent(out, "preferred_username", claims.get("preferred_username"));
        putIfPresent(out, "email", claims.get("email"));
        putIfPresent(out, "realm_access", claims.get("realm_access"));
        putIfPresent(out, "resource_access", claims.get("resource_access"));
        putIfPresent(out, "cnf", claims.get("cnf"));
        putIfPresent(out, "jti", claims.get("jti"));

        // 나머지는 key 순으로 붙이되, 제외 목록은 빼기
        claims.keySet().stream()
                .filter(k -> !out.containsKey(k))
                .filter(k -> !OMIT_CLAIMS.contains(k))
                .sorted(Comparator.naturalOrder())
                .forEach(k -> out.put(k, claims.get(k)));

        return out;
    }

    private static void putIfPresent(Map<String, Object> out, String key, Object value) {
        if (value != null) out.put(key, value);
    }

    private static String formatAuthorities(Collection<? extends GrantedAuthority> authorities) {
        if (authorities == null || authorities.isEmpty()) return "[]";
        return authorities.stream()
                .map(GrantedAuthority::getAuthority)
                .sorted()
                .collect(Collectors.joining(", ", "[", "]"));
    }

    private static String ttlSeconds(Instant iat, Instant exp) {
        if (iat == null || exp == null) return "-";
        long ttl = exp.getEpochSecond() - Instant.now().getEpochSecond();
        return String.valueOf(ttl);
    }

    private static String fmt(Instant t) {
        if (t == null) return "-";
        return KST_FMT.format(t) + " KST";
    }

    private static boolean hasHeader(HttpServletRequest req, String name) {
        String v = req.getHeader(name);
        return v != null && !v.isBlank();
    }

    private static String yn(boolean b) {
        return b ? "Y" : "N";
    }

    private static String asString(Object o) {
        if (o == null) return null;
        String s = String.valueOf(o);
        return s.isBlank() ? null : s;
    }

    private static String nullToDash(String s) {
        return (s == null) ? "-" : s;
    }

    private static String safeToString(Object o) {
        if (o == null) return "-";
        String s = String.valueOf(o);
        // 너무 길면 잘라서 로그 폭발 방지
        int max = 300;
        return s.length() > max ? s.substring(0, max) + "...(truncated)" : s;
    }
}
