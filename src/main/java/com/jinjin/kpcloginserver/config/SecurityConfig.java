/**
 * 주요 클래스 설명:
 * - SecurityConfig:
 *   Spring Security의 필터 체인을 구성하고 인증 및 권한 관련 설정을 정의
 */

/**
 * 주요 필드 및 메서드 설명:
 * 1. jwtUtil:
 *    - JWT 관련 작업을 처리하는 유틸리티 객체
 * 2. refreshRepository:accessRepository
 *    - 토큰 관리에 필요한 데이터베이스 레포지토리
 * 3. jwtProperties:
 *    - JWT 관련 설정 정보를 보관하는 프로퍼티 객체
 * 4. securityFilterChain(HttpSecurity http, MvcRequestMatcher.Builder mvc):
 *    - Spring Security의 필터 체인을 구성
 *    - 주요 설정:
 *      . CORS 정책 정의
 *      . 특정 경로에 대해 접근 제어 설정
 *      . 세션 상태를 STATELESS로 설정하여 세션 비활성화
 *      . Content Security Policy(CSP)와 X-Frame-Options 설정
 * 5. mvc(HandlerMappingIntrospector introspector):
 *    - MVC 요청 매처 빌더를 생성
 *    - Spring MVC 요청 경로와 패턴을 매칭
 * 6. bCryptPasswordEncoder():
 *    - BCrypt 해싱 알고리즘을 사용하는 비밀번호 인코더를 빈으로 등록
 * 7. authenticationManager(AuthenticationConfiguration authConfiguration):
 *    - Spring Security 인증 관리자 빈 등록
 */

/**
 * 주요 필터 추가:
 * 1. LoginFilter: 로그인 요청 처리
 *    - Access Token 및 Refresh Token 발급
 * 2. JWTFilter:
 *    - 요청의 JWT 토큰을 검증하여 사용자 인증
 * 3. CustomLogoutFilter:
 *    - 로그아웃 요청 처리
 *    - Refresh Token 삭제 및 쿠키 초기화
 * 4. RequestLoggingFilter:
 *    - 요청 정보(URI, 메서드, 헤더 등)를 로깅
 */


 package com.jinjin.kpcloginserver.config;

import com.jinjin.kpcloginserver.jwt.JwtProperties;
import com.jinjin.kpcloginserver.filter.CustomLogoutFilter;
import com.jinjin.kpcloginserver.filter.JWTFilter;
import com.jinjin.kpcloginserver.filter.LoginFilter;
import com.jinjin.kpcloginserver.filter.RequestLoggingFilter;
import com.jinjin.kpcloginserver.jwt.repository.RefreshRepository;
import com.jinjin.kpcloginserver.jwt.repository.AccessRepository;
import com.jinjin.kpcloginserver.jwt.service.JWTUtil;

import org.springframework.core.env.Environment;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.logout.LogoutFilter;
import org.springframework.security.web.servlet.util.matcher.MvcRequestMatcher;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.servlet.handler.HandlerMappingIntrospector;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Configuration
@EnableWebSecurity
// @AllArgsConstructor
public class SecurityConfig {

    Logger logger = LoggerFactory.getLogger(SecurityConfig.class);

    // AuthenticationConfiguration: Spring Security에서 인증 관리와 관련된 설정을 제공
    private final AuthenticationConfiguration authConfiguration; 

    // JwtProperties: JWT 관련 설정(토큰 만료 시간, 키 등)을 담고 있는 프로퍼티 객체
    private final JwtProperties jwtProperties;

    // JWTUtil: JWT 생성 및 검증, 토큰 처리 로직을 담당하는 유틸리티 클래스
    private final JWTUtil jwtUtil;

    // RefreshRepository: Refresh 토큰의 데이터베이스 저장소
    private final RefreshRepository refreshRepository;

    // AccessRepository: Access 토큰의 데이터베이스 저장소
    private final AccessRepository accessRepository;

    // Environment: 애플리케이션의 환경 정보 객체, 설정 파일(application.properties 등)의 값을 읽어올 수 있음
    private final Environment environment;

    // client web이 서버와 다른 port엣 실행되는 경우 port설정
    private final ClientProperties clientProperties;

