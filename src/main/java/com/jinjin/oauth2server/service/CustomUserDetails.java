package com.jinjin.oauth2server.service;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.jinjin.oauth2server.user.dto.UserDto;


// Spring Security의 기본 제공 스펙 이상으로 사용자 정보(이름, 부서, 연락처 등)를 토큰에 담거나 검증에 활용하고 싶다면 반드시 필요
public class CustomUserDetails implements UserDetails {

    private final String username;
    private final String role;

    // 기존 엔티티 대신 DTO로 받는 생성자 추가
    public CustomUserDetails(UserDto userDto) {
        this.username = userDto.getUsername();
        this.role = userDto.getRole();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(role));
    }

    @Override
    public String getPassword() {
        return null; // 필요에 따라 추가
    }

    @Override
    public String getUsername() {
        return username;
    }

    // 나머지 메서드 구현
}

