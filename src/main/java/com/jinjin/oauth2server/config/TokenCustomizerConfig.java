package com.jinjin.oauth2server.config;

import com.jinjin.oauth2server.oauth2.repository.UserRepository;
import com.nimbusds.jose.jwk.JWK;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.oidc.endpoint.OidcParameterNames;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.authorization.token.JwtEncodingContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenCustomizer;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/* 
* OAuth2 토큰 발급 시점에 JWT를 “커스터마이징” 하는 핵심 훅(필요한 내용을 적절히 추가 하거나 삭제)
    access token 커스터마이징 :사용자 정보(roles, userid) 주입
    ID Token에 name, email 추가
    요청에서 DPoP 헤더 추출, DPoP의 공개키(JWK) 파싱, 공개키 지문(jkt) 생성 => JWT에 cnf(jkt) 바인딩
    키 없으면 토큰 사용 불가(보안 강화)
    HTTP 요청을 RequestContextHolder로 참조
    DPoP는 검증 없이 파싱만 수행
    access token typ을 dpop+jwt로 설정 (주의 필요)
*/
@Slf4j
@Configuration
@RequiredArgsConstructor
public class TokenCustomizerConfig {

    private final UserRepository userRepository;

    @Bean
    public OAuth2TokenCustomizer<JwtEncodingContext> jwtCustomizer() {
        return context -> {

            String sub = (context.getPrincipal() != null ? context.getPrincipal().getName() : null);

            // ✅ 재할당 없이 final로 고정 (람다에서 사용 가능)
            final Set<String> scopes =
                    (context.getAuthorizedScopes() != null ? Set.copyOf(context.getAuthorizedScopes()) : Set.of());

            // Access Token
            if (OAuth2TokenType.ACCESS_TOKEN.equals(context.getTokenType())) {
                bindDPoPIfPresent(context);

                if (sub == null) return;

                userRepository.findByUsername(sub).ifPresentOrElse(user -> {
                    context.getClaims().claim("roles", user.getRoles());
                    context.getClaims().claim("userid", user.getUserid());
                }, () -> log.warn("user not found | sub={}", sub));

                return;
            }

            // ID Token
            if (OidcParameterNames.ID_TOKEN.equals(context.getTokenType().getValue())) {
                if (sub == null) return;

                userRepository.findByUsername(sub).ifPresentOrElse(user -> {

                    if (scopes.contains("profile")) {
                        context.getClaims().claim("name", user.getName());
                    }

                    if (scopes.contains("email")) {
                        context.getClaims().claim("email", user.getEmail());
                        context.getClaims().claim("email_verified", true); // 실제 검증이면 값 바꾸기
                    }

                }, () -> log.warn("user not found | sub={}", sub));
            }
        };
    }

