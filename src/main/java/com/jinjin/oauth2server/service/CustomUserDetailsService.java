package com.jinjin.oauth2server.service;

import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.jinjin.oauth2server.oauth2.entity.UserEntity;
import com.jinjin.oauth2server.oauth2.repository.UserRepository;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/* customUserdetails를 사용하지 않고 User.builder를 사용함을 유의 */
@AllArgsConstructor
@Slf4j
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String mobile) throws UsernameNotFoundException {
        log.info("🔍 [로그인 시도] mobile: {}", mobile);

        UserEntity entity = userRepository.findByMobile(mobile)
                .orElseThrow(() -> {
                    log.warn("❌ [로그인 실패] 사용자를 찾을 수 없음: {}", mobile);
                    return new UsernameNotFoundException("사용자를 찾을 수 없습니다: " + mobile);
                });

        // ✅ ROLE_ 중복 방지 + null/blank 방어
        List<GrantedAuthority> authorities;
        String role = entity.getRoles();
        if (role != null && !role.isBlank()) {
            String roleValue = role.startsWith("ROLE_") ? role : "ROLE_" + role;
            authorities = List.of(new SimpleGrantedAuthority(roleValue));
        } else {
            authorities = List.of();
        }

        // ✅ username에 UUID(=entity.getId() 또는 entity.getUsername())를 넣으면 sub로 쓰기 좋음
        // 현재 entity.getUsername()이 UUID로 세팅되는 구조라면 그대로 둬도 됨.
        String principalName = (entity.getId() != null && !entity.getId().isBlank())
                ? entity.getId()
                : entity.getUsername(); // fallback

        UserDetails userDetails = new User(
                principalName,          // ✅ sub로 쓰기 좋은 값(UUID)
                entity.getPassword(),
                authorities
        );

        log.info("✅ [로그인 성공] principalName: {}, authorities: {}",
                userDetails.getUsername(), userDetails.getAuthorities());

        return userDetails;
    }
}
