package com.jinjin.kpcloginserver.jwt.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import com.jinjin.kpcloginserver.jwt.entity.RefreshEntity;

public interface RefreshRepository extends JpaRepository<RefreshEntity, Long> {
    Boolean existsByrefresh(String refresh);

    @Transactional
    void deleteByrefresh(String refresh);

}
