package com.jinjin.oauth2server.service;

import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.jinjin.oauth2server.entity.UserEntity;
import com.jinjin.oauth2server.repository.UserRepository;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/* customUserdetails를 사용하지 않고 User.builder를 사용함을 유의 */
@AllArgsConstructor
@Slf4j
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.info("🔍 [로그인 시도] username: {}", username);        
        UserEntity entity = userRepository.findByMobile(username)           // vue에서 mobile번호로 로그인 함
        // UserEntity entity = userRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.warn("❌ [로그인 실패] 사용자를 찾을 수 없음: {}", username);
                    return new UsernameNotFoundException("사용자를 찾을 수 없습니다: " + username);
                });
                List<GrantedAuthority> authorities;
                if (entity.getRole() != null) {
                    authorities = List.of(new SimpleGrantedAuthority("ROLE_" + entity.getRole()));
                } else {
                    authorities = List.of(); // 권한 없음 처리
                }
                
                UserDetails userDetails = new User(
                    entity.getUsername(),                     // username
                    entity.getPassword(),                     // password
                    // true,                                 // enabled (임시로 true 하드코딩)
                    // true,                       // accountNonExpired (임시로 true 하드코딩)
                    // true,                   // credentialsNonExpired (임시로 true 하드코딩)
                    // true,                        // accountNonLocked (임시로 true 하드코딩)
                    List.of(new SimpleGrantedAuthority(entity.getRole())) // 권한 리스트
                );
                
        log.info("✅ [로그인 성공] username: {}, authorities : {}", userDetails.getUsername(), userDetails.getAuthorities());

        return userDetails;
    }
    
}