    private void bindDPoPIfPresent(JwtEncodingContext context) {

        // ------------------------------------------------------------
        // 목적
        // - /oauth2/token 요청에 DPoP proof(DPoP 헤더)가 포함된 경우,
        // proof 헤더의 JWK에서 thumbprint(jkt)를 계산하여 access token의 cnf.jkt에 바인딩한다.
        // - 조건이 만족되지 않으면 스킵하고, 원인 파악을 위한 로그만 남긴다.
        // ------------------------------------------------------------

        // 로그 추적용 최소 정보 (민감정보 제외)
        String sub = (context.getPrincipal() != null ? context.getPrincipal().getName() : "null");
        String tokenType = (context.getTokenType() != null ? context.getTokenType().getValue() : "null");

        // 현재 스레드에 바인딩된 요청 컨텍스트 접근
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

        // [스킵 조건] 요청 컨텍스트가 없으면(비동기/백그라운드/스케줄러/테스트 등)
        // - HTTP 요청 기반의 헤더 조회가 불가능하므로 DPoP 바인딩을 수행할 수 없다.
        if (attrs == null) {
            log.warn("⚠️⚠️ [DPoP:BIND:SKIP] reason=NO_REQUEST_ATTRS | tokenType={} | sub={}",
                    tokenType, sub);
            return;
        }

        HttpServletRequest request = attrs.getRequest();

        // 디버깅용: 토큰 엔드포인트의 grant_type 확인(민감정보 아님)
        String grantType = request.getParameter("grant_type");
        log.info("🔐 /oauth2/token grant_type={}", grantType);

        // 요청 메타(원인/흐름 파악용)
        String method = request.getMethod();
        String uri = request.getRequestURI();
        String qs = request.getQueryString();
        String fullPath = (qs == null ? uri : uri + "?" + qs);

        // DPoP proof는 표준적으로 "DPoP" 헤더에 실린 JWT 문자열
        String dpopHeader = request.getHeader("DPoP");

        // [스킵 조건] DPoP 헤더가 없으면 "Bearer 토큰"으로 간주하고 바인딩하지 않는다.
        // - DPoP를 강제하지 않는 환경(혼합 운용)에서 정상 케이스일 수 있음.
        if (dpopHeader == null || dpopHeader.isBlank()) {
            log.info("⚠️⚠️ [DPoP:BIND:SKIP] reason=NO_DPOP_HEADER | {} {} | tokenType={} | sub={} | headers.hasAuth={}",
                    method, fullPath, tokenType, sub, (request.getHeader("Authorization") != null));
            return;
        }

        // 보안/프라이버시: 헤더 원문을 그대로 남기지 않고 짧은 fingerprint만 로그에 기록
        String dpopFp = shortSha256Fp(dpopHeader);

        try {
            // DPoP 헤더(JWT)를 파싱하여 헤더/키 정보를 확인
            var signedJWT = com.nimbusds.jwt.SignedJWT.parse(dpopHeader);

            // proof 헤더 메타(민감정보 제외)
            var h = signedJWT.getHeader();
            String alg = (h.getAlgorithm() != null ? h.getAlgorithm().getName() : "null");
            String typ = (h.getType() != null ? h.getType().toString() : "null");
            String kid = (h.getKeyID() != null ? h.getKeyID() : "null");

            // DPoP proof에는 공개키(JWK)가 포함되어야 cnf.jkt 생성 가능
            // (주의) 구현에 따라 헤더에 jwk 대신 kid만 두는 경우가 있을 수 있음 → 그 경우 바인딩 불가
            JWK jwk = h.getJWK();
            if (jwk == null) {
                log.warn(
                        "⚠️⚠️ [DPoP:BIND:FAIL] reason=JWK_MISSING | {} {} | sub={} | dpop.fp={} | alg={} typ={} kid={}",
                        method, fullPath, sub, dpopFp, alg, typ, kid);
                return;
            }

            // 공개키 thumbprint를 계산하여 cnf.jkt로 바인딩
            String jkt = jwk.computeThumbprint().toString();

            Map<String, String> cnf = new HashMap<>();
            cnf.put("jkt", jkt);
            context.getClaims().claim("cnf", cnf);

            // 참고:
            // - access token의 JWS header "typ"는 일반적으로 access token 자체의 타입을 의미
            // - "dpop+jwt"는 원래 DPoP proof JWT의 typ에서 흔히 쓰이므로,
            // access token에 넣을지 여부는 정책/호환성에 따라 결정(논쟁적일 수 있음).
            // - 필요 없다면 아래 한 줄은 제거하는 편이 안전하다.
            context.getJwsHeader().type("dpop+jwt");

            log.info("✅✅ [DPoP:BIND:OK] {} {} | sub={} | dpop.fp={} | cnf.jkt={} | alg={} typ={} kid={}",
                    method, fullPath, sub, dpopFp, jkt, alg, typ, kid);

        } catch (Exception e) {
            // [실패] DPoP 헤더가 JWT 형식이 아니거나, 파싱/계산 중 예외 발생
            log.error("⚠️⚠️ [DPoP:BIND:FAIL] reason=EXCEPTION | {} {} | sub={} | dpop.fp={} | err={}",
                    method, fullPath, sub, dpopFp, e.toString());
        }
    }

    private String shortSha256Fp(String s) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] dig = md.digest(s.getBytes(StandardCharsets.UTF_8));
            // 앞 6바이트만 hex로(로그 짧게)
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 6; i++)
                sb.append(String.format("%02x", dig[i]));
            return sb.toString();
        } catch (Exception e) {
            return "fp-error";
        }
    }

}
