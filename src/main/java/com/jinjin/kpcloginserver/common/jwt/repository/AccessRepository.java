package com.jinjin.kpcloginserver.common.jwt.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import com.jinjin.kpcloginserver.common.jwt.entity.AccessEntity;

public interface AccessRepository extends JpaRepository<AccessEntity, Long> {
    Boolean existsByuserid(String userid);

    @Transactional
    void deleteByuserid(String userid);

    AccessEntity findByuserid(String userid); 
}
