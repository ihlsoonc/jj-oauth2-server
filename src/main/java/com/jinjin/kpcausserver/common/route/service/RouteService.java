package com.jinjin.kpcausserver.common.route.service;

import com.jinjin.kpcausserver.common.error.service.ExceptionService.NotFoundException;
import com.jinjin.kpcausserver.common.error.service.ExceptionService.DataAccessException;
import com.jinjin.kpcausserver.common.route.entity.RouteEntity;
import com.jinjin.kpcausserver.common.route.repository.RouteRepository;

import lombok.AllArgsConstructor;

import org.springframework.stereotype.Service;
import java.util.Optional;

@AllArgsConstructor
@Service
public class RouteService {

    private final RouteRepository routeRepository;

    /**
     * Fetches the RouteEntity by the given key.
     *
     * @param routeKey The key to fetch the RouteEntity.
     * @return The RouteEntity associated with the key.
    */
    public Optional<RouteEntity> getRouteByKey(String routeKey) {
        try {
            Optional<RouteEntity> routeEntity = routeRepository.findByKey(routeKey);
            if (routeEntity.isEmpty()) {        //optiional은 null Check 불필요.
                throw new NotFoundException("route 데이터를 찾을 수 없습니다. : "+ routeKey);
            }
            return routeEntity;
        }catch(NotFoundException e){
            throw e;
        }catch(Exception e){
            throw new DataAccessException("route 데이터 조회 중 오류가 발행하였습니다.", e);
        }
    }
}