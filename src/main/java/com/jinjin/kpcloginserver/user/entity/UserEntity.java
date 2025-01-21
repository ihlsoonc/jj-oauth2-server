package com.jinjin.kpcloginserver.user.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

/*
 * 사용자 테이블
 */
@Entity
@Table(name = "user")
public class UserEntity {

    @Id
    @Column(name = "id", unique = true, nullable = false, updatable = false)
    private String id; // UUID로 생성된 고유 식별자
    private String username; // 사용자 이름
    private String email;    // 이메일
    private String password; // 비밀번호
    private String telno;    // 전화번호
    private String role;     // 사용자 권한

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt; // 생성 시간

    @Override
    public String toString() {
        return "UserEntity{" +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", telno='" + telno + '\'' +
                ", role='" + role + '\'' +
                "id='" + id +
                '}';
    }

    // Getter와 Setter
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getTelno() {
        return telno;
    }

    public void setTelno(String telno) {
        this.telno = telno;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    // Entity가 persist되기 전 실행
    @PrePersist
    protected void onCreate() {
        if (this.id == null) {
            this.id = UUID.randomUUID().toString(); // UUID를 고유 ID로 생성
        }
        this.createdAt = LocalDateTime.now();
    }
}
