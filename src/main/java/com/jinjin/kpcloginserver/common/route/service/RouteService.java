package com.jinjin.kpcloginserver.common.route.service;

import com.jinjin.kpcloginserver.common.error.service.ExceptionService.NotFoundException;
import com.jinjin.kpcloginserver.common.error.service.ExceptionService.DataAccessException;
import com.jinjin.kpcloginserver.common.route.entity.RouteEntity;
import com.jinjin.kpcloginserver.common.route.repository.RouteRepository;

import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class RouteService {

    private final RouteRepository routeRepository;

    public RouteService(RouteRepository routeRepository) {
        this.routeRepository = routeRepository;
    }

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