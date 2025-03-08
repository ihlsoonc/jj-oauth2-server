package com.jinjin.oauth2server.entity;

import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

/*
 * 사용자 테이블
 */
@Getter
@Setter
@Entity
@Table(name = "user")

public class UserEntity {

    @Id
    @Column(name = "id", unique = true, nullable = false, updatable = false)
    private String id; // UUID로 생성된 고유 식별자

    @Column(name = "userid", nullable = false)
    private String userid; // 사용자 아이디

    @Column(name = "username", nullable = false)
    private String username; // 사용자 고유 uuid

    @Column(name = "name", nullable = false)
    private String name; // 사용자 이름

    @Column(name = "email", nullable = false, unique = true)
    private String email; // 이메일

    @Column(name = "password", nullable = false)
    private String password; // 비밀번호

    @Column(name = "mobile", nullable = false, unique = true)
    private String mobile; // 전화번호

    @Column(name = "roles", nullable = false)
    private String roles; // roles

    @Column(name = "postcode")
    private String postcode; // 우편번호

    @Column(name = "addr1")
    private String addr1; // 주소1

    @Column(name = "addr2")
    private String addr2; // 주소2

    @Column(name = "createdat", nullable = false, updatable = false)
    private LocalDateTime createdAt; // 생성 시간

    @PrePersist
    protected void onCreate() {
        if (this.id == null) {
            this.id = UUID.randomUUID().toString(); // UUID를 고유 ID로 생성
            this.username = this.id;
        }
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now(); // 생성 시간 설정
        }
    }
    
}

