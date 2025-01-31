package com.jinjin.kpcausserver.common.controller;

import com.jinjin.kpcausserver.common.route.entity.RouteEntity;
import com.jinjin.kpcausserver.common.route.service.RouteService;

import lombok.AllArgsConstructor;

import java.util.HashMap;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@AllArgsConstructor
@RestController
@RequestMapping("/api/route")
public class RouteController {

    private final RouteService routeService;

    //route구성을 위해 path로 module명 조회
    @PostMapping("/get-route")
    public ResponseEntity<Optional<RouteEntity>> getRoute(@RequestBody HashMap<String, Object> requestBody)  {
        // Extract the key from the request body
        String routeKey = (String) requestBody.get("key");
        // Call the service to get the RouteEntity
        Optional<RouteEntity> routeEntity = routeService.getRouteByKey(routeKey);
        return ResponseEntity.ok(routeEntity);
    }
}
