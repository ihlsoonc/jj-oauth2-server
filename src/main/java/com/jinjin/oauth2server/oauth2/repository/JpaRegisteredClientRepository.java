package com.jinjin.oauth2server.oauth2.repository;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;

import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;
import org.springframework.stereotype.Component;

import com.jinjin.oauth2server.oauth2.entity.RegisterEntity;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class JpaRegisteredClientRepository implements RegisteredClientRepository {

    private final RegisterRepository registerRepository;

    @Override
    public RegisteredClient findByClientId(String clientId) {
        return registerRepository.findByClientId(clientId)
                .map(e -> {
                    return toRegisteredClient(e);
                })
                .orElseGet(() -> {
                    log.warn("❌ RegisterEntity 조회 실패: clientId={}", clientId);
                    return null;
                });
    }

    @Override
    public RegisteredClient findById(String id) {
        return registerRepository.findById(id)
                .map(e -> {
                    return toRegisteredClient(e);
                })
                .orElseGet(() -> {
                    log.warn("❌ RegisterEntity 조회 실패: id={}", id);
                    return null;
                });
    }

    @Override
    public void save(RegisteredClient registeredClient) {
        throw new UnsupportedOperationException("JpaRegisteredClientRepository는 읽기 전용입니다.");
    }

    /**
     * RegisterEntity(DB) -> RegisteredClient(SAS)
     */
    private RegisteredClient toRegisteredClient(RegisterEntity e) {


        // -----------------------------
        // 필수값 체크
        // -----------------------------
        if (e.getId() == null || e.getClientId() == null) {
            log.warn("❌ 필수값 누락으로 RegisteredClient 생성 불가: id={}, clientId={}",
                    e.getId(), e.getClientId());
            return null;
        }

        RegisteredClient.Builder b = RegisteredClient.withId(e.getId())
                .clientId(e.getClientId())
                .clientSecret(e.getClientSecret()) // ⚠️ 로그 금지
                .clientName(nvl(e.getClientName(), e.getClientId()));

        // -----------------------------
        // 1) Client Authentication Methods
        // -----------------------------
        List<String> authMethods = splitCsv(e.getClientAuthenticationMethods());

        if (authMethods.isEmpty()) {
            log.info("❌ clientAuthenticationMethods 비어있음 → 기본값 CLIENT_SECRET_BASIC 사용");
            b.clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC);
        } else {
            for (String m : authMethods) {
                ClientAuthenticationMethod method = toClientAuthMethod(m);
                if (method != null) {
                    b.clientAuthenticationMethod(method);
                } else {
                    log.warn("❌ 알 수 없는 clientAuthenticationMethod 무시: {}", m);
                }
            }
        }

        // -----------------------------
        // 2) Authorization Grant Types
        // -----------------------------
        List<String> grants = splitCsv(e.getAuthorizationGrantTypes());
        log.info("🚪RegisterEntity 조회 authorizationGrantTypes(raw)={}", grants);

        if (grants.isEmpty()) {
            log.info("❌ grantTypes 비어있음 → 기본값 AUTHORIZATION_CODE 사용");
            b.authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE);
        } else {
            for (String g : grants) {
                AuthorizationGrantType grant = toGrantType(g);
                if (grant != null) {
                    b.authorizationGrantType(grant);
                } else {
                    log.warn("❌ 알 수 없는 authorizationGrantType 무시: {}", g);
                }
            }
        }

        // -----------------------------
        // 3) Redirect URIs
        // -----------------------------
        List<String> redirectUris = splitCsv(e.getRedirectUris());

        for (String uri : redirectUris) {
            b.redirectUri(uri);
        }

        List<String> postLogoutUris = splitCsv(e.getPostLogoutRedirectUris());
        if (!postLogoutUris.isEmpty()) {
            for (String uri : postLogoutUris) {
                b.postLogoutRedirectUri(uri);
            }
        }

        // -----------------------------
        // 4) Scopes
        // -----------------------------
        List<String> scopes = splitCsv(e.getScopes());

        if (scopes.isEmpty()) {
            log.info("❌ scopes 비어있음 → 기본값 openid 사용");
            b.scope("openid");
        } else {
            for (String s : scopes) {
                b.scope(s);
            }
        }

        // ----------------------------------------------------------------
        // 5) Client / Token Settings(db값을 사용하지 않고 여기서 세팅)
        // ----------------------------------------------------------------
        b.clientSettings(ClientSettings.builder().build());

        TokenSettings tokenSettings = TokenSettings.builder()
                .accessTokenTimeToLive(Duration.ofMinutes(2))
                .refreshTokenTimeToLive(Duration.ofDays(5))
                .reuseRefreshTokens(false)
                .build();

        b.tokenSettings(tokenSettings);
        RegisteredClient rc = b.build();
        return rc;
    }

    // --------------------------------
    // 유틸
    // --------------------------------

    private static List<String> splitCsv(String v) {
        if (v == null) return List.of();
        String s = v.trim();
        if (s.isEmpty()) return List.of();
        return Arrays.stream(s.split(","))
                .map(String::trim)
                .filter(x -> !x.isEmpty())
                .toList();
    }

    private static String nvl(String v, String def) {
        return (v == null || v.isBlank()) ? def : v;
    }

    private static ClientAuthenticationMethod toClientAuthMethod(String raw) {
        if ("client_secret_basic".equalsIgnoreCase(raw)) return ClientAuthenticationMethod.CLIENT_SECRET_BASIC;
        if ("client_secret_post".equalsIgnoreCase(raw)) return ClientAuthenticationMethod.CLIENT_SECRET_POST;
        if ("none".equalsIgnoreCase(raw)) return ClientAuthenticationMethod.NONE;
        return null;
    }

    private static AuthorizationGrantType toGrantType(String raw) {
        if ("authorization_code".equalsIgnoreCase(raw)) return AuthorizationGrantType.AUTHORIZATION_CODE;
        if ("refresh_token".equalsIgnoreCase(raw)) return AuthorizationGrantType.REFRESH_TOKEN;
        if ("client_credentials".equalsIgnoreCase(raw)) return AuthorizationGrantType.CLIENT_CREDENTIALS;
        return null;
    }
}
// ofile%20email%20read%20offline_access&state=WwIE6kpAx4q24ecGbmdmXPB5niHt107f13cZna63YmA%3D&redirect_uri=http://localhost:9001/login/oauth2/code/jinjin&nonce=CTPVKO5Xx5lny2P2AgRbWQ8-xJA5rNy0imopbl5AWV0&continue
// 2026-02-23T14:47:09.198+09:00 DEBUG 6440 --- [oauth2server] [nio-9002-exec-6] w.c.HttpSessionSecurityContextRepository : Retrieved SecurityContextImpl [Authentication=UsernamePasswordAuthenticationToken [Principal=org.springframework.security.core.userdetails.User [Username=6807b3d3-efa7-477c-9951-a430515b7964, Password=[PROTECTED], Enabled=true, AccountNonExpired=true, CredentialsNonExpired=true, AccountNonLocked=true, Granted Authorities=[ROLE_ADMIN,USER]], Credentials=[PROTECTED], Authenticated=true, Details=WebAuthenticationDetails [RemoteIpAddress=0:0:0:0:0:0:0:1, SessionId=A1FD93705473FAD5C3E8AC6EE8347C50], Granted Authorities=[ROLE_ADMIN,USER]]]
// 2026-02-23T14:47:09.199+09:00  INFO 6440 --- [oauth2server] [nio-9002-exec-6] c.j.o.o.r.JpaRegisteredClientRepository  : 
// 🚪findByClientId 호출: clientId=59ed8dae-7070-460f-abe0-50e04e2a4cf9
// 2026-02-23T14:47:09.203+09:00  INFO 6440 --- [oauth2server] [nio-9002-exec-6] c.j.o.o.r.JpaRegisteredClientRepository  : 🚪RegisterEntity 조회 성공: id=2ba1b5f0-7f10-4576-b1cd-d0d16d637870, clientId=59ed8dae-7070-460f-abe0-50e04e2a4cf9
// 2026-02-23T14:47:09.204+09:00  INFO 6440 --- [oauth2server] [nio-9002-exec-6] c.j.o.o.r.JpaRegisteredClientRepository  : 🚪clientAuthenticationMethods(raw)=[client_secret_basic]
// 2026-02-23T14:47:09.204+09:00  INFO 6440 --- [oauth2server] [nio-9002-exec-6] c.j.o.o.r.JpaRegisteredClientRepository  : 🚪authorizationGrantTypes(raw)=[refresh_token, authorization_code]
// 2026-02-23T14:47:09.204+09:00  INFO 6440 --- [oauth2server] [nio-9002-exec-6] c.j.o.o.r.JpaRegisteredClientRepository  : 🚪scopes(raw)=[openid, profile, email, read, offline_access]
// 2026-02-23T14:47:09.204+09:00  INFO 6440 --- [oauth2server] [nio-9002-exec-6] c.j.o.o.r.JpaRegisteredClientRepository  : 🚪tokenSettings: accessTTL=120s, refreshTTL=432000s, reuseRefreshTokens=false
// 2026-02-23T14:47:09.242+09:00  INFO 6440 --- [oauth2server] [nio-9002-exec-6] c.j.o.o.r.JpaRegisteredClientRepository  : 
// 🚪findById 호출: id=2ba1b5f0-7f10-4576-b1cd-d0d16d637870
