

package com.jinjin.oauth2server.config;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.core.annotation.Order;
import org.springframework.core.env.Environment;
import org.springframework.http.MediaType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.core.OAuth2Token;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtDecoders;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationConsentService;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.config.annotation.web.configuration.OAuth2AuthorizationServerConfiguration;
import org.springframework.security.oauth2.server.authorization.config.annotation.web.configurers.OAuth2AuthorizationServerConfigurer;
import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenGenerator;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.servlet.util.matcher.MvcRequestMatcher;
import org.springframework.security.web.util.matcher.MediaTypeRequestMatcher;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.servlet.handler.HandlerMappingIntrospector;

import static org.springframework.security.config.Customizer.withDefaults;

import com.jinjin.oauth2server.filter.CorsLoggingFilter;
import com.jinjin.oauth2server.filter.RequestLoggingFilter;
import com.jinjin.oauth2server.filter.SecurityContextLoggingFilter;
import com.jinjin.oauth2server.repository.RegisterRepository;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.UUID;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;


@Slf4j
@AllArgsConstructor
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // Environment: 애플리케이션의 환경 정보 객체, 설정 파일(application.properties 등)의 값을 읽어올 수 있음
    private final Environment environment;

    // client web이 서버와 다른 port엣 실행되는 경우 port설정
    private final ClientProperties clientProperties;

    // permitAll path의 정의
    private final SecurityProperties securityProperties;

    
    @Bean
    @Order(1)
    public SecurityFilterChain authorizationServer(HttpSecurity http) throws Exception {
    
        OAuth2AuthorizationServerConfiguration.applyDefaultSecurity(http);
    
        http
                .getConfigurer(OAuth2AuthorizationServerConfigurer.class)
                        .oidc(withDefaults());
        http
                .exceptionHandling((exceptions) -> exceptions
                        .defaultAuthenticationEntryPointFor(
                                new LoginUrlAuthenticationEntryPoint("/login"),
                                new MediaTypeRequestMatcher(MediaType.TEXT_HTML)
                        )
                );
    
        return http.build();
    }
    
        // 아래 사용시 No static resource oauth2/v1/authorize. 발생
    // @Bean
    // @Order(1)
    // public SecurityFilterChain authorizationServer(HttpSecurity http) throws Exception {
    
    //     OAuth2AuthorizationServerConfigurer authorizationServerConfigurer =
    //     OAuth2AuthorizationServerConfigurer.authorizationServer();
    
    // http
    //     .securityMatcher(authorizationServerConfigurer.getEndpointsMatcher())
    //     .with(authorizationServerConfigurer, authorizationServer -> authorizationServer
    //         .registeredClientRepository(registeredClientRepository)
    //         .authorizationService(authorizationService)
    //         .authorizationConsentService(authorizationConsentService)
    //         .authorizationServerSettings(authorizationServerSettings)
    //         .tokenGenerator(tokenGenerator)
    //         .clientAuthentication(clientAuthentication -> {
    //             // 필요 시 설정 추가
    //         })
    //         .authorizationEndpoint(authorizationEndpoint -> {
    //             // 필요 시 설정 추가
    //         })
    //         .deviceAuthorizationEndpoint(deviceAuthorizationEndpoint -> {
    //             // 필요 시 설정 추가
    //         })
    //         .deviceVerificationEndpoint(deviceVerificationEndpoint -> {
    //             // 필요 시 설정 추가
    //         })
    //         .tokenEndpoint(tokenEndpoint -> {
    //             // 필요 시 설정 추가
    //         })
    //         .tokenIntrospectionEndpoint(tokenIntrospectionEndpoint -> {
    //             // 필요 시 설정 추가
    //         })
    //         .tokenRevocationEndpoint(tokenRevocationEndpoint -> {
    //             // 필요 시 설정 추가
    //         })
    //         .authorizationServerMetadataEndpoint(authorizationServerMetadataEndpoint -> {
    //             // 필요 시 설정 추가
    //         })
    //         .oidc(oidc -> oidc
    //             .providerConfigurationEndpoint(providerConfigurationEndpoint -> {
    //                 // 필요 시 설정 추가
    //             })
    //             .logoutEndpoint(logoutEndpoint -> {
    //                 // 필요 시 설정 추가
    //             })
    //             .userInfoEndpoint(userInfoEndpoint -> {
    //                 // 필요 시 설정 추가
    //             })
    //             .clientRegistrationEndpoint(clientRegistrationEndpoint -> {
    //                 // 필요 시 설정 추가
    //             })
    //         )
    //     )
    //     .exceptionHandling(exceptions -> exceptions
    //         .defaultAuthenticationEntryPointFor(
    //                 new LoginUrlAuthenticationEntryPoint("/login"),
    //                 new MediaTypeRequestMatcher(MediaType.TEXT_HTML)
    //         )
    //     );
    //     return http.build();
    // }


    @Bean
    @Order(2)
    public SecurityFilterChain securityFilterChain(HttpSecurity http, MvcRequestMatcher.Builder mvc) throws Exception {

        String serverPortStr = environment.getProperty("server.port", "8080");
        int serverPort = Integer.parseInt(serverPortStr);
        String cspPolicy = String.format("frame-ancestors 'self' http://localhost:%d", serverPort);
        
        log.info("✅ Content Security Policy 설정: {}", cspPolicy);

        // 🔹 보안 관련 기본 설정 비활성화
        http.csrf(AbstractHttpConfigurer::disable);
        log.info("🚫 CSRF 보호 비활성화");

        http.httpBasic(AbstractHttpConfigurer::disable);
        log.info("🚫 HTTP Basic 인증 비활성화");

        http.formLogin(configurer -> withDefaults());
        log.info("🔹 기본 폼 로그인 설정 완료");


        // http.cors(cors -> cors.disable()); // ✅ CORS 완전 비활성화

            
        http.cors(cors -> {
            cors.configurationSource(request -> {
                try {
                    CorsConfiguration configuration = new CorsConfiguration();
                    List<String> allowedOrigins;

                    try {
                        allowedOrigins = clientProperties.getWebPorts().stream()
                            .map(port -> "http://localhost:" + port)
                            .collect(Collectors.toList());
                    } catch (Exception e) {
                        allowedOrigins = new ArrayList<>();
                        log.error("❌ CORS 설정 중 예외 발생 (clientProperties.getWebPorts): {}", e.getMessage());
                    }
                    log.info("🔥 CORS allowedOrigins: {}", allowedOrigins);
                    configuration.setAllowedOrigins(allowedOrigins);
                    configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
                    configuration.setAllowCredentials(true);
                    configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type"));
                    configuration.setMaxAge(3600L);
                    configuration.setExposedHeaders(Arrays.asList("Authorization"));
                    return configuration;

                } catch (Exception e) {
                    log.error("❌ CORS 설정 중 예외 발생: {}", e.getMessage(), e);
                    return null; // 예외 발생 시 null 반환하여 Spring Security가 기본 설정을 사용하도록 함
                }
            });
         });


        // 🔹 인증 및 권한 설정
        http.authorizeHttpRequests(authorize -> {
            securityProperties.getPermitAllPaths().forEach(path -> {
                authorize.requestMatchers(path).permitAll();
                log.info("✅ permitAll 경로 : {}", path);
            });

            authorize.anyRequest().authenticated();
            log.info("🔹 그 외 모든 요청은 인증 필요");
        });

        // 🔹 보안 헤더 설정
        http.headers(headers -> headers
            .frameOptions(frameOptions -> frameOptions.sameOrigin())
            .contentSecurityPolicy(csp -> csp.policyDirectives(cspPolicy))
        );

        // 🔹 필터 추가
        http.addFilterBefore(new RequestLoggingFilter(), UsernamePasswordAuthenticationFilter.class);
        http.addFilterBefore(new CorsLoggingFilter(), UsernamePasswordAuthenticationFilter.class);
        http.addFilterBefore(new SecurityContextLoggingFilter(), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    
    @Bean
    public AuthorizationServerSettings authorizationServerSettings() {
        String serverPortStr = environment.getProperty("server.port", "8080"); // 기본값 8080
        String issuerUrl = "http://localhost:" + serverPortStr;
        log.info("✅ Issuer URL 설정: {}", issuerUrl); // ✅ Issuer URL 확인 로그

        return AuthorizationServerSettings.builder()
                .issuer(issuerUrl)
                .authorizationEndpoint("/oauth2/authorize")
                .tokenEndpoint("/oauth2/token")
                .tokenIntrospectionEndpoint("/oauth2/introspect") // 토큰 상태
                .tokenRevocationEndpoint("/oauth2/revoke") // 토큰 폐기 RFC 7009
                .jwkSetEndpoint("/oauth2/jwks") // 공개키 확인
                .oidcLogoutEndpoint("/connect/logout")
                .oidcUserInfoEndpoint("/connect/userinfo") // 리소스 서버 유저 정보 연관
                .oidcClientRegistrationEndpoint("/connect/register") // OAuth2 사용 신청
                .build();
    }
    
    @Bean
    // 키 쌍(RSA Public/Private Key)를 생성하고 보관
    public JWKSource<SecurityContext> jwkSource() {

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

        return (jwkSelector, securityContext) -> {
            log.info("🔍 JWK Selector 호출됨");
            return jwkSelector.select(jwkSet);
        };
    }
    
    // 2048비트 RSA 키 생성
    private static KeyPair generateRsaKey() {
        KeyPair keyPair;
        try {
            KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
            keyPairGenerator.initialize(2048);
            keyPair = keyPairGenerator.generateKeyPair();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
        return keyPair;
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

}
 