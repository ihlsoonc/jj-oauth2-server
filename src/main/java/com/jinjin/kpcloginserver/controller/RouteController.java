package com.jinjin.kpcloginserver.controller;

import com.jinjin.kpcloginserver.common.route.entity.RouteEntity;
import com.jinjin.kpcloginserver.common.route.service.RouteService;

import java.util.HashMap;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/route")
public class RouteController {

    private final RouteService routeService;

    public RouteController(RouteService routeService) {
        this.routeService = routeService;
    }

    @PostMapping("/get-route")
    public ResponseEntity<Optional<RouteEntity>> getRoute(@RequestBody HashMap<String, Object> requestBody)  {
        // Extract the key from the request body
        String routeKey = (String) requestBody.get("key");
        // Call the service to get the RouteEntity
        Optional<RouteEntity> routeEntity = routeService.getRouteByKey(routeKey);
        return ResponseEntity.ok(routeEntity);
    }
}
