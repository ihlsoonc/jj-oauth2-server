package com.jinjin.kpcloginserver.common.route.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.jinjin.kpcloginserver.common.route.entity.RouteEntity;

import java.util.Optional;

@Repository
public interface RouteRepository extends JpaRepository<RouteEntity, String> {
    /**
     * key로 RouteEntity를 조회
     * @param key RouteEntity의 key 값
     * @return 해당 key에 해당하는 RouteEntity(Optional 형태)
     */
    Optional<RouteEntity> findByKey(String key);
}
