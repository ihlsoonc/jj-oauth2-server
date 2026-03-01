package com.jinjin.oauth2server.oauth2.repository;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jinjin.oauth2server.oauth2.entity.ConsentEntity;
public interface ConsentRepository extends JpaRepository<ConsentEntity, ConsentEntity.AuthorizationConsentId> {
// public interface ConsentRepository extends JpaRepository<ConsentEntity, String> {

    Optional<ConsentEntity> findByRegisteredClientIdAndPrincipalName(String registeredClientId, String principalName);
    void deleteByRegisteredClientIdAndPrincipalName(String registeredClientId, String principalName);
}