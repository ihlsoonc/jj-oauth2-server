package com.jinjin.oauth2server.config;

import static org.springframework.security.config.Customizer.withDefaults;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.core.env.Environment;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.authorization.config.annotation.web.configurers.OAuth2AuthorizationServerConfigurer;
import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.util.matcher.MediaTypeRequestMatcher;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.jinjin.oauth2server.loggingFilter.CorsLoggingFilter;
import com.jinjin.oauth2server.loggingFilter.RequestLoggingFilter;
import com.jinjin.oauth2server.loggingFilter.SecurityContextLoggingFilter;
import com.nimbusds.jose.JOSEObjectType;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.BadJOSEException;
import com.nimbusds.jose.proc.JOSEObjectTypeVerifier;
import com.nimbusds.jose.proc.SecurityContext;
import com.nimbusds.jwt.proc.ConfigurableJWTProcessor;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // ---------------------------------------------------------------------
    // 1) 기본 설정 / 프로퍼티
    // ---------------------------------------------------------------------
    private final Environment environment;
    private final ClientWebProperties clientWebProperties;
    private final WebPermitPaths webPermitPaths;

    /**
     * =========================================================
     * /userinfo 전용 체인 (API 엔드포인트만 처리)
     * 세션이 아닌 JWT/DPoP 기반 인증 사용 (Resource Server 방식)
     * 인증 실패 시 /login 리다이렉트 대신 401 Unauthorized 반환
     * =========================================================
     */
    @Bean
    @Order(1)
    public SecurityFilterChain userInfoChain(
            HttpSecurity http,
            JwtDecoder userInfoJwtDecoderAllowDpopTyp
    ) throws Exception {

        http
            .securityMatcher("/userinfo")
            .authorizeHttpRequests(a -> a.anyRequest().authenticated())
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt.decoder(userInfoJwtDecoderAllowDpopTyp))
            )
            // ✅ API니까 로그인 페이지로 튕기지 말고 401로
            .exceptionHandling(e -> e
                .authenticationEntryPoint((req, res, ex) -> res.sendError(401))
            );

        return http.build();
    }
    /**
     * =========================================================
     * (2) Authorization Server 체인
     * - /oauth2/authorize, /oauth2/token, /.well-known/*, /oauth2/jwks 등
     * - SAS 권장: applyDefaultSecurity + oidc 활성화 + (보강) EntryPoint/CSRF/CORS
     * =========================================================
     */

    @Bean
    @Order(2)
    public SecurityFilterChain authorizationServerSecurityFilterChain(HttpSecurity http)
            throws Exception {

    OAuth2AuthorizationServerConfigurer authorizationServerConfigurer = new OAuth2AuthorizationServerConfigurer();   // Authorization Server Configurer 생성

    // AS 엔드포인트 matcher 적용 (/oauth2/**, /.well-known/** 같은 AS 엔드포인트만 이 체인이
    // 처리하도록 제한)
    http.securityMatcher(authorizationServerConfigurer.getEndpointsMatcher());

    // 3. Authorization Server 적용 (apply 대신 DSL 방식)
    http.with(authorizationServerConfigurer,configurer->configurer.oidc(Customizer.withDefaults()) // OIDC 기능 활성화
    );

    // AS 엔드포인트 접근은 모두 로그인 필요
    http.authorizeHttpRequests(authorize->authorize.anyRequest().authenticated());

    // 브라우저 요청은 → /login, API → 401
    http.exceptionHandling(exceptions->exceptions.defaultAuthenticationEntryPointFor(new LoginUrlAuthenticationEntryPoint("/login"),new MediaTypeRequestMatcher(MediaType.TEXT_HTML)));

    // CSRF (AS 엔드포인트는 예외 처리 필요 :/oauth2/token 같은 API 요청은 CSRF 검사 제외)
    http.csrf(csrf->csrf.ignoringRequestMatchers(authorizationServerConfigurer.getEndpointsMatcher()));

    // CORS(다른 포트(프론트)에서 AS 호출 가능하게 CORS 허용)
    http.cors(withDefaults());

        return http.build();
    }

    /**
     * =========================================================
     * (3) 기본 웹 체인 (로그인/정적리소스 등)
     * - AS는 "사용자 인증"이 필요하므로 /login 처리 체인이 별도로 있어야 함
     * - formLogin + permitAll + (선택) CSP + 로깅 필터
     * =========================================================
     */
    @Bean
    @Order(3)
    public SecurityFilterChain defaultWebChain(
            HttpSecurity http,
            RequestLoggingFilter requestLoggingFilter,
            CorsLoggingFilter corsLoggingFilter,
            SecurityContextLoggingFilter securityContextLoggingFilter) throws Exception {

        // AS 엔드포인트는 @Order(2) 체인에서 처리하도록 제외
        http.securityMatcher("/login", "/join", "/register", "/error", "/css/**", "/images/**");  

        // 기본 인증은 사용하지 않음
        http.httpBasic(AbstractHttpConfigurer::disable);

        // 폼 로그인(세션 기반)에서는 CSRF 기본 활성(권장)
        http.csrf(csrf -> csrf
                .ignoringRequestMatchers("/register", "/join"));

        // 접근 제어

        http.authorizeHttpRequests(authorize -> {
            List<String> permitAll = webPermitPaths.getPermitAllPaths();
            if (permitAll == null) permitAll = List.of(); // ✅ null 방어
            permitAll.forEach(path -> {
                authorize.requestMatchers(path).permitAll();
                log.info("✅ permitAll 경로: {}", path);
            });
            authorize.anyRequest().authenticated();
        });

        // 로그인 페이지
        // http.formLogin(withDefaults());

        http.formLogin(form -> form
            .loginPage("/login")              // 우리가 만든 로그인 페이지
            .loginProcessingUrl("/login")     // POST 처리 URL
            .failureUrl("/login?error=true")  // 실패 시
            .permitAll()
        );

        // (선택) CORS: 로그인 페이지는 보통 불필요. 유지해도 큰 문제는 없음.
        http.cors(withDefaults());


        // (선택) CSP(frame-ancestors)
        String cspPolicy = frameAncestorsPolicy();
        log.info("✅ CSP(frame-ancestors) = {}", cspPolicy);
        // 보안 헤더 설정 (클릭재킹 방지 + iframe 제한)
        http.headers(headers -> headers
                .frameOptions(frame -> frame.sameOrigin())
                .contentSecurityPolicy(csp -> csp.policyDirectives(cspPolicy)));

        // 로깅 필터
        http.addFilterBefore(requestLoggingFilter, UsernamePasswordAuthenticationFilter.class);
        http.addFilterBefore(corsLoggingFilter, UsernamePasswordAuthenticationFilter.class);
        http.addFilterAfter(securityContextLoggingFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * -----------------------------
     * AuthorizationServerSettings (issuer 권장: 반드시 정확)
     * -----------------------------
     */
    @Bean
    public AuthorizationServerSettings authorizationServerSettings() {

        String serverPortStr = environment.getProperty("server.port", "8080");

        // ✅ 개발 기준(로컬)
        // - 운영에서는 반드시 "외부에서 접근 가능한 도메인(https 포함)"으로 설정해야 함
        String issuerUrl = "http://localhost:" + serverPortStr;

        log.info("✅ Issuer URL 설정: {}", issuerUrl);

        return AuthorizationServerSettings.builder()
                .issuer(issuerUrl)
                .build();
    }

    /*
     * -----------------------------
     * JWKSource (토큰 서명키)
     * -----------------------------
     */
    @Bean
    public JWKSource<SecurityContext> jwkSource() {

        // (선택/주의) 서버 재시작마다 키가 바뀝니다(인메모리 키 생성).
        // - 개발용 OK
        // - 운영용: KeyStore/Vault/HSM 등 "고정 키"로 관리 권장
        KeyPair keyPair = generateRsaKey();
        RSAPublicKey publicKey = (RSAPublicKey) keyPair.getPublic();
        RSAPrivateKey privateKey = (RSAPrivateKey) keyPair.getPrivate();

        String keyId = UUID.randomUUID().toString();
        RSAKey rsaKey = new RSAKey.Builder(publicKey)
                .privateKey(privateKey)
                .keyID(keyId)
                .build();

        JWKSet jwkSet = new JWKSet(rsaKey);
        log.info("✅ JWKSource 생성 완료");

        return (jwkSelector, securityContext) -> jwkSelector.select(jwkSet);
    }

    private static KeyPair generateRsaKey() {
        try {
            KeyPairGenerator g = KeyPairGenerator.getInstance("RSA");
            g.initialize(2048);
            return g.generateKeyPair();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    /*
     * -----------------------------
     * CORS 설정
     * -----------------------------
     */

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        // ✅ 허용 Origin 목록: allowed-origins + web-ports 기반 자동 생성 통합
        List<String> origins = clientWebProperties.resolveOrigins(); // yml 기반으로 생성된 Origin 목록
        log.info("🔥 CORS allowedOrigins(from client.*): {}", origins); // 로그 출력
        configuration.setAllowCredentials(true);
        configuration.setAllowedOrigins(origins); // ✅ 정확히 일치하는 Origin만 허용
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")); // 허용 메서드
        configuration.setAllowedHeaders(
                Arrays.asList("Authorization", "Content-Type", "DPoP", "Cache-Control", "Pragma", "X-Requested-With"));
        ; // 허용 헤더(필요 시 좁히기)
        configuration.setExposedHeaders(List.of("DPoP-Nonce")); // 프론트가 읽어야 하는 헤더만 노출
        configuration.setExposedHeaders(List.of(
                "DPoP-Nonce", // DPoP 재요청용
                "WWW-Authenticate" // 인증 에러 처리
        ));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration); // 전체 경로에 적용

        return source;
    }

    /**
     * CSP(frame-ancestors) 용: 허용 Origin들
     */
    public String frameAncestorsPolicy() {
        List<String> origins = clientWebProperties.resolveOrigins(); // yml 기반으로 생성된 Origin 목록
        String joined = String.join(" ", origins);

        return joined.isBlank()
                ? "frame-ancestors 'self'"
                : "frame-ancestors 'self' " + joined;
    }

    @Bean
    public BCryptPasswordEncoder bCryptPasswordEncoder() {
        return new BCryptPasswordEncoder();
    }
@Bean
public JwtDecoder userInfoJwtDecoderAllowDpopTyp() {

    // ✅ JwtDecoder를 "builder"로 생성하면서 커스터마이저를 붙인다
    return NimbusJwtDecoder
            .withJwkSetUri("http://localhost:9002/oauth2/jwks")
            .jwtProcessorCustomizer((ConfigurableJWTProcessor<SecurityContext> processor) -> {

                // ✅ typ 검증을 커스터마이징: JWT + dpop+jwt 허용
                Set<String> allowed = Set.of("JWT", "dpop+jwt");

                processor.setJWSTypeVerifier(new JOSEObjectTypeVerifier<SecurityContext>() {
                    @Override
                    public void verify(JOSEObjectType typ, SecurityContext context) throws BadJOSEException {
                        // typ가 없으면(Null) 통과시키고 싶으면 여기서 허용
                        if (typ == null) return;

                        if (!allowed.contains(typ.getType())) {
                            throw new BadJOSEException("JOSE header typ not allowed: " + typ.getType());
                        }
                    }
                });
            })
            .build();
}
}
