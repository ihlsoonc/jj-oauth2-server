package com.jinjin.oauth2server.oauth2.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jinjin.oauth2server.oauth2.entity.RegisterEntity;

public interface RegisterRepository extends JpaRepository<RegisterEntity, String> {
    Optional<RegisterEntity> findByClientId(String clientId);
}