    public SecurityConfig(
            AuthenticationConfiguration authConfiguration,
            JwtProperties jwtProperties,
            JWTUtil jwtUtil,
            RefreshRepository refreshRepository,
            AccessRepository accessRepository,
            Environment environment,
            ClientProperties clientProperties
    ) {
        this.authConfiguration = authConfiguration;
        this.jwtProperties = jwtProperties;
        this.jwtUtil = jwtUtil;
        this.refreshRepository = refreshRepository;
        this.accessRepository = accessRepository;
        this.environment = environment;
        this.clientProperties =clientProperties;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, MvcRequestMatcher.Builder mvc) throws Exception {
        String serverPortStr = environment.getProperty("server.port", "8080"); // 'server.port' 값을 가져오고 기본값은 8080으로 설정
        int serverPort = Integer.parseInt(serverPortStr); // 문자열을 정수로 변환
        String cspPolicy = String.format("frame-ancestors 'self' http://localhost:%d", serverPort); //iframe정책 설정용

        // 비활성화 설정
        http.csrf(AbstractHttpConfigurer::disable)      // CSRF 보호 비활성화
            .httpBasic(AbstractHttpConfigurer::disable)     // HTTP Basic 인증 비활성화
            .formLogin(AbstractHttpConfigurer::disable);       // Form-based 로그인 비활성화
            
        // CORS 설정
        http.cors(cors -> cors.configurationSource(request -> {
            CorsConfiguration configuration = new CorsConfiguration();
            List<String> allowedOrigins;
            try {
                allowedOrigins = clientProperties.getWebPorts().stream()   //client web port
                    .map(port -> "http://localhost:" + port)
                    .collect(Collectors.toList());
            } catch (NullPointerException e) {
                allowedOrigins = Collections.emptyList(); // 문제 발생시 빈 리스트로 대체
            }
            allowedOrigins.add("http://localhost:" + serverPortStr); // 서버 port 추가 
            configuration.setAllowedOrigins(allowedOrigins);

            configuration.setAllowedMethods(Collections.singletonList("*")); // 모든 HTTP 메서드 허용
            configuration.setAllowCredentials(true); // 쿠키 및 인증 정보 포함 허용
            configuration.setAllowedHeaders(Collections.singletonList("*")); // 모든 헤더 허용
            configuration.setMaxAge(3600L); // 옵션 요청(Preflight) 캐싱 시간 설정 (3600초 = 1시간)
            configuration.setExposedHeaders(Arrays.asList("Authorization")); // 클라이언트에 노출할 헤더 설정
            
            // CORS 설정 로깅
            // logger.info("\n------------------  CORS Configuration allowed Origins: {}\n", configuration.getAllowedOrigins());
            return configuration; // 완성된 CORS 설정 반환
        }));
  
        // 권한 및 인증 설정 .permitlAll()도 filter chain을 거치므로 jwtfilter의 shouldnotFiler에 기술해야 한다.
        http.authorizeHttpRequests(authorize -> authorize
                .requestMatchers(mvc.pattern("/login")).permitAll()
                .requestMatchers(mvc.pattern("/register")).permitAll()
                .requestMatchers(mvc.pattern("/api/jwt/get-access")).permitAll()
                .requestMatchers(mvc.pattern("/api/user/get-telno-count")).permitAll()
                .requestMatchers(mvc.pattern("/api/user/get-email-count")).permitAll()
                .requestMatchers(mvc.pattern("/api/sendsms/send-auth-code")).permitAll()
                .requestMatchers(mvc.pattern("/api/sendsms/verify-code")).permitAll()
                .requestMatchers(mvc.pattern("/reissue-access-token")).permitAll()
                .requestMatchers(mvc.pattern("/api/pg**")).permitAll()
                /* 
                * client(vue) 프로그램 build 후 수행되는 path, .
                */
                .requestMatchers("/indexkpclogin.html","/indexkpcmain.html", "/indexkpcplayer.html","/indexkpctraining.html","/indexkpcoperation.html").permitAll() 
                .requestMatchers("/kpclogin","/kpcmain","/kpcplayer","/kpctraining","/kpcoperation").permitAll() 
                .requestMatchers("/WEB-INF/**","/WEB-INF/views/**","/assets/**","/css/**", "/icons/**","/images/**","/favicon.ico").permitAll() 
                .requestMatchers("/error/**").permitAll() // 에러 경로 허용
                .anyRequest().authenticated()
        );

        // 세션 관리 설정
        http.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        // 보안 헤더 설정
        http.headers(headers -> headers
                // 동일 출처에서만 iframe 허용,오래된 브라우저와의 호환성을 위해 필요
                .frameOptions(frameOptions -> frameOptions.sameOrigin()) 
                .contentSecurityPolicy(csp -> csp.policyDirectives(cspPolicy))
        );

        // 필터 추가 
        http.addFilterAt(new LoginFilter(authenticationManager(authConfiguration), refreshRepository, accessRepository, jwtUtil, jwtProperties), UsernamePasswordAuthenticationFilter.class);
        http.addFilterBefore(new JWTFilter(jwtUtil), LoginFilter.class);
        http.addFilterBefore(new CustomLogoutFilter(jwtUtil, refreshRepository), LogoutFilter.class);
        http.addFilterBefore(new RequestLoggingFilter(), UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    // MVC 요청 매처 빌더 등록
    @Bean
    public MvcRequestMatcher.Builder mvc(HandlerMappingIntrospector introspector) {
        return new MvcRequestMatcher.Builder(introspector);
    }

    // BCrypt 비밀번호 인코더 빈 등록
    @Bean
    public BCryptPasswordEncoder bCryptPasswordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // 인증 관리자 빈 등록
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfiguration) throws Exception {
        return authConfiguration.getAuthenticationManager();
    }

}
